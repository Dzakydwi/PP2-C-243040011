# Tugas 4 - Aplikasi Inventaris Barang (Persistensi JDBC)

- **Mata Kuliah:** IF21W0508 – Praktikum Pemrograman II
- **NIM:** 243040011
- **Proyek:** `T04_243040011` (lanjutan dari `T03_243040011`)

---

## 1. Versi JDK, Database, & IDE
- **JDK:** OpenJDK 25.0.3 (kompatibel target kompilasi Java 17 pada `pom.xml`).
- **Database:** MySQL / MariaDB (mis. Laragon pada `localhost:3306`).
- **Driver JDBC:** `com.mysql:mysql-connector-j` versi `9.1.0`.
- **IDE:** Visual Studio Code (*Extension Pack for Java*) atau IDE Java Maven standar (NetBeans / IntelliJ IDEA).

---

## 2. Struktur Proyek
```text
T04_243040011/
├── pom.xml
├── README.md
├── CHANGELOG.md
├── sql/
│   └── schema.sql                          # Skema DB, tabel barang (PK kode), & 10 data awal
└── src/
    ├── main/java/inventaris/
    │   ├── Main.java                       # Entry point aplikasi Swing (EDT)
    │   ├── db/DbConfig.java                # Koneksi JDBC via environment variable
    │   ├── model/Barang.java               # Entity Barang & hitung nilai persediaan
    │   ├── dao/BarangDao.java              # Operasi CRUD & pencarian PreparedStatement
    │   ├── service/InventarisService.java  # Layanan bisnis & penanganan error DB
    │   └── ui/
    │       ├── BarangTableModel.java       # AbstractTableModel tersinkron hasil query DB
    │       └── InventarisFrame.java        # Form, pencarian, JTable, & SwingWorker
    └── test/java/inventaris/
        └── InventarisJdbcTest.java         # Uji CRUD, apostrof, duplikat, & gagal koneksi
```

---

## 3. Persiapan Basis Data (Wajib Sebelum Menjalankan)
1. Pastikan layanan MySQL (mis. di Laragon) sedang berjalan.
2. Jalankan file `sql/schema.sql` melalui **phpMyAdmin** (tab SQL / Import) atau CLI MySQL untuk membuat database `inventaris_243040011`, tabel `barang`, dan 10 data awal.

---

## 4. Konfigurasi Koneksi (Environment Variable)
Aplikasi membaca konfigurasi dari environment variable (tidak menyimpan kata sandi di kode Java):
- `PP2_DB_URL` — contoh: `jdbc:mysql://localhost:3306/inventaris_243040011`
- `PP2_DB_USER` — contoh: `root` (atau akun DB khusus aplikasi)
- `PP2_DB_PASSWORD` — kata sandi akun DB (untuk Laragon default tanpa password bisa diisi string kosong `""` di `launch.json`, atau gunakan user ber-password jika menjalankan lewat terminal PowerShell).

---

## 5. Cara Build dan Menjalankan Aplikasi

### Opsi A — Melalui VS Code / Antigravity IDE (`F5`)
1. Buka langsung folder **`T04_243040011`** melalui **`File` -> `Open Folder...`** (agar proyek Maven terdeteksi otomatis dan tidak bentrok dengan proyek lain).
2. Tunggu hingga status di pojok kiri bawah menjadi **`Java: Ready`**.
3. Buka tab **Run and Debug** (`Ctrl + Shift + D`), pilih **`Tugas 4 - Inventaris Barang JDBC`**, lalu tekan **`F5`**.

---

### Opsi B — Melalui Terminal (PowerShell)
Pastikan `mysql-connector-j-9.1.0.jar` tersedia di repositori Maven lokal (`$env:USERPROFILE\.m2\repository\com\mysql\mysql-connector-j\9.1.0\mysql-connector-j-9.1.0.jar`), lalu jalankan dari folder `T04_243040011`:

