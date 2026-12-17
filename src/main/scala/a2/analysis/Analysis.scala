package a2.analysis

import a2.model.CropRecord
import scala.math.Numeric.Implicits.*

trait Analysis[R]:
  def name: String
  def run(records: Seq[CropRecord]): R

object AnalysisHelper:
  def round2(x: Double): Double = BigDecimal(x).setScale(2,BigDecimal.RoundingMode.HALF_UP).toDouble
  def topN[A, K: Ordering](xs: Seq[A], n: Int)(key: A => K): Seq[A] = xs.sortBy{key}.take(n)
  def mean[A, N: Numeric](xs: Seq[A])(f: A => N): Double = xs.map(f).sum.toDouble/xs.size