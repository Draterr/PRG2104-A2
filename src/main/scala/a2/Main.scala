package a2

import scala.io.Source
import scala.util.Using
import a2.io.{CsvSplitter,CsvLoader,DataQualityReportBuilder}
/** Program entry point. Only wires the layers together; holds no logic. */
object Main:

  /** File read when no path is given on the command line. */
  private val DefaultPath = "data/dataset.csv"

  /** Reads the CSV path from `args(0)`, or [[DefaultPath]] when absent. */
  def main(args: Array[String]): Unit =
    val path = args.headOption.getOrElse(DefaultPath)
    val data = Using(Source.fromFile(path)){source => source.mkString}.map(CsvSplitter.split)
    // Standard output is reserved for the five report sections.
    val rows = data.getOrElse(Vector.empty)

    val rawText = Using(Source.fromFile(path)) { source => source.mkString }.getOrElse("")
    val loadResult = CsvLoader.load(rawText)
    val report = DataQualityReportBuilder.fromLoadResult(loadResult)
    print(loadResult)