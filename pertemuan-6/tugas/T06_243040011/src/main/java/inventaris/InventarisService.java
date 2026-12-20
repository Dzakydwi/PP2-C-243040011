package inventaris;

/**
 *
 * @author Dzaky
 */
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class InventarisService {

    private final BarangDao barangDao;

    public InventarisService(BarangDao barangDao) {
        if (barangDao == null) {
            throw new IllegalArgumentException("BarangDao tidak boleh null.");
        }
        this.barangDao = barangDao;
    }

    public List<Barang> muatSemuaBarang() throws SQLException {
        return barangDao.ambilSemua();
    }

    public List<Barang> cariBarang(String kataKunci) throws SQLException {
        return barangDao.cari(kataKunci);
    }

    public Optional<Barang> cariBerdasarkanKode(String kode) throws SQLException {
        if (kode == null || kode.trim().isEmpty()) {
            return Optional.empty();
        }
        return barangDao.cariBerdasarkanKode(kode.trim());
    }

    public LaporanInventaris buatLaporanInventaris(String kategori) throws SQLException {
        String param = (kategori == null || kategori.trim().isEmpty()) ? null : kategori.trim();
        return new LaporanInventaris(param, java.time.LocalDateTime.now(), barangDao.ambilBerdasarkanKategori(param));
    }

    public void tambahBarang(Barang barang) throws SQLException {
        if (barang == null) {
            throw new IllegalArgumentException("Data barang tidak boleh kosong.");
        }
        if (barangDao.cariBerdasarkanKode(barang.getKode()).isPresent()) {
            throw new IllegalArgumentException("Kode barang '" + barang.getKode() + "' sudah terdaftar.");
        }
        barangDao.simpan(barang);
    }

    public int ubahBarang(String kode, String nama, String kategori, int jumlah, double harga) throws SQLException {
        Barang barangDiperbarui = new Barang(kode, nama, kategori, jumlah, harga);
        return barangDao.ubah(barangDiperbarui);
    }

    public int hapusBarang(String kode) throws SQLException {
        if (kode == null || kode.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode barang wajib dipilih.");
        }
        return barangDao.hapus(kode.trim());
    }
}
