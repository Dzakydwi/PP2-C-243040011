package p11;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Db {
    private Db() { }

    private static String wajibEnv(String nama, boolean bolehKosong) {
        String nilai = System.getenv(nama);
        if (nilai == null || (!bolehKosong && nilai.trim().isEmpty())) {
            throw new IllegalStateException(
                    "Konfigurasi environment belum diisi: " + nama);
        }
        return nilai;
    }

    public static Connection buka() throws SQLException {
        String url = wajibEnv("PP2_DB_URL", false);
        String user = wajibEnv("PP2_DB_USER", false);
        String password = wajibEnv("PP2_DB_PASSWORD", true);

        return DriverManager.getConnection(url, user, password);
    }
}
