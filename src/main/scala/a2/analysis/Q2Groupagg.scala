package a2.analysis

import a2.model.CropRecord

object Q2Groupagg extends Analysis[Seq[(String,Double)]]:
  val name = "Group Aggregate"
  def run(records: Seq[CropRecord]): Seq[(String,Double)] = {
    //Group record by state
    records.groupBy(_.state)
    //Calculate the mean for each state (state, sum of production of each state / number of crop per state) and round by 2dp
    .toSeq.map{case (state,croprecord) => (state,AnalysisHelper.round2(AnalysisHelper.mean(croprecord)(_.production)))}
    //sort the record by the name of the state from A-Z in ascending order
    .sortBy(_._1)
  }

