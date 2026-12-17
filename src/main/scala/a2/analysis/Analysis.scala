package a2.analysis

import a2.model.CropRecord

trait Analysis[R]:
  def name: String
  def run(records: Seq[CropRecord]): R

object AnalysisHelper:
  def round2(x: Double): Double = BigDecimal(x).setScale(2,BigDecimal.RoundingMode.HALF_UP).toDouble