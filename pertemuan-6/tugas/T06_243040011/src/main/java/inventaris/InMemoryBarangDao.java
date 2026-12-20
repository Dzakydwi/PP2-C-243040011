/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package inventaris;

/**
 *
 * @author Dzaky
 */
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class InMemoryBarangDao implements BarangDao {

    private final Map<String, Barang> penyimpanan = new LinkedHashMap<>();

    @Override
    public void simpan(Barang barang) {
        if (penyimpanan.containsKey(barang.getKode())) {
            throw new IllegalArgumentException("Kode barang sudah terdaftar: " + barang.getKode());
        }
        penyimpanan.put(barang.getKode(), salin(barang));
    }

    @Override
    public int ubah(Barang barang) {
        if (!penyimpanan.containsKey(barang.getKode())) {
            return 0;
        }
        penyimpanan.put(barang.getKode(), salin(barang));
        return 1;
    }

    @Override
    public int hapus(String kode) {
        if (kode == null || !penyimpanan.containsKey(kode)) {
            return 0;
        }
        penyimpanan.remove(kode);
        return 1;
    }

    @Override
    public Optional<Barang> cariBerdasarkanKode(String kode) {
        if (kode == null) {
            return Optional.empty();
        }
        Barang ditemukan = penyimpanan.get(kode.trim());
        return ditemukan == null ? Optional.empty() : Optional.of(salin(ditemukan));
    }

    @Override
    public List<Barang> ambilSemua() {
        List<Barang> daftar = new ArrayList<>();
        for (Barang b : penyimpanan.values()) {
            daftar.add(salin(b));
        }
        daftar.sort(Comparator.comparing(Barang::getKode));
        return daftar;
    }

    @Override
    public List<Barang> cari(String kataKunci) {
        String key = kataKunci == null ? "" : kataKunci.trim().toLowerCase(Locale.ROOT);
        List<Barang> hasil = new ArrayList<>();
        for (Barang b : penyimpanan.values()) {
            if (key.isEmpty()
                    || b.getKode().toLowerCase(Locale.ROOT).contains(key)
                    || b.getNama().toLowerCase(Locale.ROOT).contains(key)) {
                hasil.add(salin(b));
            }
        }
        hasil.sort(Comparator.comparing(Barang::getKode));
        return hasil;
    }

    @Override
    public List<Barang> ambilBerdasarkanKategori(String kategori) {
        if (kategori == null || kategori.trim().isEmpty()) {
            return ambilSemua();
        }
        String key = kategori.trim();
        List<Barang> hasil = new ArrayList<>();
        for (Barang b : penyimpanan.values()) {
            if (b.getKategori().equalsIgnoreCase(key)) {
                hasil.add(salin(b));
            }
        }
        hasil.sort(Comparator.comparing(Barang::getKode));
        return hasil;
    }

    private Barang salin(Barang sumber) {
        return new Barang(
                sumber.getKode(),
                sumber.getNama(),
                sumber.getKategori(),
                sumber.getJumlah(),
                sumber.getHarga()
        );
    }
}