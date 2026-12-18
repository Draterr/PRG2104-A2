package a2

import a2.io.{CsvLoader,DataQualityReportBuilder,Io}
import a2.report.*
import scala.util.{Failure,Success}

/** Program entry point. Only wires the layers together; holds no logic. */
object Main:

  /** File read when no path is given on the command line. */
  private val DefaultPath = "data/dataset.csv"

  /** Reads the CSV path from `args(0)`, or [[DefaultPath]] when absent. */
  def main(args: Array[String]): Unit =
    val path = args.headOption.getOrElse(DefaultPath)
    Io.readFile(path) match
      case Failure(error) =>
        System.err.println(s"Cannot read $path: ${error.getMessage}")
        sys.exit(1)
      case Success(rawText) =>
        val loadResult = CsvLoader.load(rawText)
        val report = DataQualityReportBuilder.fromLoadResult(loadResult)
        val records = loadResult.rows
        Report.printOut(records, report).foreach(println)