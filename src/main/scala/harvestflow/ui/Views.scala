package harvestflow.ui

import harvestflow.model.*
import harvestflow.logic.{AppState, PanenLogic}
import harvestflow.logic.EstimasiLogic.{formatRupiah, kelompokkanRibuan}

// ============================================================
// VIEWS
// Mengubah data menjadi teks HTML. Tidak menyentuh DOM,
// jadi tetap fungsi murni (String masuk, String keluar).
// ============================================================
object Views:

  /** Mencegah teks input pengguna dibaca sebagai HTML. */
  def esc(s: String): String =
    s.flatMap {
      case '<' => "&lt;"
      case '>' => "&gt;"
      case '&' => "&amp;"
      case '"' => "&quot;"
      case '\'' => "&#39;"
      case c   => c.toString
    }

  private def kg(n: Int): String = s"${kelompokkanRibuan(n)} kg"

  private def badgeGrade(g: String): String =
    val warna = g match
      case "A" => "success"
      case "B" => "primary"
      case _   => "secondary"
    s"""<span class="badge text-bg-$warna">Grade $g</span>"""

  private def tabel(kepala: List[String], baris: List[List[String]], kosong: String): String =
    if baris.isEmpty then s"""<p class="text-muted fst-italic mb-0">$kosong</p>"""
    else
      val th = kepala.map(h => s"<th>$h</th>").mkString
      val tb = baris.map(r => r.map(c => s"<td>$c</td>").mkString("<tr>", "", "</tr>")).mkString
      s"""<div class="table-responsive"><table class="table table-sm table-hover align-middle mb-0">
         |<thead class="table-light"><tr>$th</tr></thead><tbody>$tb</tbody></table></div>""".stripMargin

  // ---------------- Modul Panen ----------------

  def tabelPanen(panen: List[Panen]): String =
    tabel(
      List("Kode input", "Kode bersih", "Komoditas", "Berat", ""),
      panen.map { p =>
        val bersih = PanenLogic.bersihkanKode(p.kode)
        List(
          s"<code>[${esc(p.kode)}]</code>",
          esc(bersih),
          esc(PanenLogic.identifikasiKomoditas(p.kode)),
          kg(p.beratKg),
          s"""<button class="btn btn-sm btn-outline-secondary me-1" data-aksi="lihat-kode" data-kode="${esc(bersih)}">Lihat proses</button>""" +
            s"""<button class="btn btn-sm btn-outline-danger" data-aksi="hapus-panen" data-kode="${esc(bersih)}">Hapus</button>"""
        )
      },
      "Belum ada catatan panen."
    )

  def prosesKomposisi(kode: Option[String]): String =
    kode match
      case None => """<p class="text-muted mb-0">Klik "Lihat proses" pada salah satu catatan.</p>"""
      case Some(k) =>
        PanenLogic.langkahIdentifikasi(k)
          .map { case (langkah, hasil) => s"""<li class="list-group-item d-flex justify-content-between"><span>$langkah</span><code>${esc(hasil)}</code></li>""" }
          .mkString("""<ul class="list-group list-group-flush">""", "", "</ul>")

  // ---------------- Modul Grading ----------------

  def tabelGrading(batch: List[Batch]): String =
    tabel(
      List("Kode batch", "Komoditas", "Tahun", "No.", "Berat", "Grade", "Harga/kg", "Nilai jual", "Status"),
      batch.map { b =>
        val layak = b.komoditas != "Lainnya" && b.grade != "C"
        List(
          esc(b.kodeBersih), esc(b.komoditas), b.tahun.toString, b.nomor.toString, kg(b.beratKg),
          badgeGrade(b.grade), formatRupiah(b.hargaPerKg), formatRupiah(b.nilaiJual),
          if layak then """<span class="text-success">Layak jual</span>"""
          else """<span class="text-danger">Tidak layak</span>"""
        )
      },
      "Belum ada batch."
    )

  def ringkasanGrade(jumlah: Map[String, Int]): String =
    List("A", "B", "C")
      .map(g => s"""<div class="col"><div class="border rounded p-2 text-center">${badgeGrade(g)}<div class="fs-4">${jumlah.getOrElse(g, 0)}</div><small class="text-muted">batch</small></div></div>""")
      .mkString("""<div class="row g-2">""", "", "</div>")

  // ---------------- Modul Stok & Pesanan ----------------

  def tabelStokKomoditas(stok: Map[String, Int]): String =
    tabel(
      List("Komoditas", "Total stok"),
      stok.toList.sortBy(_._1).map { case (k, n) => List(esc(k), kg(n)) },
      "Stok kosong."
    )

  def tabelBatchStok(stok: List[Batch]): String =
    tabel(
      List("Urutan FIFO", "Kode batch", "Komoditas", "Grade", "Sisa"),
      stok.zipWithIndex.map { case (b, i) =>
        List((i + 1).toString, esc(b.kodeBersih), esc(b.komoditas), badgeGrade(b.grade), kg(b.beratKg))
      },
      "Stok habis."
    )

  def tabelPesanan(hasil: List[HasilPesanan]): String =
    tabel(
      List("#", "Pembeli", "Komoditas", "Dipesan", "Dialokasikan dari batch", "Terpenuhi", "Status", ""),
      hasil.map { h =>
        val p = h.pesanan
        val rincian =
          if h.alokasi.isEmpty then "-"
          else h.alokasi.map(a => s"${esc(a.kodeBatch)} (${kg(a.jumlahKg)})").mkString("<br>")
        val status =
          if h.kekuranganKg == 0 then """<span class="badge text-bg-success">Terpenuhi</span>"""
          else s"""<span class="badge text-bg-warning">Kurang ${kg(h.kekuranganKg)}</span>"""
        List(
          p.id.toString, esc(p.pembeli), esc(p.komoditas), kg(p.jumlahKg), rincian, kg(h.terpenuhiKg), status,
          s"""<button class="btn btn-sm btn-outline-danger" data-aksi="hapus-pesanan" data-id="${p.id}">Hapus</button>"""
        )
      },
      "Belum ada pesanan."
    )

  // ---------------- Modul Estimasi ----------------

  def tabelEstimasi(laporan: List[LaporanPesanan]): String =
    tabel(
      List("#", "Pembeli", "Muatan", "Kapasitas truk", "Sisa muatan tiap keberangkatan", "Trip", "Biaya angkut"),
      laporan.map { l =>
        val k = l.pengiriman
        List(
          l.hasil.pesanan.id.toString, esc(l.hasil.pesanan.pembeli), kg(k.totalKg), kg(k.kapasitasTruk),
          if k.jejakSisa.isEmpty then "-" else k.jejakSisa.map(kelompokkanRibuan(_)).mkString(" &rarr; "),
          s"${k.jumlahTrip}x", formatRupiah(k.totalBiaya)
        )
      },
      "Belum ada pesanan untuk diestimasi."
    )

  // ---------------- Modul Laporan ----------------

  def kartuRingkasan(r: Ringkasan): String =
    val kartu = List(
      ("Total panen", kg(r.totalPanenKg), "secondary"),
      ("Stok layak jual", kg(r.totalLayakKg), "primary"),
      ("Terjual", kg(r.totalTerjualKg), "info"),
      ("Nilai penjualan", formatRupiah(r.totalNilaiJual), "success"),
      ("Biaya angkut", s"${formatRupiah(r.totalBiayaAngkut)} (${r.totalTrip} trip)", "warning"),
      ("Keuntungan", formatRupiah(r.totalKeuntungan), if r.totalKeuntungan >= 0 then "success" else "danger")
    )
    kartu
      .map { case (judul, isi, warna) =>
        s"""<div class="col-6 col-lg-4"><div class="card border-$warna h-100"><div class="card-body py-2">
           |<div class="small text-muted">$judul</div><div class="fs-5 fw-semibold">$isi</div></div></div></div>""".stripMargin
      }
      .mkString("""<div class="row g-2">""", "", "</div>")

  def tabelLaporan(laporan: List[LaporanPesanan]): String =
    tabel(
      List("#", "Pembeli", "Komoditas", "Terjual", "Nilai jual", "Biaya angkut", "Keuntungan"),
      laporan.map { l =>
        List(
          l.hasil.pesanan.id.toString, esc(l.hasil.pesanan.pembeli), esc(l.hasil.pesanan.komoditas),
          kg(l.hasil.terpenuhiKg), formatRupiah(l.nilaiJual), formatRupiah(l.pengiriman.totalBiaya),
          s"<strong>${formatRupiah(l.keuntungan)}</strong>"
        )
      },
      "Belum ada pesanan."
    )

  def infoPengaturan(s: AppState): String =
    s"Skema harga: <strong>${esc(s.skemaHarga)}</strong> &middot; Kapasitas truk: <strong>${kg(s.kapasitasTruk)}</strong> &middot; Biaya per trip: <strong>${formatRupiah(s.biayaPerTrip)}</strong>"
