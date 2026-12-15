package harvestflow.storage

import harvestflow.model.*

// ============================================================
// STORAGE (memori)
// Data simulasi yang dimuat saat aplikasi dibuka. Tidak ada
// database: semua data hilang saat halaman ditutup.
// ============================================================ 

val daftarLahan: List[String] = List("Petak A", "Petak B", "Petak C", "Petak D", "Petak E")

val dataContoh: List[Panen] = List(
  Panen(1, "2026-06-10", "Petak A", " pdi ", 1200),
  Panen(2, "2026-06-11", "Petak B", "jgg", 650),
  Panen(3, "2026-06-11", "Petak C", " cbe ", 300),
  Panen(4, "2026-06-12", "Petak D", "PDI", 900),
  Panen(5, "2026-06-12", "Petak E", "xyz", 500),
  Panen(6, "2026-06-13", "Petak B", "jgg ", 450),
  Panen(7, "2026-06-13", "Petak C", "cbe", 420)
)

val pesananContoh: List[Pesanan] = List(
  Pesanan(1, "Toko Beras Makmur", "Padi", 1500),
  Pesanan(2, "Pakan Ternak Jaya", "Jagung", 800)
)

/** Komoditas yang sudah tercatat saat aplikasi dibuka (bisa ditambah lewat form). */
val komoditasAwal: List[Komoditas] = List(
  Komoditas("PDI", "Padi"), Komoditas("JGG", "Jagung"), Komoditas("CBE", "Cabai")
)

val kapasitasDefault: Int    = 500
val biayaTripDefault: Double = 150000.0

/** State saat aplikasi pertama dibuka. */
val stateAwal: AppState =
  AppState(
    langkah = 1,
    panen = dataContoh, pesanan = pesananContoh, komoditas = komoditasAwal,
    skemaHarga = "Normal", filterKomoditas = "Semua",
    kapasitasTruk = kapasitasDefault, biayaPerTrip = biayaTripDefault
  )
