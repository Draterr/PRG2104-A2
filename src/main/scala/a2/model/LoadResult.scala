package a2.model

/** Data type that encapsulates the read in cropRecord, the errors and the number of reads*/
case class LoadResult(rows: Vector[CropRecord],
                      errors: Vector[ParseError],
                      read: Int
                     )
