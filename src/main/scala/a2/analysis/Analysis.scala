package a2.analysis

import a2.model.CropRecord

trait Analysis[R]:
  def name: String
  def run(records: Seq[CropRecord]): R

