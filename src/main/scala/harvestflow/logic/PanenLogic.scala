package harvestflow.logic

import harvestflow.model.Panen

// ============================================================
// MODUL PANEN
// Membersihkan, mengurai, dan memvalidasi kode catatan panen.
// Semua fungsi di sini murni: tidak membaca input, tidak mencetak.
// ============================================================
object PanenLogic:

  // First-class function: fungsi disimpan sebagai nilai (val)
  val bersihkanKode: String => String =
    kode => kode.trim.toUpperCase

  val ambilKodeKomoditas: String => String =
    kode => kode.take(3)

  val namaKomoditas: String => String =
    kode =>
      kode match
        case "PDI" => "Padi"
        case "JGG" => "Jagung"
        case "CBE" => "Cabai"
        case _     => "Lainnya"

  /** Daftar komoditas yang dikenali (dipakai juga oleh dropdown pesanan). */
  val daftarKomoditas: List[String] = List("Padi", "Jagung", "Cabai")

  // Function Composition: bersihkan -> ambil 3 huruf -> nama komoditas
  // (compose dibaca dari kanan ke kiri)
  val identifikasiKomoditas: String => String =
    namaKomoditas compose ambilKodeKomoditas compose bersihkanKode

  // Versi andThen (dibaca kiri ke kanan), hasilnya sama
  val identifikasiKomoditasAndThen: String => String =
    bersihkanKode andThen ambilKodeKomoditas andThen namaKomoditas

  /**
   * Pure function: mengurai kode "KOM-TAHUN-NOMOR" menjadi (kodeKomoditas, tahun, nomor).
   * Contoh: " pdi-2026-001 " -> Some(("PDI", 2026, 1)).
   */
  def parseKode(kode: String): Option[(String, Int, Int)] =
    bersihkanKode(kode).split("-").toList match
      case kom :: tahunTeks :: nomorTeks :: Nil if kom.length == 3 =>
        for
          tahun <- tahunTeks.toIntOption.filter(t => t >= 2000 && t <= 2100)
          nomor <- nomorTeks.toIntOption.filter(_ > 0)
        yield (kom, tahun, nomor)
      case _ => None

  /**
   * Pure function: memvalidasi input form lalu membentuk Panen.
   * Left berisi pesan galat untuk ditampilkan UI, Right berisi data yang valid.
   */
  def buatPanen(kode: String, beratTeks: String, dataLama: List[Panen]): Either[String, Panen] =
    val kodeBersih = bersihkanKode(kode)
    for
      _ <- parseKode(kode).toRight("Format kode harus KOM-TAHUN-NOMOR, contoh: PDI-2026-001")
      berat <- beratTeks.trim.toIntOption.filter(_ > 0).toRight("Berat harus bilangan bulat lebih dari 0")
      _ <- Either.cond(
        !dataLama.exists(p => bersihkanKode(p.kode) == kodeBersih),
        (),
        s"Kode $kodeBersih sudah pernah dicatat"
      )
    yield Panen(kodeBersih, berat)

  /** Langkah-langkah composition untuk ditampilkan di UI (agar prosesnya terlihat). */
  def langkahIdentifikasi(kode: String): List[(String, String)] =
    val t1 = bersihkanKode(kode)
    val t2 = ambilKodeKomoditas(t1)
    val t3 = namaKomoditas(t2)
    List(
      "Input"                  -> s"[$kode]",
      "bersihkanKode"          -> t1,
      "ambilKodeKomoditas"     -> t2,
      "namaKomoditas"          -> t3,
      "identifikasiKomoditas"  -> identifikasiKomoditas(kode)
    )
