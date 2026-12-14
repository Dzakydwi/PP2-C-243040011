package inventaris.dao;

import inventaris.model.Barang;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementasi BarangDao berbasis memori (RAM) untuk pembuktian polimorfisme.
 */
public class InMemoryBarangDao implements BarangDao {

    private final Map<String, Barang> penyimpanan = new LinkedHashMap<>();

    public InMemoryBarangDao() {
        this(true);
    }

    public InMemoryBarangDao(boolean isiDataAwal) {
        if (isiDataAwal) {
            simpan(new Barang("BRG-001", "Laptop Asus Vivobook", "Elektronik", 5, new BigDecimal("8500000")));
            simpan(new Barang("BRG-002", "Pulpen Gel Hitam", "Alat Tulis", 40, new BigDecimal("5000")));
            simpan(new Barang("BRG-003", "Kertas A4 80gsm", "Perlengkapan", 15, new BigDecimal("55000")));
        }
    }

    private static String normalisasiKey(String kode) {
        return kode.trim().toLowerCase();
    }

    private static Barang salinBarang(Barang b) {
        return new Barang(b.getKode(), b.getNama(), b.getKategori(), b.getJumlah(), b.getHarga());
    }

    @Override
    public synchronized void simpan(Barang barang) {
        if (barang == null) {
            throw new IllegalArgumentException("Data barang tidak boleh null.");
        }
        String key = normalisasiKey(barang.getKode());
        if (penyimpanan.containsKey(key)) {
            throw new IllegalArgumentException(
                    "Kode barang '" + barang.getKode() + "' sudah terdaftar di penyimpanan memori.");
        }
        penyimpanan.put(key, salinBarang(barang));
    }

    @Override
    public synchronized void ubah(String kodeLama, Barang barangBaru) {
        if (kodeLama == null || kodeLama.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode barang lama tidak valid.");
        }
        if (barangBaru == null) {
            throw new IllegalArgumentException("Data barang tidak boleh null.");
        }

        String keyLama = normalisasiKey(kodeLama);
        if (!penyimpanan.containsKey(keyLama)) {
            throw new IllegalStateException(
                    "Data dengan kode '" + kodeLama + "' tidak ditemukan di penyimpanan memori.");
        }

        String keyBaru = normalisasiKey(barangBaru.getKode());
        if (!keyLama.equals(keyBaru) && penyimpanan.containsKey(keyBaru)) {
            throw new IllegalArgumentException(
                    "Kode barang '" + barangBaru.getKode() + "' sudah terdaftar di penyimpanan memori.");
        }

        penyimpanan.remove(keyLama);
        penyimpanan.put(keyBaru, salinBarang(barangBaru));
    }

    @Override
    public synchronized void hapus(String kode) {
        if (kode == null || kode.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode barang tidak valid.");
        }
        String key = normalisasiKey(kode);
        if (penyimpanan.remove(key) == null) {
            throw new IllegalStateException(
                    "Data dengan kode '" + kode + "' tidak ditemukan di penyimpanan memori.");
        }
    }

    @Override
    public synchronized Optional<Barang> cariBerdasarkanKode(String kode) {
        if (kode == null || kode.trim().isEmpty()) {
            return Optional.empty();
        }
        Barang ditemukan = penyimpanan.get(normalisasiKey(kode));
        return ditemukan == null ? Optional.empty() : Optional.of(salinBarang(ditemukan));
    }

    @Override
    public synchronized List<Barang> ambilSemua() {
        List<Barang> hasil = new ArrayList<>();
        for (Barang b : penyimpanan.values()) {
            hasil.add(salinBarang(b));
        }
        hasil.sort(Comparator.comparing(Barang::getKode, String.CASE_INSENSITIVE_ORDER));
        return hasil;
    }

    @Override
    public synchronized List<Barang> cariDaftar(String kataKunci) {
        String kunci = kataKunci == null ? "" : kataKunci.trim().toLowerCase();
        if (kunci.isEmpty()) {
            return ambilSemua();
        }
        List<Barang> hasil = new ArrayList<>();
        for (Barang b : penyimpanan.values()) {
            if (b.getKode().toLowerCase().contains(kunci)
                    || b.getNama().toLowerCase().contains(kunci)) {
                hasil.add(salinBarang(b));
            }
        }
        hasil.sort(Comparator.comparing(Barang::getKode, String.CASE_INSENSITIVE_ORDER));
        return hasil;
    }
}