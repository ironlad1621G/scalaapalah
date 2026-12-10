package harvestflow.logic.pengiriman

import harvestflow.model.RencanaPengiriman
import harvestflow.storage.{biayaTripDefault, kapasitasDefault}

/** First-class function: biaya angkut = jumlah trip x biaya per trip. */
val hitungBiaya: (Int, Double) => Double =
  (jumlahTrip, biayaPerTrip) => jumlahTrip * biayaPerTrip

/** Kapasitas kosong/tidak valid -> default 500 kg (sesuai proposal). */
def bacaKapasitas(teks: String): Int =
  teks.trim.toIntOption.filter(_ > 0).getOrElse(kapasitasDefault)

def bacaBiaya(teks: String): Double =
  teks.trim.toDoubleOption.filter(_ >= 0).getOrElse(biayaTripDefault)

/** Pure function: menyusun rencana pengiriman lengkap dari total muatan. */
def buatRencanaPengiriman(totalKg: Int, kapasitasTruk: Int, biayaPerTrip: Double): RencanaPengiriman =
  val trip = hitungPengiriman(totalKg, kapasitasTruk)
  RencanaPengiriman(
    totalKg, kapasitasTruk, trip,
    muatanPerTrip(totalKg, kapasitasTruk),
    biayaPerTrip, hitungBiaya(trip, biayaPerTrip)
  )
