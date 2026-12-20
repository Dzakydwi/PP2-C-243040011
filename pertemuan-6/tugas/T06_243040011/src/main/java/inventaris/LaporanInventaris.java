package inventaris;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class LaporanInventaris {

    private final String kategori; 
    private final LocalDateTime tanggalCetak;
    private final List<Barang> data;

    public LaporanInventaris(String kategori, LocalDateTime tanggalCetak, List<Barang> data) {
        this.kategori = kategori;
        this.tanggalCetak = tanggalCetak;
        this.data = Collections.unmodifiableList(new ArrayList<>(data));
    }

    public String getKategori() {
        return kategori;
    }

    public String getLabelParameter() {
        return kategori == null ? "Semua Kategori" : kategori;
    }

    public LocalDateTime getTanggalCetak() {
        return tanggalCetak;
    }

    public List<Barang> getData() {
        return data;
    }

    public static BigDecimal nilaiPersediaan(Barang b) {
        return BigDecimal.valueOf(b.getJumlah()).multiply(BigDecimal.valueOf(b.getHarga()));
    }

    public BigDecimal getTotalNilai() {
        BigDecimal total = BigDecimal.ZERO;
        for (Barang b : data) {
            total = total.add(nilaiPersediaan(b));
        }
        return total;
    }
}
