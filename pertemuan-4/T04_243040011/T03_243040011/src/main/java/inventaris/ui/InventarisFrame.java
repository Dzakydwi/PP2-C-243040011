package inventaris.ui;

import inventaris.model.Barang;
import inventaris.service.InventarisService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Antarmuka utama aplikasi Inventaris Barang berbasis Java Swing.
 */
public class InventarisFrame extends JFrame {
    private static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");

    private final BarangTableModel tableModel;
    private final JTable tabelBarang;

    private final JTextField txtKode = new JTextField(16);
    private final JTextField txtNama = new JTextField(24);
    private final JComboBox<String> cmbKategori = new JComboBox<>(new String[] {
        "Elektronik", "Alat Tulis", "Perlengkapan"
    });
    private final JTextField txtJumlah = new JTextField(12);
    private final JTextField txtHarga = new JTextField(16);

    private final JButton btnTambah = new JButton("Tambah");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnPilih = new JButton("Pilih Baris ke Form");
    private final JButton btnBersihkan = new JButton("Bersihkan");

    private final JLabel lblRingkasan = new JLabel();

    public InventarisFrame(InventarisService service) {
        this.tableModel = new BarangTableModel(service);
        this.tabelBarang = new JTable(tableModel);

        aturJendela();
        bangunAntarmuka();
        pasangListener();
        perbaruiRingkasan();
    }

