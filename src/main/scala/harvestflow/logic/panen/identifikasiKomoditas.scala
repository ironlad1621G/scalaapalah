package harvestflow.logic.panen

import harvestflow.model.Komoditas

/**
 * Function Composition (compose, dibaca kanan ke kiri):
 * bersihkanKode -> ambilKodeKomoditas -> namaKomoditas.   " pdi " -> "Padi"
 */
def identifikasiKomoditas(daftar: List[Komoditas]): String => String =
  namaKomoditas(daftar) compose ambilKodeKomoditas compose bersihkanKode

/** Versi andThen (dibaca kiri ke kanan), hasilnya sama. */
def identifikasiKomoditasAndThen(daftar: List[Komoditas]): String => String =
  bersihkanKode andThen ambilKodeKomoditas andThen namaKomoditas(daftar)

/** Composition juga: kode bersih 3 huruf. " pdi " -> "PDI" */
val kodeBersih: String => String =
  bersihkanKode andThen ambilKodeKomoditas