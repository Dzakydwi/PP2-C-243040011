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
import java.util.Optional;

public class JdbcBarangDao implements BarangDao {

    @FunctionalInterface
    public interface ConnectionSupplier {
        Connection get() throws SQLException;
    }

    private final ConnectionSupplier connectionSupplier;

    public JdbcBarangDao() {
        this(DbConfig::bukaKoneksi);
    }

    public JdbcBarangDao(ConnectionSupplier connectionSupplier) {
        this.connectionSupplier = connectionSupplier;
    }

    @Override
    public List<Barang> ambilSemua() throws SQLException {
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

    @Override
    public Optional<Barang> cariBerdasarkanKode(String kode) throws SQLException {
        if (kode == null || kode.trim().isEmpty()) {
            return Optional.empty();
        }
        String sql = "SELECT kode, nama, kategori, jumlah, harga "
                + "FROM barang WHERE kode = ?";

        try (Connection koneksi = connectionSupplier.get();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, kode.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapBaris(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Barang> cariDaftar(String kataKunci) throws SQLException {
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

    @Override
    public void simpan(Barang barang) throws SQLException {
        if (barang == null) {
            throw new IllegalArgumentException("Data barang tidak boleh null.");
        }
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

    @Override
    public void ubah(String kodeLama, Barang barangBaru) throws SQLException {
        if (kodeLama == null || kodeLama.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode barang lama tidak valid.");
        }
        if (barangBaru == null) {
            throw new IllegalArgumentException("Data barang tidak boleh null.");
        }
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
            ps.setString(6, kodeLama.trim());

            int terdampak = ps.executeUpdate();
            if (terdampak == 0) {
                throw new IllegalStateException(
                        "Data dengan kode '" + kodeLama + "' tidak ditemukan di basis data.");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw terjemahkanConstraint(barangBaru.getKode(), e);
        }
    }

    @Override
    public void hapus(String kode) throws SQLException {
        if (kode == null || kode.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode barang tidak valid.");
        }
        String sql = "DELETE FROM barang WHERE kode = ?";

        try (Connection koneksi = connectionSupplier.get();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, kode.trim());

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