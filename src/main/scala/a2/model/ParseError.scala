package a2.model

sealed trait ParseError

/** ParseError sealed trait for the 4 different rejected row instances */
object ParseError:
  final case class DuplicateRecord(raw: String) extends ParseError
  final case class WrongColumnCount(expected: Int, actual: Int) extends ParseError
  final case class EmptyColumn(column: String) extends ParseError
  final case class BadNumber(column: String, rawValue: String) extends ParseError

