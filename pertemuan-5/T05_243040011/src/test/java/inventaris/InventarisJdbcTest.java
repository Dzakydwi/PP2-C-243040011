package inventaris;

import inventaris.dao.BarangDao;
import inventaris.dao.InMemoryBarangDao;
import inventaris.dao.JdbcBarangDao;
import inventaris.model.Barang;
import inventaris.service.InventarisService;
import inventaris.service.InventarisService.PersistenceException;
import inventaris.ui.BarangTableModel;
import java.math.BigDecimal;
import java.sql.DriverManager;
import java.util.List;

public class InventarisJdbcTest {
    private static final String KODE_UJI = "UJI-DAO-01";
    private static final String KODE_UJI_UBAH = "UJI-DAO-02";

    public static void main(String[] args) {
        // 1. Pengujian menggunakan implementasi JDBC (Database MySQL)
        InventarisService serviceJdbc = new InventarisService(new JdbcBarangDao());
        bersihkanDataUji(serviceJdbc);

        try {
            ujiMuatDataAwal(serviceJdbc);
            ujiSkenarioCrudDanPencarian(serviceJdbc, true);
            ujiPenolakanDuplikat(serviceJdbc);
            ujiDataTidakDitemukan(serviceJdbc);
            ujiKegagalanKoneksiTidakMengubahTableModel();
            System.out.println("[OK] Pengujian JdbcBarangDao berhasil.");
        } finally {
            bersihkanDataUji(serviceJdbc);
        }

        // 2. Pengujian skenario yang sama menggunakan implementasi Memori (Polimorfisme)
        InventarisService serviceMemori = new InventarisService(new InMemoryBarangDao());
        ujiSkenarioCrudDanPencarian(serviceMemori, false);
        ujiPenolakanDuplikat(serviceMemori);
        ujiDataTidakDitemukan(serviceMemori);
        System.out.println("[OK] Pengujian InMemoryBarangDao berhasil.");

        System.out.println("\nSEMUA PENGUJIAN DAO TUGAS 5 BERHASIL TANPA REGRESI.");
    }

    private static void ujiMuatDataAwal(InventarisService service) {
        List<Barang> semua = service.muatSemuaBarang();
        assertTrue(semua.size() >= 10, "Basis data harus berisi minimal 10 barang awal.");
    }

    private static void ujiSkenarioCrudDanPencarian(InventarisService service, boolean cekSesiBaruJdbc) {
        // 1. Insert dengan teks berisi apostrof
        Barang baru = new Barang(
                KODE_UJI,
                "Buku Panduan O'Reilly 'Java'",
                "Alat Tulis",
                3,
                new BigDecimal("120000.00"));
        service.tambah(baru);

        // 2. Verifikasi pencarian dan persistensi
        InventarisService sesiBaca = cekSesiBaruJdbc
                ? new InventarisService(new JdbcBarangDao())
                : service;

        assertTrue(sesiBaca.cariBerdasarkanKode(KODE_UJI).isPresent(),
                "Barang yang baru disimpan harus ditemukan lewat cariBerdasarkanKode.");

        List<Barang> hasilCari = sesiBaca.cariBarang("O'Reilly");
        assertTrue(hasilCari.stream().anyMatch(b -> b.getKode().equals(KODE_UJI)),
                "Barang dengan apostrof harus ditemukan melalui pencarian daftar.");

        // 3. Sinkronisasi ke TableModel
        BarangTableModel tableModel = new BarangTableModel();
        tableModel.setDaftarBarang(sesiBaca.muatSemuaBarang());
        assertTrue(tableModel.getDaftarBarang().stream().anyMatch(b -> b.getKode().equals(KODE_UJI)),
                "TableModel harus memuat data yang baru ditambahkan.");

        // 4. Update termasuk perubahan kode dan jumlah
        Barang diperbarui = new Barang(
                KODE_UJI_UBAH,
                "Buku Panduan O'Reilly Edisi 2",
                "Alat Tulis",
                5,
                new BigDecimal("150000.00"));
        sesiBaca.ubah(KODE_UJI, diperbarui);

        List<Barang> setelahUbah = sesiBaca.cariBarang(KODE_UJI_UBAH);
        assertEquals(1, setelahUbah.size(), "Data hasil ubah harus ditemukan dengan kode baru.");
        assertEquals(0, new BigDecimal("750000.00").compareTo(setelahUbah.get(0).getNilaiPersediaan()),
                "Nilai persediaan setelah ubah harus 5 x 150000 = 750000.");

        // 5. Delete dan verifikasi hilang dari penyimpanan
        sesiBaca.hapus(KODE_UJI_UBAH);
        assertTrue(sesiBaca.cariBerdasarkanKode(KODE_UJI_UBAH).isEmpty(),
                "Data yang sudah dihapus tidak boleh masih ada di penyimpanan.");
    }

