import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        BarangDAO dao = new BarangDAO();
        String nama = "Uji-" + System.currentTimeMillis();

        long id = dao.tambah(nama, 20);
        System.out.println("Tambah berhasil, ID baru: " + id);

        try {
            int barisUbah = dao.ubah(id, nama + "-Edit", 20);
            System.out.println("Baris diubah: " + barisUbah);

            int stokSementara = dao.simulasiRollback(id, 3);
            System.out.println("Stok sementara saat simulasiRollback(3): " + stokSementara);

            List<Barang> daftar = dao.semua();
            System.out.println("Daftar barang saat ini:");
            for (Barang b : daftar) {
                System.out.println(b.getId() + " | " + b.getNama() + " | stok=" + b.getStok());
            }
        } finally {
            int barisHapus = dao.hapus(id);
            System.out.println("Baris dihapus (ID " + id + "): " + barisHapus);
        }
    }
}
