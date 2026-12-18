package a2.io

import a2.model.{DataQualityReport, LoadResult}
import a2.model.ParseError.*
/** processes the loadresult and build the dataqualityreport data type  */
object DataQualityReportBuilder:
  /** load the result and count the error type*/
  def fromLoadResult(result: LoadResult): DataQualityReport =
    val wrongColumnCount = result.errors.count {
      case _: WrongColumnCount => true
      case _                     => false
    }
    val emptyColumn = result.errors.count {
      case _: EmptyColumn => true
      case _                => false
    }
    val badNumber = result.errors.count {
      case _: BadNumber => true
      case _              => false
    }
    val duplicateRecord = result.errors.count {
      case _: DuplicateRecord => true
      case _                  => false
    }

    val accepted = result.rows.size
    val rejected = result.errors.size
    val read = accepted + rejected

    DataQualityReport(
      read = read,
      accepted = accepted,
      rejected = rejected,
      wrongColumnCount = wrongColumnCount,
      emptyColumn = emptyColumn,
      badNumber = badNumber,
      duplicateRecord = duplicateRecord
    )
