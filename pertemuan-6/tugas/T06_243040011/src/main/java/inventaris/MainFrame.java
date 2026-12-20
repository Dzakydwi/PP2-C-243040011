
package inventaris;

/**
 *
 * @author Dzaky
 */
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;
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
import javax.swing.SwingUtilities;

public class MainFrame extends JFrame {

    private final InventarisService service;
    private final String labelSumber;
    private final BarangTableModel tableModel = new BarangTableModel();
    private final JTable table = new JTable(tableModel);

    private final JTextField txtKode = new JTextField(15);
    private final JTextField txtNama = new JTextField(20);
    private final JComboBox<String> cmbKategori = new JComboBox<>(
        new String[]{"ATK", "Elektronik", "Perlengkapan"}
    );
    private final JTextField txtJumlah = new JTextField(10);
    private final JTextField txtHarga = new JTextField(12);

    private final JTextField txtCari = new JTextField(18);
    private final JComboBox<String> cmbKategoriLaporan = new JComboBox<>(
        new String[]{"Semua Kategori", "ATK", "Elektronik", "Perlengkapan"}
    );
    private final JLabel lblStatus = new JLabel("Siap.");

    public MainFrame() {
        this(new JdbcBarangDao(), "JDBC (MySQL)");
    }

    public MainFrame(BarangDao barangDao, String labelSumber) {
        this(new InventarisService(barangDao), labelSumber);
    }

    public MainFrame(InventarisService service, String labelSumber) {
        super("Tugas 6 Inventaris Barang [" + labelSumber + "]");
        if (service == null) {
            throw new IllegalArgumentException("InventarisService tidak boleh null.");
        }
        this.service = service;
        this.labelSumber = (labelSumber == null || labelSumber.trim().isEmpty())
                ? "DAO"
                : labelSumber.trim();
        initComponents();
        refreshTable();
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 560);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 8, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Input Barang"));

        formPanel.add(new JLabel("Kode Unik:"));
        formPanel.add(txtKode);
        formPanel.add(new JLabel("Nama Barang:"));
        formPanel.add(txtNama);
        formPanel.add(new JLabel("Kategori:"));
        formPanel.add(cmbKategori);
        formPanel.add(new JLabel("Jumlah (>= 0):"));
        formPanel.add(txtJumlah);
        formPanel.add(new JLabel("Harga (>= 0):"));
        formPanel.add(txtHarga);

        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnPilih = new JButton("Pilih ke Form");
        JButton btnBersihkan = new JButton("Bersihkan");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        buttonPanel.add(btnTambah);
        buttonPanel.add(btnUbah);
        buttonPanel.add(btnHapus);
        buttonPanel.add(btnPilih);
        buttonPanel.add(btnBersihkan);

        JButton btnCari = new JButton("Cari");
        JButton btnResetCari = new JButton("Tampil Semua");

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Pencarian (Kode / Nama)"));
        searchPanel.add(new JLabel("Kata Kunci:"));
        searchPanel.add(txtCari);
        searchPanel.add(btnCari);
        searchPanel.add(btnResetCari);

        JPanel topPanel = new JPanel(new BorderLayout(6, 6));
        topPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        topPanel.add(formPanel, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.CENTER);

        JButton btnLaporan = new JButton("Pratinjau & Cetak Laporan");
        JPanel laporanPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        laporanPanel.setBorder(BorderFactory.createTitledBorder("Laporan Inventaris"));
        laporanPanel.add(new JLabel("Kategori:"));
        laporanPanel.add(cmbKategoriLaporan);
        laporanPanel.add(btnLaporan);

