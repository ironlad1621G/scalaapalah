package harvestflow.storage

import harvestflow.model.*

// ============================================================
// STORAGE (memori)
// Data simulasi yang dimuat saat aplikasi dibuka. Tidak ada
// database: semua data hilang saat halaman ditutup.
// ============================================================

val daftarLahan: List[String] = List("Petak A", "Petak B", "Petak C", "Petak D", "Petak E")

val dataContoh: List[Panen] = List(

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
