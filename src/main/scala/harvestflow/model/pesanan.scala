package harvestflow.model

/** Pesanan dari pembeli (Modul Stok & Pesanan). */
case class Pesanan(id: Int, pembeli: String, komoditas: String, jumlahKg: Int)
