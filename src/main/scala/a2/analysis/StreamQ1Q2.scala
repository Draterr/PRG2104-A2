package a2.analysis

import a2.io.{CsvLoader, CsvSplitter}
import scala.io.Source
import scala.util.{Try, Using}


object StreamQ1Q2:

  case class Acc(
                  read: Int,
                  accepted: Int,
                  rejected: Int,
                  cropTotals: Map[String, Double],
                  stateTotals: Map[String,(Double, Int)]
                )

  val Empty: Acc = Acc(0,0,0,Map.empty,Map.empty)

  def step(positions: Map[String, Int], expected: Int)(acc: Acc, line: String): Acc = 

  def foldLines(lines: Iterator[String]): Acc = ???

  def q1(acc: Acc): Seq[(Int, String, Double)] = ???

  def q2(acc: Acc): Seq[(String, Double)] = ???

  def runFile(path: String): Try[Acc] = ???