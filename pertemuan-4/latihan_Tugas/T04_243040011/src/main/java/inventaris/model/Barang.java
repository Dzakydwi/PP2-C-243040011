package inventaris.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Merepresentasikan satu item barang pada aplikasi Inventaris Barang.
 */
public class Barang {
    private String kode;
    private String nama;
    private String kategori;
    private int jumlah;
    private BigDecimal harga;

    public Barang(String kode, String nama, String kategori, int jumlah, BigDecimal harga) {
        setKode(kode);
        setNama(nama);
        setKategori(kategori);
        setJumlah(jumlah);
        setHarga(harga);
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        if (kode == null || kode.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode barang tidak boleh kosong.");
        }
        this.kode = kode.trim();
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama barang tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        if (kategori == null || kategori.trim().isEmpty()) {
            throw new IllegalArgumentException("Kategori barang tidak boleh kosong.");
        }
        this.kategori = kategori.trim();
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        if (jumlah < 0) {
            throw new IllegalArgumentException("Jumlah barang tidak boleh negatif.");
        }
        this.jumlah = jumlah;
    }

    public BigDecimal getHarga() {
        return harga;
    }

    public void setHarga(BigDecimal harga) {
        if (harga == null || harga.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Harga barang tidak boleh negatif atau kosong.");
        }
        this.harga = harga;
    }

    /**
     * Menghitung nilai persediaan = jumlah x harga.
     */
    public BigDecimal getNilaiPersediaan() {
        return harga.multiply(BigDecimal.valueOf(jumlah));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Barang other)) {
            return false;
        }
        return kode.equalsIgnoreCase(other.kode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(kode.toLowerCase());
    }
}
