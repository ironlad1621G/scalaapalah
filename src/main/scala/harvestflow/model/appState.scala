package harvestflow.model

/**
 * Seluruh keadaan aplikasi (immutable). Setiap aksi pengguna menghasilkan
 * AppState BARU lewat copy; state lama tidak pernah diubah.
 */
case class AppState(
    pengguna: Option[Akun],
    langkah: Int,                 // 1 Mulai, 2 Baca & bersihkan, 3 Grade & seleksi, 4 Berat & pengiriman, 5 Laporan
    panen: List[Panen],
    pesanan: List[Pesanan],
    skemaHarga: String,
    filterKomoditas: String,
    kapasitasTruk: Int,
    biayaPerTrip: Double
)

/** Semua hasil olahan dari satu AppState (alur lintas modul). */
case class HasilProses(
    laporanPanen: List[LaporanPanen],
    stokLayak: List[LaporanPanen],
    hasilPesanan: List[HasilPesanan],
    sisaStok: List[LaporanPanen],
    laporanPesanan: List[LaporanPesanan],
    ringkasan: Ringkasan
)

object AppState:

  val jumlahLangkah = 5

  // Semua fungsi di bawah murni: AppState masuk, AppState baru keluar.

  def login(s: AppState, akun: Akun): AppState = s.copy(pengguna = Some(akun), langkah = 1)

  def keluar(s: AppState): AppState = s.copy(pengguna = None)

  def keLangkah(s: AppState, n: Int): AppState =
    s.copy(langkah = math.max(1, math.min(jumlahLangkah, n)))

  def tambahPanen(s: AppState, p: Panen): AppState = s.copy(panen = s.panen :+ p)

  def hapusPanen(s: AppState, id: Int): AppState = s.copy(panen = s.panen.filterNot(_.id == id))

  def gantiData(s: AppState, panen: List[Panen], pesanan: List[Pesanan]): AppState =
    s.copy(panen = panen, pesanan = pesanan)

  /** Tombol "Masukan Data Baru": data dikosongkan, kembali ke Baca & bersihkan. */
  def dataBaru(s: AppState): AppState = s.copy(panen = Nil, pesanan = Nil, langkah = 2, filterKomoditas = "Semua")

  def tambahPesanan(s: AppState, p: Pesanan): AppState = s.copy(pesanan = s.pesanan :+ p)

  def hapusPesanan(s: AppState, id: Int): AppState = s.copy(pesanan = s.pesanan.filterNot(_.id == id))

  def gantiSkema(s: AppState, nama: String): AppState = s.copy(skemaHarga = nama)

  def gantiFilter(s: AppState, komoditas: String): AppState = s.copy(filterKomoditas = komoditas)

  def aturPengiriman(s: AppState, kapasitas: Int, biaya: Double): AppState =
    s.copy(kapasitasTruk = kapasitas, biayaPerTrip = biaya)
