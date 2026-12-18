package a2.report

import a2.analysis.{Analysis, Q1TopN, Q2Groupagg, Q3TwoCond, Q4Buckets}
import a2.model.{CropRecord, DataQualityReport}

import java.util.Locale

/** Singleton Object that handles the outputting part of the program
 * each question and the data quality has its own formatting function
 * */
object Report {
  /** get the 2dp of a double and convert to string */
  private def fmt2(x: Double): String = "%.2f".formatLocal(Locale.ROOT,x)
  /** display the output of Q1 in desired format*/
  private def q1Lines(rows: Seq[(Int,String,Double)]): Seq[String] = rows.map{case (rank,crop,production) => s"$rank|$crop|${fmt2(production)}"}
  /** display the output of Q2 in desired format*/
  private def q2Lines(rows: Seq[(String,Double)]): Seq[String] = rows.map{case (state,production) => s"$state|${fmt2(production)}"}
  /** display the output of Q3 in desired format*/
  private def q3Lines(rows: Seq[(String,Double,Double)]): Seq[String] = rows.map{case (district,a1,a2) => s"$district|${fmt2(a1)}|${fmt2(a2)}"}
  /** display the output of Q4 in desired format*/
  private def q4Lines(rows: Seq[(Int,Double,Double,Int)]): Seq[String] = rows.map{case (i,lower,upper,count) => s"$i|${fmt2(lower)}|${fmt2(upper)}|$count"}
  /** display the output of data quality in desired format*/
  private def dataqualityLines(header: String, dataquality: DataQualityReport): Seq[String] = Seq(header,s"read|${dataquality.read}",s"accepted|${dataquality.accepted}",s"rejected|${dataquality.rejected}",s"wrongColumnCount|${dataquality.wrongColumnCount}",s"emptyColumn|${dataquality.emptyColumn}",s"badNumber|${dataquality.badNumber}",s"duplicateRecord|${dataquality.duplicateRecord}")
  /** combines all the formatted Seq[string] and return it to main for printing */
  def printOut(records: Seq[CropRecord],report: DataQualityReport): Seq[String]=
    val sections = Seq(Section("== Q1 ==",Q1TopN,Report.q1Lines),Section("== Q2 ==",Q2Groupagg,Report.q2Lines),Section("== Q3 ==",Q3TwoCond,Report.q3Lines),Section("== Q4 ==",Q4Buckets,Report.q4Lines))
    dataqualityLines("== DATA QUALITY ==",report) ++ sections.flatMap(_.render(records))
}

/**The Section case class which combines the analysis function, formatting function header into the final output string*/
case class Section[R](header: String, analysis: Analysis[R], format: R => Seq[String]):
  /** combines the analysis function, formatting function and the header into the final rendered string*/
  def render(records: Seq[CropRecord]): Seq[String] = header +: format(analysis.run(records))
