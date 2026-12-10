package harvestflow.model

/** Tabel harga dasar per kg tiap komoditas (data immutable). */
val hargaPerKg: Map[String, Double] =
  Map("Padi" -> 6500.0, "Jagung" -> 5000.0, "Cabai" -> 40000.0)

/** Harga dasar untuk komoditas yang tidak dikenali. */
val hargaLainnya: Double = 3000.0
