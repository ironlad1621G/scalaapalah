package harvestflow.logic.auth

import harvestflow.model.Akun

/**
 * Pure function: memeriksa username & password terhadap daftar akun.
 * Right = akun yang berhasil masuk, Left = pesan galat.
 */
def masuk(username: String, password: String, daftarAkun: List[Akun]): Either[String, Akun] =
  val user = username.trim
  if user.isEmpty || password.isEmpty then Left("Username dan password wajib diisi")
  else
    daftarAkun
      .find(a => a.username == user && a.password == password)
      .toRight("Username atau password salah")
