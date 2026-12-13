package harvestflow.logic.pengiriman

import harvestflow.model.*
import harvestflow.logic.grading.{aturanDariNama, buatLaporan}
import harvestflow.logic.stok.{alokasikanStok, stokLayak}

/** Laporan satu pesanan: nilai jual - biaya angkut = keuntungan. */
def hitungLaporan(hasil: HasilPesanan, kapasitasTruk: Int, biayaPerTrip: Double): LaporanPesanan =
  val nilai      = hasil.alokasi.map(_.nilai).sum
  val pengiriman = buatRencanaPengiriman(hasil.terpenuhiKg, kapasitasTruk, biayaPerTrip)
  LaporanPesanan(hasil, nilai, pengiriman, nilai - pengiriman.totalBiaya)

def buatRingkasan(
    semua: List[LaporanPanen], layak: List[LaporanPanen], laporan: List[LaporanPesanan],
    kapasitasTruk: Int, biayaPerTrip: Double
): Ringkasan =
  val layakKg = totalBerat(layak)
  Ringkasan(
    jumlahCatatan     = semua.length,
    jumlahLayak       = layak.length,
    totalPanenKg      = totalBerat(semua),
    totalLayakKg      = layakKg,
    nilaiLayak        = layak.map(_.nilaiJual).sum,
    pengirimanLayak   = buatRencanaPengiriman(layakKg, kapasitasTruk, biayaPerTrip),
    totalTerjualKg    = laporan.map(_.hasil.terpenuhiKg).sum,
    totalNilaiPesanan = laporan.map(_.nilaiJual).sum,
    totalBiayaAngkut  = laporan.map(_.pengiriman.totalBiaya).sum,
    totalKeuntungan   = laporan.map(_.keuntungan).sum
  )

/**
 * Alur proses lintas modul:
 * Panen -> Grading -> Stok & Pesanan -> Pengiriman -> Laporan.
 * Fungsi murni: state yang sama selalu menghasilkan laporan yang sama.
 */
def prosesSemua(s: AppState): HasilProses =
  val laporanPanen         = buatLaporan(s.panen, aturanDariNama(s.skemaHarga), s.komoditas)
  val stok                 = stokLayak(laporanPanen)
  val (hasilPesanan, sisa) = alokasikanStok(stok, s.pesanan)
  val laporanPesanan       = hasilPesanan.map(h => hitungLaporan(h, s.kapasitasTruk, s.biayaPerTrip))
  val ringkasan            = buatRingkasan(laporanPanen, stok, laporanPesanan, s.kapasitasTruk, s.biayaPerTrip)
  HasilProses(laporanPanen, stok, hasilPesanan, sisa, laporanPesanan, ringkasan)
