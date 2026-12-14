package inventaris.service;

import inventaris.dao.BarangDao;
import inventaris.model.Barang;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class InventarisService {

    public static class PersistenceException extends RuntimeException {
        private final String sqlState;
        private final int errorCode;

        public PersistenceException(String message, SQLException cause) {
            super(message, cause);
            this.sqlState = cause.getSQLState();
            this.errorCode = cause.getErrorCode();
        }

        public PersistenceException(String message, Throwable cause) {
            super(message, cause);
            this.sqlState = "N/A";
            this.errorCode = -1;
        }

        public String getSqlState() {
            return sqlState;
        }

        public int getErrorCode() {
            return errorCode;
        }
    }

    private final BarangDao barangDao;

    public InventarisService(BarangDao barangDao) {
        this.barangDao = Objects.requireNonNull(barangDao, "BarangDao wajib disuntikkan.");
    }

    public String getNamaImplementasiDao() {
        return barangDao.getClass().getSimpleName();
    }

    public List<Barang> muatSemuaBarang() {
        try {
            return barangDao.ambilSemua();
        } catch (Exception e) {
            throw tanganiException("Gagal memuat data dari penyimpanan.", e);
        }
    }

    public Optional<Barang> cariBerdasarkanKode(String kode) {
        if (kode == null || kode.trim().isEmpty()) {
            return Optional.empty();
        }
        try {
            return barangDao.cariBerdasarkanKode(kode.trim());
        } catch (Exception e) {
            throw tanganiException("Gagal mencari data berdasarkan kode.", e);
        }
    }

    public List<Barang> cariBarang(String kataKunci) {
        String bersih = kataKunci == null ? "" : kataKunci.trim();
        if (bersih.isEmpty()) {
            return muatSemuaBarang();
        }
        try {
            return barangDao.cariDaftar(bersih);
        } catch (Exception e) {
            throw tanganiException("Gagal mencari data pada penyimpanan.", e);
        }
    }

    public void tambah(Barang barang) {
        if (barang == null) {
            throw new IllegalArgumentException("Data barang tidak boleh null.");
        }
        try {
            barangDao.simpan(barang);
        } catch (Exception e) {
            throw tanganiException("Gagal menyimpan data baru.", e);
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
            barangDao.ubah(kodeLama.trim(), barangBaru);
        } catch (Exception e) {
            throw tanganiException("Gagal memperbarui data barang.", e);
        }
    }

    public void hapus(String kode) {
        if (kode == null || kode.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode barang tidak valid.");
        }
        try {
            barangDao.hapus(kode.trim());
        } catch (Exception e) {
            throw tanganiException("Gagal menghapus data barang.", e);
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

    private static RuntimeException tanganiException(String pesanAwal, Exception e) {
        if (e instanceof RuntimeException re) {
            return re;
        }
        if (e instanceof SQLException sqlEx) {
            String detail = pesanAwal + " Periksa koneksi MySQL, konfigurasi environment, "
                    + "dan skema tabel (SQLState=" + sqlEx.getSQLState()
                    + ", kode=" + sqlEx.getErrorCode() + ").";
            return new PersistenceException(detail, sqlEx);
        }
        return new PersistenceException(pesanAwal + " (" + e.getMessage() + ")", e);
    }
}