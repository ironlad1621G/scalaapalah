package harvestflow.model

/** Estimasi pengiriman: jumlah trip truk, muatan tiap trip, dan biaya angkut. */
case class RencanaPengiriman(
    totalKg: Int,
    kapasitasTruk: Int,
    jumlahTrip: Int,
    muatanPerTrip: List[Int],
    biayaPerTrip: Double,
    totalBiaya: Double
)
