package harvestflow.model

// ============================================================
// MODEL DATA (Immutability)
// Semua data berupa case class yang immutable. Perubahan selalu
// dilakukan dengan membuat nilai baru (copy / :+ / filter),
// tidak pernah mengubah nilai lama.
// ============================================================

/** Catatan panen mentah dari input pengguna. Format kode: KOM-TAHUN-NOMOR, mis. "pdi-2026-001". */
case class Panen(kode: String, beratKg: Int)

/** Hasil pengolahan satu catatan panen di Modul Grading (satu batch siap stok). */
case class Batch(
    kodeBersih: String,
    komoditas: String,
    tahun: Int,
    nomor: Int,
    beratKg: Int,
    grade: String,
    nilaiJual: Double
):
  /** Harga jual per kg setelah bonus/potongan grade. */
  def hargaPerKg: Double = if beratKg == 0 then 0.0 else nilaiJual / beratKg

/** Pesanan dari pembeli (Modul Stok & Pesanan). */
case class Pesanan(id: Int, pembeli: String, komoditas: String, jumlahKg: Int)

/** Potongan stok dari satu batch yang dipakai untuk memenuhi sebuah pesanan. */
case class Alokasi(kodeBatch: String, jumlahKg: Int, nilai: Double)

/** Hasil alokasi FIFO untuk satu pesanan. */
case class HasilPesanan(pesanan: Pesanan, alokasi: List[Alokasi]):
  def terpenuhiKg: Int  = alokasi.map(_.jumlahKg).sum
  def kekuranganKg: Int = pesanan.jumlahKg - terpenuhiKg

/** Estimasi pengiriman (Modul Estimasi). */
case class Pengiriman(
    totalKg: Int,
    kapasitasTruk: Int,
    jumlahTrip: Int,
    jejakSisa: List[Int],
    biayaPerTrip: Double,
    totalBiaya: Double
)

/** Laporan akhir per pesanan (Modul Laporan). */
case class LaporanPesanan(
    hasil: HasilPesanan,
    nilaiJual: Double,
    pengiriman: Pengiriman,
    keuntungan: Double
)

/** Ringkasan keseluruhan. */
case class Ringkasan(
    totalPanenKg: Int,
    totalLayakKg: Int,
    totalTerjualKg: Int,
    totalNilaiJual: Double,
    totalBiayaAngkut: Double,
    totalKeuntungan: Double,
    totalTrip: Int
)

/** Seluruh hasil olahan aplikasi dari satu kali proses (alur lintas modul). */
case class HasilProses(
    batch: List[Batch],
    stokLayak: List[Batch],
    hasilPesanan: List[HasilPesanan],
    sisaStok: List[Batch],
    laporan: List[LaporanPesanan],
    ringkasan: Ringkasan
)
