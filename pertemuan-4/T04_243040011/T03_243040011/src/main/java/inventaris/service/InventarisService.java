package inventaris.service;

import inventaris.model.Barang;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Mengelola koleksi data Barang di memori beserta aturan validasi keunikan kode.
 */
public class InventarisService {
    private final List<Barang> daftarBarang = new ArrayList<>();

    public List<Barang> getSemuaBarang() {
        return Collections.unmodifiableList(daftarBarang);
    }

    public int getJumlahJenisBarang() {
        return daftarBarang.size();
    }

    public Barang getBarangPadaIndeks(int index) {
        if (index < 0 || index >= daftarBarang.size()) {
            throw new IndexOutOfBoundsException("Indeks barang tidak valid: " + index);
        }
        return daftarBarang.get(index);
    }

    public boolean kodeSudahAda(String kode, int abaikanIndeks) {
        if (kode == null) {
            return false;
        }
        String kodeTrim = kode.trim();
        for (int i = 0; i < daftarBarang.size(); i++) {
            if (i == abaikanIndeks) {
                continue;
            }
            if (daftarBarang.get(i).getKode().equalsIgnoreCase(kodeTrim)) {
                return true;
            }
        }
        return false;
    }

    public int tambah(Barang barang) {
        if (barang == null) {
            throw new IllegalArgumentException("Data barang tidak boleh null.");
        }
        if (kodeSudahAda(barang.getKode(), -1)) {
            throw new IllegalArgumentException(
                    "Kode barang '" + barang.getKode() + "' sudah terdaftar.");
        }
        daftarBarang.add(barang);
        return daftarBarang.size() - 1;
    }

    public void ubah(int index, Barang barangBaru) {
        if (index < 0 || index >= daftarBarang.size()) {
            throw new IndexOutOfBoundsException("Baris yang dipilih tidak valid.");
        }
        if (barangBaru == null) {
            throw new IllegalArgumentException("Data barang tidak boleh null.");
        }
        if (kodeSudahAda(barangBaru.getKode(), index)) {
            throw new IllegalArgumentException(
                    "Kode barang '" + barangBaru.getKode() + "' sudah digunakan oleh barang lain.");
        }
        daftarBarang.set(index, barangBaru);
    }

    public Barang hapus(int index) {
        if (index < 0 || index >= daftarBarang.size()) {
            throw new IndexOutOfBoundsException("Baris yang dipilih tidak valid.");
        }
        return daftarBarang.remove(index);
    }

    public int hitungTotalUnit() {
        int total = 0;
        for (Barang barang : daftarBarang) {
            total += barang.getJumlah();
        }
        return total;
    }

    public BigDecimal hitungTotalNilaiPersediaan() {
        BigDecimal total = BigDecimal.ZERO;
        for (Barang barang : daftarBarang) {
            total = total.add(barang.getNilaiPersediaan());
        }
        return total;
    }

    /**
     * Mengisi 10 data barang awal dengan 3 kategori sesuai kebutuhan pengujian Bagian 2.
     */
    public void isiDataAwal() {
        daftarBarang.clear();
        tambah(new Barang("ELK-001", "Laptop Kerja 14\"", "Elektronik", 4, new BigDecimal("7500000")));
        tambah(new Barang("ELK-002", "Mouse Wireless", "Elektronik", 15, new BigDecimal("125000")));
        tambah(new Barang("ELK-003", "Keyboard Mekanikal", "Elektronik", 8, new BigDecimal("450000")));
        tambah(new Barang("ELK-004", "Monitor LED 24\"", "Elektronik", 5, new BigDecimal("1850000")));
        tambah(new Barang("ATK-001", "Kertas A4 80gsm (Rim)", "Alat Tulis", 25, new BigDecimal("52000")));
        tambah(new Barang("ATK-002", "Pulpen Gel Hitam (Box)", "Alat Tulis", 18, new BigDecimal("36000")));
        tambah(new Barang("ATK-003", "Spidol Whiteboard", "Alat Tulis", 30, new BigDecimal("11000")));
        tambah(new Barang("PRL-001", "Kursi Ergonomis", "Perlengkapan", 6, new BigDecimal("1250000")));
        tambah(new Barang("PRL-002", "Meja Kerja Minimalis", "Perlengkapan", 3, new BigDecimal("1600000")));
        tambah(new Barang("PRL-003", "Rak Arsip Besi", "Perlengkapan", 2, new BigDecimal("980000")));
    }
}
