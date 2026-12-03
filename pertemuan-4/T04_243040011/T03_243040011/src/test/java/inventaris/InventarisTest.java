package inventaris;

import inventaris.model.Barang;
import inventaris.service.InventarisService;
import inventaris.ui.BarangTableModel;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

/**
 * Pengujian terautomasi untuk model Barang, InventarisService, dan BarangTableModel.
 */
public class InventarisTest {
    public static void main(String[] args) {
        ujiDataAwalMinimal10BarangDan3Kategori();
        ujiPerhitunganNilaiPersediaan();
        ujiTambahDanPenolakanDuplikat();
        ujiValidasiNegatifDanKosong();
        ujiUbahDanHapusSertaSinkronisasiTableModel();
        System.out.println("SEMUA PENGUJIAN TUGAS 3 BERHASIL.");
    }

    private static void ujiDataAwalMinimal10BarangDan3Kategori() {
        InventarisService service = new InventarisService();
        service.isiDataAwal();

        assertTrue(service.getJumlahJenisBarang() >= 10,
                "Jumlah data awal harus minimal 10 barang.");

        Set<String> kategori = new HashSet<>();
        for (Barang b : service.getSemuaBarang()) {
            kategori.add(b.getKategori());
        }
        assertTrue(kategori.size() >= 3,
                "Harus terdapat minimal 3 kategori berbeda.");
    }

    private static void ujiPerhitunganNilaiPersediaan() {
        Barang b = new Barang("TST-001", "Barang Uji", "Elektronik", 4, new BigDecimal("150000"));
        assertEquals(new BigDecimal("600000"), b.getNilaiPersediaan(),
                "Nilai persediaan harus jumlah x harga.");

        Barang nol = new Barang("TST-002", "Stok Kosong", "Alat Tulis", 0, new BigDecimal("5000"));
        assertEquals(BigDecimal.ZERO, nol.getNilaiPersediaan(),
                "Nilai persediaan dengan jumlah 0 harus 0.");
    }

    private static void ujiTambahDanPenolakanDuplikat() {
        InventarisService service = new InventarisService();
        service.isiDataAwal();
        int awal = service.getJumlahJenisBarang();

        service.tambah(new Barang("BARU-01", "Proyektor", "Elektronik", 2, new BigDecimal("3500000")));
        assertEquals(awal + 1, service.getJumlahJenisBarang(),
                "Tambah barang baru harus menambah jumlah data.");

        boolean duplikatDitolak = false;
        try {
            service.tambah(new Barang("baru-01", "Proyektor Duplikat", "Elektronik", 1, new BigDecimal("1000")));
        } catch (IllegalArgumentException e) {
            duplikatDitolak = true;
        }
        assertTrue(duplikatDitolak, "Kode duplikat (case-insensitive) harus ditolak.");
    }

    private static void ujiValidasiNegatifDanKosong() {
        assertThrowsIllegalArg(() ->
                new Barang("   ", "Nama", "Kategori", 1, BigDecimal.TEN),
                "Kode kosong harus ditolak.");
        assertThrowsIllegalArg(() ->
                new Barang("K01", "", "Kategori", 1, BigDecimal.TEN),
                "Nama kosong harus ditolak.");
        assertThrowsIllegalArg(() ->
                new Barang("K01", "Nama", " ", 1, BigDecimal.TEN),
                "Kategori kosong harus ditolak.");
        assertThrowsIllegalArg(() ->
                new Barang("K01", "Nama", "Kategori", -1, BigDecimal.TEN),
                "Jumlah negatif harus ditolak.");
        assertThrowsIllegalArg(() ->
                new Barang("K01", "Nama", "Kategori", 1, new BigDecimal("-1")),
                "Harga negatif harus ditolak.");
    }

    private static void ujiUbahDanHapusSertaSinkronisasiTableModel() {
        InventarisService service = new InventarisService();
        service.isiDataAwal();
        BarangTableModel model = new BarangTableModel(service);

        int jumlahAwal = model.getRowCount();
        assertEquals(6, model.getColumnCount(), "TableModel harus memiliki 6 kolom.");

        // Ubah baris 0 dengan mempertahankan kode yang sama
        Barang baru = new Barang("ELK-001", "Laptop Kerja Pro", "Elektronik", 5, new BigDecimal("8000000"));
        model.ubahBarang(0, baru);
        assertEquals("Laptop Kerja Pro", model.getValueAt(0, 1), "Nama pada TableModel harus terbarui.");
        assertEquals(new BigDecimal("40000000"), model.getValueAt(0, 5),
                "Nilai persediaan pada TableModel harus ikut terbarui.");

        // Tolak ubah jika memakai kode milik baris lain (baris 1 = ELK-002)
        boolean ubahDuplikatDitolak = false;
        try {
            model.ubahBarang(0, new Barang("ELK-002", "Laptop", "Elektronik", 1, BigDecimal.TEN));
        } catch (IllegalArgumentException e) {
            ubahDuplikatDitolak = true;
        }
        assertTrue(ubahDuplikatDitolak, "Ubah ke kode milik baris lain harus ditolak.");

        // Hapus baris 0
        model.hapusBarang(0);
        assertEquals(jumlahAwal - 1, model.getRowCount(), "Hapus harus mengurangi jumlah baris TableModel.");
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

    private static void assertThrowsIllegalArg(Runnable aksi, String pesan) {
        boolean dilempar = false;
        try {
            aksi.run();
        } catch (IllegalArgumentException e) {
            dilempar = true;
        }
        assertTrue(dilempar, pesan);
    }
}
