**Nama / NPM:** Raja Saut Sihaloho / 243040039  
**Tugas 6 - Fitur Cetak Laporan Inventaris (Praktikum Pemrograman II, IF21W0508)**

## Lingkungan Pengembangan
- **JDK:** Java 25 (Apache NetBeans Bundled JDK)
- **IDE:** Visual Studio Code
- **Build Tool:** Apache Maven (`pom.xml`)
- **Basis Data:** MySQL (`inventaris_t05_243040011`) - skema sama dengan Tugas 5, tidak ada perubahan tabel.
- **Cetak:** Java Printing API (`java.awt.print`: `Printable`, `PageFormat`, `PrinterJob`), tanpa library report lain.

## Langkah Build & Run
1. Siapkan database dan environment variable seperti Tugas 5 (`PP2_DB_URL`, `PP2_DB_USER`, `PP2_DB_PASSWORD`; tulis `KOSONG` bila password kosong).
2. Build: `mvn clean compile`
3. Jalankan (MySQL): `mvn exec:java "-Dexec.mainClass=inventaris.MainFrame"`
4. Jalankan (tanpa MySQL, data di memori): `mvn exec:java "-Dexec.mainClass=inventaris.MainFrame" "-Dexec.appArgs=memory"`

## Cara Memakai Fitur Laporan
1. Pada panel **Laporan Inventaris**, pilih kategori (Semua Kategori / ATK / Elektronik / Perlengkapan).
2. Klik **Pratinjau & Cetak Laporan**. Data dibaca ulang lewat DAO setiap kali tombol ditekan.
3. Di jendela pratinjau: pindah halaman, ubah zoom, lalu **Cetak...** untuk membuka dialog cetak. Pilih printer virtual (mis. *Microsoft Print to PDF*) untuk menghasilkan PDF.
4. Cancel pada dialog cetak menampilkan pesan "Pencetakan dibatalkan"; data kosong menampilkan "Tidak ada data barang" dan meminta konfirmasi sebelum mencetak.

## Struktur Tambahan Tugas 6 (`package inventaris`)
- `LaporanInventaris`: snapshot data laporan (judul, tanggal cetak, parameter kategori, daftar barang, total nilai dengan `BigDecimal`).
- `LaporanPrintable`: implementasi `Printable`; paginasi otomatis, judul kolom dan kop berulang di tiap halaman, "Halaman x dari y", kolom lebar proporsional dalam area cetak (teks terlalu panjang dipotong "..." di dalam kolomnya).
- `PratinjauLaporanDialog`: pratinjau memakai `Printable` yang sama dengan yang dicetak.
- `LaporanPencetak`: menjalankan `PrinterJob.printDialog()`/`print()`; menangani Cancel, `PrinterAbortException`, dan tidak adanya printer.
- `BarangDao.ambilBerdasarkanKategori(String)` (baru) diimplementasikan di `JdbcBarangDao` dan `InMemoryBarangDao`; `InventarisService.buatLaporanInventaris(String)` memanggilnya. UI tidak memuat SQL.

## Pengujian
- Uji otomatis (tanpa JUnit/MySQL), kelas `src/test/java/inventaris/UjiLaporan.java`:
  ```bash
  mvn clean compile
  javac -cp target/classes -d target/test-classes src/test/java/inventaris/UjiLaporan.java
  java -cp "target/classes;target/test-classes" inventaris.UjiLaporan bukti_uji
  ```
  (Windows memakai `;` sebagai pemisah classpath; Linux/macOS memakai `:`). Keluaran: `bukti_uji/hasil_uji.txt` dan gambar halaman laporan `bukti_uji/*.png`.
- Uji manual (dialog cetak ke PDF, data MySQL 60+ baris, pembatalan dialog cetak, perbandingan total dengan `SELECT SUM(jumlah*harga) FROM barang`) dicatat di laporan ringkas.

## Isi Paket Pengumpulan
- `src/`, `pom.xml`: kode sumber proyek lengkap.
- `README.md`: dokumen ini.
- `Laporan_Ringkas_Tugas_6_243040039.docx`: laporan ringkas (tangkapan layar, penjelasan kode, bukti uji).
- `arsip/inventaris_t05_243040011.zip`: versi Tugas 5 sebagai versi sebelumnya.

## Catatan Perubahan dari Tugas 5 (`t5` -> `t6`)
- Proyek Tugas 5 (`inventaris_t05_243040011.zip`) disimpan utuh di folder `arsip/` sebagai versi sebelumnya.
- `BarangDao`: ditambah `ambilBerdasarkanKategori`; diimplementasikan di dua DAO.
- `InventarisService`: ditambah `buatLaporanInventaris`.
- `MainFrame`: ditambah panel "Laporan Inventaris" (pilihan kategori + tombol pratinjau/cetak); judul jendela menjadi Tugas 6.
- Baru: `LaporanInventaris`, `LaporanPrintable`, `PratinjauLaporanDialog`, `LaporanPencetak`, `UjiLaporan`.
- `pom.xml`: `exec.mainClass` diarahkan ke `inventaris.MainFrame`, versi 1.1.0.