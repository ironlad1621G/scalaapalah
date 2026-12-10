package harvestflow.logic.panen

/** First-class function: mengambil 3 huruf kode komoditas. "PDI-2026" -> "PDI" */
val ambilKodeKomoditas: String => String =
  kode => kode.take(3)
