package a2.stream

import a2.io.{CsvLoader, Io}
import a2.analysis.{Q1TopN, Q2Groupagg}

object Runner {
  private val DefaultPath = "data/APY.csv"
  private def listVersion(path: String) = {
    val input = CsvLoader.load(Io.readFile(path).get).rows
    Q1TopN.run(input)
    Q2Groupagg.run(input)
  }
  private def streamVersion(path: String) = {
   StreamQ1Q2.fromFile(path)
  }
  def main(args: Array[String]): Unit =
    val path = args.headOption.getOrElse(DefaultPath)
    val t0 = System.nanoTime()
    Runner.streamVersion(path)
    println(s"stream: ${(System.nanoTime() - t0)/1000000} ms")
    val t1 = System.nanoTime()
    Runner.listVersion(path)
    println(s"list: ${(System.nanoTime() - t1)/1000000} ms")
}

