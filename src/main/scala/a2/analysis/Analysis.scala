package a2.analysis

import a2.model.CropRecord
import scala.math.Numeric.Implicits.*

/** A trait for the 4 Analysis Questions
 * each question returns a different shaped tuple, so we use an abstract type parmaeter R for the different shaped tuple
 *  */
trait Analysis[R]:
  /** The description for each question */
  def name: String
  /** Run the code for that specific question */
  def run(records: Seq[CropRecord]): R

/** Analysis Helper functions*/
object AnalysisHelper:
  /** round a double to 2dp */
  def round2(x: Double): Double = BigDecimal(x).setScale(2,BigDecimal.RoundingMode.HALF_UP).toDouble
  /** Takes a sequnce of a data type and sort it by a key then choose the top n result */
  def topN[A, K: Ordering](xs: Seq[A], n: Int)(key: A => K): Seq[A] = xs.sortBy{key}.take(n)
  /** Takes a sequence a data type and find the mean of a specific attribute of that datatype*/
  def mean[A, N: Numeric](xs: Seq[A])(f: A => N): Double = xs.map(f).sum.toDouble/xs.size