        JPanel selatanPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        selatanPanel.add(searchPanel);
        selatanPanel.add(laporanPanel);
        topPanel.add(selatanPanel, BorderLayout.SOUTH);

        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createEmptyBorder(4, 10, 8, 10));
        statusPanel.add(lblStatus, BorderLayout.WEST);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(statusPanel, BorderLayout.SOUTH);

        btnTambah.addActionListener(e -> aksiTambah());
        btnUbah.addActionListener(e -> aksiUbah());
        btnHapus.addActionListener(e -> aksiHapus());
        btnPilih.addActionListener(e -> aksiPilihKeForm());
        btnBersihkan.addActionListener(e -> bersihkanForm());
        btnCari.addActionListener(e -> aksiCari());
        btnLaporan.addActionListener(e -> aksiLaporan());
        btnResetCari.addActionListener(e -> {
            txtCari.setText("");
            refreshTable();
        });
    }

    private void refreshTable() {
        try {
            List<Barang> daftar = service.muatSemuaBarang();
            tableModel.setData(daftar);
            lblStatus.setText("[" + labelSumber + "] Data dimuat (" + daftar.size() + " barang).");
        } catch (SQLException | IllegalStateException ex) {
            tampilkanError("Gagal memuat data (" + labelSumber + "): " + ex.getMessage());
            lblStatus.setText("[" + labelSumber + "] Gagal memuat data.");
        }
    }

    private void aksiCari() {
        try {
            String kataKunci = txtCari.getText();
            List<Barang> hasil = service.cariBarang(kataKunci);
            tableModel.setData(hasil);
            lblStatus.setText("[" + labelSumber + "] Pencarian selesai: ditemukan " + hasil.size() + " barang.");
        } catch (SQLException | IllegalStateException ex) {
            tampilkanError("Gagal mencari data (" + labelSumber + "): " + ex.getMessage());
            lblStatus.setText("[" + labelSumber + "] Pencarian gagal.");
        }
    }

    private void aksiLaporan() {
        String pilihan = (String) cmbKategoriLaporan.getSelectedItem();
        String kategori = "Semua Kategori".equals(pilihan) ? null : pilihan;
        try {
            // data selalu dibaca ulang lewat DAO agar cetak ulang mencerminkan perubahan terbaru
            LaporanInventaris laporan = service.buatLaporanInventaris(kategori);
            PratinjauLaporanDialog dialog = new PratinjauLaporanDialog(this, laporan);
            dialog.setVisible(true);
            lblStatus.setText("[" + labelSumber + "] " + dialog.getPesanTerakhir());
        } catch (SQLException | IllegalStateException ex) {
            tampilkanError("Gagal menyiapkan laporan (" + labelSumber + "): " + ex.getMessage());
            lblStatus.setText("[" + labelSumber + "] Laporan gagal dibuat.");
        }
    }

    private int parseJumlah() {
        String raw = txtJumlah.getText().trim();
        if (raw.isEmpty()) {
            throw new IllegalArgumentException("Jumlah wajib diisi.");
        }
        try {
            int val = Integer.parseInt(raw);
            if (val < 0) {
                throw new IllegalArgumentException("Jumlah tidak boleh negatif.");
            }
            return val;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Jumlah harus berupa bilangan bulat valid.");
        }
    }

    private double parseHarga() {
        String raw = txtHarga.getText().trim();
        if (raw.isEmpty()) {
            throw new IllegalArgumentException("Harga wajib diisi.");
        }
        try {
            double val = Double.parseDouble(raw);
            if (val < 0 || Double.isNaN(val) || Double.isInfinite(val)) {
                throw new IllegalArgumentException("Harga harus berupa angka >= 0.");
            }
            return val;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Harga harus berupa angka valid.");
        }
    }

    private void aksiTambah() {
        try {
            String kode = txtKode.getText().trim();
            String nama = txtNama.getText().trim();
            String kategori = (String) cmbKategori.getSelectedItem();
            int jumlah = parseJumlah();
            double harga = parseHarga();

            Barang barang = new Barang(kode, nama, kategori, jumlah, harga);
            service.tambahBarang(barang);
            refreshTable();
            bersihkanForm();
            lblStatus.setText("[" + labelSumber + "] Barang '" + kode + "' berhasil disimpan.");
        } catch (IllegalArgumentException | SQLException | IllegalStateException ex) {
            tampilkanError("Gagal menambah barang: " + ex.getMessage());
        }
    }

    private void aksiUbah() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            tampilkanError("Pilih satu baris pada tabel terlebih dahulu sebelum mengubah data.");
            return;
        }

        int modelRow = table.convertRowIndexToModel(viewRow);
        Barang terpilih = tableModel.getBarangAt(modelRow);

        try {
            String nama = txtNama.getText().trim();
            String kategori = (String) cmbKategori.getSelectedItem();
            int jumlah = parseJumlah();
            double harga = parseHarga();

            int terpengaruh = service.ubahBarang(terpilih.getKode(), nama, kategori, jumlah, harga);
            if (terpengaruh == 0) {
                tampilkanError("Data dengan kode '" + terpilih.getKode() + "' tidak ditemukan atau tidak berubah.");
                refreshTable();
                return;
            }
            refreshTable();
            lblStatus.setText("[" + labelSumber + "] Barang '" + terpilih.getKode() + "' berhasil diperbarui.");
        } catch (IllegalArgumentException | SQLException | IllegalStateException ex) {
            tampilkanError("Gagal mengubah barang: " + ex.getMessage());
        }
    }

    private void aksiHapus() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            tampilkanError("Pilih satu baris pada tabel terlebih dahulu sebelum menghapus data.");
            return;
        }

        int modelRow = table.convertRowIndexToModel(viewRow);
        Barang terpilih = tableModel.getBarangAt(modelRow);

        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin menghapus barang [" + terpilih.getKode() + "] " + terpilih.getNama() + "?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                int terpengaruh = service.hapusBarang(terpilih.getKode());
                if (terpengaruh == 0) {
                    tampilkanError("Data dengan kode '" + terpilih.getKode() + "' tidak ditemukan.");
                    refreshTable();
                    return;
                }
                refreshTable();
                bersihkanForm();
                lblStatus.setText("[" + labelSumber + "] Barang '" + terpilih.getKode() + "' berhasil dihapus.");
            } catch (SQLException | IllegalStateException ex) {
                tampilkanError("Gagal menghapus barang: " + ex.getMessage());
            }
        }
    }

    private void aksiPilihKeForm() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            tampilkanError("Pilih satu baris pada tabel terlebih dahulu.");
            return;
        }

        int modelRow = table.convertRowIndexToModel(viewRow);
        Barang terpilih = tableModel.getBarangAt(modelRow);

        txtKode.setText(terpilih.getKode());
        txtNama.setText(terpilih.getNama());
        cmbKategori.setSelectedItem(terpilih.getKategori());
        txtJumlah.setText(String.valueOf(terpilih.getJumlah()));
        txtHarga.setText(String.valueOf(terpilih.getHarga()));
        lblStatus.setText("[" + labelSumber + "] Memuat data [" + terpilih.getKode() + "] ke form.");
    }

    private void bersihkanForm() {
        txtKode.setText("");
        txtNama.setText("");
        if (cmbKategori.getItemCount() > 0) {
            cmbKategori.setSelectedIndex(0);
        }
        txtJumlah.setText("");
        txtHarga.setText("");
        table.clearSelection();
    }

    private void tampilkanError(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Validasi / Kesalahan", JOptionPane.WARNING_MESSAGE);
    }

    public static void main(String[] args) {
        BarangDao daoTerpilih = (args != null && args.length > 0 && "memory".equalsIgnoreCase(args[0]))
                ? new InMemoryBarangDao()
                : new JdbcBarangDao();
        String label = (daoTerpilih instanceof InMemoryBarangDao) ? "In-Memory DAO" : "JDBC (MySQL)";
        SwingUtilities.invokeLater(() -> new MainFrame(daoTerpilih, label).setVisible(true));
    }
}

