package inventaris.ui;

import inventaris.model.Barang;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/**
 * TableModel yang menampilkan hasil query Barang dari basis data ke JTable.
 */
public class BarangTableModel extends AbstractTableModel {
    private static final String[] KOLOM = {
        "Kode", "Nama", "Kategori", "Jumlah", "Harga", "Nilai Persediaan"
    };

    private final List<Barang> daftarBarang = new ArrayList<>();

    @Override
    public int getRowCount() {
        return daftarBarang.size();
    }

    @Override
    public int getColumnCount() {
        return KOLOM.length;
    }

    @Override
    public String getColumnName(int column) {
        return KOLOM[column];
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return switch (columnIndex) {
            case 3 -> Integer.class;
            case 4, 5 -> BigDecimal.class;
            default -> String.class;
        };
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Barang barang = daftarBarang.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> barang.getKode();
            case 1 -> barang.getNama();
            case 2 -> barang.getKategori();
            case 3 -> barang.getJumlah();
            case 4 -> barang.getHarga();
            case 5 -> barang.getNilaiPersediaan();
            default -> null;
        };
    }

    public Barang getBarangAt(int modelRow) {
        return daftarBarang.get(modelRow);
    }

    public List<Barang> getDaftarBarang() {
        return Collections.unmodifiableList(daftarBarang);
    }

    public void setDaftarBarang(List<Barang> daftarBaru) {
        daftarBarang.clear();
        if (daftarBaru != null) {
            daftarBarang.addAll(daftarBaru);
        }
        fireTableDataChanged();
    }
}
