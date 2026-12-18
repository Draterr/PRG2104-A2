package a2.io

import a2.model.CropRecord
import a2.model.ParseError
import a2.model.ParseError.*
import a2.model.LoadResult
/** The CsvLoader singleton object for parsing csv file*/
// ai-assisted: #3 (R)
object CsvLoader:

  private val RequiredColumns: Vector[String] =
    Vector("State", "District", "Crop","Crop_Year", "Area", "Production")
  private val NumericColumns: Vector[String] =
    Vector("Area", "Production")

  private [a2] def buildHeaderIndex(header: Vector[String]): Map[String, Int] =
    //Trims the row inputted and zips it with an index
    header.map(_.trim).zipWithIndex.toMap

  private def checkColumnCount(fields: Vector[String], expected: Int): Option[ParseError] = {
    //Checks each row, if the row.size is not equal to expected amount, if so return WrongColumnCount
    if fields.size != expected then Some(WrongColumnCount(expected, fields.size))
    else None
  }

  private def checkEmpty(fields: Vector[String], positions: Map[String, Int]): Option[ParseError] = {
    //Only required columns are checked if empty, if empty return the EmptyColumn, else None
    RequiredColumns
      .find(column => fields(positions(column)).trim.isEmpty)
      .map(EmptyColumn(_))
  }

  private def checkNumbers(fields: Vector[String], positions: Map[String, Int]): Option[ParseError] =
    //Only Numeric columns are checked for finite and is empty, if not valid number return the BadNumber, else None
    NumericColumns
      .find(column => fields(positions(column)).trim.toDoubleOption.filter(_.isFinite).isEmpty)
      .map(column => BadNumber(column, fields(positions(column))))

  private def buildCropRecord(fields: Vector[String], positions: Map[String, Int]): CropRecord =
    //Creates the CropRecord instance. Normalizes input by trimming the columns to removes leading & trailing whitespaces
    //Also converting Area and Production to doubles
    def text(column: String): String = fields(positions(column)).trim
    def number(column: String): Double = text(column).trim.toDouble
    CropRecord(text("State"), text("District"), text("Crop"), text("Crop_Year"), number("Area"), number("Production"))

  private[a2] def parseRawData(record: String, expected: Int, positions: Map[String, Int]): Either[ParseError, CropRecord] =
    val fields = CsvSplitter.splitFields(record)
    //Check column count first to reject rows where insufficient fields are present
    checkColumnCount(fields, expected)
      .orElse(checkEmpty(fields, positions))
      .orElse(checkNumbers(fields, positions))
      //If pass all checks, return CropRecord
      .toLeft(buildCropRecord(fields, positions))

  //A class to keep track of seenRecords during runtime to easily check for duplicates.
  //Once finished, used to create a Load Result instance
  private case class LoadProgress(
                                   seenRecords: Set[String],
                                   rows: Vector[CropRecord],
                                   errors: Vector[ParseError]
                                 )
  /** loads the raw text data from the csv and returns a LoadResult type with the accepted rows, errors and number of reads */
  def load(text: String): LoadResult = {
    //Extracts each row and drops any that contains only whitespaces
    CsvSplitter.splitRecords(text).filterNot(_.isBlank) match
      //Grabs the first row and assigns it to headerRecord, all the following rows are dataRecords
      case headerRecord +: dataRecords =>
        val headerFields = CsvSplitter.splitFields(headerRecord)
        val positions = buildHeaderIndex(headerFields)
        val expectedColumns = headerFields.size

        def step(progress: LoadProgress, rawRecord: String): LoadProgress =
          parseRawData(rawRecord, expectedColumns, positions) match
            //If the parseRawData returns an error, copy it into progress.errors
            case Left(error) =>
              progress.copy(errors = progress.errors :+ error)
            //If the parseRawData returns a row, run check statement
            case Right(row) =>
              //Check if row has been processed before, if not copy into seenRecords
              if progress.seenRecords.contains(rawRecord) then
                progress.copy(errors = progress.errors :+ DuplicateRecord(rawRecord))
              else
                progress.copy(
                  seenRecords = progress.seenRecords + rawRecord,
                  rows = progress.rows :+ row
                )

        //Creates the empty LoadProgress
        val start = LoadProgress(Set.empty,Vector.empty,Vector.empty)
        //Runs step function using start
        val finish = dataRecords.foldLeft(start)(step)
        // creates the LoadResult instance using output from finish
        LoadResult(finish.rows, finish.errors, dataRecords.size)

      case _ => LoadResult(Vector.empty, Vector.empty, 0)
  }


