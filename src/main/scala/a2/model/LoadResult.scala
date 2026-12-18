package a2.model

case class LoadResult(rows: Vector[CropRecord],
                      errors: Vector[ParseError],
                      read: Int
                     )