    private static void ujiPenolakanDuplikat(InventarisService service) {
        List<Barang> semua = service.muatSemuaBarang();
        String kodeSudahAda = semua.get(0).getKode();
        int jumlahAwal = semua.size();

        boolean duplikatDitolak = false;
        try {
            service.tambah(new Barang(kodeSudahAda, "Barang Duplikat", "Elektronik", 1, BigDecimal.TEN));
        } catch (IllegalArgumentException e) {
            duplikatDitolak = true;
        }
        assertTrue(duplikatDitolak, "Insert kode duplikat harus ditolak pada " + service.getNamaImplementasiDao());
        assertEquals(jumlahAwal, service.muatSemuaBarang().size(),
                "Operasi gagal tidak boleh mengubah jumlah data.");
    }

    private static void ujiDataTidakDitemukan(InventarisService service) {
        String kodeFiktif = "KODE-TIDAK-ADA-999";

        assertTrue(service.cariBerdasarkanKode(kodeFiktif).isEmpty(),
                "Pencarian kode tidak ada harus mengembalikan Optional.empty().");

        boolean ubahDitolak = false;
        try {
            service.ubah(kodeFiktif, new Barang(kodeFiktif, "Fiktif", "Elektronik", 1, BigDecimal.TEN));
        } catch (IllegalStateException e) {
            ubahDitolak = true;
        }
        assertTrue(ubahDitolak, "Ubah data dengan kode tidak ditemukan harus ditolak.");

        boolean hapusDitolak = false;
        try {
            service.hapus(kodeFiktif);
        } catch (IllegalStateException e) {
            hapusDitolak = true;
        }
        assertTrue(hapusDitolak, "Hapus data dengan kode tidak ditemukan harus ditolak.");
    }

    private static void ujiKegagalanKoneksiTidakMengubahTableModel() {
        BarangTableModel tableModel = new BarangTableModel();
        Barang dataValid = new Barang("VALID-1", "Item Valid", "Elektronik", 2, BigDecimal.TEN);
        tableModel.setDaftarBarang(List.of(dataValid));

        BarangDao daoGagal = new JdbcBarangDao(() ->
                DriverManager.getConnection("jdbc:mysql://localhost:3306/database_tidak_ada_xyz", "root", ""));
        InventarisService serviceGagal = new InventarisService(daoGagal);

        boolean gagal = false;
        try {
            serviceGagal.tambah(new Barang("GAGAL-1", "Tidak Tersimpan", "Elektronik", 1, BigDecimal.TEN));
        } catch (PersistenceException e) {
            gagal = true;
        }
        assertTrue(gagal, "Koneksi ke database yang salah harus melempar PersistenceException.");
        assertEquals(1, tableModel.getRowCount(),
                "Saat operasi basis data gagal, TableModel tidak boleh berubah seolah tersimpan.");
        assertEquals("VALID-1", tableModel.getBarangAt(0).getKode(),
                "Isi TableModel harus tetap konsisten seperti sebelum operasi gagal.");
    }

    private static void bersihkanDataUji(InventarisService service) {
        for (String kode : new String[] { KODE_UJI, KODE_UJI_UBAH }) {
            try {
                service.hapus(kode);
            } catch (Exception ignored) {
                // Abaikan jika data uji memang belum ada
            }
        }
    }

    private static void assertTrue(boolean kondisi, String pesan) {
        if (!kondisi) {
            throw new AssertionError(pesan);
        }
    }

    private static void assertEquals(Object expected, Object actual, String pesan) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(pesan + " | Expected: " + expected + ", Actual: " + actual);
        }
    }
}