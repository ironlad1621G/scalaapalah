# HarvestFlow (Scala 3 + Scala.js)

Sistem Manajemen Distribusi, Kualitas, dan Estimasi Kebutuhan Pengiriman hasil panen.
Semua logika berjalan di browser (tanpa server, data di memori selama halaman terbuka).

## Cara menjalankan

Yang dibutuhkan: **JDK 17+** dan **sbt** (https://www.scala-sbt.org/download). Scala dan Scala.js diunduh otomatis oleh sbt.

```bash
cd harvestflow
sbt fastLinkJS      # kompilasi Scala -> target/scala-3.3.7/harvestflow-fastopt/main.js
```

Lalu buka `index.html` langsung di browser (double-click). Butuh internet untuk memuat Bootstrap dari CDN.

Perintah lain:

- `sbt test` : menjalankan 8 unit test fungsi murni (butuh Node.js).
- `sbt ~fastLinkJS` : kompilasi ulang otomatis setiap file disimpan, tinggal refresh browser.

## Struktur program

```
build.sbt, project/          konfigurasi sbt + plugin Scala.js
index.html, style.css        kerangka halaman (Bootstrap)
src/main/scala/harvestflow/
  model/Model.scala          case class immutable (Panen, Batch, Pesanan, Alokasi, ...)
  logic/PanenLogic.scala     Modul Panen: bersihkan, parse, validasi kode
  logic/GradingLogic.scala   Modul Grading: grade, harga, skema harga, buatBatch (HOF)
  logic/StokLogic.scala      Modul Stok & Pesanan: stok layak, alokasi FIFO (rekursif)
  logic/EstimasiLogic.scala  Modul Estimasi & Laporan: trip, biaya, keuntungan, ringkasan
  logic/AppState.scala       state immutable + alur lintas modul (proses)
  ui/Views.scala             data -> teks HTML (murni)
  ui/Main.scala              satu-satunya bagian I/O: event form, DOM, render
src/test/scala/.../LogicTest.scala   unit test
```

Paket `model` dan `logic` tidak mengimpor `org.scalajs.dom` sama sekali, jadi logika fungsional benar-benar terpisah dari antarmuka (ketentuan C.8).

## Alur proses bisnis (lintas modul)

1. **Pencatatan → Grading**: input kode + berat (Panen) → divalidasi `buatPanen` → `buatBatch` memberi grade dan nilai jual.
2. **Grading → Stok & Pesanan**: `stokLayak` menyaring batch layak jual dan mengurutkan FIFO → pesanan dialokasikan oleh `alokasiFIFO`.
3. **Pesanan → Estimasi → Laporan**: hasil alokasi → `buatPengiriman` (trip & biaya angkut) → `hitungLaporan` (keuntungan per pesanan) → `buatRingkasan`.

Seluruh alur dijalankan oleh `AppState.proses(state)` setiap kali data berubah.

## Pemetaan konsep Pemrograman Fungsional

| Konsep | Di mana | Fitur |
|---|---|---|
| Pure function (≥6) | `parseKode`, `buatPanen`, `hitungNilai`, `buatBatch`, `stokLayak`, `alokasiFIFO`, `prosesPesanan`, `hitungPengiriman`, `hitungLaporan`, `buatRingkasan`, semua fungsi `AppState` | Semua perhitungan modul |
| Immutability (≥3 case class) | `Panen`, `Batch`, `Pesanan`, `Alokasi`, `HasilPesanan`, `Pengiriman`, `LaporanPesanan`, `Ringkasan`, `AppState` | Perubahan lewat `copy`, `:+`, `filterNot`; `kurangiBatch` membuat batch baru |
| First-class function | `bersihkanKode`, `tentukanGrade`, `bonusGrade`, `formatRupiah`, `biayaAngkut` (val); fungsi disimpan di `skemaHarga` | Grading, format laporan |
| Lambda (≥2) | 2 lambda di `skemaHarga` (Musim Ramai, Panen Raya), lambda di `filter`/`map`/`sortBy`/`foldLeft` | Pilihan skema harga |
| HOF buatan sendiri | `buatBatch(data, aturanNilai)` | Nilai jual mengikuti skema yang dipilih |
| Composition | `identifikasiKomoditas` (`compose`) dan `identifikasiKomoditasAndThen` (`andThen`) | Identifikasi komoditas dari kode; tahapannya ditampilkan di halaman Panen |
| Chaining (≥3 operasi) | `stokLayak`: `filter → filter → sortBy` | Stok layak jual urut FIFO |
| Operasi koleksi | `map`, `flatMap`, `filter`, `groupMapReduce`, `foldLeft`, `sum`, `zipWithIndex` | Seluruh modul |
| Rekursi | `alokasiFIFO`, `hitungPengiriman`, `jejakSisa` (`@tailrec`), `totalBerat`, `kelompokkanRibuan` | Alokasi stok, estimasi trip, ringkasan, format Rupiah |

## Aturan bisnis

- Kode panen: `KOM-TAHUN-NOMOR` (PDI = Padi, JGG = Jagung, CBE = Cabai). Kode lain dicatat sebagai "Lainnya" dan tidak layak jual.
- Grade: A ≥ 800 kg (harga +10%), B ≥ 400 kg, C < 400 kg (−10%, tidak layak jual).
- Harga dasar per kg: Padi Rp6.500, Jagung Rp5.000, Cabai Rp40.000.
- Kapasitas truk default 500 kg, biaya default Rp150.000 per trip.
- Keuntungan per pesanan = nilai jual − biaya angkut.
