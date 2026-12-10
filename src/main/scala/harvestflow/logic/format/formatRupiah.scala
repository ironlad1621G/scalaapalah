package harvestflow.logic.format

import harvestflow.logic.panen.parseTanggal

/** Rekursi: memberi titik pemisah ribuan. 1234567 -> "1.234.567" */
def kelompokkanRibuan(n: Long): String =
  if n < 0 then "-" + kelompokkanRibuan(-n)
  else if n < 1000 then n.toString
  else kelompokkanRibuan(n / 1000) + "." + f"${n % 1000}%03d"

/** 7150000.0 -> "Rp7.150.000" */
val formatRupiah: Double => String =
  nilai => "Rp" + kelompokkanRibuan(math.round(nilai))

/** 1200 -> "1.200 kg" */
val formatKg: Int => String =
  n => s"${kelompokkanRibuan(n)} kg"

/** 1.35 -> "1,35" */
val formatDesimal: Double => String =
  x => f"$x%.2f".replace('.', ',')

private val namaBulan =
  Vector("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")

/** "2026-06-10" -> "10 Jun 2026" */
def formatTanggal(iso: String): String =
  parseTanggal(iso).map { case (t, b, h) => s"$h ${namaBulan(b - 1)} $t" }.getOrElse(iso)
