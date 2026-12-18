package a2.stream

import a2.analysis.AnalysisHelper
import a2.io.CsvLoader.{LoadProgress, parseRawData}
import a2.io.{CsvLoader, CsvSplitter}
import a2.model.*
import a2.model.ParseError.*

import scala.io.Source
import scala.util.{Try, Using}

//Stores the output of the final pass at the end of a run
final case class StreamResult(
                               read: Int,
                               accepted: Int,
                               rejected: Int,
                               errorCounts: Map[String, Int],
                               q1: Seq[(Int, String, Double)],
                               q2: Seq[(String, Double)]
                             )

/** Production total and record count for one state, so the mean is taken once at the end. */
private final case class StateTotal(sum: Double, count: Int)

//Stores all the running values
private final case class Progress(
                                   read: Int,
                                   rejected: Int,
                                   errorCounts: Map[String, Int],
                                   seenRecords: Set[String],
                                   productionByCrop: Map[String, Double],
                                   productionByState: Map[String, StateTotal]
                                 ):
  //Keeps track of what errors have been encountered
  def rejectedFor(label: String): Progress =
    copy(
      rejected = rejected + 1,
      errorCounts = errorCounts.updated(label, errorCounts.getOrElse(label, 0) + 1)
    )

object StreamQ1Q2:
  private val TopN = 7
  private val ByteOrderMark = "\uFEFF"
  private val DuplicateLabel = "duplicate"

  //Opens the file, runs the single pass and closes the file
  def fromFile(path: String): Try[StreamResult] =
    Using(Source.fromFile(path))(source => run(source.getLines()))

  def run(lines: Iterator[String]): StreamResult =
    val records = lines.filterNot(_.isBlank)
    //Ensures there is a record then creates an empty StreamResults instance
    if !records.hasNext then StreamResult(0, 0, 0, Map.empty, Seq.empty, Seq.empty)
    else
      //The first record is stored as the header, from there bind headers to indexes and expectedColumns using size
      val headerFields = CsvSplitter.splitFields(records.next().stripPrefix(ByteOrderMark))
      val positions = CsvLoader.buildHeaderIndex(headerFields)
      val expectedColumns = headerFields.size


      def step(progress: Progress, rawRecord: String): Progress =
        val counted = progress.copy(read = progress.read+1)
        CsvLoader.parseRawData(rawRecord, expectedColumns, positions) match
          //If the parseRawData returns an error, increment the error found
          case Left(error) => counted.rejectedFor(label(error))
          //If the parseRawData returns a row, run check statement
          case Right(row) =>
            //Check if row has been processed before, if been processed before increment DuplicateLabel by 1
            if counted.seenRecords.contains(rawRecord) then counted.rejectedFor(DuplicateLabel)
            //If not accept the data and create an instance of accept to be used for Q1 and Q2 calculation
            else accept(counted, rawRecord, row)

      val start = Progress(0, 0, Map.empty, Set.empty, Map.empty, Map.empty)
      val finish = records.foldLeft(start)(step)

      StreamResult(
        read   =  finish.read,
        accepted = finish.read - finish.rejected,
        rejected = finish.rejected,
        errorCounts = finish.errorCounts,
        q1 =  topCrops(finish.productionByCrop),
        q2 = meanByState(finish.productionByState)
      )

  /** Adds the row's production to its crop and state totals, then forgets the row. */
  private def accept(progress: Progress, rawRecord: String, row: CropRecord): Progress  =
    //Look up the running production total for this crop (default 0.0) and add the new row's production
    val cropTotal = progress.productionByCrop.getOrElse(row.crop, 0.0) + row.production
    val stateTotal = progress.productionByState.getOrElse(row.state, StateTotal(0.0, 0))
    progress.copy(
      seenRecords = progress.seenRecords + rawRecord,
      productionByCrop = progress.productionByCrop.updated(row.crop, cropTotal),
      productionByState = progress.productionByState.updated(
        row.state,
        StateTotal(stateTotal.sum + row.production, stateTotal.count + 1)
      )
    )

  /** Q1 finish: round, sort by total descending then name, keep the top N, add the rank. */
  private def topCrops(productionByCrop: Map[String, Double]): Seq[(Int, String, Double)] =
    productionByCrop.toSeq
      .map { case (crop, total) => (crop, AnalysisHelper.round2(total)) }
      .sortBy { case (crop, total) => (-total, crop) }
      .take(TopN)
      .zipWithIndex
      .map { case ((crop, total), index) => (index + 1, crop, total) }

  /** Q2 finish: mean per state, rounded, sorted by state name. */
  private def meanByState(productionByState: Map[String, StateTotal]): Seq[(String, Double)] =
    productionByState.toSeq
      .map { case (state, total) => (state, AnalysisHelper.round2(total.sum / total.count)) }
      .sortBy { case (state, _) => state }

  private def label(error: ParseError): String = error match
    case _: WrongColumnCount => "wrong_column_count"
    case _: EmptyColumn      => "empty_column"
    case _: BadNumber        => "bad_number"
    case _: DuplicateRecord  => DuplicateLabel


