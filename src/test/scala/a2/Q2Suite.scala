package a2

import a2.analysis.Q2Groupagg
import a2.io.{CsvLoader,Io}

// ai-assisted: #2 (T) - clean_small.csv
class Q2Suite extends munit.FunSuite:
  test("Q2 Group Aggregate on clean_small"):
    val cleanSmall = CsvLoader.load(Io.readFile("src/test/resources/fixtures/clean_small.csv").get).rows
    //Hand Calculation:
    //Kerala:
    //(200 + 500 + 400 + 300 + 100) / 5 = 300

    //Punjab:
    //(1200 + 900 + 600 + 1000 + 0) / 5 = 740

    //Assam:
    //(300 + 80 + 700 + 50 + 200) / 5 = 266

    //Bihar:
    // (250 + 150 + 30 + 150 + 120) / 5 = 140
    val result = Q2Groupagg.run(cleanSmall)
    assert(result == Seq(("Assam",266.0),("Bihar",140.0),("Kerala",300.0),("Punjab",740.0)))
