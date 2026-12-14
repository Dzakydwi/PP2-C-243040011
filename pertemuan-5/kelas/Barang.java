public final class Barang {
    private final long id;
    private final String nama;
    private final int stok;

    public Barang(long id, String nama, int stok) {
        this.id = id;
        this.nama = nama;
        this.stok = stok;
    }

    public long getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public int getStok() {
        return stok;
    }
}
