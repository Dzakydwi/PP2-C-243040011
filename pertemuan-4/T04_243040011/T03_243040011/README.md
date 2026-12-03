# Tugas 3 - Aplikasi Inventaris Barang (Java Swing & JTable)

- **Mata Kuliah:** IF21W0508 – Praktikum Pemrograman II
- **NIM:** 243040011
- **Proyek:** `T03_243040011`

---

## 1. Versi JDK & Lingkungan Pengembangan (IDE)
- **JDK:** OpenJDK 25.0.3 (kompatibel dengan target kompilasi Java 17 pada `pom.xml`, dapat dijalankan di JDK 17 ke atas).
- **IDE:** Visual Studio Code (dengan *Extension Pack for Java*), atau IDE Java lain yang mendukung proyek Maven standar (NetBeans / IntelliJ IDEA / Eclipse).
- **Dependensi:** Tidak memerlukan library eksternal tambahan (hanya Java SE & Java Swing bawaan JDK).

---

## 2. Struktur Proyek
```text
T03_243040011/
├── pom.xml
├── README.md
└── src/
    ├── main/java/inventaris/
    │   ├── Main.java                      # Entry point aplikasi GUI (EDT)
    │   ├── model/Barang.java              # Model data Barang & hitung nilai persediaan
    │   ├── service/InventarisService.java # Koleksi List<Barang> di memori + 10 data awal
    │   └── ui/
    │       ├── BarangTableModel.java      # AbstractTableModel tersinkron dengan JTable
    │       └── InventarisFrame.java       # Antarmuka Form, JTable, dan validasi GUI
    └── test/java/inventaris/
        └── InventarisTest.java            # Pengujian terautomasi model, service, & TableModel
```

---

## 3. Cara Build dan Menjalankan Aplikasi

### Opsi A — Melalui VS Code (Paling Mudah)
1. Buka folder workspace proyek di VS Code.
2. Buka panel **Run and Debug** (tekan `Ctrl + Shift + D`).
3. Pada dropdown konfigurasi di bagian atas, pilih **`Tugas 3 - Inventaris Barang`**.
4. Tekan **`F5`** (atau klik tombol ikon Play hijau) untuk menjalankan aplikasi.

> Alternatif cepat: buka file `src/main/java/inventaris/Main.java`, lalu klik **`Run`** di atas method `main`.

---

### Opsi B — Melalui Terminal (PowerShell)
Pastikan `java` dan `javac` sudah terdaftar di `PATH` (cek dengan `java -version` dan `javac -version`).

1. Masuk ke folder proyek `T03_243040011`:
   ```powershell
   cd "T03_243040011"
   ```
2. Buat folder output kompilasi dan kompilasi seluruh file Java:
   ```powershell
   New-Item -ItemType Directory -Force -Path "target\classes" | Out-Null
   javac -encoding UTF-8 -d "target\classes" (Get-ChildItem -Recurse -Filter *.java "src\main\java").FullName
   ```
3. Jalankan aplikasi GUI:
   ```powershell
   java -cp "target\classes" inventaris.Main
   ```

---

### Opsi C — Melalui Terminal (`cmd.exe`)
1. Masuk ke folder `T03_243040011`:
   ```bat
   cd T03_243040011
   ```
2. Kompilasi dan jalankan:
   ```bat
   if not exist target\classes mkdir target\classes
   javac -encoding UTF-8 -d target\classes src\main\java\inventaris\model\Barang.java src\main\java\inventaris\service\InventarisService.java src\main\java\inventaris\ui\BarangTableModel.java src\main\java\inventaris\ui\InventarisFrame.java src\main\java\inventaris\Main.java
   java -cp target\classes inventaris.Main
   ```

---

### Opsi D — Menggunakan Maven (Jika `mvn` Terpasang)
Dari dalam folder `T03_243040011`:
```powershell
mvn clean compile
java -cp "target\classes" inventaris.Main
```

---

## 4. Cara Menjalankan Pengujian Otomatis (`InventarisTest`)
Pengujian ini memverifikasi 10 data awal dengan 3 kategori, perhitungan `nilai persediaan = jumlah x harga`, penolakan kode duplikat/kosong, penolakan angka negatif, serta sinkronisasi `BarangTableModel`.

Dari dalam folder `T03_243040011` (PowerShell):
```powershell
New-Item -ItemType Directory -Force -Path "target\test-classes" | Out-Null
javac -encoding UTF-8 -d "target\test-classes" -cp "target\classes" "src\test\java\inventaris\InventarisTest.java"
java -cp "target\classes;target\test-classes" inventaris.InventarisTest
```
Jika semua lolos, terminal akan menampilkan:
```text
SEMUA PENGUJIAN TUGAS 3 BERHASIL.
```

---

## 5. Cara Menggunakan Aplikasi & Skenario Pengujian GUI
Saat aplikasi dijalankan, tabel otomatis terisi **10 barang awal** dalam **3 kategori** (`Elektronik`, `Alat Tulis`, dan `Perlengkapan`) beserta kolom **Nilai Persediaan** (`jumlah x harga`) dan ringkasan total di bagian bawah.

* **Tambah Data:** Isi `Kode Unik`, `Nama Barang`, `Kategori`, `Jumlah` (integer >= 0), dan `Harga Satuan` (angka >= 0), lalu klik **Tambah**.
* **Pilih Baris ke Form:** Klik salah satu baris di tabel (form otomatis terisi), atau klik baris lalu tekan tombol **Pilih Baris ke Form**.
* **Ubah Data:** Pilih baris yang ingin diubah, perbaiki data pada form, lalu klik **Ubah**. Nilai persediaan dan ringkasan otomatis diperbarui.
* **Hapus Data:** Pilih baris pada tabel, klik **Hapus**, lalu konfirmasi **Yes** pada dialog konfirmasi.
* **Bersihkan Form:** Klik **Bersihkan** untuk mengosongkan input form dan membatalkan pilihan baris di tabel.
* **Validasi Keadaan Tepi:**
  * Mengisi kode kosong atau kode yang sudah ada akan ditolak dengan dialog peringatan.
  * Mengisi jumlah/harga dengan teks non-angka atau bilangan negatif akan ditolak.
  * Menekan **Ubah**, **Hapus**, atau **Pilih Baris ke Form** saat tidak ada baris yang dipilih akan menampilkan peringatan.
