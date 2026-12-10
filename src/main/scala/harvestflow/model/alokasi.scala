package harvestflow.model

/** Potongan stok dari satu batch yang dipakai untuk memenuhi sebuah pesanan. */
case class Alokasi(kodeBatch: String, jumlahKg: Int, nilai: Double)

/** Hasil alokasi FIFO untuk satu pesanan. */
case class HasilPesanan(pesanan: Pesanan, alokasi: List[Alokasi]):
  def terpenuhiKg: Int  = alokasi.map(_.jumlahKg).sum
  def kekuranganKg: Int = pesanan.jumlahKg - terpenuhiKg
