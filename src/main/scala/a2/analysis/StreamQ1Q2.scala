package a2.stream

import a2.analysis.AnalysisHelper
import a2.io.{CsvLoader, CsvSplitter}
import a2.model.*
import a2.model.ParseError.*

import scala.io.Source
import scala.util.{Try, Using}

/** Output of the single pass: data quality counts plus the Q1 and Q2 answers. */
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

/** Everything remembered while reading: counters and per key totals, never rows. */
private final case class Progress(
                                   read: Int,
                                   rejected: Int,
                                   errorCounts: Map[String, Int],
                                   seenRecords: Set[String],
                                   productionByCrop: Map[String, Double],
                                   productionByState: Map[String, StateTotal]
                                 ):
  def rejectedFor(label: String): Progress =
    copy(
      rejected = rejected + 1,
      errorCounts = errorCounts.updated(label, errorCounts.getOrElse(label, 0) + 1)
    )

/** Computes Q1 and Q2 together in one pass over the file with bounded memory. */
object StreamQ1Q2:
  private val TopN = 7
  private val ByteOrderMark = "\uFEFF"
  private val DuplicateLabel = "duplicate"

  /** Opens the file, runs the single pass and closes the file. A read failure comes back as a Failure. */
  def fromFile(path: String): Try[StreamResult] =
    Using(Source.fromFile(path))(source => run(source.getLines()))

  /** Reads the header first, then folds over the remaining lines one at a time. */
  def run(lines: Iterator[String]): StreamResult =
    val records = lines.filterNot(_.isBlank)
    if !records.hasNext then StreamResult(0, 0, 0, Map.empty, Seq.empty, Seq.empty)
    else
      val headerFields = CsvSplitter.splitFields(records.next().stripPrefix(ByteOrderMark))
      val positions = CsvLoader.buildHeaderIndex(headerFields)
      val start = Progress(0, 0, Map.empty, Set.empty, Map.empty, Map.empty)
      val finish = records.foldLeft(start)(step(headerFields.size, positions))
      StreamResult(
        read = finish.read,
        accepted = finish.read - finish.rejected,
        rejected = finish.rejected,
        errorCounts = finish.errorCounts,
        q1 = topCrops(finish.productionByCrop),
        q2 = meanByState(finish.productionByState)
      )

  /** One loop turn: count the line, run the parse checks, then reject it or add it to the totals. */
  private def step(expectedColumns: Int, positions: Map[String, Int])(
    progress: Progress,
    rawRecord: String
  ): Progress =
    val counted = progress.copy(read = progress.read + 1)
    CsvLoader.parseRawData(rawRecord, expectedColumns, positions) match
      case Left(error) => counted.rejectedFor(label(error))
      case Right(row) =>
        if counted.seenRecords.contains(rawRecord) then counted.rejectedFor(DuplicateLabel)
        else accept(counted, rawRecord, row)

  /** Adds the row's production to its crop and state totals, then forgets the row. */
  private def accept(progress: Progress, rawRecord: String, row: CropRecord): Progress =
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


