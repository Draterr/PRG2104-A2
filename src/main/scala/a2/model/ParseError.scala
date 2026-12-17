package a2.model

sealed trait ParseError
case class WrongColumnCount(expected: Int, actual: Int) extends ParseError
case class EmptyColumn(column: String) extends ParseError
case class BadNumber(column: String, rawValue: String) extends ParseError
case class DuplicateRecord(duplicateString: String) extends ParseError
