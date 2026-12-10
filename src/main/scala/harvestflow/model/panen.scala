package harvestflow.model

/**
 * Catatan panen mentah dari form "Baca & bersihkan" (immutable).
 * tanggal berformat ISO "YYYY-MM-DD", kode adalah kode komoditas apa adanya, mis. " pdi ".
 */
case class Panen(id: Int, tanggal: String, lahan: String, kode: String, beratKg: Int)
