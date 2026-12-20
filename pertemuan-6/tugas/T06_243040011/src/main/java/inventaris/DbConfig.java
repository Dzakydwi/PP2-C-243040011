/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package inventaris;

/**
 *
 * @author Dzaky
 */
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DbConfig {

    private DbConfig() {
    }

    private static String ambilEnv(String namaVar, boolean bolehKosong) {
        String nilai = System.getenv(namaVar);
        if (nilai == null || (!bolehKosong && nilai.trim().isEmpty())) {
            throw new IllegalStateException("Environment variable belum diatur: " + namaVar);
        }
        return nilai;
    }

    public static Connection bukaKoneksi() throws SQLException {
    String url = ambilEnv("PP2_DB_URL", false);
    String user = ambilEnv("PP2_DB_USER", false);
    String rawPassword = ambilEnv("PP2_DB_PASSWORD", true);
    String password = ("KOSONG".equalsIgnoreCase(rawPassword.trim()) || "EMPTY".equalsIgnoreCase(rawPassword.trim()))
            ? ""
            : rawPassword;
    return DriverManager.getConnection(url, user, password);
}}