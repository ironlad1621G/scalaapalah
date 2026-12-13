package harvestflow.ui

import org.scalajs.dom.html
import harvestflow.model.*
import harvestflow.logic.stok.{stokPerKomoditas, validasiPesanan}
import harvestflow.logic.pengiriman.{bacaBiaya, bacaKapasitas}
import harvestflow.logic.format.{formatKg, formatRupiah, formatTanggal, kelompokkanRibuan}
import Dom.*

// ============================================================
// VIEW: e. Berat & pengiriman, plus pesanan & alokasi stok (FIFO).
// ============================================================
object StokView:

  def pasang(ubah: Ubah, ambil: () => AppState): Unit =
    el[html.Form]("form-estimasi").onsubmit = e =>
      e.preventDefault()
      ubah(AppState.aturPengiriman(_, bacaKapasitas(nilai("input-kapasitas")), bacaBiaya(nilai("input-biaya"))))

    el[html.Form]("form-pesanan").onsubmit = e =>
      e.preventDefault()
      validasiPesanan(nilai("input-pembeli"), nilai("input-komoditas"), nilai("input-jumlah"), ambil().pesanan, ambil().komoditas) match
        case Right(p) =>
          ubah(AppState.tambahPesanan(_, p))
          kosongkan("input-pembeli", "input-jumlah")
          setHtml("pesan-pesanan", alert(Right("Pesanan dibuat dan stok dialokasikan (FIFO)")))
        case Left(galat) => setHtml("pesan-pesanan", alert(Left(galat)))

    padaAksi("hapus-pesanan")(b => angkaAttr(b, "data-id").foreach(id => ubah(AppState.hapusPesanan(_, id))))

  def render(s: AppState, h: HasilProses): Unit =
    // dropdown komoditas pesanan mengikuti daftar komoditas yang tercatat; pilihan saat ini dipertahankan
    val dipilih = nilai("input-komoditas")
    setHtml("input-komoditas", opsi(s.komoditas.map(k => (k.nama, k.nama))))
    if dipilih.nonEmpty then isi("input-komoditas", dipilih)
    el[html.Input]("input-kapasitas").placeholder = s"Kapasitas: ${s.kapasitasTruk} kg"
    el[html.Input]("input-biaya").placeholder = s"Biaya/trip: ${s.biayaPerTrip.toLong}"
    setHtml("ringkas-perhitungan", ringkasPerhitungan(h.stokLayak))
    setHtml("ringkas-perhitungan-sub", s"${h.ringkasan.jumlahLayak} catatan layak jual dari ${h.ringkasan.jumlahCatatan} catatan")
    setHtml("kartu-estimasi", kartuEstimasi(h.stokLayak, h.ringkasan))
    setHtml("stok-komoditas", stokKomoditas(stokPerKomoditas(h.stokLayak)))
    setHtml("tabel-pesanan", tabelPesanan(h.laporanPesanan))
    setHtml("tabel-sisa", tabelSisa(h.sisaStok))

  /** Teks ringkas di kotak abu-abu, mis. "Padi, Jagung • Kode PDI/JGG • Grade A/B • Jun 2026". */
  def ringkasPerhitungan(layak: List[LaporanPanen]): String =
    if layak.isEmpty then "Belum ada catatan layak jual"
    else
      val komoditas = layak.map(_.komoditas).distinct.mkString(", ")
      val kode      = layak.map(_.kodeKomoditas).distinct.mkString("/")
      val grade     = layak.map(_.grade).distinct.sorted.mkString("/")
      val bulan     = layak.map(l => formatTanggal(l.tanggal).split(" ").drop(1).mkString(" ")).distinct.mkString(", ")
      esc(s"$komoditas • Kode $kode • Grade $grade • $bulan")

  def kartuEstimasi(layak: List[LaporanPanen], r: Ringkasan): String =
    val p = r.pengirimanLayak
    val rincianBerat =
      if layak.isEmpty then "-"
      else s"${layak.length} catatan grade A/B &bull; " + layak.map(l => formatKg(l.beratKg)).mkString(" + ")
    val muatan = if p.muatanPerTrip.isEmpty then "-" else p.muatanPerTrip.map(kelompokkanRibuan(_)).mkString(" + ") + " kg"
    kartuStat("Total berat layak jual", formatKg(r.totalLayakKg), rincianBerat) +
      kartuStat(
        "Estimasi pengiriman", s"${p.jumlahTrip} trip",
        s"Kapasitas truk ${formatKg(p.kapasitasTruk)} &bull; muatan $muatan &bull; biaya ${formatRupiah(p.totalBiaya)}"
      )

  def stokKomoditas(stok: Map[String, Int]): String =
    if stok.isEmpty then """<span class="hf-muted hf-xs">Stok layak jual kosong.</span>"""
    else
      stok.toList.sortBy(_._1)
        .map { case (k, n) => s"""<span class="hf-pill me-1">${esc(k)}: ${formatKg(n)}</span>""" }
        .mkString("""<span class="hf-xs fw-semibold me-2">Stok tersedia:</span>""", "", "")

  def tabelPesanan(laporan: List[LaporanPesanan]): String =
    tabel(
      List("#", "Pembeli", "Komoditas", "Dipesan", "Diambil dari batch (FIFO)", "Terpenuhi", "Trip", "Status", ""),
      laporan.map { l =>
        val h = l.hasil
        val p = h.pesanan
        val rincian =
          if h.alokasi.isEmpty then "-"
          else h.alokasi.map(a => s"${esc(a.kodeBatch)} (${formatKg(a.jumlahKg)})").mkString("<br>")
        val status =
          if h.kekuranganKg == 0 then """<span class="hf-pill">Terpenuhi</span>"""
          else s"""<span class="hf-pill tidak">Kurang ${formatKg(h.kekuranganKg)}</span>"""
        List(
          p.id.toString, esc(p.pembeli), esc(p.komoditas), formatKg(p.jumlahKg), rincian,
          formatKg(h.terpenuhiKg), s"${l.pengiriman.jumlahTrip}x", status,
          tombol("Hapus", "hapus-pesanan", "id" -> p.id.toString)
        )
      },
      "Belum ada pesanan."
    )

  def tabelSisa(sisa: List[LaporanPanen]): String =
    tabel(
      List("Urutan FIFO", "Kode batch", "Tanggal panen", "Komoditas", "Grade", "Sisa"),
      sisa.zipWithIndex.map { case (l, i) =>
        List((i + 1).toString, esc(l.kodeBatch), formatTanggal(l.tanggal), esc(l.komoditas), l.grade, formatKg(l.beratKg))
      },
      "Stok habis."
    )
