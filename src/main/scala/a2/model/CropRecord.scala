package a2.model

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

