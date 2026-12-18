package a2.model

/** ParseError sealed trait for the 4 different rejected row instances */
sealed trait ParseError

/** ParseError companion object for the 4 different rejected row instances */
object ParseError:
  /** Duplicate rows */
  final case class DuplicateRecord(raw: String) extends ParseError
  /** Incorrect number of columns*/
  final case class WrongColumnCount(expected: Int, actual: Int) extends ParseError
  /** Columns with no value*/
  final case class EmptyColumn(column: String) extends ParseError
  /** Invalid numbers*/
  final case class BadNumber(column: String, rawValue: String) extends ParseError

