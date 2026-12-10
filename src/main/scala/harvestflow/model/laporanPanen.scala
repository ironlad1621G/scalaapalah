package harvestflow.model

/**
 * Hasil grading satu catatan panen (satu batch stok).
 * kodeBatch dibentuk otomatis dengan format KOM-TAHUN-NOMOR, mis. "PDI-2026-001".
 */
case class LaporanPanen(
    kodeBatch: String,
    tanggal: String,
    lahan: String,
    kodeKomoditas: String,
    komoditas: String,
    beratKg: Int,
    grade: String,
    nilaiJual: Double
):
  /** Harga jual per kg setelah bonus/potongan grade. */
  def hargaJualPerKg: Double = if beratKg == 0 then 0.0 else nilaiJual / beratKg
