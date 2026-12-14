# Catatan Perubahan (Versioning)

## v3.0 - Tugas 5 (Refaktorisasi Akses Data dengan Pola DAO)
Folder proyek: `T05_243040011` (versi sebelumnya disimpan utuh di `T04_243040011`).

### Perubahan dari Tugas 4 (v2.0) ke Tugas 5 (v3.0)
1. **Abstraksi Kontrak Akses Data (`inventaris.dao.BarangDao`):**
   - Mengubah `BarangDao` dari kelas konkret JDBC menjadi `interface` yang mendefinisikan kontrak standar: `simpan`, `ubah`, `hapus`, `cariBerdasarkanKode`, `ambilSemua`, dan `cariDaftar`.
2. **Implementasi JDBC Terpisah (`inventaris.dao.JdbcBarangDao`):**
   - Memindahkan seluruh operasi SQL (`PreparedStatement`, `try-with-resources`, pemetaan `ResultSet`, dan terjemahan `SQLIntegrityConstraintViolationException`) ke kelas `JdbcBarangDao implements BarangDao`.
3. **Implementasi Penyimpanan Memori (`inventaris.dao.InMemoryBarangDao`):**
   - Menambahkan implementasi `InMemoryBarangDao implements BarangDao` berbasis `LinkedHashMap` untuk pembuktian polimorfisme dan pengujian cepat tanpa ketergantungan server MySQL.
   - Menyamakan perilaku validasi, pencarian *case-insensitive*, penolakan duplikasi kode, dan penolakan data tidak ditemukan agar konsisten dengan versi JDBC.
4. **Penerapan *Constructor Injection* (`InventarisService`, `InventarisFrame`, & `Main`):**
   - Memperbarui `InventarisService` agar bergantung pada interface `BarangDao` yang disuntikkan lewat *constructor* (menghapus ketergantungan langsung pada kelas konkret JDBC).
   - Menambahkan dukungan *constructor injection* pada `InventarisFrame(BarangDao)` serta menampilkan nama implementasi DAO aktif pada judul jendela tanpa mengubah logika event handler GUI.
   - Mengatur `Main.java` sebagai *composition root* tempat pemilihan implementasi DAO (`new JdbcBarangDao()` atau `new InMemoryBarangDao()`).
5. **Perluasan Pengujian Integrasi & Polimorfisme (`inventaris.InventarisJdbcTest`):**
   - Memperluas kelas pengujian agar menjalankan skenario identik (CRUD, pencarian apostrof, penolakan duplikasi, data tidak ditemukan, dan simulasi kegagalan koneksi) pada kedua implementasi DAO untuk memastikan tidak terjadi regresi fitur.

---

## v2.0 - Tugas 4 (Persistensi Basis Data melalui JDBC)
Folder proyek: `T04_243040011` (versi sebelumnya disimpan utuh di `T03_243040011`).

### Perubahan dari Tugas 3 (v1.0) ke Tugas 4 (v2.0)
1. **Skema Basis Data Relasional (`sql/schema.sql`):**
   - Menambahkan database `inventaris_243040011` dan tabel `barang` dengan `PRIMARY KEY (kode)`.
   - Menambahkan tipe numerik `INT` (`jumlah`), `DECIMAL(15, 2)` (`harga`), serta constraint `CHECK` non-kosong dan `>= 0`.
   - Menyertakan 10 data seed awal dengan 3 kategori (`Elektronik`, `Alat Tulis`, `Perlengkapan`).
2. **Konfigurasi Koneksi Aman (`inventaris.db.DbConfig`):**
   - Mengambil `PP2_DB_URL`, `PP2_DB_USER`, dan `PP2_DB_PASSWORD` melalui environment variable agar kata sandi tidak ditulis di kode sumber.
3. **Lapisan DAO JDBC (`inventaris.dao.BarangDao`):**
   - Mengganti penyimpanan utama di memori dengan query JDBC (`SELECT`, `INSERT`, `UPDATE`, `DELETE`, dan pencarian `LIKE` berdasarkan kode/nama).
   - Seluruh parameter pengguna diikat dengan `PreparedStatement` (aman terhadap karakter apostrof `'` dan injeksi SQL).
   - Seluruh `Connection`, `PreparedStatement`, dan `ResultSet` dikelola menggunakan `try-with-resources`.
4. **Layanan & Penanganan Kegagalan (`inventaris.service.InventarisService`):**
   - Menerjemahkan pelanggaran primary key / constraint ke pesan yang jelas dan membungkus `SQLException` ke `PersistenceException`.
5. **Pembaruan Antarmuka Swing (`BarangTableModel` & `InventarisFrame`):**
   - Menambahkan panel pencarian (`Kata Kunci`, tombol `Cari`, tombol `Tampilkan Semua`) dan tombol `Muat Ulang DB`.
   - Mengubah alur CRUD agar operasi basis data berjalan di latar (`SwingWorker`) dan `JTable` hanya disegarkan dari hasil query basis data setelah operasi berhasil.
   - Operasi yang gagal (duplikat kode, koneksi putus, atau konfigurasi hilang) tidak menampilkan pesan sukses dan tidak mengubah tampilan `JTable`.

---

## v1.0 - Tugas 3 (Input Data dan JTable)
Folder proyek: `T03_243040011`.
- Implementasi model `Barang`, penyimpanan koleksi in-memory, `BarangTableModel`, dan form Swing (`Tambah`, `Ubah`, `Hapus`, `Pilih Baris ke Form`, `Bersihkan`).