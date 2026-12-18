package a2

import a2.analysis.Q1TopN
import a2.io.{CsvLoader,Io}

// ai-assisted: #2 (T) - clean_small.csv
class Q1Suite extends munit.FunSuite:
  test("Q1 Top7 on clean_small"):
    val cleanSmall = CsvLoader.load(Io.readFile("src/test/resources/fixtures/clean_small.csv").get).rows
    // Hand calculation:
    // Rice = (200 + 400 + 900 + 300) = 1800
    // Coconut = (500) = 500
    // Banana = (300 + 100) = 400
    // Wheat = (1200 + 600) = 1800
    // Potato = (1000 + 200) = 1200
    // Jute = (80 + 120) = 200
    // Sugarcane = (700) = 700
    // Onion = (50 + 150) = 200
    // Maize = (250 + 150 + 0) = 400
    // Gram,Whole = (30) = 30

    val result = Q1TopN.run(cleanSmall)

    assert(result == Seq(
      (1, "Rice", 1800),
      (2, "Wheat", 1800),
      (3, "Potato", 1200),
      (4, "Sugarcane", 700),
      (5, "Coconut", 500),
      (6, "Banana", 400),
      (7, "Maize", 400)
    ))

  test("Q1 Top7 on clean_small_decimal"):
    val cleanSmallDecimal = CsvLoader.load(Io.readFile("src/test/resources/fixtures/clean_small_decimal.csv").get).rows
    // Hand calculation:
    // Rice = (200 + 400 + 900 + 300) = 1800
    // Coconut = (500) = 500
    // Banana = (300 + 100) = 400.001
    // Wheat = (1200 + 600) = 1800
    // Potato = (1000 + 200) = 1200
    // Jute = (80 + 120) = 200
    // Sugarcane = (700) = 700
    // Onion = (50 + 150) = 200
    // Maize = (250 + 150 + 0) = 400.004
    // Gram,Whole = (30) = 30

    val result = Q1TopN.run(cleanSmallDecimal)

    assert(result == Seq(
      (1, "Rice", 1800),
      (2, "Wheat", 1800),
      (3, "Potato", 1200),
      (4, "Sugarcane", 700),
      (5, "Coconut", 500),
      (6, "Banana", 400),
      (7, "Maize", 400)
    ))