package a2.analysis

import a2.model.CropRecord

object Q1 extends Analysis[Seq[(Int, String,Double)]]:
  val name = "TopN"
  def run(records: Seq[CropRecord]): Seq[(Int,String, Double)] = {
    //Group records by crop type
    records.groupBy(_.crop)
    //Calculate the production sum for each crop (crop, sum) and round by 2dp
    .toSeq.map{case (crop,rows) => (crop,AnalysisHelper.round2(rows.map(_.production).sum))}
    //Sort the crop by number of production, sortBy sorts ascending by default, but we want number to sort descending and first letter ascending when 2dp tie
    //so we make production negative so it sorts the number descending but letter ascending
    .sortBy{case (crop,production)=>(-production,crop)}
    //we only take the TopN N=7 so we take the top 7
    // and add the ranking with zipWithIndex, but index starts with 0 so we need to +1
    .take(7).zipWithIndex.map{case ((crop,production),index) => (index+1,crop,production)}
  }
