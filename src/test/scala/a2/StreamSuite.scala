package a2

import a2.analysis.Q1TopN
import a2.analysis.Q2Groupagg
import a2.io.CsvLoader
import a2.stream.{StreamQ1Q2, StreamResult}

// ai-assisted: #N (T)
class StreamSuite extends munit.FunSuite:

  private val messyLines = Vector(
    "State,District ,Crop,Area ,Production",
    "Kerala,KOLLAM,Rice,100,200",
    "Kerala,KOLLAM,Rice,100,200",         // exact duplicate of the line above
    "",                                    // blank line, not counted
    "Punjab,LUDHIANA,Wheat,400",           // 4 fields against 5 columns
    "Punjab,AMRITSAR,Potato,50,abc",       // Production is not a number
    "Assam,JORHAT,Sugarcane,,700",         // Area is empty
    "Assam,JORHAT,Jute,40,80"
  )

  test("stream Q1 on clean_small gives the hand calculated top 7"):
    // hand calculation: Rice 200+400+900+300 = 1800, Wheat 1200+600 = 1800,
    // Potato 1000+200 = 1200, Sugarcane 700, Coconut 500, Banana 300+100 = 400, Maize 250+150+0 = 400
    // ties at 1800 and at 400 are ordered by name: Rice before Wheat, Banana before Maize
    val result = StreamQ1Q2.run(text("clean_small.csv").linesIterator)
    assertEquals(
      result.q1,
      Seq((1, "Rice", 1800.0), (2, "Wheat", 1800.0), (3, "Potato", 1200.0), (4, "Sugarcane", 700.0),
        (5, "Coconut", 500.0), (6, "Banana", 400.0), (7, "Maize", 400.0))
    )

  test("stream Q2 on clean_small gives the hand calculated state means"):
    // hand calculation: Assam (300+80+700+50+200)/5 = 266, Bihar (250+150+30+150+120)/5 = 140,
    // Kerala (200+500+400+300+100)/5 = 300, Punjab (1200+900+600+1000+0)/5 = 740
    val result = StreamQ1Q2.run(text("clean_small.csv").linesIterator)
    assertEquals(result.q2, Seq(("Assam", 266.0), ("Bihar", 140.0), ("Kerala", 300.0), ("Punjab", 740.0)))

  test("stream counts each kind of bad record and skips the blank line"):
    // hand calculation: 6 non-blank records after the header, so read = 6
    // duplicate Rice 1, short Wheat 1, bad number 1, empty Area 1 -> rejected = 4
    // accepted = Rice and Jute = 2, and 2 + 4 = 6
    val result = StreamQ1Q2.run(messyLines.iterator)
    assertEquals(result.read, 6)
    assertEquals(result.accepted, 2)
    assertEquals(result.rejected, 4)
    assertEquals(
      result.errorCounts,
      Map("duplicate" -> 1, "wrong_column_count" -> 1, "bad_number" -> 1, "empty_column" -> 1)
    )
    // Q1: Rice 200, Jute 80. Q2: Assam 80/1 = 80, Kerala 200/1 = 200
    assertEquals(result.q1, Seq((1, "Rice", 200.0), (2, "Jute", 80.0)))
    assertEquals(result.q2, Seq(("Assam", 80.0), ("Kerala", 200.0)))

  test("stream gives the same answers as the List version on messy data"):
    val loaded = CsvLoader.load(messyLines.mkString("\n"))   // use your real List loader name
    val streamed = StreamQ1Q2.run(messyLines.iterator)
    // both versions read the same text, so every number must agree
    assertEquals(streamed.read, loaded.read)
    assertEquals(streamed.accepted, loaded.rows.size)
    assertEquals(streamed.rejected, loaded.errors.size)
    assertEquals(streamed.q1, Q1TopN.run(loaded.rows))
    assertEquals(streamed.q2, Q2Groupagg.run(loaded.rows))

  test("stream handles 100000 generated rows without a collection of rows in the test"):
    // hand calculation: Production runs 0 to 99999, so the sum is 99999 * 100000 / 2 = 4999950000
    // one state, so the mean is 4999950000 / 100000 = 49999.5, and every row is different so all are accepted
    val count = 100000
    val lines = Iterator("State,District ,Crop,Area ,Production") ++
      Iterator.tabulate(count)(i => s"Kerala,KOLLAM,Rice,10,$i")
    val result = StreamQ1Q2.run(lines)
    assertEquals(result.accepted, count)
    assertEquals(result.q1, Seq((1, "Rice", 4999950000.0)))
    assertEquals(result.q2, Seq(("Kerala", 49999.5)))

  test("empty input and header only input give an empty result"):
    // hand calculation: no data records, so every count is 0 and both answers are empty
    val empty = StreamResult(0, 0, 0, Map.empty, Seq.empty, Seq.empty)
    assertEquals(StreamQ1Q2.run(Iterator.empty), empty)
    assertEquals(StreamQ1Q2.run(Iterator("State,District ,Crop,Area ,Production")), empty)

  test("a missing file is a Failure, not an exception"):
    assert(StreamQ1Q2.fromFile("data/does_not_exist.csv").isFailure)
