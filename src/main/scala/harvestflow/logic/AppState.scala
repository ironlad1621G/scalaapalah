package harvestflow.logic

import harvestflow.model.*

// ============================================================
// STATE APLIKASI (immutable)
// Semua aksi pengguna diterjemahkan menjadi fungsi murni
// AppState => AppState. UI hanya menyimpan state terbaru.
// ============================================================
case class AppState(
    panen: List[Panen],
    pesanan: List[Pesanan],
    skemaHarga: String,
    kapasitasTruk: Int,
    biayaPerTrip: Double
)

object AppState:

  val dataAwal: List[Panen] = List(
    Panen(" pdi-2026-001 ", 1200),
    Panen("jgg-2026-002", 650),
    Panen(" cbe-2026-003 ", 300),
    Panen("PDI-2026-004", 900),
    Panen("xyz-2026-005", 500),
    Panen("jgg-2026-006 ", 450),
    Panen("cbe-2026-007", 420)
  )

  val pesananAwal: List[Pesanan] = List(
    Pesanan(1, "Toko Beras Makmur", "Padi", 1500),
    Pesanan(2, "Pakan Ternak Jaya", "Jagung", 800)
  )

  val awal: AppState =
    AppState(dataAwal, pesananAwal, "Normal", EstimasiLogic.kapasitasDefault, EstimasiLogic.biayaTripDefault)

  // ---------- Aksi (semua mengembalikan state baru) ----------

  def tambahPanen(s: AppState, p: Panen): AppState =
    s.copy(panen = s.panen :+ p)

  def hapusPanen(s: AppState, kodeBersih: String): AppState =
    s.copy(panen = s.panen.filterNot(p => PanenLogic.bersihkanKode(p.kode) == kodeBersih))

  /** Validasi + bentuk pesanan baru. */
  def buatPesanan(s: AppState, pembeli: String, komoditas: String, jumlahTeks: String): Either[String, AppState] =
    for
      nama   <- Option(pembeli.trim).filter(_.nonEmpty).toRight("Nama pembeli wajib diisi")
      kom    <- Option(komoditas).filter(PanenLogic.daftarKomoditas.contains).toRight("Pilih komoditas")
      jumlah <- jumlahTeks.trim.toIntOption.filter(_ > 0).toRight("Jumlah harus bilangan bulat lebih dari 0")
    yield
      val idBaru = s.pesanan.map(_.id).maxOption.getOrElse(0) + 1
      s.copy(pesanan = s.pesanan :+ Pesanan(idBaru, nama, kom, jumlah))

  def hapusPesanan(s: AppState, id: Int): AppState =
    s.copy(pesanan = s.pesanan.filterNot(_.id == id))

  def gantiSkema(s: AppState, nama: String): AppState =
    s.copy(skemaHarga = nama)

  /** Kapasitas kosong/tidak valid -> default 500 kg (sesuai proposal). */
  def aturPengiriman(s: AppState, kapasitasTeks: String, biayaTeks: String): AppState =
    s.copy(
      kapasitasTruk = kapasitasTeks.trim.toIntOption.filter(_ > 0).getOrElse(EstimasiLogic.kapasitasDefault),
      biayaPerTrip  = biayaTeks.trim.toDoubleOption.filter(_ >= 0).getOrElse(EstimasiLogic.biayaTripDefault)
    )

  // ---------- Alur proses lintas modul ----------

  /**
   * Panen -> Grading -> Stok & Pesanan -> Estimasi & Laporan.
   * Fungsi murni: state yang sama selalu menghasilkan laporan yang sama.
   */
  def proses(s: AppState): HasilProses =
    val batch                   = GradingLogic.buatBatch(s.panen, GradingLogic.aturanDariNama(s.skemaHarga))
    val stok                    = StokLogic.stokLayak(batch)
    val (hasilPesanan, sisa)    = StokLogic.prosesPesanan(stok, s.pesanan)
    val laporan                 = hasilPesanan.map(h => EstimasiLogic.hitungLaporan(h, s.kapasitasTruk, s.biayaPerTrip))
    HasilProses(batch, stok, hasilPesanan, sisa, laporan, EstimasiLogic.buatRingkasan(batch, stok, laporan))
