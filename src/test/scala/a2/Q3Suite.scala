package a2

import a2.analysis.Q3TwoCond
import a2.io.{CsvLoader,Io}

class Q3Suite extends munit.FunSuite {
  private val cleanSmall = CsvLoader.load(Io.readFile("src/test/resources/fixtures/clean_small.csv"))
  println(cleanSmall)
  test("Q3 Group Aggregate on clean_small"):
    // Hand calculation:
    //
    // AMRITSAR:
    // Mean Production = (600 + 1000) / 2 = 800
    // Mean Area = (200 + 50) / 2 = 125
    //
    // LUDHIANA:
    // Mean Production = (1200 + 900 + 0) / 3 = 700
    // Mean Area = (400 + 300 + 50) / 3 = 250
    //
    // JORHAT:
    // Mean Production = (700 + 50) / 2 = 375
    // Mean Area = (10 + 5) / 2 = 7.5
    //
    // Top k = ceil(35 / 100 * 8) = 3
    //
    // Overall mean area = 89.0625
    // Filter: Mean Area < 89.0625
    //
    // AMRITSAR: 125 < 89.0625 = false
    // LUDHIANA: 250 < 89.0625 = false
    // JORHAT: 7.5 < 89.0625 = true

    val result = Q3TwoCond.run(cleanSmall.rows)

    assert(result == Seq(
      ("JORHAT", 375.0, 7.5)
    ))
}
