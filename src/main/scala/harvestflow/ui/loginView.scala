package harvestflow.ui

import org.scalajs.dom.html
import harvestflow.model.AppState
import harvestflow.logic.auth.masuk
import harvestflow.storage.daftarAkun
import Dom.*

// ============================================================
// VIEW: a. Login + info pengguna di header.
// ============================================================
object LoginView:

  def pasang(ubah: Ubah): Unit =
    el[html.Form]("form-login").onsubmit = e =>
      e.preventDefault()
      masuk(nilai("input-username"), nilai("input-password"), daftarAkun) match
        case Right(akun) =>
          kosongkan("input-username", "input-password")
          setHtml("pesan-login", "")
          ubah(AppState.login(_, akun))
        case Left(galat) => setHtml("pesan-login", alert(Left(galat)))

    el[html.Button]("btn-lihat-password").onclick = _ =>
      val i = el[html.Input]("input-password")
      i.`type` = if i.`type` == "password" then "text" else "password"

    padaAksi("keluar")(_ => ubah(AppState.keluar))

  def render(s: AppState): Unit =
    val sudahMasuk = s.pengguna.isDefined
    tampil("layar-login", !sudahMasuk)
    tampil("layar-app", sudahMasuk)
    setHtml("info-pengguna", s.pengguna.fold("")(a => s"""${esc(a.nama)} &middot; ${tombol("Keluar", "keluar")}"""))
