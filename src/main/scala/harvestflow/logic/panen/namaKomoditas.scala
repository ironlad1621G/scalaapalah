package harvestflow.logic.panen

/** First-class function: kode 3 huruf -> nama komoditas. */
val namaKomoditas: String => String =
  kode =>
    kode match
      case "PDI" => "Padi"
      case "JGG" => "Jagung"
      case "CBE" => "Cabai"
      case _     => "Lainnya"

/** Kode yang dikenali beserta namanya (untuk saran input & dropdown pesanan). */
val daftarKode: List[(String, String)] = List("PDI", "JGG", "CBE").map(k => k -> namaKomoditas(k))

val daftarKomoditas: List[String] = daftarKode.map(_._2)
