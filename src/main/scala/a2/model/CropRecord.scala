package a2.model

/**A case class that represents each row's data in the csv file
 * only includes columns that are inside submission.json
 * */
case class CropRecord(
                       state: String,
                       district: String,
                       crop: String,
                       cropYear: String,
                       area: Double,
                       production: Double,
                     )

