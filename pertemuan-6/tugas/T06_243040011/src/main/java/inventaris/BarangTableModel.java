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
import java.util.List;
import javax.swing.table.AbstractTableModel;

public class BarangTableModel extends AbstractTableModel {
    private final String[] kolom = {
        "Kode", "Nama", "Kategori", "Jumlah", "Harga", "Nilai Persediaan"
    };
    private List<Barang> daftarBarang = new ArrayList<>();

    public void setData(List<Barang> dataBaru) {
        this.daftarBarang = new ArrayList<>(dataBaru);
        fireTableDataChanged();
    }

    public Barang getBarangAt(int rowIndex) {
        return daftarBarang.get(rowIndex);
    }

    @Override
    public int getRowCount() {
        return daftarBarang.size();
    }

    @Override
    public int getColumnCount() {
        return kolom.length;
    }

    @Override
    public String getColumnName(int column) {
        return kolom[column];
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        switch (columnIndex) {
            case 0:
            case 1:
            case 2:
                return String.class;
            case 3:
                return Integer.class;
            case 4:
            case 5:
                return Double.class;
            default:
                throw new IndexOutOfBoundsException("Kolom tidak valid: " + columnIndex);
        }
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Barang b = daftarBarang.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return b.getKode();
            case 1:
                return b.getNama();
            case 2:
                return b.getKategori();
            case 3:
                return b.getJumlah();
            case 4:
                return b.getHarga();
            case 5:
                return b.getNilaiPersediaan();
            default:
                throw new IndexOutOfBoundsException("Kolom tidak valid: " + columnIndex);
        }
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }
}