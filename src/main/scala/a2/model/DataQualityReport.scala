package a2.model

case class DataQualityReport (
                               read: Int,
                               accepted: Int,
                               rejected: Int,
                               wrongColumnCount: Int = 0,
                               emptyColumn: Int = 0,
                               badNumber: Int = 0,
                               duplicateRecord: Int = 0
                             )
