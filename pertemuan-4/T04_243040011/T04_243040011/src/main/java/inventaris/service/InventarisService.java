package inventaris.service;

import inventaris.dao.BarangDao;
import inventaris.model.Barang;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Lapisan layanan yang menjembatani antarmuka Swing dengan BarangDao berbasis JDBC.
 */
public class InventarisService {

    public static class PersistenceException extends RuntimeException {
        private final String sqlState;
        private final int errorCode;

        public PersistenceException(String message, SQLException cause) {
            super(message, cause);
            this.sqlState = cause.getSQLState();
            this.errorCode = cause.getErrorCode();
        }

        public String getSqlState() {
            return sqlState;
        }

        public int getErrorCode() {
            return errorCode;
        }
    }

    private final BarangDao barangDao;

    public InventarisService() {
        this(new BarangDao());
    }

    public InventarisService(BarangDao barangDao) {
        this.barangDao = barangDao;
    }

    public List<Barang> muatSemuaBarang() {
        try {
            return barangDao.findAll();
        } catch (SQLException e) {
            throw bungkusErrorDb("Gagal memuat data dari basis data.", e);
        }
    }

    public List<Barang> cariBarang(String kataKunci) {
        String bersih = kataKunci == null ? "" : kataKunci.trim();
        if (bersih.isEmpty()) {
            return muatSemuaBarang();
        }
        try {
            return barangDao.searchByKodeOrNama(bersih);
        } catch (SQLException e) {
            throw bungkusErrorDb("Gagal mencari data pada basis data.", e);
        }
    }

    public void tambah(Barang barang) {
        if (barang == null) {
            throw new IllegalArgumentException("Data barang tidak boleh null.");
        }
        try {
            barangDao.insert(barang);
        } catch (SQLException e) {
            throw bungkusErrorDb("Gagal menyimpan data baru ke basis data.", e);
        }
    }

    public void ubah(String kodeLama, Barang barangBaru) {
        if (kodeLama == null || kodeLama.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode barang lama tidak valid.");
        }
        if (barangBaru == null) {
            throw new IllegalArgumentException("Data barang tidak boleh null.");
        }
        try {
            barangDao.update(kodeLama.trim(), barangBaru);
        } catch (SQLException e) {
            throw bungkusErrorDb("Gagal memperbarui data di basis data.", e);
        }
    }

    public void hapus(String kode) {
        if (kode == null || kode.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode barang tidak valid.");
        }
        try {
            barangDao.delete(kode.trim());
        } catch (SQLException e) {
            throw bungkusErrorDb("Gagal menghapus data dari basis data.", e);
        }
    }

    public int hitungTotalUnit(List<Barang> daftar) {
        int total = 0;
        for (Barang barang : daftar) {
            total += barang.getJumlah();
        }
        return total;
    }

    public BigDecimal hitungTotalNilaiPersediaan(List<Barang> daftar) {
        BigDecimal total = BigDecimal.ZERO;
        for (Barang barang : daftar) {
            total = total.add(barang.getNilaiPersediaan());
        }
        return total;
    }

    private static PersistenceException bungkusErrorDb(String pesanAwal, SQLException e) {
        String detail = pesanAwal + " Periksa koneksi MySQL, konfigurasi environment, "
                + "dan skema tabel (SQLState=" + e.getSQLState()
                + ", kode=" + e.getErrorCode() + ").";
        return new PersistenceException(detail, e);
    }
}
