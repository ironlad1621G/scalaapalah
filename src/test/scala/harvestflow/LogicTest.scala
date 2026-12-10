package harvestflow

import harvestflow.logic.*
import harvestflow.model.*

// Pengujian fungsi murni. Jalankan dengan: sbt test
class LogicTest extends munit.FunSuite:

  test("identifikasiKomoditas membersihkan dan mengenali kode") {
    assertEquals(PanenLogic.identifikasiKomoditas(" pdi-2026-001 "), "Padi")
    assertEquals(PanenLogic.identifikasiKomoditasAndThen("xyz-2026-005"), "Lainnya")
  }

  test("parseKode mengurai kode valid dan menolak yang salah") {
    assertEquals(PanenLogic.parseKode("jgg-2026-002"), Some(("JGG", 2026, 2)))
    assertEquals(PanenLogic.parseKode("jgg2026"), None)
  }

  test("buatPanen menolak berat tidak valid dan kode ganda") {
    val lama = List(Panen("PDI-2026-001", 100))
    assert(PanenLogic.buatPanen("PDI-2026-002", "-5", lama).isLeft)
    assert(PanenLogic.buatPanen(" pdi-2026-001", "10", lama).isLeft)
    assertEquals(PanenLogic.buatPanen("pdi-2026-002", "10", lama), Right(Panen("PDI-2026-002", 10)))
  }

  test("tentukanGrade dan hitungNilai") {
    assertEquals(GradingLogic.tentukanGrade(800), "A")
    assertEquals(GradingLogic.tentukanGrade(399), "C")
    assertEqualsDouble(GradingLogic.hitungNilai("Padi", 1000, "A"), 7150000.0, 0.01)
  }

  test("alokasiFIFO mengambil dari batch terlama dan mengurangi stok") {
    val b1 = Batch("PDI-2026-001", "Padi", 2026, 1, 1200, "A", 1200 * 7150.0)
    val b2 = Batch("PDI-2026-004", "Padi", 2026, 4, 900, "A", 900 * 7150.0)
    val j  = Batch("JGG-2026-002", "Jagung", 2026, 2, 650, "B", 650 * 5000.0)
    val (alokasi, sisa) = StokLogic.alokasiFIFO(List(b1, j, b2), "Padi", 1500)
    assertEquals(alokasi.map(a => (a.kodeBatch, a.jumlahKg)), List(("PDI-2026-001", 1200), ("PDI-2026-004", 300)))
    assertEquals(sisa.map(b => (b.kodeBersih, b.beratKg)), List(("JGG-2026-002", 650), ("PDI-2026-004", 600)))
  }

  test("pengiriman dan jejak sisa") {
    assertEquals(EstimasiLogic.hitungPengiriman(1500, 500), 3)
    assertEquals(EstimasiLogic.hitungPengiriman(1501, 500), 4)
    assertEquals(EstimasiLogic.jejakSisa(1200, 500), List(1200, 700, 200))
  }

  test("formatRupiah memakai titik ribuan") {
    assertEquals(EstimasiLogic.formatRupiah(7150000.0), "Rp7.150.000")
    assertEquals(EstimasiLogic.formatRupiah(5000.4), "Rp5.000")
  }

  test("alur lengkap dari state awal") {
    val h = AppState.proses(AppState.awal)
    assertEquals(h.batch.length, 7)
    assertEquals(h.hasilPesanan.map(_.kekuranganKg), List(0, 0))
    assert(h.ringkasan.totalKeuntungan > 0)
  }
