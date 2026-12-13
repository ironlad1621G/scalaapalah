# HarvestFlow (Scala 3 + Scala.js)

Sistem Manajemen Distribusi, Kualitas, dan Estimasi Kebutuhan Pengiriman hasil panen.
Semua logika berjalan di browser (tanpa server, data di memori selama halaman terbuka).

## Cara menjalankan

Yang dibutuhkan: **JDK 17+** dan **sbt**. Scala dan Scala.js diunduh otomatis oleh sbt.

```bash
cd harvestflow
sbt fastLinkJS      # kompilasi -> target/scala-3.3.7/harvestflow-fastopt/main.js
```

Lalu buka `index.html` di browser. Login dengan akun demo `admin` / `admin123`.

- `sbt test` : menjalankan 10 unit test fungsi murni (butuh Node.js).
- `sbt ~fastLinkJS` : kompilasi ulang otomatis setiap file disimpan.

> Folder proyek sebaiknya hanya berisi file proyek ini. File konsol lama (mis. `@main def hasilPanen`)
> pindahkan ke luar folder. `build.sbt` sudah mengunci `harvestflow.Main` sebagai main class,
> jadi file seperti itu tidak lagi menyebabkan error "Multiple main classes".

## Tampilan (mengikuti wireframe Bab 2.6)

Login, lalu wizard 5 langkah yang tampil bergiliran, dengan stepper dan tombol Kembali/Lanjut:

1. **Mulai**: halaman awal, 9 tahap pengolahan panen.
2. **Baca & bersihkan**: form tanggal, lahan, kode komoditas (dropdown), berat; di sebelah kanannya daftar kode komoditas tercatat (kotak yang bisa di-scroll); di bawah form ada form tambah jenis komoditas (kode dibersihkan `" pdi " -> PDI`); pratinjau data panen.
3. **Grade & seleksi**: grade, harga/kg, nilai jual, layak jual; filter komoditas, skema harga, ringkasan seleksi.
4. **Berat & pengiriman**: total berat layak jual dan estimasi trip; plus Pesanan & alokasi stok (FIFO).
5. **Laporan**: kartu ringkasan, rincian grade, pesanan, biaya angkut, dan keuntungan. "Masukan Data Baru" mengosongkan data.

## Struktur program (sesuai Bab 2.4)

```
harvestflow/
  build.sbt, project/plugins.sbt, index.html, style.css
  src/main/scala/harvestflow/
    Main.scala                     menyimpan state, memasang view, render ulang
    logic/
      panen/      bersihkanKode, ambilKodeKomoditas, namaKomoditas, identifikasiKomoditas, buatPanen, buatKomoditas
      grading/    tentukanGrade, bonusGrade, hitungNilai, buatLaporan
      stok/       validasiPesanan, alokasikanStok
      pengiriman/ totalBerat, hitungPengiriman, jejakSisa, hitungBiaya, hitungLaporan
      format/     formatRupiah
      auth/       masuk
    ui/           loginView, panenView, stokView, laporanView, dom
    storage/      memory
    model/        panen, laporanPanen, hargaPerKg, pesanan, alokasi, rencanaPengiriman,
                  laporanPesanan, akun, appState
  src/test/scala/harvestflow/LogicTest.scala
```

Setiap file di `logic/` berisi fungsi dengan nama yang sama dengan nama filenya (ditulis sebagai
definisi top-level Scala 3), kadang ditambah fungsi kecil pendukungnya. Paket `model`, `storage`,
dan `logic` tidak mengimpor `org.scalajs.dom`, jadi logika fungsional terpisah dari antarmuka
(ketentuan C.8). Semua I/O hanya ada di `ui/` dan `Main.scala`.

## Alur proses bisnis (lintas modul)

1. **Pencatatan → Grading**: form panen → `buatPanen` (validasi) → `buatLaporan` memberi grade, kode batch, dan nilai jual.
2. **Grading → Stok & Pesanan**: `stokLayak` menyaring batch layak jual dan mengurutkan FIFO → `validasiPesanan` → `alokasikanStok` / `alokasiFIFO`.
3. **Pesanan → Pengiriman → Laporan**: hasil alokasi → `buatRencanaPengiriman` (trip & biaya) → `hitungLaporan` (keuntungan per pesanan) → `buatRingkasan`.

Seluruh alur dijalankan oleh `prosesSemua(state)` (logic/pengiriman/hitungLaporan.scala) setiap kali data berubah.

## Pemetaan konsep Pemrograman Fungsional

| Konsep | Di mana | Fitur |
|---|---|---|
| Pure function (≥6) | `masuk`, `buatPanen`, `kodeBatch`, `hitungNilai`, `buatLaporan`, `validasiPesanan`, `stokLayak`, `alokasiFIFO`, `alokasikanStok`, `hitungPengiriman`, `buatRencanaPengiriman`, `hitungLaporan`, `prosesSemua`, fungsi di `AppState` | Semua modul |
| Immutability (≥3 case class) | `Panen`, `LaporanPanen`, `Pesanan`, `Alokasi`, `HasilPesanan`, `RencanaPengiriman`, `LaporanPesanan`, `Ringkasan`, `Akun`, `AppState` | Perubahan lewat `copy`, `:+`, `filterNot`; `kurangiBatch` membuat batch baru |
| First-class function | `bersihkanKode`, `ambilKodeKomoditas`, `namaKomoditas`, `tentukanGrade`, `bonusGrade`, `hitungBiaya`, `formatRupiah`, `layakJual` (val); fungsi di `skemaHarga` | Panen, grading, laporan |
| Lambda (≥2) | 2 lambda di `skemaHarga` (Musim Ramai, Panen Raya), lambda di `filter`/`map`/`sortBy`/`foldLeft` | Pilihan skema harga |
| HOF buatan sendiri | `buatLaporan(data, aturanNilai)` | Nilai jual mengikuti skema harga yang dipilih |
| Composition | `identifikasiKomoditas` (`compose`), `identifikasiKomoditasAndThen`, `kodeBersih` (`andThen`) | Identifikasi komoditas di halaman Baca & bersihkan |
| Chaining (≥3 operasi) | `stokLayak`: `filter → filter → sortBy` | Stok layak jual urut FIFO |
| Operasi koleksi | `map`, `filter`, `find`, `groupMapReduce`, `foldLeft`, `sum`, `distinct`, `zipWithIndex` | Seluruh modul |
| Rekursi | `alokasiFIFO`, `hitungPengiriman`, `jejakSisa` (`@tailrec`), `totalBerat`, `kelompokkanRibuan` | Alokasi stok, estimasi trip, ringkasan, format Rupiah |

## Aturan bisnis

- Kode komoditas 3 huruf (awal: PDI = Padi, JGG = Jagung, CBE = Cabai); jenis baru ditambah lewat form di langkah 2, dan kode panen dipilih dari dropdown komoditas tercatat.
- Kode batch `KOM-TAHUN-NOMOR` dibentuk otomatis dari kode, tahun tanggal panen, dan nomor catatan.
- Grade: A ≥ 800 kg (harga +10%), B ≥ 400 kg, C < 400 kg (−10%, tidak layak jual).
- Harga dasar per kg: Padi Rp6.500, Jagung Rp5.000, Cabai Rp40.000; komoditas yang ditambahkan sendiri memakai harga dasar Rp3.000.
- Kapasitas truk default 500 kg, biaya default Rp150.000 per trip.
- Keuntungan per pesanan = nilai jual − biaya angkut.
