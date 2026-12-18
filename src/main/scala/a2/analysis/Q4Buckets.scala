package a2.analysis

import a2.model.CropRecord
import math.floor
import math.min

/** The singleton object for the Q4 Analysis questions
 *  subtype of the Analysis trait with its own type of [Seq[(Int,Double,Double,Int)]]
 *  */
object Q4Buckets extends Analysis[Seq[(Int,Double,Double,Int)]]:
  /** The description for this question */
  val name = "Buckets"
  /** The number of buckets*/
  val bucketsCount = 5
  /** The last buckets number*/
  val lastBucket = bucketsCount - 1
  /** The code to find which bucket each row belongs*/
  def run(records: Seq[CropRecord]):Seq[(Int,Double,Double,Int)]  = {
    val minProduction = if records.isEmpty then 0 else records.map(_.production).min
    val maxProduction = if records.isEmpty then 0 else records.map(_.production).max
    val width = (maxProduction - minProduction) / bucketsCount
    val buckets = if minProduction == maxProduction then records.map(_ => 0) else records.map(r => min(floor((r.production-minProduction)/width),lastBucket).toInt)
    (0 to lastBucket).map(i => (i,AnalysisHelper.round2(minProduction+i*width),AnalysisHelper.round2(minProduction+i*width+width),buckets.count(_ == i)))
  }
