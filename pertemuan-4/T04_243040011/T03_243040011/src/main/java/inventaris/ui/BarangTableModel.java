package inventaris.ui;

import inventaris.model.Barang;
import inventaris.service.InventarisService;
import java.math.BigDecimal;
import javax.swing.table.AbstractTableModel;

/**
 * TableModel yang menghubungkan koleksi Barang pada InventarisService ke JTable.
 */
public class BarangTableModel extends AbstractTableModel {
    private static final String[] KOLOM = {
        "Kode", "Nama", "Kategori", "Jumlah", "Harga", "Nilai Persediaan"
    };

    private final InventarisService service;

    public BarangTableModel(InventarisService service) {
        this.service = service;
    }

    @Override
    public int getRowCount() {
        return service.getJumlahJenisBarang();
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
        Barang barang = service.getBarangPadaIndeks(rowIndex);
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
        return service.getBarangPadaIndeks(modelRow);
    }

    public int tambahBarang(Barang barang) {
        int index = service.tambah(barang);
        fireTableRowsInserted(index, index);
        return index;
    }

    public void ubahBarang(int modelRow, Barang barangBaru) {
        service.ubah(modelRow, barangBaru);
        fireTableRowsUpdated(modelRow, modelRow);
    }

    public Barang hapusBarang(int modelRow) {
        Barang terhapus = service.hapus(modelRow);
        fireTableRowsDeleted(modelRow, modelRow);
        return terhapus;
    }

    public void muatDataAwal() {
        service.isiDataAwal();
        fireTableDataChanged();
    }

    public InventarisService getService() {
        return service;
    }
}
