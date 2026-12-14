package p12;

import java.sql.SQLException;
import java.util.Arrays;

public class Main {
    public static void main(String[] args) throws Exception {
        BarangDAO dao = new BarangDAO();
        String nama = "Uji-" + System.currentTimeMillis();

        int id = dao.tambah(nama, 4);
        System.out.println("1. TAMBAH DATA");
        System.out.println("ID baru hasil tambah: " + id + " (Valid > 0: " + (id > 0) + ")");
        cetakDaftar(dao);

        try {
            System.out.println("\n2. UBAH DATA (ID: " + id + ")");
            dao.ubah(id, nama, 9);
            System.out.println("Stok sebelum simulasiRollback:");
            cetakDaftar(dao);

            System.out.println("\n3. SIMULASI ROLLBACK (ID: " + id + ")");
            dao.simulasiRollback(id);
            System.out.println("Stok sesudah simulasiRollback (harus tetap 9):");
            cetakDaftar(dao);

            System.out.println("\n4. UJI ID TIDAK DITEMUKAN (ID: 99999)");
            try {
                dao.ubah(99999, "Barang Fiktif", 5);
            } catch (SQLException e) {
                System.out.println("Berhasil ditolak saat ubah ID 99999" + e.getMessage());
            }

        } finally {
            System.out.println("\n5. UJI HAPUS DUA KALI (ID: " + id + ") ");
            dao.hapus(id);
            System.out.println("Hapus pertama berhasil untuk ID: " + id);

            try {
                dao.hapus(id);
            } catch (SQLException e) {
                System.out.println("Hapus kedua berhasil ditolak -> " + e.getMessage());
            }
        }
    }

    private static void cetakDaftar(BarangDAO dao) throws SQLException {
        for (Object[] baris : dao.semua()) {
            System.out.println(Arrays.toString(baris));
        }
    }
}