```powershell
# 1. Masuk ke folder proyek & kompilasi kode sumber
cd "T04_243040011"
New-Item -ItemType Directory -Force -Path "target\classes" | Out-Null
javac -encoding UTF-8 -d "target\classes" (Get-ChildItem -Recurse -Filter *.java "src\main\java").FullName

# 2. Jalankan aplikasi dengan environment variable
$jar = "$env:USERPROFILE\.m2\repository\com\mysql\mysql-connector-j\9.1.0\mysql-connector-j-9.1.0.jar"
$psi = [System.Diagnostics.ProcessStartInfo]::new("java", "-cp `"target\classes;$jar`" inventaris.Main")
$psi.WorkingDirectory = (Get-Location).Path
$psi.UseShellExecute = $false
$psi.EnvironmentVariables["PP2_DB_URL"] = "jdbc:mysql://localhost:3306/inventaris_243040011"
$psi.EnvironmentVariables["PP2_DB_USER"] = "root"
$psi.EnvironmentVariables["PP2_DB_PASSWORD"] = ""
[System.Diagnostics.Process]::Start($psi) | Out-Null
```

> **Catatan:** Menggunakan `ProcessStartInfo` memastikan `PP2_DB_PASSWORD = ""` tetap terkirim sebagai string kosong (bukan `null`) ke Java untuk konfigurasi Laragon tanpa kata sandi. Jika user MySQL Anda memiliki password, ganti `""` dengan password Anda.

---

### Opsi C — Menggunakan IDE Java Lain (NetBeans / IntelliJ IDEA) atau Maven
* **NetBeans / IntelliJ IDEA:** Buka `T04_243040011` sebagai proyek Maven (`pom.xml`), atur *Environment Variables* (`PP2_DB_URL`, `PP2_DB_USER`, `PP2_DB_PASSWORD`) pada *Run Configuration* untuk kelas utama `inventaris.Main`, lalu jalankan.
* **Maven CLI (jika `mvn` terpasang):**
  ```powershell
  mvn clean compile exec:java -Dexec.mainClass="inventaris.Main"
  ```

---

## 6. Cara Menjalankan Pengujian Otomatis (`InventarisJdbcTest`)
Pengujian ini menguji koneksi DB, muat data, `INSERT`, `UPDATE`, `DELETE`, pencarian dengan tanda apostrof `'`, penolakan kode duplikat, dan kegagalan koneksi.

Dari folder `T04_243040011` (PowerShell):
```powershell
# 1. Kompilasi test
New-Item -ItemType Directory -Force -Path "target\test-classes" | Out-Null
javac -encoding UTF-8 -d "target\test-classes" -cp "target\classes" "src\test\java\inventaris\InventarisJdbcTest.java"

# 2. Jalankan test integrasi JDBC
$jar = "$env:USERPROFILE\.m2\repository\com\mysql\mysql-connector-j\9.1.0\mysql-connector-j-9.1.0.jar"
$psi = [System.Diagnostics.ProcessStartInfo]::new("java", "-cp `"target\classes;target\test-classes;$jar`" inventaris.InventarisJdbcTest")
$psi.WorkingDirectory = (Get-Location).Path
$psi.UseShellExecute = $false
$psi.EnvironmentVariables["PP2_DB_URL"] = "jdbc:mysql://localhost:3306/inventaris_243040011"
$psi.EnvironmentVariables["PP2_DB_USER"] = "root"
$psi.EnvironmentVariables["PP2_DB_PASSWORD"] = ""
$p = [System.Diagnostics.Process]::Start($psi)
$p.WaitForExit()
```
Jika seluruh pengujian berhasil, terminal akan menampilkan: `SEMUA PENGUJIAN JDBC TUGAS 4 BERHASIL.`

---

## 7. Panduan Pengujian Manual (Bagian 2)
1. **Persistensi:** Tambah/ubah barang -> tutup aplikasi -> buka ulang aplikasi -> pastikan perubahan tetap tampil di tabel.
2. **CRUD & Refresh:** Uji **Tambah**, **Pilih Baris ke Form**, **Ubah**, dan **Hapus** (dengan konfirmasi), lalu pastikan nilai persediaan (`jumlah x harga`) ikut berubah.
3. **Pencarian:** Ketik kode atau nama barang pada kolom `Kata Kunci`, klik **Cari**, lalu klik **Tampilkan Semua** untuk mereset.
4. **Teks Berisi Apostrof (`'`):** Tambah/cari barang dengan nama mengandung apostrof (mis. `Buku O'Reilly`), pastikan berhasil tanpa SQL error.
5. **Penolakan Duplikat & Kegagalan Koneksi:** Uji input kode yang sudah ada atau ubah `PP2_DB_URL` ke nama database salah; pastikan muncul dialog gagal dan `JTable` tidak berubah seolah berhasil.
