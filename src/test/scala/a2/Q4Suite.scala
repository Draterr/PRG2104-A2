package a2

import a2.analysis.Q4Buckets
import a2.io.{CsvLoader, Io}

// ai-assisted: #2 (T) - clean_small.csv
class Q4Suite extends munit.FunSuite {
  test("Q4 Buckets on clean_small"):
    val cleanSmall = CsvLoader.load(Io.readFile("src/test/resources/fixtures/clean_small.csv").get).rows
    // Production values:
    // 0, 30, 50, 80, 100, 120, 150, 200, 200, 250,
    // 300, 300, 400, 500, 600, 700, 900, 1000, 1200
    //
    // Min = 0
    // Max = 1200
    // Width = (1200 - 0) / 5 = 240
    //
    // Bucket 0: (0, 240)     = 10 values
    // Bucket 1: (240, 480)   = 4 values
    // Bucket 2: (480, 720)   = 3 values
    // Bucket 3: (720, 960)   = 1 value
    // Bucket 4: (960, 1200]  = 2 values

    val result = Q4Buckets.run(cleanSmall)
    assert(result == Seq(
      (0, 0.0, 240.0, 10),
      (1, 240.0, 480.0, 4),
      (2, 480.0, 720.0, 3),
      (3, 720.0, 960.0, 1),
      (4, 960.0, 1200.0, 2)
    ))
  test("Q4 Buckets on buckets_equal"):
    val bucketsEqual = CsvLoader.load(Io.readFile("src/test/resources/fixtures/buckets_equal.csv").get).rows
    // Hand calculation:
    // Production values = (100, 100, 100, 100)
    //
    // Min = 100
    // Max = 100
    // Since max = min, all values belong to bucket 0.
    //
    // Bucket 0 = 4
    // Bucket 1 = 0
    // Bucket 2 = 0
    // Bucket 3 = 0
    // Bucket 4 = 0

    val result = Q4Buckets.run(bucketsEqual)

    assert(result == Seq(
      (0, 100.0, 100.0, 4),
      (1, 100.0, 100.0, 0),
      (2, 100.0, 100.0, 0),
      (3, 100.0, 100.0, 0),
      (4, 100.0, 100.0, 0)
    ))

}