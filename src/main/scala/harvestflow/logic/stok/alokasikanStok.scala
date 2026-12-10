package harvestflow.logic.stok

import harvestflow.model.{Alokasi, HasilPesanan, LaporanPanen, Pesanan}

/**
 * Function chaining (3 operasi): buang komoditas tak dikenal,
 * buang grade C, lalu urutkan FIFO (tanggal panen terlama dulu).
 */
def stokLayak(data: List[LaporanPanen]): List[LaporanPanen] =
  data
    .filter(_.komoditas != "Lainnya")
    .filter(_.grade != "C")
    .sortBy(l => (l.tanggal, l.kodeBatch))

/** Total stok per komoditas (operasi koleksi fungsional). */
def stokPerKomoditas(stok: List[LaporanPanen]): Map[String, Int] =
  stok.groupMapReduce(_.komoditas)(_.beratKg)(_ + _)

/** Mengurangi isi batch; menghasilkan nilai BARU lewat copy, batch lama tetap utuh. */
def kurangiBatch(b: LaporanPanen, kg: Int): LaporanPanen =
  val sisa = b.beratKg - kg
  b.copy(beratKg = sisa, nilaiJual = b.hargaJualPerKg * sisa)

/**
 * Rekursi: alokasi FIFO untuk satu pesanan.
 * Menelusuri stok dari batch terlama; mengambil sebanyak mungkin dari tiap batch
 * berkomoditas sama sampai kebutuhan terpenuhi atau stok habis.
 * Hasil: (daftar alokasi, sisa stok setelah alokasi).
 */
def alokasiFIFO(stok: List[LaporanPanen], komoditas: String, kebutuhanKg: Int): (List[Alokasi], List[LaporanPanen]) =
  stok match
    case Nil                   => (Nil, Nil)          // base case: stok habis
    case _ if kebutuhanKg <= 0 => (Nil, stok)         // base case: kebutuhan terpenuhi
    case b :: sisa if b.komoditas != komoditas =>
      val (alokasi, stokBaru) = alokasiFIFO(sisa, komoditas, kebutuhanKg)
      (alokasi, b :: stokBaru)                         // batch komoditas lain dibiarkan
    case b :: sisa =>
      val ambil               = math.min(b.beratKg, kebutuhanKg)
      val alokasiIni          = Alokasi(b.kodeBatch, ambil, b.hargaJualPerKg * ambil)
      val (alokasi, stokBaru) = alokasiFIFO(sisa, komoditas, kebutuhanKg - ambil) // recursive case
      val stokHasil =
        if ambil == b.beratKg then stokBaru            // batch habis terpakai
        else kurangiBatch(b, ambil) :: stokBaru        // batch tersisa sebagian
      (alokasiIni :: alokasi, stokHasil)

/**
 * Mengalokasikan stok ke semua pesanan berurutan (foldLeft):
 * sisa stok pesanan pertama menjadi stok awal pesanan berikutnya.
 */
def alokasikanStok(stok: List[LaporanPanen], pesanan: List[Pesanan]): (List[HasilPesanan], List[LaporanPanen]) =
  val (hasilTerbalik, sisaStok) =
    pesanan.foldLeft((List.empty[HasilPesanan], stok)) { case ((hasil, stokSaatIni), p) =>
      val (alokasi, stokBaru) = alokasiFIFO(stokSaatIni, p.komoditas, p.jumlahKg)
      (HasilPesanan(p, alokasi) :: hasil, stokBaru)
    }
  (hasilTerbalik.reverse, sisaStok)
