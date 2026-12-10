package harvestflow

import harvestflow.model.*
import harvestflow.storage.{daftarAkun, stateAwal}
import harvestflow.logic.auth.masuk
import harvestflow.logic.panen.*
import harvestflow.logic.grading.*
import harvestflow.logic.stok.*
import harvestflow.logic.pengiriman.*
import harvestflow.logic.format.*

// Pengujian fungsi murni. Jalankan dengan: sbt test
class LogicTest extends munit.FunSuite:

  test("masuk menerima akun benar dan menolak yang salah") {
    assert(masuk("admin", "admin123", daftarAkun).isRight)
    assert(masuk("admin", "salah", daftarAkun).isLeft)
    assert(masuk("", "", daftarAkun).isLeft)
  }

  test("identifikasiKomoditas membersihkan dan mengenali kode") {
    assertEquals(identifikasiKomoditas(" pdi "), "Padi")
    assertEquals(identifikasiKomoditasAndThen("xyz"), "Lainnya")
    assertEquals(kodeBersih(" pDi "), "PDI")
  }

  test("kodeBatch dan format tanggal") {
    assertEquals(kodeBatch(" pdi ", "2026-06-10", 1), "PDI-2026-001")
    assertEquals(formatTanggal("2026-06-10"), "10 Jun 2026")
  }

  test("buatPanen memvalidasi input") {
    assert(buatPanen("", "Petak A", "pdi", "10", Nil).isLeft)
    assert(buatPanen("2026-06-10", "Petak A", "p1", "10", Nil).isLeft)
    assert(buatPanen("2026-06-10", "Petak A", "pdi", "-5", Nil).isLeft)
    assertEquals(
      buatPanen("2026-06-10", "Petak A", " pdi ", "10", List(Panen(4, "2026-06-01", "Petak B", "jgg", 5))),
      Right(Panen(5, "2026-06-10", "Petak A", " pdi ", 10))
    )
  }

  test("tentukanGrade dan hitungNilai") {
    assertEquals(tentukanGrade(800), "A")
    assertEquals(tentukanGrade(399), "C")
    assertEqualsDouble(hitungNilai("Padi", 1000, "A"), 7150000.0, 0.01)
  }

  test("validasiPesanan") {
    assert(validasiPesanan("", "Padi", "10", Nil).isLeft)
    assertEquals(validasiPesanan(" Toko ", "Padi", "10", Nil), Right(Pesanan(1, "Toko", "Padi", 10)))
  }

  test("alokasiFIFO mengambil dari batch terlama dan mengurangi stok") {
    val b1 = LaporanPanen("PDI-2026-001", "2026-06-10", "Petak A", "PDI", "Padi", 1200, "A", 1200 * 7150.0)
    val j  = LaporanPanen("JGG-2026-002", "2026-06-11", "Petak B", "JGG", "Jagung", 650, "B", 650 * 5000.0)
    val b2 = LaporanPanen("PDI-2026-004", "2026-06-12", "Petak D", "PDI", "Padi", 900, "A", 900 * 7150.0)
    val (alokasi, sisa) = alokasiFIFO(List(b1, j, b2), "Padi", 1500)
    assertEquals(alokasi.map(a => (a.kodeBatch, a.jumlahKg)), List(("PDI-2026-001", 1200), ("PDI-2026-004", 300)))
    assertEquals(sisa.map(b => (b.kodeBatch, b.beratKg)), List(("JGG-2026-002", 650), ("PDI-2026-004", 600)))
  }

  test("pengiriman, jejak sisa, muatan per trip, dan biaya") {
    assertEquals(hitungPengiriman(1500, 500), 3)
    assertEquals(hitungPengiriman(1501, 500), 4)
    assertEquals(jejakSisa(1200, 500), List(1200, 700, 200))
    assertEquals(muatanPerTrip(2700, 2000), List(2000, 700))
    assertEquals(bacaKapasitas(""), 500)
    assertEqualsDouble(hitungBiaya(3, 150000.0), 450000.0, 0.01)
  }

  test("format angka gaya Indonesia") {
    assertEquals(formatRupiah(7150000.0), "Rp7.150.000")
    assertEquals(formatDesimal(1.35), "1,35")
  }

  test("alur lengkap dari state awal") {
    val h = prosesSemua(stateAwal)
    assertEquals(h.laporanPanen.length, 7)
    assertEquals(h.ringkasan.jumlahLayak, 5)
    assertEquals(h.hasilPesanan.map(_.kekuranganKg), List(0, 0))
    assert(h.ringkasan.totalKeuntungan > 0)
  }
