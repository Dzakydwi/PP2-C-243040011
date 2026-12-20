package inventaris;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author Dzaky
 */
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class JdbcBarangDao implements BarangDao {

    @Override
    public void simpan(Barang barang) throws SQLException {
        String sql = "INSERT INTO barang (kode, nama, kategori, jumlah, harga) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DbConfig.bukaKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, barang.getKode());
            ps.setString(2, barang.getNama());
            ps.setString(3, barang.getKategori());
            ps.setInt(4, barang.getJumlah());
            ps.setDouble(5, barang.getHarga());
            ps.executeUpdate();
        }
    }

    @Override
    public int ubah(Barang barang) throws SQLException {
        String sql = "UPDATE barang SET nama = ?, kategori = ?, jumlah = ?, harga = ? WHERE kode = ?";
        try (Connection conn = DbConfig.bukaKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, barang.getNama());
            ps.setString(2, barang.getKategori());
            ps.setInt(3, barang.getJumlah());
            ps.setDouble(4, barang.getHarga());
            ps.setString(5, barang.getKode());
            return ps.executeUpdate();
        }
    }

    @Override
    public int hapus(String kode) throws SQLException {
        String sql = "DELETE FROM barang WHERE kode = ?";
        try (Connection conn = DbConfig.bukaKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode);
            return ps.executeUpdate();
        }
    }

    @Override
    public Optional<Barang> cariBerdasarkanKode(String kode) throws SQLException {
        String sql = "SELECT kode, nama, kategori, jumlah, harga FROM barang WHERE kode = ?";
        try (Connection conn = DbConfig.bukaKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public List<Barang> ambilSemua() throws SQLException {
        String sql = "SELECT kode, nama, kategori, jumlah, harga FROM barang ORDER BY kode";
        List<Barang> hasil = new ArrayList<>();
        try (Connection conn = DbConfig.bukaKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(mapRow(rs));
            }
        }
        return hasil;
    }

    @Override
    public List<Barang> cari(String kataKunci) throws SQLException {
        String key = kataKunci == null ? "" : kataKunci.trim();
        if (key.isEmpty()) {
            return ambilSemua();
        }
        String pola = "%" + key.toLowerCase(Locale.ROOT) + "%";
        String sql = "SELECT kode, nama, kategori, jumlah, harga FROM barang "
                + "WHERE LOWER(kode) LIKE ? OR LOWER(nama) LIKE ? ORDER BY kode";
        List<Barang> hasil = new ArrayList<>();
        try (Connection conn = DbConfig.bukaKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pola);
            ps.setString(2, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapRow(rs));
                }
            }
        }
        return hasil;
    }

    @Override
    public List<Barang> ambilBerdasarkanKategori(String kategori) throws SQLException {
        if (kategori == null || kategori.trim().isEmpty()) {
            return ambilSemua();
        }
        String sql = "SELECT kode, nama, kategori, jumlah, harga FROM barang WHERE kategori = ? ORDER BY kode";
        List<Barang> hasil = new ArrayList<>();
        try (Connection conn = DbConfig.bukaKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kategori.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapRow(rs));
                }
            }
        }
        return hasil;
    }

    private Barang mapRow(ResultSet rs) throws SQLException {
        return new Barang(
                rs.getString("kode"),
                rs.getString("nama"),
                rs.getString("kategori"),
                rs.getInt("jumlah"),
                rs.getDouble("harga")
        );
    }
}