package a2.analysis

import a2.model.CropRecord

object Q1TopN extends Analysis[Seq[(Int, String,Double)]]:
  val name = "TopN"
  val N = 7
  def run(records: Seq[CropRecord]): Seq[(Int,String, Double)] = {
    //Group records by crop type
    val processed_record = records.groupBy(_.crop)
    //Calculate the production sum for each crop (crop, sum) and round by 2dp
    .toSeq.map{case (crop,rows) => (crop,AnalysisHelper.round2(rows.map(_.production).sum))}
    AnalysisHelper.topN(processed_record,N){case (crop,production)=>(-production,crop)}
    //add the ranking with zipWithIndex, but index starts with 0 so we need to +1
    .zipWithIndex.map{case ((crop,production),index) => (index+1,crop,production)}
  }
