package harvestflow.logic.panen

/** First-class function: menghapus spasi di tepi dan menyeragamkan huruf besar. " pdi " -> "PDI" */
val bersihkanKode: String => String =
  kode => kode.trim.toUpperCase
