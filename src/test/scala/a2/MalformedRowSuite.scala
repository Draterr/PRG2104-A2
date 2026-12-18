package a2

import a2.io.CsvLoader
import a2.model.CropRecord
import a2.model.ParseError.*
import scala.io.Source
import scala.util.Using

// ai-assisted: #6 (D)
class MalformedRowSuite extends munit.FunSuite:
  test("Insufficient columns in a row is rejected as wrong column count"):
    val result = CsvLoader.load(text("short_row.csv")) // use your loader's real object name
    // Compares results.error to expected error which is WrongColumnCount where a single row has 6 columns when 8 is expected
    assertEquals(result.errors, Vector(WrongColumnCount(8, 6)))
    //Checks if the error was copied into row accidentally (Row.size becomes 5 instead of 4)
    assertEquals(result.rows.size, 4)
    //Checks to ensure all rows were read
    assertEquals(result.read, 5)
    assertEquals(result.rows.head, CropRecord("Kerala", "KOLLAM", "Rice", "2010",100, 200))

  test("Non numeric and Non finite Area or Production are rejected as bad number"):
    val result = CsvLoader.load(text("bad_number.csv"))
    //Checks for the three errors where production and area has characters instead of ints
    assertEquals(
      result.errors,
      Vector(BadNumber("Production", "abc"), BadNumber("Area", "xyz"), BadNumber("Production", "NaN"))
    )
    //Checks valid rows are only 2 since 3 of them are errors
    assertEquals(result.rows.size, 2)
    //Checks to ensure all rows were read
    assertEquals(result.read, 5)

  test("Empty required columns are rejected and empty ignored columns are not"):
    val result = CsvLoader.load(text("empty_column.csv"))
    //Checks for empty columns in Production,District and Area
    assertEquals(
      result.errors,
      Vector(EmptyColumn("Production"), EmptyColumn("District"), EmptyColumn("Area"))
    )
    assertEquals(result.read, 6)
    assertEquals(result.rows.size, 3)

  test("Only an identical accepted record is recognised as duplicate"):
    val result = CsvLoader.load(text("duplicates.csv"))
    //Checks for the duplicate case where it should equal to 1
    assertEquals(result.errors.count { case _: DuplicateRecord => true; case _ => false }, 1)
    //There are two WrongColumnCounts but will not be checked for duplicates
    assertEquals(result.errors.count { case WrongColumnCount(8, 6) => true; case _ => false }, 2)
    assertEquals(result.read, 6)
    assertEquals(result.rows.size, 3)

def text(fileName: String): String =
  Using.resource(Source.fromResource(s"fixtures/$fileName"))(_.mkString)