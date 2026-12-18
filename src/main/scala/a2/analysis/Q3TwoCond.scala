package a2.analysis

import a2.model.CropRecord
import math.ceil

/** The singleton object for the Q3 Analysis questions
 *  subtype of the Analysis trait with its own type of [Seq[(String,Double,Double)]]
 *  */
object Q3TwoCond extends Analysis[Seq[(String,Double,Double)]]:
  /** The description for this question */
  val name = "Two Conditions"
  /** The P value which determines the top K result we take*/
  val P = 35.0
  /** The code that finds the top K result that pass the a1 and a2 filter */
  def run(records: Seq[CropRecord]): Seq[(String,Double,Double)] = {
    //Group by District (district, Seq[croprecord for that district])
     val districtGroup = records.groupBy(_.district)
    //Convert the data to (district,a1 mean of attr1,a2 mean of attr2) and round by 2dp
     val districtMapped = districtGroup.toSeq.map{case (district, croprecord) => (district,AnalysisHelper.round2(AnalysisHelper.mean(croprecord)(_.production)),AnalysisHelper.round2(AnalysisHelper.mean(croprecord)(_.area)))}
    // we take the top 35% since P = 35
     val k = ceil((P/100.0)*districtGroup.size).toInt
     val threshold = AnalysisHelper.mean(districtMapped)(_._3)
     AnalysisHelper.topN(districtMapped,k){case (district,a1,_)=>(-a1,district)}
     //Then we filter out those whose a2 < threshold(mean of a2)
     .filter{case (_,_,a2) => a2 < threshold}
  }

