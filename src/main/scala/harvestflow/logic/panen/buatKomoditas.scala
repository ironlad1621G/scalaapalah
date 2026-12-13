package harvestflow.logic.panen

import harvestflow.model.Komoditas

/**
 * Pure function: memvalidasi form "tambah jenis komoditas" lalu membentuk Komoditas baru.
 * Kode dibersihkan dengan logika yang sama seperti input kode panen (kodeBersih):
 * " pdi " -> "PDI". Left = pesan galat untuk UI, Right = komoditas yang valid.
 */
def buatKomoditas(kode: String, nama: String, daftarLama: List[Komoditas]): Either[String, Komoditas] =
  for
    k <- Option(kodeBersih(kode)).filter(x => x.length == 3 && x.forall(_.isLetter))
           .toRight("Kode komoditas harus 3 huruf, mis. PDI, JGG, CBE")
    n <- Option(nama.trim).filter(_.nonEmpty).toRight("Nama jenis komoditas wajib diisi")
    _ <- Either.cond(!n.equalsIgnoreCase("Lainnya"), (), "Nama \"Lainnya\" dipakai sistem, gunakan nama lain")
    _ <- Either.cond(!daftarLama.exists(_.kode == k), (), s"Kode $k sudah tercatat")
    _ <- Either.cond(!daftarLama.exists(_.nama.equalsIgnoreCase(n)), (), s"Jenis komoditas \"$n\" sudah tercatat")
  yield Komoditas(k, n)
