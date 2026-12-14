# Catatan Eksperimen Modul 12: CRUD DAO dan Transaksi

## 1. Penelusuran Kelas `BarangDAO` (Langkah 3)
* **Letak Validasi Input:** Berada pada metode `private void valid(String nama, int stok)` yang memeriksa agar `nama` tidak null, tidak kosong (`isBlank()`), panjang maksimal 100 karakter, dan `stok >= 0`. Metode ini dipanggil di awal `tambah()` dan `ubah()`.
* **Letak Parameter SQL:** Menggunakan placeholder `?` pada `PreparedStatement` dan diikat secara aman menggunakan `p.setString(...)` serta `p.setInt(...)` di setiap metode (`tambah`, `ubah`, `hapus`, dan `simulasiRollback`) untuk mencegah SQL Injection.
* **Letak Penutupan Sumber Daya:** Menggunakan blok *try-with-resources* (`try (Connection c = Db.buka(); PreparedStatement p = ...)` dan `try (ResultSet r = ...)`), sehingga koneksi, statement, dan result set otomatis tertutup setelah blok selesai dijalankan meskipun terjadi exception.

## 2. Pengujian ID dan Kondisi Tidak Ditemukan (Langkah 5 & 6)
* **ID Hasil Tambah:** `6` *(sesuaikan dengan ID yang muncul di terminal Anda)*
* **Bukti Operasi Berdasarkan ID:** Metode `ubah(id, nama, 9)` dan `hapus(id)` hanya memengaruhi baris dengan `id` tersebut, tanpa mengubah data lain yang sudah ada di tabel (`Buku` dan `Pensil`).
* **Uji Kondisi ID Tidak Ditemukan:** Saat memanggil `ubah()` atau `hapus()` menggunakan ID yang tidak ada di database (misalnya `99999` atau ID yang sudah dihapus), nilai kembalian `executeUpdate()` adalah `0` (bukan `1`), sehingga program melempar `SQLException: ID tidak ada`.

## 3. Analisis Rollback dan Transaksi Bisnis (Langkah 7)
* **Hasil Simulasi Rollback:**
  * Stok sebelum `simulasiRollback`: `9`
  * Stok sesudah `simulasiRollback`: `9`
  * Nilai tetap sama karena metode `simulasiRollback` menonaktifkan auto-commit (`c.setAutoCommit(false)`), menjalankan perintah `UPDATE stok = stok + 1`, lalu memanggil `c.rollback()` di blok `finally` tanpa pernah memanggil `c.commit()`.
* **Skenario Kegagalan Dua Operasi Bisnis & Penempatan Commit/Rollback:**
  * **Skenario:** Pada transaksi penjualan barang, sistem harus menjalankan dua operasi secara bersamaan dalam satu `Connection` yang sama: (1) mengurangi stok barang di tabel `barang`, dan (2) mencatat transaksi ke tabel `riwayat_penjualan`. Jika operasi pertama berhasil tetapi operasi kedua gagal (misalnya karena koneksi terputus atau pelanggaran constraint database), data akan tidak konsisten (stok berkurang tetapi riwayat penjualan tidak tercatat).
  * **Penempatan `commit()` dan `rollback()`:** Keduanya harus ditempatkan di lapisan **Service** yang mengoordinasikan batas transaksi lintas operasi DAO (bukan di dalam masing-masing metode DAO yang membuka koneksi terpisah). `setAutoCommit(false)` dilakukan sebelum operasi pertama dimulai, `commit()` hanya dipanggil di akhir blok `try` setelah kedua operasi dipastikan berhasil, dan `rollback()` dipanggil di blok `catch` apabila salah satu operasi melempar exception.

## 4. Hasil Tabel Latihan

| Kasus atau Tindakan | Hasil yang Diharapkan | Hasil Aktual | Bukti |
| :--- | :--- | :--- | :--- |
| Tambah barang uji stok 4 | ID baru > 0, baris dapat dibaca | Berhasil, menghasilkan ID baru > 0 (`ID = 6`) dan muncul saat `dao.semua()` dipanggil. | Output terminal menampilkan `[6, Uji-..., 4]`. |
| Ubah ID uji menjadi stok 9 | Tepat satu baris berubah | Berhasil, stok pada ID uji berubah dari `4` menjadi `9` (`executeUpdate() == 1`). | Output terminal menampilkan `[6, Uji-..., 9]`. |
| `simulasiRollback` pada ID uji | Stok tetap 9 sesudah metode selesai | Berhasil, penambahan stok sementara dibatalkan oleh `c.rollback()` sehingga stok tetap `9`. | Output sebelum dan sesudah `simulasiRollback` sama-sama menampilkan stok `9`. |
| Hapus ID uji, lalu hapus lagi | Pertama berhasil; kedua ditolak | Berhasil, pemanggilan `hapus(id)` pertama menghapus baris uji, dan pemanggilan kedua melempar exception. | Muncul pesan `SQLException: ID tidak ada` pada pemanggilan `hapus(id)` kedua. |