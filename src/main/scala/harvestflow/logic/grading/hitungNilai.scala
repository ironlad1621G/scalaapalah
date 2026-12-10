package harvestflow.logic.grading

import harvestflow.model.{hargaLainnya, hargaPerKg}

/** Tipe aturan harga: (komoditas, beratKg, grade) => nilai jual. */
type AturanNilai = (String, Int, String) => Double

/** Pure function: nilai jual = harga/kg x berat x bonus grade. */
def hitungNilai(komoditas: String, beratKg: Int, grade: String): Double =
  hargaPerKg.getOrElse(komoditas, hargaLainnya) * beratKg * bonusGrade(grade)

/** Skema harga yang bisa dipilih pengguna: fungsi disimpan sebagai nilai, dua di antaranya lambda. */
val skemaHarga: List[(String, AturanNilai)] = List(
  "Normal"            -> hitungNilai,
  "Musim Ramai (+5%)" -> ((k, b, g) => hitungNilai(k, b, g) * 1.05),  // lambda
  "Panen Raya (-10%)" -> ((k, b, g) => hitungNilai(k, b, g) * 0.90)   // lambda
)

def aturanDariNama(nama: String): AturanNilai =
  skemaHarga.find(_._1 == nama).map(_._2).getOrElse(hitungNilai)
