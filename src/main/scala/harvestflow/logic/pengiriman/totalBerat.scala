package harvestflow.logic.pengiriman

import harvestflow.model.LaporanPanen

/** Rekursi: total berat dari daftar batch. */
def totalBerat(data: List[LaporanPanen]): Int =
  data match
    case Nil          => 0                                // base case
    case head :: tail => head.beratKg + totalBerat(tail)  // recursive case
