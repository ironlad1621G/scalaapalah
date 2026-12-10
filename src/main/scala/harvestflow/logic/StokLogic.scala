package harvestflow.logic

import harvestflow.model.{Alokasi, Batch, HasilPesanan, Pesanan}

// ============================================================
// MODUL STOK & PESANAN
// Menyaring batch layak jual, menyusun stok FIFO,
// dan mengalokasikan stok ke pesanan.
// ============================================================
object StokLogic:

  /**
   * Function chaining (3 operasi): buang komoditas tak dikenal,
   * buang grade C, lalu urutkan FIFO (tahun panen lalu nomor catatan terlama dulu).
   */
  def stokLayak(batch: List[Batch]): List[Batch] =
    batch
      .filter(_.komoditas != "Lainnya")
      .filter(_.grade != "C")
      .sortBy(b => (b.tahun, b.nomor))

  /** Total stok per komoditas (operasi koleksi fungsional). */
  def stokPerKomoditas(stok: List[Batch]): Map[String, Int] =
    stok.groupMapReduce(_.komoditas)(_.beratKg)(_ + _)

  /** Mengurangi isi batch; menghasilkan batch BARU (copy), batch lama tetap utuh. */
  def kurangiBatch(b: Batch, kg: Int): Batch =
    val sisa = b.beratKg - kg
    b.copy(beratKg = sisa, nilaiJual = b.hargaPerKg * sisa)

  /**
   * Rekursi: alokasi FIFO.
   * Menelusuri stok dari batch terlama; mengambil sebanyak mungkin dari tiap batch
   * berkomoditas sama sampai kebutuhan terpenuhi atau stok habis.
   * Mengembalikan (daftar alokasi, sisa stok setelah alokasi).
   */
  def alokasiFIFO(stok: List[Batch], komoditas: String, kebutuhanKg: Int): (List[Alokasi], List[Batch]) =
    stok match
      case Nil                        => (Nil, Nil)          // base case: stok habis
      case _ if kebutuhanKg <= 0      => (Nil, stok)         // base case: kebutuhan terpenuhi
      case b :: sisa if b.komoditas != komoditas =>
        val (alokasi, stokBaru) = alokasiFIFO(sisa, komoditas, kebutuhanKg)
        (alokasi, b :: stokBaru)                              // batch lain dibiarkan
      case b :: sisa =>
        val ambil              = math.min(b.beratKg, kebutuhanKg)
        val alokasiIni         = Alokasi(b.kodeBersih, ambil, b.hargaPerKg * ambil)
        val (alokasi, stokBaru) = alokasiFIFO(sisa, komoditas, kebutuhanKg - ambil) // recursive case
        val stokHasil =
          if ambil == b.beratKg then stokBaru                 // batch habis terpakai
          else kurangiBatch(b, ambil) :: stokBaru             // batch tersisa sebagian
        (alokasiIni :: alokasi, stokHasil)

  /**
   * Memproses semua pesanan berurutan. Stok hasil pesanan pertama
   * menjadi stok awal pesanan berikutnya (foldLeft).
   */
  def prosesPesanan(stok: List[Batch], pesanan: List[Pesanan]): (List[HasilPesanan], List[Batch]) =
    val (hasilTerbalik, sisaStok) =
      pesanan.foldLeft((List.empty[HasilPesanan], stok)) { case ((hasil, stokSaatIni), p) =>
        val (alokasi, stokBaru) = alokasiFIFO(stokSaatIni, p.komoditas, p.jumlahKg)
        (HasilPesanan(p, alokasi) :: hasil, stokBaru)
      }
    (hasilTerbalik.reverse, sisaStok)
