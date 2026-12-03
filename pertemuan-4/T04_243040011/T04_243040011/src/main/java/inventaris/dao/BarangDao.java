package inventaris.dao;

import inventaris.db.DbConfig;
import inventaris.model.Barang;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO JDBC untuk operasi CRUD dan pencarian pada tabel barang.
 */
public class BarangDao {

    @FunctionalInterface
    public interface ConnectionSupplier {
        Connection get() throws SQLException;
    }

    private final ConnectionSupplier connectionSupplier;

    public BarangDao() {
        this(DbConfig::bukaKoneksi);
    }

    public BarangDao(ConnectionSupplier connectionSupplier) {
        this.connectionSupplier = connectionSupplier;
    }

    public List<Barang> findAll() throws SQLException {
        String sql = "SELECT kode, nama, kategori, jumlah, harga "
                + "FROM barang ORDER BY kode";

        List<Barang> hasil = new ArrayList<>();
        try (Connection koneksi = connectionSupplier.get();
             PreparedStatement ps = koneksi.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(mapBaris(rs));
            }
        }
        return hasil;
    }

    public List<Barang> searchByKodeOrNama(String kataKunci) throws SQLException {
        String pola = "%" + escapeLike(kataKunci == null ? "" : kataKunci.trim()) + "%";
        String sql = "SELECT kode, nama, kategori, jumlah, harga "
                + "FROM barang "
                + "WHERE kode LIKE ? ESCAPE '!' OR nama LIKE ? ESCAPE '!' "
                + "ORDER BY kode";

        List<Barang> hasil = new ArrayList<>();
        try (Connection koneksi = connectionSupplier.get();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, pola);
            ps.setString(2, pola);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapBaris(rs));
                }
            }
        }
        return hasil;
    }

    public void insert(Barang barang) throws SQLException {
        String sql = "INSERT INTO barang (kode, nama, kategori, jumlah, harga) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection koneksi = connectionSupplier.get();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, barang.getKode());
            ps.setString(2, barang.getNama());
            ps.setString(3, barang.getKategori());
            ps.setInt(4, barang.getJumlah());
            ps.setBigDecimal(5, barang.getHarga());

            int terdampak = ps.executeUpdate();
            if (terdampak != 1) {
                throw new SQLException("Penyimpanan barang gagal (baris terdampak=" + terdampak + ").");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw terjemahkanConstraint(barang.getKode(), e);
        }
    }

    public void update(String kodeLama, Barang barangBaru) throws SQLException {
        String sql = "UPDATE barang "
                + "SET kode = ?, nama = ?, kategori = ?, jumlah = ?, harga = ? "
                + "WHERE kode = ?";

        try (Connection koneksi = connectionSupplier.get();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, barangBaru.getKode());
            ps.setString(2, barangBaru.getNama());
            ps.setString(3, barangBaru.getKategori());
            ps.setInt(4, barangBaru.getJumlah());
            ps.setBigDecimal(5, barangBaru.getHarga());
            ps.setString(6, kodeLama);

            int terdampak = ps.executeUpdate();
            if (terdampak == 0) {
                throw new IllegalStateException(
                        "Data dengan kode '" + kodeLama + "' tidak ditemukan di basis data.");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw terjemahkanConstraint(barangBaru.getKode(), e);
        }
    }

    public void delete(String kode) throws SQLException {
        String sql = "DELETE FROM barang WHERE kode = ?";

        try (Connection koneksi = connectionSupplier.get();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, kode);

            int terdampak = ps.executeUpdate();
            if (terdampak == 0) {
                throw new IllegalStateException(
                        "Data dengan kode '" + kode + "' tidak ditemukan di basis data.");
            }
        }
    }

    private static Barang mapBaris(ResultSet rs) throws SQLException {
        String kode = rs.getString("kode");
        String nama = rs.getString("nama");
        String kategori = rs.getString("kategori");
        int jumlah = rs.getInt("jumlah");
        BigDecimal harga = rs.getBigDecimal("harga");
        return new Barang(kode, nama, kategori, jumlah, harga);
    }

    private static String escapeLike(String teks) {
        return teks.replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
    }

    private static IllegalArgumentException terjemahkanConstraint(
            String kode, SQLIntegrityConstraintViolationException e) {
        if (e.getErrorCode() == 1062 || "23000".equals(e.getSQLState())) {
            return new IllegalArgumentException(
                    "Kode barang '" + kode + "' sudah terdaftar di basis data.");
        }
        return new IllegalArgumentException(
                "Data melanggar batasan tabel basis data (SQLState=" + e.getSQLState() + ").");
    }
}
