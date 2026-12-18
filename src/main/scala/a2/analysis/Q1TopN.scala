package a2.analysis

import a2.model.CropRecord

/** The singleton object for the Q1 Analysis questions
 *  subtype of the Analysis trait with its own type of [Seq[(Int, String,Double)]]
 *  */

object Q1TopN extends Analysis[Seq[(Int, String,Double)]]:
  /** The description for this question */
  val name = "TopN"
  /** The top N number */
  val N = 7
  /** The Code to find the sum of production for each crop */
  def run(records: Seq[CropRecord]): Seq[(Int,String, Double)] = {
    //Group records by crop type
    val processedRecord = records.groupBy(_.crop)
    //Calculate the production sum for each crop (crop, sum) and round by 2dp
    .toSeq.map{case (crop,rows) => (crop,AnalysisHelper.round2(rows.map(_.production).sum))}
    AnalysisHelper.topN(processedRecord,N){case (crop,production)=>(-production,crop)}
    //add the ranking with zipWithIndex, but index starts with 0 so we need to +1
    .zipWithIndex.map{case ((crop,production),index) => (index+1,crop,production)}
  }
