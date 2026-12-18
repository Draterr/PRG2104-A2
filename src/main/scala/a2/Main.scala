package a2

import a2.io.{CsvLoader,DataQualityReportBuilder,Io}
import a2.report.*

/** Program entry point. Only wires the layers together; holds no logic. */
object Main:

  /** File read when no path is given on the command line. */
  private val DefaultPath = "data/dataset.csv"

  /** Reads the CSV path from `args(0)`, or [[DefaultPath]] when absent. */
  def main(args: Array[String]): Unit =
    val path = args.headOption.getOrElse(DefaultPath)

    val rawText = Io.readFile(path)
    val loadResult = CsvLoader.load(rawText)
    val report = DataQualityReportBuilder.fromLoadResult(loadResult)
    
    val records = loadResult.rows
    Report.printOut(records, report).foreach(println)