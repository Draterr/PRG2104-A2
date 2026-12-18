package a2

import a2.analysis.Q3TwoCond
import a2.io.{CsvLoader,Io}

class Q3Suite extends munit.FunSuite {
  test("Q3 Two Conditions on clean_small"):
    val cleanSmall = CsvLoader.load(Io.readFile("src/test/resources/fixtures/clean_small.csv"))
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

  test("Q3 Two Conditions on q3_k different K value"):
    val differentK = CsvLoader.load(Io.readFile("src/test/resources/fixtures/q3_k.csv"))
    // Hand Calculation:

    // Hand calculation:
    //
    // KOLLAM:
    // Mean Production = (1000 + 800) / 2 = 900
    // Mean Area = (350 + 250) / 2 = 300
    //
    // JORHAT:
    // Mean Production = (650 + 750) / 2 = 700
    // Mean Area = (10 + 30) / 2 = 20
    //
    // LUDHIANA:
    // Mean Production = 800 / 1 = 800
    // Mean Area = 250 / 1 = 250
    //
    // PATNA:
    // Mean Production = 600 / 1 = 600
    // Mean Area = 30 / 1 = 30
    //
    // AMRITSAR:
    // Mean Production = 500 / 1 = 500
    // Mean Area = 200 / 1 = 200
    //
    // GAYA:
    // Mean Production = 400 / 1 = 400
    // Mean Area = 10 / 1 = 10
    //
    // Overall mean of district mean areas:
    // (300 + 20 + 250 + 30 + 200 + 10) / 6 = 135
    //
    // Sort by mean Production descending:
    //
    // 1. KOLLAM    = (900, 300)
    // 2. LUDHIANA  = (800, 250)
    // 3. JORHAT    = (700, 20)
    // 4. PATNA     = (600, 30)
    // 5. AMRITSAR  = (500, 200)
    // 6. GAYA      = (400, 10)
    //
    // Filter condition: Mean Area < 135
    //
    // KOLLAM:   300 < 135 = false
    // LUDHIANA: 250 < 135 = false
    // JORHAT:    20 < 135 = true
    // PATNA:     30 < 135 = true
    // AMRITSAR: 200 < 135 = false
    // GAYA:      10 < 135 = true
    //
    // Top k calculations:
    //
    // P = 10:  k = ceil(0.10 * 6) = 1
    // Top 1: KOLLAM
    // Result: Seq()
    val result = Q3TwoCond.run(differentK)
    //
    // P = 20:  k = ceil(0.20 * 6) = 2
    // Top 2: KOLLAM, LUDHIANA
    // Result: Seq()
    //
    // P = 35:  k = ceil(0.35 * 6) = 3
    // Top 3: KOLLAM, LUDHIANA, JORHAT
    // Result: JORHAT
    //
    // P = 50:  k = ceil(0.50 * 6) = 3
    // Top 3: KOLLAM, LUDHIANA, JORHAT
    // Result: JORHAT
    //
    // P = 60:  k = ceil(0.60 * 6) = 4
    // Top 4: KOLLAM, LUDHIANA, JORHAT, PATNA
    // Result: JORHAT, PATNA
    //
    // P = 70:  k = ceil(0.70 * 6) = 5
    // Top 5: KOLLAM, LUDHIANA, JORHAT, PATNA, AMRITSAR
    // Result: JORHAT, PATNA
    //
    // P = 100: k = ceil(1.00 * 6) = 6
    // Top 6: KOLLAM, LUDHIANA, JORHAT, PATNA, AMRITSAR, GAYA
    // Result: JORHAT, PATNA, GAYA
}