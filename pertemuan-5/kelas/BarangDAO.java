import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class BarangDAO {
    private static String validasi(String nama, int stok) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama wajib diisi.");
        }
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        }
        return nama.trim();
    }

    private static void validasiId(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID harus positif.");
        }
    }

    public long tambah(String nama, int stok) throws SQLException {
        String namaBersih = validasi(nama, stok);
        String sql = "INSERT INTO barang (nama, stok) VALUES (?, ?)";

        try (Connection koneksi = KoneksiDatabase.buka()) {
            koneksi.setAutoCommit(false);
            try {
                long id;
                try (PreparedStatement perintah = koneksi.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
                    perintah.setString(1, namaBersih);
                    perintah.setInt(2, stok);
                    if (perintah.executeUpdate() != 1) {
                        throw new SQLException("Penambahan bukan satu baris.");
                    }
                    try (ResultSet kunci = perintah.getGeneratedKeys()) {
                        if (!kunci.next()) {
                            throw new SQLException("ID baru tidak tersedia.");
                        }
                        id = kunci.getLong(1);
                    }
                }
                koneksi.commit();
                return id;
            } catch (SQLException | RuntimeException e) {
                rollbackDenganPenyebab(koneksi, e);
                throw e;
            }
        }
    }

    public List<Barang> semua() throws SQLException {
        List<Barang> hasil = new ArrayList<>();
        String sql = "SELECT id, nama, stok FROM barang ORDER BY id";
        try (Connection koneksi = KoneksiDatabase.buka();
             PreparedStatement perintah = koneksi.prepareStatement(sql);
             ResultSet baris = perintah.executeQuery()) {
            while (baris.next()) {
                hasil.add(new Barang(
                        baris.getLong("id"),
                        baris.getString("nama"),
                        baris.getInt("stok")));
            }
        }
        return hasil;
    }

    public int ubah(long id, String nama, int stok) throws SQLException {
        validasiId(id);
        String namaBersih = validasi(nama, stok);
        String sql = "UPDATE barang SET nama = ?, stok = ? WHERE id = ?";
        try (Connection koneksi = KoneksiDatabase.buka();
             PreparedStatement perintah = koneksi.prepareStatement(sql)) {
            perintah.setString(1, namaBersih);
            perintah.setInt(2, stok);
            perintah.setLong(3, id);
            return perintah.executeUpdate();
        }
    }

    public int hapus(long id) throws SQLException {
        validasiId(id);
        String sql = "DELETE FROM barang WHERE id = ?";
        try (Connection koneksi = KoneksiDatabase.buka();
             PreparedStatement perintah = koneksi.prepareStatement(sql)) {
            perintah.setLong(1, id);
            return perintah.executeUpdate();
        }
    }

    public int simulasiRollback(long id, int jumlahAmbil) throws SQLException {
        validasiId(id);
        if (jumlahAmbil <= 0) {
            throw new IllegalArgumentException("Jumlah ambil harus positif.");
        }

        String ubahSql = "UPDATE barang SET stok = stok - ? "
                + "WHERE id = ? AND stok >= ?";
        String bacaSql = "SELECT stok FROM barang WHERE id = ?";

        try (Connection koneksi = KoneksiDatabase.buka()) {
            koneksi.setAutoCommit(false);
            try {
                try (PreparedStatement ubah = koneksi.prepareStatement(ubahSql)) {
                    ubah.setInt(1, jumlahAmbil);
                    ubah.setLong(2, id);
                    ubah.setInt(3, jumlahAmbil);
                    if (ubah.executeUpdate() != 1) {
                        throw new IllegalArgumentException(
                                "Barang tidak ditemukan atau stok tidak cukup.");
                    }
                }

                int stokSementara;
                try (PreparedStatement baca = koneksi.prepareStatement(bacaSql)) {
                    baca.setLong(1, id);
                    try (ResultSet hasil = baca.executeQuery()) {
                        if (!hasil.next()) {
                            throw new SQLException("Barang simulasi tidak ditemukan.");
                        }
                        stokSementara = hasil.getInt("stok");
                    }
                }

                koneksi.rollback();
                return stokSementara;
            } catch (SQLException | RuntimeException e) {
                rollbackDenganPenyebab(koneksi, e);
                throw e;
            }
        }
    }

    private static void rollbackDenganPenyebab(
            Connection koneksi, Exception penyebab) {
        try {
            koneksi.rollback();
        } catch (SQLException gagalRollback) {
            penyebab.addSuppressed(gagalRollback);
        }
    }
}
