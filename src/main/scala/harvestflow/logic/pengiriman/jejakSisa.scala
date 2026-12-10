package harvestflow.logic.pengiriman

import scala.annotation.tailrec

/** Rekursi ekor (tailrec): sisa muatan sebelum tiap keberangkatan. (1200, 500) -> List(1200, 700, 200) */
@tailrec
def jejakSisa(sisaKg: Int, kapasitasTruk: Int, jejak: List[Int] = Nil): List[Int] =
  if sisaKg <= 0 || kapasitasTruk <= 0 then jejak.reverse
  else jejakSisa(sisaKg - kapasitasTruk, kapasitasTruk, sisaKg :: jejak)

/** Muatan tiap trip. (2700, 2000) -> List(2000, 700) */
def muatanPerTrip(totalKg: Int, kapasitasTruk: Int): List[Int] =
  jejakSisa(totalKg, kapasitasTruk).map(sisa => math.min(sisa, kapasitasTruk))
