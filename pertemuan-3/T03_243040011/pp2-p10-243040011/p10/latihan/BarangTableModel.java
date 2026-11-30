package p10.latihan;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

public class BarangTableModel extends AbstractTableModel {
    private final String[] namaKolom = {"ID", "Nama", "Stok"};
    private final List<Barang> daftarBarang;

    public BarangTableModel() {
        this.daftarBarang = new ArrayList<>();
    }

    public BarangTableModel(List<Barang> daftarBarang) {
        this.daftarBarang = daftarBarang != null ? daftarBarang : new ArrayList<>();
    }

    @Override
    public int getRowCount() {
        return daftarBarang.size();
    }

    @Override
    public int getColumnCount() {
        return namaKolom.length;
    }

    @Override
    public String getColumnName(int col) {
        return namaKolom[col];
    }

    // Poin 4: Mengembalikan Long.class (ID), String.class (Nama), Integer.class (Stok) agar sorting numerik benar
    @Override
    public Class<?> getColumnClass(int col) {
        switch (col) {
            case 0: return Long.class;
            case 1: return String.class;
            case 2: return Integer.class;
            default: return Object.class;
        }
    }

    // Pengujian 4: Sel tidak dapat diedit langsung
    @Override
    public boolean isCellEditable(int row, int col) {
        return false;
    }

    @Override
    public Object getValueAt(int row, int col) {
        Barang b = daftarBarang.get(row);
        switch (col) {
            case 0: return b.getId();
            case 1: return b.getNama();
            case 2: return b.getStok();
            default: return null;
        }
    }

    // Mengambil objek Barang berdasarkan indeks model
    public Barang getBarangAt(int row) {
        if (row >= 0 && row < daftarBarang.size()) {
            return daftarBarang.get(row);
        }
        return null;
    }

    // Fungsi untuk menambah / menyimpan barang baru ke dalam model tabel
    public void tambahBarang(Barang barang) {
        daftarBarang.add(barang);
        int indexTerakhir = daftarBarang.size() - 1;
        fireTableRowsInserted(indexTerakhir, indexTerakhir);
    }
}
