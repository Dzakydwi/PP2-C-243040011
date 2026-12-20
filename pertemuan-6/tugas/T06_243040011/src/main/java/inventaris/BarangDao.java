/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package inventaris;

/**
 *
 * @author Dzaky
 */
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface BarangDao {
    void simpan(Barang barang) throws SQLException;
    int ubah(Barang barang) throws SQLException;
    int hapus(String kode) throws SQLException;
    Optional<Barang> cariBerdasarkanKode(String kode) throws SQLException;
    List<Barang> ambilSemua() throws SQLException;
    List<Barang> cari(String kataKunci) throws SQLException;
    /** Data laporan: kategori null/kosong = semua kategori. Urut berdasarkan kode. */
    List<Barang> ambilBerdasarkanKategori(String kategori) throws SQLException;
}
