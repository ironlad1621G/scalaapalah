package harvestflow.logic.stok

import harvestflow.model.Pesanan
import harvestflow.logic.panen.daftarKomoditas

/** Pure function: memvalidasi form pesanan lalu membentuk Pesanan baru. */
def validasiPesanan(pembeli: String, komoditas: String, jumlahTeks: String, pesananLama: List[Pesanan]): Either[String, Pesanan] =
  for
    nama   <- Option(pembeli.trim).filter(_.nonEmpty).toRight("Nama pembeli wajib diisi")
    kom    <- Option(komoditas).filter(daftarKomoditas.contains).toRight("Pilih komoditas")
    jumlah <- jumlahTeks.trim.toIntOption.filter(_ > 0).toRight("Jumlah harus angka lebih dari 0")
  yield
    val idBaru = pesananLama.map(_.id).maxOption.getOrElse(0) + 1
    Pesanan(idBaru, nama, kom, jumlah)
