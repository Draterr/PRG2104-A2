package a2.model

case class CropRecord(
                       state: String,
                       district: String,
                       crop: String,
                       crop_year: String,
                       area: Double,
                       production: Double,
                     )

