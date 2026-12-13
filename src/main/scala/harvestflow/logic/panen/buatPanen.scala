package harvestflow.logic.panen

import harvestflow.model.{Komoditas, Panen}

/** Pure function: "2026-06-10" -> Some((2026, 6, 10)). */
def parseTanggal(iso: String): Option[(Int, Int, Int)] =
  iso.trim.split("-").toList match
    case t :: b :: h :: Nil =>
      for
        tahun <- t.toIntOption.filter(x => x >= 2000 && x <= 2100)
        bulan <- b.toIntOption.filter(x => x >= 1 && x <= 12)
        hari  <- h.toIntOption.filter(x => x >= 1 && x <= 31)
      yield (tahun, bulan, hari)
    case _ => None

/** Pure function: kode batch KOM-TAHUN-NOMOR. (" pdi ", "2026-06-10", 1) -> "PDI-2026-001" */
def kodeBatch(kode: String, tanggal: String, nomor: Int): String =
  val tahun = parseTanggal(tanggal).map(_._1).getOrElse(0)
  f"${kodeBersih(kode)}-$tahun-$nomor%03d"

/**
 * Pure function: memvalidasi isi form lalu membentuk Panen baru.
 * Left = pesan galat untuk ditampilkan UI, Right = data yang valid.
 */
def buatPanen(tanggal: String, lahan: String, kode: String, beratTeks: String, dataLama: List[Panen], daftar: List[Komoditas]): Either[String, Panen] =
  for
    _     <- parseTanggal(tanggal).toRight("Tanggal panen wajib diisi")
    lhn   <- Option(lahan.trim).filter(_.nonEmpty).toRight("Pilih lahan")
    _     <- Option(kodeBersih(kode)).filter(k => daftar.exists(_.kode == k))
               .toRight("Pilih kode komoditas yang sudah tercatat")
    berat <- beratTeks.trim.toIntOption.filter(_ > 0).toRight("Berat panen harus angka lebih dari 0")
  yield
    val idBaru = dataLama.map(_.id).maxOption.getOrElse(0) + 1
    Panen(idBaru, tanggal.trim, lhn, kode, berat)
