package harvestflow.ui

import scala.scalajs.js
import org.scalajs.dom.html
import harvestflow.model.*
import harvestflow.logic.panen.*
import harvestflow.logic.grading.{layakJual, saringKomoditas, skemaHarga}
import harvestflow.logic.stok.stokLayak
import harvestflow.logic.format.{formatKg, formatRupiah, formatTanggal}
import harvestflow.storage.daftarLahan
import Dom.*

// ============================================================
// VIEW: b. Halaman awal, c. Baca & bersihkan (input panen),
//       d. Grade & seleksi.
// ============================================================
object PanenView:
  

  def pasang(ubah: Ubah, ambil: () => AppState): Unit =
    setHtml("input-lahan", opsi(daftarLahan.map(l => (l, l))))
    setHtml("select-skema", opsi(skemaHarga.map(s => (s._1, s"Harga: ${s._1}"))))
    isi("input-tanggal", new js.Date().toISOString().take(10))

    // c. Input panen
    el[html.Form]("form-panen").onsubmit = e =>
      e.preventDefault()
      buatPanen(nilai("input-tanggal"), nilai("input-lahan"), nilai("input-kode"), nilai("input-berat"), ambil().panen, ambil().komoditas) match
        case Right(p) =>
          ubah(AppState.tambahPanen(_, p))
          kosongkan("input-berat")   // kode komoditas dibiarkan terpilih agar input berulang lebih cepat
          setHtml("pesan-panen", alert(Right(
            s"${identifikasiKomoditas(ambil().komoditas)(p.kode)} (${kodeBersih(p.kode)}), ${p.beratKg} kg ditambahkan"
          )))
        case Left(galat) => setHtml("pesan-panen", alert(Left(galat)))

    // Tambah jenis komoditas (kode dibersihkan dengan logika yang sama seperti input kode panen)
    el[html.Form]("form-komoditas").onsubmit = e =>
      e.preventDefault()
      val kodeMentah = nilai("input-kode-baru")
      buatKomoditas(kodeMentah, nilai("input-nama-komoditas"), ambil().komoditas) match
        case Right(k) =>
          ubah(AppState.tambahKomoditas(_, k))
          kosongkan("input-kode-baru", "input-nama-komoditas")
          isi("input-kode", k.kode)   // langsung terpilih di dropdown input panen
          setHtml("pesan-komoditas", alert(Right(
            s"\"$kodeMentah\" dibersihkan menjadi ${k.kode}, jenis komoditas ${k.nama} ditambahkan"
          )))
        case Left(galat) => setHtml("pesan-komoditas", alert(Left(galat)))

    padaAksi("hapus-panen")(b => angkaAttr(b, "data-id").foreach(id => ubah(AppState.hapusPanen(_, id))))

    // d. Grade & seleksi
    el[html.Select]("select-filter").onchange = _ => ubah(AppState.gantiFilter(_, nilai("select-filter")))
    el[html.Select]("select-skema").onchange  = _ => ubah(AppState.gantiSkema(_, nilai("select-skema")))
    el[html.Anchor]("btn-reset-filter").onclick = e =>
      e.preventDefault()
      ubah(s => AppState.gantiSkema(AppState.gantiFilter(s, "Semua"), "Normal"))

  // ---------------- render ----------------

  def render(s: AppState, h: HasilProses): Unit =
    // dropdown kode komoditas & daftar komoditas tercatat; pilihan saat ini dipertahankan
    val kodeDipilih = nilai("input-kode")
    setHtml("input-kode", opsi(("", "Pilih kode komoditas") :: s.komoditas.map(k => (k.kode, s"${k.kode} - ${k.nama}"))))
    isi("input-kode", kodeDipilih)
    setHtml("daftar-komoditas", daftarKomoditasHtml(s.komoditas))
    setHtml("jumlah-komoditas", s"${s.komoditas.length} jenis")
    setHtml("select-filter", opsi(("Semua", "Semua komoditas") :: s.komoditas.map(k => (k.nama, k.nama))))

    setHtml("tabel-panen", tabelPanen(s.panen, s.komoditas))
    setHtml("jumlah-panen", s"${s.panen.length} catatan")

    val tampilGrading = saringKomoditas(h.laporanPanen, s.filterKomoditas)
    isi("select-filter", s.filterKomoditas)
    isi("select-skema", s.skemaHarga)
    setHtml("jumlah-grading", s"Menampilkan ${tampilGrading.length} dari ${h.laporanPanen.length} catatan")
    setHtml("tabel-grading", tabelGrading(tampilGrading))
    setHtml("ringkasan-seleksi", ringkasanSeleksi(tampilGrading, stokLayak(tampilGrading)))

  /** Daftar kode komoditas tercatat, mis. [PDI] = Padi. Kotaknya bisa di-scroll lewat CSS. */
  def daftarKomoditasHtml(daftar: List[Komoditas]): String =
    if daftar.isEmpty then """<p class="hf-muted fst-italic small mb-0">Belum ada komoditas tercatat.</p>"""
    else
      daftar.map { k =>
        s"""<div class="hf-kode-item"><span class="hf-kode">${esc(k.kode)}</span><span class="hf-muted">=</span><span>${esc(k.nama)}</span></div>"""
      }.mkString

  def tabelPanen(panen: List[Panen], daftar: List[Komoditas]): String =
    val namaDari = identifikasiKomoditas(daftar)
    tabel(
      List("Tanggal panen", "Lahan", "Kode komoditas", "Jenis komoditas", "Berat panen", ""),
      panen.map { p =>
        List(
          formatTanggal(p.tanggal),
          esc(p.lahan),
          s"""&quot;${esc(p.kode)}&quot; &rarr; ${esc(kodeBersih(p.kode))}""",
          esc(namaDari(p.kode)),
          formatKg(p.beratKg),
          tombol("Hapus", "hapus-panen", "id" -> p.id.toString)
        )
      },
      "Belum ada catatan panen. Isi form di atas."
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
