package a2.io

sealed trait ParseError
case class WrongColumnCount(expected: Int, actual: Int) extends ParseError
case class EmptyColumn(column: String) extends ParseError
case class BadNumber(column: String, rawValue: String) extends ParseError
case class DuplicateRecord(duplicateString: String) extends ParseError


object FilterData:

  case class CropRecord(
                         state: String,
                         district: String,
                         crop: String,
                         cropYear: Int,
                         season: String,
                         area: Double,
                         production: Double,
                         yieldVal: Double
                       )

