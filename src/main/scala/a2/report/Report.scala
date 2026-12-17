package a2.report

import a2.analysis.Analysis
import a2.model.CropRecord

import java.util.Locale

object Report {
  def fmt2(x: Double): String = "%.2f".formatLocal(Locale.ROOT,x)
  def q1Lines(rows: Seq[(Int,String,Double)]): Seq[String] = rows.map{case (rank,crop,production) => s"$rank|$crop|${fmt2(production)}"}
  def q2Lines(rows: Seq[(String,Double)]): Seq[String] = rows.map{case (state,production) => s"$state|${fmt2(production)}"}
  def q3Lines(rows: Seq[(String,Double,Double)]): Seq[String] = rows.map{case (district,a1,a2) => s"$district|${fmt2(a1)}|${fmt2(a2)}"}
  def q4Lines(rows: Seq[(Int,Double,Double,Int)]): Seq[String] = rows.map{case (i,lower,upper,count) => s"$i|${fmt2(lower)}|${fmt2(upper)}|${fmt2(count)}"}
}

case class Section[R](header: String, analysis: Analysis[R], format: R => Seq[String]):
  def render(records: Seq[CropRecord]): Seq[String] = header +: format(analysis.run(records))
