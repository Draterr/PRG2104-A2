package a2.analysis

import a2.model.CropRecord
import math.floor
import math.min

object Q4Buckets extends Analysis[Seq[(Int,Double,Double,Int)]]:
  val name = "Buckets"
  def run(records: Seq[CropRecord]):Seq[(Int,Double,Double,Int)]  = {
    val min_production = if records.isEmpty then 0 else records.map(_.production).min
    val max_production = if records.isEmpty then 0 else records.map(_.production).max
    val width = (max_production - min_production) / 5
    val buckets = if min_production == max_production then records.map(_ => 0) else records.map(r => min(floor((r.production-min_production)/width),4).toInt)
    (0 to 4).map(i => (i,AnalysisHelper.round2(min_production+i*width),AnalysisHelper.round2(min_production+i*width+width),buckets.count(_ == i)))
  }
