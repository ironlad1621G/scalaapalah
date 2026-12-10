package harvestflow

import org.scalajs.dom
import org.scalajs.dom.html
import harvestflow.model.{AppState, HasilProses}
import harvestflow.logic.pengiriman.prosesSemua
import harvestflow.storage.stateAwal
import harvestflow.ui.*
import harvestflow.ui.Dom.*

// ============================================================
// MAIN
// Satu-satunya tempat state disimpan. Setiap aksi pengguna:
//   state lama --(fungsi murni)--> state baru --> render ulang.
// Perhitungan ada di paket logic, tampilan di paket ui.
// ============================================================
object Main:

  private var state: AppState = stateAwal

  private def ambil(): AppState = state

  private def ubah(f: AppState => AppState): Unit =
    state = f(state)
    render()

  def main(args: Array[String]): Unit =
    LoginView.pasang(ubah)
    PanenView.pasang(ubah, ambil)
    StokView.pasang(ubah, ambil)
    pasangNavigasi()
    render()

  // ---------- wizard 5 langkah ----------

  private val namaLangkah = List("Mulai", "Baca & bersihkan", "Grade & seleksi", "Berat & pengiriman", "Laporan")

  /** Label tombol kanan bawah, sesuai wireframe. */
  private val labelLanjut: Int => String =
    langkah =>
      langkah match
        case 1 => "Mulai &rarr;"
        case 2 => "Seleksi &rarr;"
        case 3 => "Pengiriman &rarr;"
        case 4 => "Laporan &rarr;"
        case _ => "Masukan Data Baru &rarr;"

  private def stepper(aktif: Int): String =
    namaLangkah.zipWithIndex.map { case (nama, i) =>
      val n     = i + 1
      val kelas = List(Option.when(n <= aktif)("lewat"), Option.when(n == aktif)("aktif")).flatten.mkString(" ")
      s"""<div class="col"><div class="hf-step $kelas" data-aksi="ke-langkah" data-n="$n"><span class="bulat">$n</span>${esc(nama)}</div></div>"""
    }.mkString

  private def pasangNavigasi(): Unit =
    el[html.Button]("btn-kembali").onclick = _ => ubah(s => AppState.keLangkah(s, s.langkah - 1))
    el[html.Button]("btn-lanjut").onclick = _ =>
      ubah(s => if s.langkah == AppState.jumlahLangkah then AppState.dataBaru(s) else AppState.keLangkah(s, s.langkah + 1))
      dom.window.scrollTo(0, 0)
    padaAksi("ke-langkah")(b => angkaAttr(b, "data-n").foreach(n => ubah(AppState.keLangkah(_, n))))

  // ---------- render ----------

  private def render(): Unit =
    LoginView.render(state)
    if state.pengguna.isDefined then
      val h: HasilProses = prosesSemua(state)
      (1 to AppState.jumlahLangkah).foreach(n => tampil(s"langkah-$n", n == state.langkah))
      setHtml("stepper", stepper(state.langkah))
      el[html.Button]("btn-kembali").disabled = state.langkah == 1
      setHtml("btn-lanjut", labelLanjut(state.langkah))
      PanenView.render(state, h)
      StokView.render(state, h)
      LaporanView.render(state, h)
