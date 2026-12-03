# Catatan Perubahan (Versioning)

## v2.0 — Tugas 4 (Persistensi Basis Data melalui JDBC)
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

## v1.0 — Tugas 3 (Input Data dan JTable)
Folder proyek: `T03_243040011`.
- Implementasi model `Barang`, penyimpanan koleksi in-memory, `BarangTableModel`, dan form Swing (`Tambah`, `Ubah`, `Hapus`, `Pilih Baris ke Form`, `Bersihkan`).
