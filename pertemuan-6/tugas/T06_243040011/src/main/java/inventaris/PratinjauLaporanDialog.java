package inventaris;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.print.PageFormat;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

public class PratinjauLaporanDialog extends JDialog {

    private final LaporanPrintable printable;
    private final PageFormat pageFormat = LaporanPrintable.halamanA4();
    private final int jumlahHalaman;
    private int halaman = 0;
    private double zoom = 0.8;
    private String pesanTerakhir = "Pratinjau laporan ditutup.";

    private final JLabel lblHalaman = new JLabel();
    private final JButton btnSebelumnya = new JButton("< Sebelumnya");
    private final JButton btnBerikutnya = new JButton("Berikutnya >");
    private final PanelHalaman panelHalaman = new PanelHalaman();

    public PratinjauLaporanDialog(Frame owner, LaporanInventaris laporan) {
        super(owner, "Pratinjau Laporan Inventaris - " + laporan.getLabelParameter(), true);
        this.printable = new LaporanPrintable(laporan);
        this.jumlahHalaman = printable.jumlahHalaman(pageFormat);

        JComboBox<String> cmbZoom = new JComboBox<>(new String[]{"60%", "80%", "100%"});
        cmbZoom.setSelectedItem("80%");
        JButton btnCetak = new JButton("Cetak...");
        JButton btnTutup = new JButton("Tutup");

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bar.add(btnSebelumnya);
        bar.add(lblHalaman);
        bar.add(btnBerikutnya);
        bar.add(new JLabel("Zoom:"));
        bar.add(cmbZoom);
        bar.add(btnCetak);
        bar.add(btnTutup);

        JScrollPane scroll = new JScrollPane(panelHalaman);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        setLayout(new BorderLayout());
        add(bar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        btnSebelumnya.addActionListener(e -> pindah(-1));
        btnBerikutnya.addActionListener(e -> pindah(1));
        cmbZoom.addActionListener(e -> {
            String z = (String) cmbZoom.getSelectedItem();
            zoom = Integer.parseInt(z.replace("%", "")) / 100.0;
            panelHalaman.revalidate();
            panelHalaman.repaint();
        });
        btnCetak.addActionListener(e -> aksiCetak());
        btnTutup.addActionListener(e -> dispose());

        perbaruiNavigasi();
        setSize(720, 760);
        setLocationRelativeTo(owner);
    }

    public String getPesanTerakhir() {
        return pesanTerakhir;
    }

    public int getJumlahHalaman() {
        return jumlahHalaman;
    }

    private void pindah(int delta) {
        halaman = Math.max(0, Math.min(jumlahHalaman - 1, halaman + delta));
        perbaruiNavigasi();
        panelHalaman.repaint();
    }

    private void perbaruiNavigasi() {
        lblHalaman.setText("Halaman " + (halaman + 1) + " / " + jumlahHalaman);
        btnSebelumnya.setEnabled(halaman > 0);
        btnBerikutnya.setEnabled(halaman < jumlahHalaman - 1);
    }

    private void aksiCetak() {
        if (printable.getLaporan().getData().isEmpty()) {
            int pilih = JOptionPane.showConfirmDialog(this,
                    "Tidak ada data barang untuk parameter ini.\nTetap cetak laporan kosong?",
                    "Data Kosong", JOptionPane.YES_NO_OPTION);
            if (pilih != JOptionPane.YES_OPTION) {
                pesanTerakhir = "Pencetakan dibatalkan (data kosong).";
                return;
            }
        }
        LaporanPencetak.Hasil hasil = LaporanPencetak.cetak(printable, pageFormat, this);
        switch (hasil) {
            case SELESAI:
                pesanTerakhir = "Laporan '" + printable.getLaporan().getLabelParameter()
                        + "' dikirim ke printer (" + jumlahHalaman + " halaman).";
                JOptionPane.showMessageDialog(this, pesanTerakhir, "Cetak Laporan", JOptionPane.INFORMATION_MESSAGE);
                break;
            case DIBATALKAN:
                pesanTerakhir = "Pencetakan dibatalkan pengguna.";
                JOptionPane.showMessageDialog(this, pesanTerakhir, "Cetak Laporan", JOptionPane.INFORMATION_MESSAGE);
                break;
            default:
                pesanTerakhir = "Pencetakan gagal.";
        }
    }

    private final class PanelHalaman extends JPanel {
        private static final int TEPI = 16;

        PanelHalaman() {
            setBackground(new Color(110, 110, 110));
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension((int) (pageFormat.getWidth() * zoom) + 2 * TEPI,
                    (int) (pageFormat.getHeight() * zoom) + 2 * TEPI);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            int w = (int) (pageFormat.getWidth() * zoom);
            int h = (int) (pageFormat.getHeight() * zoom);
            int ox = Math.max(TEPI, (getWidth() - w) / 2);
            g2.translate(ox, TEPI);
            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, w, h);
            g2.scale(zoom, zoom);
            printable.print(g2, pageFormat, halaman);
            g2.dispose();
        }
    }
}
