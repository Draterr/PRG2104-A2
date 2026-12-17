package a2

import a2.model.CropRecord

// ai-assisted: #N (T)  <- replace N with your Template 2 entry number
// Same rows as src/test/resources/fixtures/clean_small.csv (seasons trimmed).
// Test data only: compute every expected value yourself.
object Fixtures:
  val cleanSmall: Seq[CropRecord] = Seq(
    CropRecord("Kerala", "KOLLAM", "Rice", 2010, "Kharif", 100, 200, 2),
    CropRecord("Kerala", "KOLLAM", "Coconut", 2010, "Whole Year", 50, 500, 10),
    CropRecord("Kerala", "THRISSUR", "Rice", 2011, "Kharif", 200, 400, 2),
    CropRecord("Kerala", "THRISSUR", "Banana", 2011, "Whole Year", 20, 300, 15),
    CropRecord("Punjab", "LUDHIANA", "Wheat", 2010, "Rabi", 400, 1200, 3),
    CropRecord("Punjab", "LUDHIANA", "Rice", 2011, "Kharif", 300, 900, 3),
    CropRecord("Punjab", "AMRITSAR", "Wheat", 2011, "Rabi", 200, 600, 3),
    CropRecord("Punjab", "AMRITSAR", "Potato", 2012, "Rabi", 50, 1000, 20),
    CropRecord("Assam", "KAMRUP", "Rice", 2012, "Autumn", 150, 300, 2),
    CropRecord("Assam", "KAMRUP", "Jute", 2010, "Kharif", 40, 80, 2),
    CropRecord("Assam", "JORHAT", "Sugarcane", 2011, "Whole Year", 10, 700, 70),
    CropRecord("Assam", "JORHAT", "Onion", 2012, "Rabi", 5, 50, 10),
    CropRecord("Bihar", "PATNA", "Maize", 2010, "Kharif", 100, 250, 2.5),
    CropRecord("Bihar", "PATNA", "Onion", 2011, "Rabi", 10, 150, 15),
    CropRecord("Bihar", "GAYA", "Gram, whole", 2012, "Rabi", 30, 30, 1),
    CropRecord("Bihar", "GAYA", "Maize", 2012, "Rabi", 50, 150, 3),
    CropRecord("Kerala", "KOLLAM", "Banana", 2012, "Whole Year", 10, 100, 10),
    CropRecord("Bihar", "PATNA", "Jute", 2012, "Kharif", 60, 120, 2),
    CropRecord("Assam", "KAMRUP", "Potato", 2011, "Rabi", 20, 200, 10),
    CropRecord("Punjab", "LUDHIANA", "Maize", 2012, "Kharif", 50, 0, 0)
  )
