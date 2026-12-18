package a2.io

import a2.model.CropRecord
import a2.model.ParseError
import a2.model.ParseError.*
import a2.model.LoadResult

object CsvLoader:

  private val RequiredColumns: Vector[String] =
    Vector("State", "District", "Crop", "Area", "Production")
  private val NumericColumns: Vector[String] =
    Vector("Area", "Production")

  //Maps each header to an index
  private def buildHeaderIndex(header: Vector[String]): Map[String, Int] =
    header.map(_.trim).zipWithIndex.toMap

  private def checkColumnCount(fields: Vector[String], expected: Int): Option[ParseError] =
    if fields.size != expected then Some(WrongColumnCount(expected, fields.size))
    else None

  private def checkEmpty(fields: Vector[String], positions: Map[String, Int]): Option[ParseError] =
    RequiredColumns
      .find(column => fields(positions(column)).trim.isEmpty)
      .map(EmptyColumn(_))

  //Only checks the columns where numbers are used. Checks the quality of the numbers
  private def checkNumbers(fields: Vector[String], positions: Map[String, Int]): Option[ParseError] =
    NumericColumns
      .find(column => fields(positions(column)).trim.toDoubleOption.filter(_.isFinite).isEmpty)
      .map(column => BadNumber(column, fields(positions(column))))

  //Creates the CropRecord instance. Trims the columns to removes leading & trailing whitespaces
  private def buildCropRecord(fields: Vector[String], positions: Map[String, Int]): CropRecord =
    def text(column: String): String = fields(positions(column)).trim
    def number(column: String): Double = text(column).trim.toDouble
    CropRecord(text("State"), text("District"), text("Crop"), number("Area"), number("Production"))

  //Runs all the checks and returns ParseError if fails any checks, else returns CropRecord
  private def parseRawData(record: String, expected: Int, positions: Map[String, Int]): Either[ParseError, CropRecord] =
    val fields = CsvSplitter.splitFields(record)
    checkColumnCount(fields, expected)
      .orElse(checkEmpty(fields, positions))
      .orElse(checkNumbers(fields, positions))
      .toLeft(buildCropRecord(fields, positions))


  private case class LoadProgress(
                                   seenRecords: Set[String],
                                   rows: Vector[CropRecord],
                                   errors: Vector[ParseError]
                                 )

  def load(text: String): LoadResult =
    CsvSplitter.splitRecords(text).filterNot(_.isBlank) match
      case headerRecord +: dataRecords =>
        val headerFields = CsvSplitter.splitFields(headerRecord)
        val positions = buildHeaderIndex(headerFields)
        val start = LoadProgress(Set.empty, Vector.empty, Vector.empty)
        
        val finish = dataRecords.foldLeft(start) { (progress, rawRecord) =>
          parseRawData(rawRecord, headerFields.size, positions) match
            case Left(error) =>
              progress.copy(errors = progress.errors :+ error)
            case Right(row) =>
              if progress.seenRecords.contains(rawRecord) then
                progress.copy(errors = progress.errors :+ DuplicateRecord(rawRecord))
              else
                progress.copy(
                  seenRecords = progress.seenRecords + rawRecord,
                  rows = progress.rows :+ row
                )
        }
        LoadResult(finish.rows, finish.errors, dataRecords.size)
      case _ => LoadResult(Vector.empty, Vector.empty, 0)


