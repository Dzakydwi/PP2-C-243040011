package inventaris.dao;

import inventaris.model.Barang;
import java.util.List;
import java.util.Optional;

public interface BarangDao {
    void simpan(Barang barang) throws Exception;

    void ubah(String kodeLama, Barang barangBaru) throws Exception;

    void hapus(String kode) throws Exception;

    Optional<Barang> cariBerdasarkanKode(String kode) throws Exception;

    List<Barang> ambilSemua() throws Exception;

    List<Barang> cariDaftar(String kataKunci) throws Exception;
}