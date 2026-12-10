package harvestflow.ui

import org.scalajs.dom
import org.scalajs.dom.{document, html}
import harvestflow.model.AppState

// ============================================================
// DOM helper (lapisan I/O) + komponen HTML kecil yang dipakai
// bersama oleh semua view.
// ============================================================
object Dom:

  /** Fungsi yang dipakai view untuk mengubah state aplikasi. */
  type Ubah = (AppState => AppState) => Unit

  // ---------- baca/tulis elemen ----------

  def el[T <: dom.Element](id: String): T =
    document.getElementById(id).asInstanceOf[T]

  def setHtml(id: String, isi: String): Unit =
    el[dom.Element](id).innerHTML = isi

  def nilai(id: String): String =
    el[dom.Element](id) match
      case i: html.Input  => i.value
      case s: html.Select => s.value
      case _              => ""

  def isi(id: String, v: String): Unit =
    el[dom.Element](id) match
      case i: html.Input  => i.value = v
      case s: html.Select => s.value = v
      case _              => ()

  def kosongkan(ids: String*): Unit = ids.foreach(isi(_, ""))

  def tampil(id: String, ya: Boolean): Unit =
    el[dom.Element](id).classList.toggle("d-none", !ya)

  /** Memasang aksi untuk tombol bertanda data-aksi="nama" (event delegation). */
  def padaAksi(nama: String)(f: html.Element => Unit): Unit =
    document.addEventListener("click", (e: dom.MouseEvent) =>
      e.target match
        case t: html.Element =>
          Option(t.closest(s"[data-aksi='$nama']")).collect { case b: html.Element => b }.foreach(f)
        case _ => ()
    )

  def angkaAttr(b: html.Element, attr: String): Option[Int] =
    Option(b.getAttribute(attr)).flatMap(_.toIntOption)

  // ---------- komponen HTML (murni) ----------

  /** Mencegah teks input pengguna dibaca sebagai HTML. */
  def esc(s: String): String =
    s.flatMap {
      case '<'  => "&lt;"
      case '>'  => "&gt;"
      case '&'  => "&amp;"
      case '"'  => "&quot;"
      case '\'' => "&#39;"
      case c    => c.toString
    }

  def opsi(nilaiDanLabel: List[(String, String)]): String =
    nilaiDanLabel.map { case (v, l) => s"""<option value="${esc(v)}">${esc(l)}</option>""" }.mkString

  def tabel(kepala: List[String], baris: List[List[String]], kosong: String): String =
    if baris.isEmpty then s"""<p class="hf-muted fst-italic small mb-0">$kosong</p>"""
    else
      val th = kepala.map(h => s"<th>$h</th>").mkString
      val tb = baris.map(r => r.map(c => s"<td>$c</td>").mkString("<tr>", "", "</tr>")).mkString
      s"""<div class="hf-table-wrap table-responsive"><table class="table hf-table align-middle">
         |<thead><tr>$th</tr></thead><tbody>$tb</tbody></table></div>""".stripMargin

  /** Kartu angka besar seperti di wireframe (judul kecil, angka, keterangan). */
  def kartuStat(judul: String, angka: String, ket: String, kolom: String = "col-md-6"): String =
    s"""<div class="$kolom"><div class="hf-stat"><div class="judul">$judul</div>
       |<div class="angka">$angka</div><div class="ket">$ket</div></div></div>""".stripMargin

  def alert(hasil: Either[String, String]): String =
    hasil match
      case Left(galat) => s"""<div class="alert alert-danger py-1 px-2 small mb-0">${esc(galat)}</div>"""
      case Right(ok)   => s"""<div class="alert alert-secondary py-1 px-2 small mb-0">${esc(ok)}</div>"""

  def tombol(teks: String, aksi: String, data: (String, String)*): String =
    val attr = data.map { case (k, v) => s"""data-$k="${esc(v)}"""" }.mkString(" ")
    s"""<button class="btn btn-sm btn-link text-secondary p-0" data-aksi="$aksi" $attr>$teks</button>"""
