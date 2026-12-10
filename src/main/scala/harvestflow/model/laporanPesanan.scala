package harvestflow.model

/** Laporan akhir satu pesanan: nilai jual - biaya angkut = keuntungan. */
case class LaporanPesanan(
    hasil: HasilPesanan,
    nilaiJual: Double,
    pengiriman: RencanaPengiriman,
    keuntungan: Double
)

/** Ringkasan keseluruhan untuk halaman Laporan. */
case class Ringkasan(
    jumlahCatatan: Int,
    jumlahLayak: Int,
    totalPanenKg: Int,
    totalLayakKg: Int,
    nilaiLayak: Double,
    pengirimanLayak: RencanaPengiriman,
    totalTerjualKg: Int,
    totalNilaiPesanan: Double,
    totalBiayaAngkut: Double,
    totalKeuntungan: Double
)
