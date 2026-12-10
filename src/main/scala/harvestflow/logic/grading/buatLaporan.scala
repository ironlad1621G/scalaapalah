package harvestflow.logic.grading

import harvestflow.model.{LaporanPanen, Panen}
import harvestflow.logic.panen.{identifikasiKomoditas, kodeBatch, kodeBersih}

/**
 * Higher-Order Function buatan sendiri: menerima aturanNilai (sebuah fungsi)
 * sebagai parameter, sehingga skema harga bisa diganti tanpa mengubah fungsi ini.
 */
def buatLaporan(data: List[Panen], aturanNilai: AturanNilai): List[LaporanPanen] =
  data.map { panen =>
    val komoditas = identifikasiKomoditas(panen.kode)
    val grade     = tentukanGrade(panen.beratKg)
    LaporanPanen(
      kodeBatch(panen.kode, panen.tanggal, panen.id), panen.tanggal, panen.lahan,
      kodeBersih(panen.kode), komoditas, panen.beratKg, grade,
      aturanNilai(komoditas, panen.beratKg, grade)
    )
  }

/** Layak jual = komoditas dikenali dan grade bukan C. */
val layakJual: LaporanPanen => Boolean =
  l => l.komoditas != "Lainnya" && l.grade != "C"

/** Menyaring tabel grading per komoditas ("Semua" = tanpa filter). */
def saringKomoditas(data: List[LaporanPanen], komoditas: String): List[LaporanPanen] =
  if komoditas == "Semua" then data else data.filter(_.komoditas == komoditas)
