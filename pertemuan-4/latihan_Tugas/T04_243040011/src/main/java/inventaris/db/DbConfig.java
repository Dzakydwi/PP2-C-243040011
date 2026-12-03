package inventaris.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Penyedia koneksi JDBC berbasis environment variable agar kredensial tidak
 * ditulis langsung di dalam kode sumber.
 */
public final class DbConfig {
    private DbConfig() {
    }

    private static String wajibEnv(String nama) {
        String nilai = System.getenv(nama);
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new IllegalStateException(
                    "Konfigurasi environment belum diisi: " + nama);
        }
        return nilai;
    }

    public static Connection bukaKoneksi() throws SQLException {
        String url = wajibEnv("PP2_DB_URL");
        String user = wajibEnv("PP2_DB_USER");
        String password = System.getenv("PP2_DB_PASSWORD");
        if (password == null) {
            // Di Windows (VS Code / PowerShell / CMD), env var kosong "" sering dianggap null
            password = "";
        }

        return DriverManager.getConnection(url, user, password);
    }
}
