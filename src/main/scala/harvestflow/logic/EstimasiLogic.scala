package harvestflow.logic

import scala.annotation.tailrec
import harvestflow.model.*

// ============================================================
// MODUL ESTIMASI & LAPORAN
// Menghitung jumlah trip truk, biaya angkut, keuntungan per pesanan,
// dan ringkasan keseluruhan.
// ============================================================
object EstimasiLogic:

  val kapasitasDefault: Int     = 500
  val biayaTripDefault: Double  = 150000.0

  /** Rekursi: total berat dari daftar batch. */
  def totalBerat(data: List[Batch]): Int =
    data match
      case Nil          => 0                                // base case
      case head :: tail => head.beratKg + totalBerat(tail)  // recursive case

  /** Rekursi: berapa kali truk berangkat sampai muatan habis. */
  def hitungPengiriman(sisaKg: Int, kapasitasTruk: Int): Int =
    if sisaKg <= 0 || kapasitasTruk <= 0 then 0
    else 1 + hitungPengiriman(sisaKg - kapasitasTruk, kapasitasTruk)

  /** Rekursi ekor (tailrec): sisa muatan sebelum tiap keberangkatan. */
  @tailrec
  def jejakSisa(sisaKg: Int, kapasitasTruk: Int, jejak: List[Int] = Nil): List[Int] =
    if sisaKg <= 0 || kapasitasTruk <= 0 then jejak.reverse
    else jejakSisa(sisaKg - kapasitasTruk, kapasitasTruk, sisaKg :: jejak)

  val biayaAngkut: (Int, Double) => Double =
    (jumlahTrip, biayaPerTrip) => jumlahTrip * biayaPerTrip

  def buatPengiriman(totalKg: Int, kapasitasTruk: Int, biayaPerTrip: Double): Pengiriman =
    val trip = hitungPengiriman(totalKg, kapasitasTruk)
    Pengiriman(
      totalKg, kapasitasTruk, trip,
      jejakSisa(totalKg, kapasitasTruk),
      biayaPerTrip, biayaAngkut(trip, biayaPerTrip)
    )

  /** Laporan satu pesanan: nilai jual - biaya angkut = keuntungan. */
  def hitungLaporan(hasil: HasilPesanan, kapasitasTruk: Int, biayaPerTrip: Double): LaporanPesanan =
    val nilai      = hasil.alokasi.map(_.nilai).sum
    val pengiriman = buatPengiriman(hasil.terpenuhiKg, kapasitasTruk, biayaPerTrip)
    LaporanPesanan(hasil, nilai, pengiriman, nilai - pengiriman.totalBiaya)

  def buatRingkasan(batch: List[Batch], stokLayak: List[Batch], laporan: List[LaporanPesanan]): Ringkasan =
    Ringkasan(
      totalPanenKg     = totalBerat(batch),
      totalLayakKg     = totalBerat(stokLayak),
      totalTerjualKg   = laporan.map(_.hasil.terpenuhiKg).sum,
      totalNilaiJual   = laporan.map(_.nilaiJual).sum,
      totalBiayaAngkut = laporan.map(_.pengiriman.totalBiaya).sum,
      totalKeuntungan  = laporan.map(_.keuntungan).sum,
      totalTrip        = laporan.map(_.pengiriman.jumlahTrip).sum
    )

  /** Rekursi: memberi titik pemisah ribuan, mis. 1234567 -> "1.234.567". */
  def kelompokkanRibuan(n: Long): String =
    if n < 0 then "-" + kelompokkanRibuan(-n)
    else if n < 1000 then n.toString
    else kelompokkanRibuan(n / 1000) + "." + f"${n % 1000}%03d"

  val formatRupiah: Double => String =
    nilai => "Rp" + kelompokkanRibuan(math.round(nilai))
