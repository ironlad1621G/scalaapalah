package harvestflow.logic.panen

import harvestflow.model.Komoditas

/**
 * First-class function: kode 3 huruf -> nama komoditas, menurut daftar yang tercatat.
 * Kode yang tidak ada di daftar menghasilkan "Lainnya" (pengaman saja; form memakai dropdown).
 */
def namaKomoditas(daftar: List[Komoditas]): String => String =
  kode => daftar.find(_.kode == kode).map(_.nama).getOrElse("Lainnya")