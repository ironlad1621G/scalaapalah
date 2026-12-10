package harvestflow.ui

import org.scalajs.dom
import org.scalajs.dom.{document, html}
import harvestflow.logic.*

// ============================================================
// MAIN (lapisan antarmuka / I/O)
// Satu-satunya bagian yang tidak murni: membaca form, menyimpan
// state terbaru, dan menulis HTML ke halaman. Semua perhitungan
// diserahkan ke paket logic.
// ============================================================
object Main:

  private var state: AppState            = AppState.awal
  private var kodeDipilih: Option[String] = None

  def main(args: Array[String]): Unit =
    isiPilihan()
    pasangEvent()
    render()

  // ---------- helper DOM ----------

  private def el[T <: dom.Element](id: String): T =
    document.getElementById(id).asInstanceOf[T]

  private def setHtml(id: String, isi: String): Unit =
    el[dom.Element](id).innerHTML = isi

  private def nilai(id: String): String =
    el[dom.Element](id) match
      case i: html.Input  => i.value
      case s: html.Select => s.value
      case _              => ""

  private def kosongkan(ids: String*): Unit =
    ids.foreach(id => el[html.Input](id).value = "")

  private def tampilkanPesan(id: String, hasil: Either[String, String]): Unit =
    val (kelas, teks) = hasil match
      case Left(galat) => ("alert alert-danger py-1 px-2 mb-0", galat)
      case Right(ok)   => ("alert alert-success py-1 px-2 mb-0", ok)
    setHtml(id, s"""<div class="$kelas">${Views.esc(teks)}</div>""")

  // ---------- setup ----------

  private def isiPilihan(): Unit =
    setHtml("select-skema",
      GradingLogic.skemaHarga.map(_._1).map(n => s"""<option value="$n">$n</option>""").mkString)
    setHtml("input-komoditas",
      PanenLogic.daftarKomoditas.map(k => s"""<option value="$k">$k</option>""").mkString)

  private def ubahState(f: AppState => AppState): Unit =
    state = f(state)
    render()

  private def pasangEvent(): Unit =
    // Modul Panen: tambah catatan
    el[html.Form]("form-panen").onsubmit = e =>
      e.preventDefault()
      PanenLogic.buatPanen(nilai("input-kode"), nilai("input-berat"), state.panen) match
        case Right(p) =>
          kodeDipilih = Some(p.kode)
          ubahState(AppState.tambahPanen(_, p))
          kosongkan("input-kode", "input-berat")
          tampilkanPesan("pesan-panen", Right(s"Panen ${p.kode} (${p.beratKg} kg) ditambahkan"))
        case Left(galat) => tampilkanPesan("pesan-panen", Left(galat))

    // Modul Grading: ganti skema harga
    el[html.Select]("select-skema").onchange = _ =>
      ubahState(AppState.gantiSkema(_, nilai("select-skema")))

    // Modul Stok & Pesanan: buat pesanan
    el[html.Form]("form-pesanan").onsubmit = e =>
      e.preventDefault()
      AppState.buatPesanan(state, nilai("input-pembeli"), nilai("input-komoditas"), nilai("input-jumlah")) match
        case Right(baru) =>
          ubahState(_ => baru)
          kosongkan("input-pembeli", "input-jumlah")
          tampilkanPesan("pesan-pesanan", Right("Pesanan ditambahkan dan stok dialokasikan (FIFO)"))
        case Left(galat) => tampilkanPesan("pesan-pesanan", Left(galat))

    // Modul Estimasi: kapasitas & biaya
    el[html.Form]("form-estimasi").onsubmit = e =>
      e.preventDefault()
      ubahState(AppState.aturPengiriman(_, nilai("input-kapasitas"), nilai("input-biaya")))

    // Tombol reset
    el[html.Button]("btn-reset").onclick = _ =>
      kodeDipilih = None
      ubahState(_ => AppState.awal)

    // Tombol di dalam tabel (event delegation lewat atribut data-aksi)
    document.addEventListener("click", (e: dom.MouseEvent) =>
      e.target match
        case t: html.Element =>
          Option(t.closest("[data-aksi]")).collect { case b: html.Element => b }.foreach { b =>
            b.getAttribute("data-aksi") match
              case "hapus-panen" =>
                val kode = b.getAttribute("data-kode")
                if kodeDipilih.contains(kode) then kodeDipilih = None
                ubahState(AppState.hapusPanen(_, kode))
              case "lihat-kode" =>
                kodeDipilih = Some(b.getAttribute("data-kode"))
                render()
              case "hapus-pesanan" =>
                b.getAttribute("data-id").toIntOption.foreach(id => ubahState(AppState.hapusPesanan(_, id)))
              case _ => ()
          }
        case _ => ()
    )

  // ---------- render ----------

  private def render(): Unit =
    val hasil = AppState.proses(state)

    // Panen
    setHtml("tabel-panen", Views.tabelPanen(state.panen))
    setHtml("proses-komposisi", Views.prosesKomposisi(kodeDipilih))
    setHtml("jumlah-panen", state.panen.length.toString)

    // Grading
    el[html.Select]("select-skema").value = state.skemaHarga
    setHtml("tabel-grading", Views.tabelGrading(hasil.batch))
    setHtml("ringkasan-grade", Views.ringkasanGrade(GradingLogic.jumlahPerGrade(hasil.batch)))

    // Stok & Pesanan
    setHtml("tabel-stok", Views.tabelStokKomoditas(StokLogic.stokPerKomoditas(hasil.stokLayak)))
    setHtml("tabel-pesanan", Views.tabelPesanan(hasil.hasilPesanan))
    setHtml("tabel-sisa", Views.tabelBatchStok(hasil.sisaStok))

    // Estimasi
    el[html.Input]("input-kapasitas").placeholder = s"${state.kapasitasTruk}"
    el[html.Input]("input-biaya").placeholder = s"${state.biayaPerTrip.toLong}"
    setHtml("tabel-estimasi", Views.tabelEstimasi(hasil.laporan))

    // Laporan
    setHtml("info-pengaturan", Views.infoPengaturan(state))
    setHtml("ringkasan", Views.kartuRingkasan(hasil.ringkasan))
    setHtml("tabel-laporan", Views.tabelLaporan(hasil.laporan))
