package p11;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        int ambang = 5;
        if (args.length > 0) {
            try {
                ambang = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.println("Ambang harus berupa bilangan bulat.");
                return;
            }
        }

        if (ambang < 0) {
            System.err.println("Ambang stok tidak boleh negatif.");
            return;
        }

        String sql = "SELECT nama, stok FROM barang "
                + "WHERE stok < ? ORDER BY id";

        try (Connection c = Db.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, ambang);

            try (ResultSet rs = ps.executeQuery()) {
                boolean adaData = false;
                while (rs.next()) {
                    adaData = true;
                    System.out.println(rs.getString("nama") + " "
                            + rs.getInt("stok"));
                }
                if (!adaData) {
                    System.out.println("Tidak ada baris.");
                }
            }
        } catch (SQLException e) {
            System.err.println("Query gagal; SQLState=" + e.getSQLState()
                    + "; kode vendor=" + e.getErrorCode());
        } catch (IllegalStateException e) {
            System.err.println(e.getMessage());
        }
    }
}
