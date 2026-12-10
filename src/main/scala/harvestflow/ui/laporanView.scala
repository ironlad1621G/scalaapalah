package harvestflow.ui

import harvestflow.model.*
import harvestflow.logic.grading.layakJual
import harvestflow.logic.format.*
import Dom.*

// ============================================================
// VIEW: f. Laporan hasil akhir.
// ============================================================
object LaporanView:

  def render(s: AppState, h: HasilProses): Unit =
    setHtml("isi-laporan", isiLaporan(h, s.skemaHarga))

  private def rentangTanggal(data: List[LaporanPanen]): String =
    data.map(_.tanggal).sorted match
      case Nil => "-"
      case xs  =>
        val awal  = formatTanggal(xs.head)
        val akhir = formatTanggal(xs.last)
        if awal == akhir then awal else s"$awal &ndash; $akhir"

  def isiLaporan(h: HasilProses, skema: String): String =
    val r = h.ringkasan
    val p = r.pengirimanLayak
    val perhitungan =
      if p.kapasitasTruk > 0 && r.totalLayakKg > 0 then
        s"Perhitungan: ${kelompokkanRibuan(r.totalLayakKg)} &divide; ${kelompokkanRibuan(p.kapasitasTruk)} = " +
          s"${formatDesimal(r.totalLayakKg.toDouble / p.kapasitasTruk)}, dibulatkan ke atas."
      else ""
    val kode = h.laporanPanen.map(l => s"${l.kodeKomoditas} = ${l.komoditas}").distinct.mkString(", ")

    val kepala =
      s"""<div class="d-flex gap-3 align-items-start mb-3">
         |  <span class="hf-h-circle">H</span>
         |  <div><div class="fw-semibold">Laporan hasil panen</div>
         |  <div class="hf-muted hf-xs">Estimasi: ${p.jumlahTrip} pengiriman &bull; Kapasitas truk: ${formatKg(p.kapasitasTruk)}. $perhitungan</div></div>
         |</div>
         |<div class="hf-box mb-3">Input: ${r.jumlahCatatan} catatan &bull; ${formatKg(r.totalPanenKg)} &bull; ${esc(kode)} &bull; ${rentangTanggal(h.laporanPanen)} &bull; Skema harga ${esc(skema)}</div>""".stripMargin

    val kartu =
      s"""<div class="row g-3 mb-3">""" +
        kartuStat("Catatan layak jual", s"${r.jumlahLayak} dari ${r.jumlahCatatan}", "Seleksi grade A/B", "col-md-4") +
        kartuStat("Berat layak jual", formatKg(r.totalLayakKg), h.stokLayak.map(l => formatKg(l.beratKg)).mkString(" + "), "col-md-4") +
        kartuStat("Nilai jual terpilih", formatRupiah(r.nilaiLayak), h.stokLayak.map(l => formatRupiah(l.nilaiJual)).mkString(" + "), "col-md-4") +
        "</div>"

    val rincian =
      h.laporanPanen.map { l =>
        val status = if layakJual(l) then "Layak jual" else "Tidak dipilih"
        s"""<div class="hf-rincian"><strong class="me-2">${l.grade}</strong>${esc(l.kodeBatch)} &middot; ${esc(l.komoditas)} &bull; ${formatKg(l.beratKg)} &times; ${formatRupiah(l.hargaJualPerKg)}/kg = ${formatRupiah(l.nilaiJual)} &bull; $status</div>"""
      }.mkString("""<hr><div class="fw-semibold mb-2">Rincian grade, nilai jual &amp; kelayakan</div>""", "", "")

    val pesanan =
      """<hr><div class="fw-semibold mb-2">Pesanan, pengiriman &amp; keuntungan</div>""" +
        tabel(
          List("#", "Pembeli", "Komoditas", "Terjual", "Nilai jual", "Trip", "Biaya angkut", "Keuntungan"),
          h.laporanPesanan.map { l =>
            List(
              l.hasil.pesanan.id.toString, esc(l.hasil.pesanan.pembeli), esc(l.hasil.pesanan.komoditas),
              formatKg(l.hasil.terpenuhiKg), formatRupiah(l.nilaiJual), s"${l.pengiriman.jumlahTrip}x",
              formatRupiah(l.pengiriman.totalBiaya), s"<strong>${formatRupiah(l.keuntungan)}</strong>"
            )
          },
          "Belum ada pesanan."
        ) +
        s"""<div class="hf-box mt-2">Total terjual ${formatKg(r.totalTerjualKg)} &bull; Nilai penjualan ${formatRupiah(r.totalNilaiPesanan)} &bull; Biaya angkut ${formatRupiah(r.totalBiayaAngkut)} &bull; <strong>Keuntungan ${formatRupiah(r.totalKeuntungan)}</strong> &bull; Sisa stok ${formatKg(h.sisaStok.map(_.beratKg).sum)}</div>"""

    kepala + kartu + rincian + pesanan