    private void aturJendela() {
        setTitle("Inventaris Barang - Tugas 3 (243040011)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 620));
        setSize(980, 680);
        setLocationRelativeTo(null);
    }

    private void bangunAntarmuka() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel panelAtas = new JPanel(new BorderLayout(8, 8));
        panelAtas.add(buatPanelJudul(), BorderLayout.NORTH);
        panelAtas.add(buatPanelForm(), BorderLayout.CENTER);
        panelAtas.add(buatPanelTombol(), BorderLayout.SOUTH);

        root.add(panelAtas, BorderLayout.NORTH);
        root.add(buatPanelTabel(), BorderLayout.CENTER);
        root.add(buatPanelRingkasan(), BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel buatPanelJudul() {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel judul = new JLabel("Aplikasi Inventaris Barang");
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 18f));
        JLabel subjudul = new JLabel(
                "Kelola data barang, stok, harga, dan perhitungan nilai persediaan secara langsung");
        subjudul.setForeground(new Color(90, 90, 90));

        panel.add(judul, BorderLayout.NORTH);
        panel.add(subjudul, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buatPanelForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Form Input Data Barang"));

        cmbKategori.setEditable(true);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;

        // Baris 0: Kode & Nama
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Kode Unik:"), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.35;
        panel.add(txtKode, gbc);

        gbc.gridx = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        panel.add(new JLabel("Nama Barang:"), gbc);

        gbc.gridx = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.65;
        panel.add(txtNama, gbc);

        // Baris 1: Kategori & Jumlah
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        panel.add(new JLabel("Kategori:"), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.35;
        panel.add(cmbKategori, gbc);

        gbc.gridx = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        panel.add(new JLabel("Jumlah (>= 0):"), gbc);

        gbc.gridx = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.65;
        panel.add(txtJumlah, gbc);

        // Baris 2: Harga
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        panel.add(new JLabel("Harga Satuan (>= 0):"), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.35;
        panel.add(txtHarga, gbc);

        gbc.gridx = 2;
        gbc.gridwidth = 2;
        JLabel catatan = new JLabel(
                "Catatan: Nilai persediaan dihitung otomatis (jumlah x harga).");
        catatan.setForeground(new Color(100, 100, 100));
        panel.add(catatan, gbc);

        return panel;
    }

    private JPanel buatPanelTombol() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        panel.add(btnTambah);
        panel.add(btnUbah);
        panel.add(btnHapus);
        panel.add(btnPilih);
        panel.add(btnBersihkan);
        return panel;
    }

    private JScrollPane buatPanelTabel() {
        tabelBarang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelBarang.setAutoCreateRowSorter(true);
        tabelBarang.setRowHeight(24);
        tabelBarang.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer kananRenderer = new DefaultTableCellRenderer();
        kananRenderer.setHorizontalAlignment(SwingConstants.RIGHT);

        RupiahRenderer rupiahRenderer = new RupiahRenderer();

        tabelBarang.getColumnModel().getColumn(0).setPreferredWidth(90);
        tabelBarang.getColumnModel().getColumn(1).setPreferredWidth(220);
        tabelBarang.getColumnModel().getColumn(2).setPreferredWidth(130);
        tabelBarang.getColumnModel().getColumn(3).setPreferredWidth(80);
        tabelBarang.getColumnModel().getColumn(3).setCellRenderer(kananRenderer);
        tabelBarang.getColumnModel().getColumn(4).setPreferredWidth(140);
        tabelBarang.getColumnModel().getColumn(4).setCellRenderer(rupiahRenderer);
        tabelBarang.getColumnModel().getColumn(5).setPreferredWidth(160);
        tabelBarang.getColumnModel().getColumn(5).setCellRenderer(rupiahRenderer);

        JScrollPane scrollPane = new JScrollPane(tabelBarang);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Daftar Inventaris Barang"));
        return scrollPane;
    }

    private JPanel buatPanelRingkasan() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(210, 210, 210)),
                new EmptyBorder(8, 4, 2, 4)));
        lblRingkasan.setFont(lblRingkasan.getFont().deriveFont(Font.BOLD));
        panel.add(lblRingkasan, BorderLayout.WEST);
        return panel;
    }

    private void pasangListener() {
        btnTambah.addActionListener(e -> aksiTambah());
        btnUbah.addActionListener(e -> aksiUbah());
        btnHapus.addActionListener(e -> aksiHapus());
        btnPilih.addActionListener(e -> aksiPilihKeForm());
        btnBersihkan.addActionListener(e -> bersihkanForm());

        tabelBarang.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int modelRow = getSelectedModelRow();
                if (modelRow >= 0) {
                    isiFormDariBarang(tableModel.getBarangAt(modelRow));
                }
            }
        });

        tableModel.addTableModelListener(e -> perbaruiRingkasan());
    }

    private int getSelectedModelRow() {
        int viewRow = tabelBarang.getSelectedRow();
        if (viewRow < 0) {
            return -1;
        }
        return tabelBarang.convertRowIndexToModel(viewRow);
    }

    private void aksiTambah() {
        Barang barangBaru = bacaDanValidasiForm();
        if (barangBaru == null) {
            return;
        }

        try {
            int modelRow = tableModel.tambahBarang(barangBaru);
            int viewRow = tabelBarang.convertRowIndexToView(modelRow);
            if (viewRow >= 0) {
                tabelBarang.setRowSelectionInterval(viewRow, viewRow);
                tabelBarang.scrollRectToVisible(tabelBarang.getCellRect(viewRow, 0, true));
            }
            bersihkanForm();
            JOptionPane.showMessageDialog(
                    this,
                    "Barang '" + barangBaru.getNama() + "' berhasil ditambahkan.",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            tampilkanPeringatan(ex.getMessage(), txtKode);
        }
    }

    private void aksiUbah() {
        int modelRow = getSelectedModelRow();
        if (modelRow < 0) {
            tampilkanPeringatan(
                    "Pilih baris barang pada tabel terlebih dahulu sebelum mengubah data.",
                    tabelBarang);
            return;
        }

        Barang barangBaru = bacaDanValidasiForm();
        if (barangBaru == null) {
            return;
        }

        try {
            tableModel.ubahBarang(modelRow, barangBaru);
            int viewRow = tabelBarang.convertRowIndexToView(modelRow);
            if (viewRow >= 0) {
                tabelBarang.setRowSelectionInterval(viewRow, viewRow);
            }
            JOptionPane.showMessageDialog(
                    this,
                    "Data barang berhasil diperbarui.",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            tampilkanPeringatan(ex.getMessage(), txtKode);
        }
    }

    private void aksiHapus() {
        int modelRow = getSelectedModelRow();
        if (modelRow < 0) {
            tampilkanPeringatan(
                    "Pilih baris barang pada tabel terlebih dahulu sebelum menghapus data.",
                    tabelBarang);
            return;
        }

        Barang target = tableModel.getBarangAt(modelRow);
        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus barang '" + target.getNama()
                        + "' (" + target.getKode() + ")?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (konfirmasi == JOptionPane.YES_OPTION) {
            tableModel.hapusBarang(modelRow);
            bersihkanForm();
            JOptionPane.showMessageDialog(
                    this,
                    "Barang berhasil dihapus.",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void aksiPilihKeForm() {
        int modelRow = getSelectedModelRow();
        if (modelRow < 0) {
            tampilkanPeringatan(
                    "Belum ada baris yang dipilih pada tabel.",
                    tabelBarang);
            return;
        }
        isiFormDariBarang(tableModel.getBarangAt(modelRow));
        txtKode.requestFocusInWindow();
    }

    private void isiFormDariBarang(Barang barang) {
        txtKode.setText(barang.getKode());
        txtNama.setText(barang.getNama());
        cmbKategori.setSelectedItem(barang.getKategori());
        txtJumlah.setText(String.valueOf(barang.getJumlah()));
        txtHarga.setText(barang.getHarga().toPlainString());
    }

    private void bersihkanForm() {
        txtKode.setText("");
        txtNama.setText("");
        if (cmbKategori.getItemCount() > 0) {
            cmbKategori.setSelectedIndex(0);
        } else {
            cmbKategori.setSelectedItem("");
        }
        txtJumlah.setText("");
        txtHarga.setText("");
        tabelBarang.clearSelection();
        txtKode.requestFocusInWindow();
    }

    private Barang bacaDanValidasiForm() {
        String kode = txtKode.getText().trim();
        if (kode.isEmpty()) {
            tampilkanPeringatan("Kode barang tidak boleh kosong.", txtKode);
            return null;
        }

        String nama = txtNama.getText().trim();
        if (nama.isEmpty()) {
            tampilkanPeringatan("Nama barang tidak boleh kosong.", txtNama);
            return null;
        }

        Object itemKategori = cmbKategori.getEditor().getItem();
        String kategori = itemKategori == null ? "" : itemKategori.toString().trim();
        if (kategori.isEmpty()) {
            tampilkanPeringatan("Kategori barang tidak boleh kosong.", cmbKategori);
            return null;
        }

        String teksJumlah = txtJumlah.getText().trim();
        if (teksJumlah.isEmpty()) {
            tampilkanPeringatan("Jumlah barang tidak boleh kosong.", txtJumlah);
            return null;
        }
        int jumlah;
        try {
            jumlah = Integer.parseInt(teksJumlah);
        } catch (NumberFormatException ex) {
            tampilkanPeringatan("Jumlah harus berupa bilangan bulat (integer).", txtJumlah);
            return null;
        }
        if (jumlah < 0) {
            tampilkanPeringatan("Jumlah tidak boleh bernilai negatif (>= 0).", txtJumlah);
            return null;
        }

        String teksHarga = txtHarga.getText().trim();
        if (teksHarga.isEmpty()) {
            tampilkanPeringatan("Harga barang tidak boleh kosong.", txtHarga);
            return null;
        }
        BigDecimal harga;
        try {
            harga = new BigDecimal(teksHarga);
        } catch (NumberFormatException ex) {
            tampilkanPeringatan("Harga harus berupa angka yang valid.", txtHarga);
            return null;
        }
        if (harga.compareTo(BigDecimal.ZERO) < 0) {
            tampilkanPeringatan("Harga tidak boleh bernilai negatif (>= 0).", txtHarga);
            return null;
        }

        return new Barang(kode, nama, kategori, jumlah, harga);
    }

    private void tampilkanPeringatan(String pesan, Component fokus) {
        JOptionPane.showMessageDialog(this, pesan, "Validasi Masukan", JOptionPane.WARNING_MESSAGE);
        if (fokus != null) {
            fokus.requestFocusInWindow();
        }
    }

    private void perbaruiRingkasan() {
        InventarisService service = tableModel.getService();
        NumberFormat formatRupiah = buatFormatRupiah();
        lblRingkasan.setText(String.format(
                "Total Jenis Barang: %d  |  Total Unit: %d  |  Total Nilai Persediaan: %s",
                service.getJumlahJenisBarang(),
                service.hitungTotalUnit(),
                formatRupiah.format(service.hitungTotalNilaiPersediaan())));
    }

    private static NumberFormat buatFormatRupiah() {
        NumberFormat format = NumberFormat.getCurrencyInstance(LOCALE_ID);
        format.setMaximumFractionDigits(2);
        return format;
    }

    private static class RupiahRenderer extends DefaultTableCellRenderer {
        private final NumberFormat formatter = buatFormatRupiah();

        RupiahRenderer() {
            setHorizontalAlignment(SwingConstants.RIGHT);
        }

        @Override
        protected void setValue(Object value) {
            if (value instanceof BigDecimal angka) {
                setText(formatter.format(angka));
            } else {
                super.setValue(value);
            }
        }
    }
}
