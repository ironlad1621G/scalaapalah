package harvestflow.logic

import harvestflow.model.{Batch, Panen}
import PanenLogic.*

// ============================================================
// MODUL GRADING
// Menentukan grade tiap catatan panen lalu menghitung nilai jual.
// ============================================================
object GradingLogic:

  /** Tipe aturan harga: (komoditas, beratKg, grade) => nilai jual. */
  type AturanNilai = (String, Int, String) => Double

  val tentukanGrade: Int => String =
    berat =>
      // Conditional expression
      if berat >= 800 then "A"
      else if berat >= 400 then "B"
      else "C"

  val bonusGrade: String => Double =
    grade =>
      grade match
        case "A" => 1.10
        case "B" => 1.00
        case _   => 0.90

  val hargaPerKg: Map[String, Double] =
    Map("Padi" -> 6500.0, "Jagung" -> 5000.0, "Cabai" -> 40000.0)

  /** Pure function: nilai jual dasar = harga/kg x berat x bonus grade. */
  def hitungNilai(komoditas: String, beratKg: Int, grade: String): Double =
    hargaPerKg.getOrElse(komoditas, 3000.0) * beratKg * bonusGrade(grade)

  /**
   * Skema harga yang bisa dipilih pengguna.
   * Fungsi disimpan di dalam Map (first-class function), dua di antaranya lambda.
   */
  val skemaHarga: List[(String, AturanNilai)] = List(
    "Normal"             -> hitungNilai,
    "Musim Ramai (+5%)"  -> ((k, b, g) => hitungNilai(k, b, g) * 1.05),  // lambda
    "Panen Raya (-10%)"  -> ((k, b, g) => hitungNilai(k, b, g) * 0.90)   // lambda
  )

  def aturanDariNama(nama: String): AturanNilai =
    skemaHarga.find(_._1 == nama).map(_._2).getOrElse(hitungNilai)

  /**
   * Higher-Order Function buatan sendiri: menerima aturanNilai (sebuah fungsi)
   * sebagai parameter, sehingga skema harga bisa diganti tanpa mengubah fungsi ini.
   * Catatan dengan kode tidak valid dilewati (flatMap + Option).
   */
  def buatBatch(data: List[Panen], aturanNilai: AturanNilai): List[Batch] =
    data.flatMap { panen =>
      parseKode(panen.kode).map { case (_, tahun, nomor) =>
        val komoditas = identifikasiKomoditas(panen.kode)
        val grade     = tentukanGrade(panen.beratKg)
        Batch(
          bersihkanKode(panen.kode), komoditas, tahun, nomor,
          panen.beratKg, grade, aturanNilai(komoditas, panen.beratKg, grade)
        )
      }
    }

  /** Jumlah batch per grade, untuk ringkasan di halaman Grading. */
  def jumlahPerGrade(batch: List[Batch]): Map[String, Int] =
    batch.groupMapReduce(_.grade)(_ => 1)(_ + _)
