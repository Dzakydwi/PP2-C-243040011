/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package inventaris;

/**
 *
 * @author Dzaky
 */
import java.util.Objects;

public class Barang {
    private final String kode;
    private String nama;
    private String kategori;
    private int jumlah;
    private double harga;

    public Barang(String kode, String nama, String kategori, int jumlah, double harga) {
        setKodeValidasi(kode);
        setNama(nama);
        setKategori(kategori);
        setJumlah(jumlah);
        setHarga(harga);
        this.kode = kode.trim();
    }

    private void setKodeValidasi(String kode) {
        if (kode == null || kode.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode barang wajib diisi.");
        }
    }

    public String getKode() {
        return kode;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama barang wajib diisi.");
        }
        this.nama = nama.trim();
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        if (kategori == null || kategori.trim().isEmpty()) {
            throw new IllegalArgumentException("Kategori barang wajib diisi.");
        }
        this.kategori = kategori.trim();
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        if (jumlah < 0) {
            throw new IllegalArgumentException("Jumlah tidak boleh negatif.");
        }
        this.jumlah = jumlah;
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        if (harga < 0 || Double.isNaN(harga) || Double.isInfinite(harga)) {
            throw new IllegalArgumentException("Harga harus berupa angka >= 0.");
        }
        this.harga = harga;
    }

    public double getNilaiPersediaan() {
        return jumlah * harga;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Barang)) return false;
        Barang barang = (Barang) o;
        return kode.equalsIgnoreCase(barang.kode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(kode.toLowerCase());
    }
}
