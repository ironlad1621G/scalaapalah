package harvestflow.logic.panen

/**
 * Function Composition (compose, dibaca kanan ke kiri):
 * bersihkanKode -> ambilKodeKomoditas -> namaKomoditas.   " pdi " -> "Padi"
 */
val identifikasiKomoditas: String => String =
  namaKomoditas compose ambilKodeKomoditas compose bersihkanKode

/** Versi andThen (dibaca kiri ke kanan), hasilnya sama. */
val identifikasiKomoditasAndThen: String => String =
  bersihkanKode andThen ambilKodeKomoditas andThen namaKomoditas

/** Composition juga: kode bersih 3 huruf. " pdi " -> "PDI" */
val kodeBersih: String => String =
  bersihkanKode andThen ambilKodeKomoditas
