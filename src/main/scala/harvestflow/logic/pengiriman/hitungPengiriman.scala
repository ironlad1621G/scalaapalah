package harvestflow.logic.pengiriman

/** Rekursi: berapa kali truk berangkat sampai muatan habis. */
def hitungPengiriman(sisaKg: Int, kapasitasTruk: Int): Int =
  if sisaKg <= 0 || kapasitasTruk <= 0 then 0
  else 1 + hitungPengiriman(sisaKg - kapasitasTruk, kapasitasTruk)
