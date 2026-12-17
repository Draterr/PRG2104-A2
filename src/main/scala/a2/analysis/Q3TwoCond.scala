package a2.analysis

import a2.model.CropRecord
import math.ceil

object Q3TwoCond extends Analysis[Seq[(String,Double,Double)]]:
  val name = "Two Conditions"
  def run(records: Seq[CropRecord]): Seq[(String,Double,Double)] = {
    //Group by District (district, Seq[croprecord for that district])
     val district_gropup = records.groupBy(_.district)
    //Convert the data to (district,a1 mean of attr1,a2 mean of attr2) and round by 2dp
     val district_mapped = district_gropup.toSeq.map{case (district, croprecord) => (district,AnalysisHelper.round2(croprecord.map(_.production).sum/croprecord.size),AnalysisHelper.round2(croprecord.map(_.area).sum/croprecord.size))}
    //Sort the district by number of production(a1), sortBy sorts ascending by default, but we want a1 to sort descending and first letter ascending when 2dp tie
    //so we make a1 negative so it sorts the number descending but letter ascending
     district_mapped.sortBy{case (district, a1,_) => (-a1,district)}
     // we take the top 35% since P = 35
     .take(ceil(35.0/100.0*district_gropup.size).toInt)
     //Then we filter out those whose a2 < threshold(mean of a2)
     .filter{case (distirct,a1,a2) => a2 < district_mapped.map(_._3).sum/district_gropup.size}
  }

