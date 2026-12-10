package harvestflow.ui

import scala.scalajs.js
import org.scalajs.dom.html
import harvestflow.model.*
import harvestflow.logic.panen.*
import harvestflow.logic.grading.{layakJual, saringKomoditas, skemaHarga}
import harvestflow.logic.stok.stokLayak
import harvestflow.logic.format.{formatKg, formatRupiah, formatTanggal}
import harvestflow.storage.{daftarLahan, dataContoh, pesananContoh}
import Dom.*

// ============================================================
// VIEW: b. Halaman awal, c. Baca & bersihkan (input panen),
//       d. Grade & seleksi.
// ============================================================
object PanenView:

  val sembilanTahap: List[String] = List(
    "Membaca data panen", "Membersihkan kode komoditas", "Mengidentifikasi jenis komoditas",
    "Menentukan grade A, B, atau C", "Menghitung nilai jual", "Menyeleksi panen layak jual",
    "Menghitung total berat", "Estimasi pengiriman sesuai kapasitas truk", "Menampilkan laporan hasil panen"
  )

  // ---------------- pasang event ----------------

  def pasang(ubah: Ubah, ambil: () => AppState): Unit =
    setHtml("sembilan-tahap",
      sembilanTahap.zipWithIndex.map { case (nama, i) =>
        f"""<div class="col-md-4"><div class="hf-tahap"><div class="no">${i + 1}%02d</div><div class="nama">$nama</div></div></div>"""
      }.mkString)
    setHtml("input-lahan", opsi(daftarLahan.map(l => (l, l))))
    setHtml("daftar-kode", daftarKode.map { case (k, n) => s"""<option value="$k">$n</option>""" }.mkString)
    setHtml("select-filter", opsi(("Semua", "Semua komoditas") :: daftarKomoditas.map(k => (k, k)) ++ List(("Lainnya", "Lainnya"))))
    setHtml("select-skema", opsi(skemaHarga.map(s => (s._1, s"Harga: ${s._1}"))))
    isi("input-tanggal", new js.Date().toISOString().take(10))

    // c. Input panen
    el[html.Form]("form-panen").onsubmit = e =>
      e.preventDefault()
      buatPanen(nilai("input-tanggal"), nilai("input-lahan"), nilai("input-kode"), nilai("input-berat"), ambil().panen) match
        case Right(p) =>
          ubah(AppState.tambahPanen(_, p))
          kosongkan("input-kode", "input-berat")
          setHtml("pesan-panen", alert(Right(
            s"\"${p.kode}\" dibersihkan menjadi ${kodeBersih(p.kode)} (${identifikasiKomoditas(p.kode)}), ${p.beratKg} kg ditambahkan"
          )))
        case Left(galat) => setHtml("pesan-panen", alert(Left(galat)))

    el[html.Anchor]("btn-muat-contoh").onclick = e =>
      e.preventDefault()
      setHtml("pesan-panen", "")
      ubah(AppState.gantiData(_, dataContoh, pesananContoh))

    padaAksi("hapus-panen")(b => angkaAttr(b, "data-id").foreach(id => ubah(AppState.hapusPanen(_, id))))

    // d. Grade & seleksi
    el[html.Select]("select-filter").onchange = _ => ubah(AppState.gantiFilter(_, nilai("select-filter")))
    el[html.Select]("select-skema").onchange  = _ => ubah(AppState.gantiSkema(_, nilai("select-skema")))
    el[html.Anchor]("btn-reset-filter").onclick = e =>
      e.preventDefault()
      ubah(s => AppState.gantiSkema(AppState.gantiFilter(s, "Semua"), "Normal"))

  // ---------------- render ----------------

  def render(s: AppState, h: HasilProses): Unit =
    setHtml("tabel-panen", tabelPanen(s.panen))
    setHtml("jumlah-panen", s"${s.panen.length} catatan")

    val tampilGrading = saringKomoditas(h.laporanPanen, s.filterKomoditas)
    isi("select-filter", s.filterKomoditas)
    isi("select-skema", s.skemaHarga)
    setHtml("jumlah-grading", s"Menampilkan ${tampilGrading.length} dari ${h.laporanPanen.length} catatan")
    setHtml("tabel-grading", tabelGrading(tampilGrading))
    setHtml("ringkasan-seleksi", ringkasanSeleksi(tampilGrading, stokLayak(tampilGrading)))

  def tabelPanen(panen: List[Panen]): String =
    tabel(
      List("Tanggal panen", "Lahan", "Kode komoditas", "Jenis komoditas", "Berat panen", ""),
      panen.map { p =>
        List(
          formatTanggal(p.tanggal),
          esc(p.lahan),
          s"""&quot;${esc(p.kode)}&quot; &rarr; ${esc(kodeBersih(p.kode))}""",
          esc(identifikasiKomoditas(p.kode)),
          formatKg(p.beratKg),
          tombol("Hapus", "hapus-panen", "id" -> p.id.toString)
        )
      },
      "Belum ada catatan panen. Isi form di atas atau klik MUAT CONTOH."
    )

  private def pillLayak(l: LaporanPanen): String =
    if layakJual(l) then """<span class="hf-pill">Ya</span>"""
    else """<span class="hf-pill tidak">Tidak</span>"""

  def tabelGrading(data: List[LaporanPanen]): String =
    tabel(
      List("Kode batch", "Tanggal panen", "Lahan", "Komoditas", "Berat panen", "Grade", "Harga/kg", "Nilai jual", "Layak jual"),
      data.map { l =>
        List(
          esc(l.kodeBatch), formatTanggal(l.tanggal), esc(l.lahan), esc(l.komoditas),
          formatKg(l.beratKg), s"<strong>${l.grade}</strong>", formatRupiah(l.hargaJualPerKg),
          s"<strong>${formatRupiah(l.nilaiJual)}</strong>", pillLayak(l)
        )
      },
      "Tidak ada catatan untuk ditampilkan."
    )

  def ringkasanSeleksi(data: List[LaporanPanen], layak: List[LaporanPanen]): String =
    val baris = data.map { l =>
      val status = if layakJual(l) then "Layak jual" else "Tidak layak jual"
      s"""${esc(l.lahan)} &middot; ${esc(l.komoditas)} (Grade ${l.grade}): ${formatKg(l.beratKg)} &times; ${formatRupiah(l.hargaJualPerKg)} = ${formatRupiah(l.nilaiJual)} &bull; $status"""
    }
    val total =
      s"Total layak jual: ${formatKg(layak.map(_.beratKg).sum)} &bull; Total nilai jual: ${formatRupiah(layak.map(_.nilaiJual).sum)}"
    (s"""<div class="fw-semibold mb-1">Ringkasan seleksi</div>""" :: (baris :+ total).map(t => s"""<div class="hf-muted">$t</div>"""))
      .mkString
