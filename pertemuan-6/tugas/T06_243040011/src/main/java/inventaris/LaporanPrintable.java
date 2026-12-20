package inventaris;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class LaporanPrintable implements Printable {

    private static final Locale ID = new Locale("id", "ID");
    private static final double[] LEBAR_KOLOM = {0.06, 0.14, 0.34, 0.10, 0.16, 0.20}; // jumlah = 1.0
    private static final String[] JUDUL_KOLOM = {"No", "Kode", "Nama Barang", "Jumlah", "Harga (Rp)", "Nilai Persediaan (Rp)"};

    static final double TINGGI_BARIS = 17;
    static final double TINGGI_JUDUL_TABEL = 22;
    static final double TINGGI_KOP = 62;     
    static final double TINGGI_FOOTER = 24;
    private static final double PAD = 4;

    private final LaporanInventaris laporan;
    private final DecimalFormat uang;
    private final DecimalFormat bulat;

    public LaporanPrintable(LaporanInventaris laporan) {
        this.laporan = laporan;
        DecimalFormatSymbols sym = new DecimalFormatSymbols(ID);
        this.uang = new DecimalFormat("#,##0.00", sym);
        this.bulat = new DecimalFormat("#,##0", sym);
    }

    public LaporanInventaris getLaporan() {
        return laporan;
    }

    public static PageFormat halamanA4() {
        Paper paper = new Paper();
        double w = 595.28, h = 841.89, m = 40;
        paper.setSize(w, h);
        paper.setImageableArea(m, m, w - 2 * m, h - 2 * m);
        PageFormat pf = new PageFormat();
        pf.setOrientation(PageFormat.PORTRAIT);
        pf.setPaper(paper);
        return pf;
    }

    private enum Jenis { DATA, KOSONG, TOTAL }

    private static final class Baris {
        final Jenis jenis;
        final int nomor;
        final Barang barang;
        Baris(Jenis jenis, int nomor, Barang barang) {
            this.jenis = jenis;
            this.nomor = nomor;
            this.barang = barang;
        }
    }

    private List<Baris> susunBaris() {
        List<Baris> baris = new ArrayList<>();
        int no = 1;
        for (Barang b : laporan.getData()) {
            baris.add(new Baris(Jenis.DATA, no++, b));
        }
        if (laporan.getData().isEmpty()) {
            baris.add(new Baris(Jenis.KOSONG, 0, null));
        }
        baris.add(new Baris(Jenis.TOTAL, 0, null));
        return baris;
    }

    public int barisPerHalaman(PageFormat pf) {
        double tersedia = pf.getImageableHeight() - TINGGI_KOP - TINGGI_JUDUL_TABEL - TINGGI_FOOTER;
        return Math.max(1, (int) Math.floor(tersedia / TINGGI_BARIS));
    }

    public int jumlahHalaman(PageFormat pf) {
        int perHalaman = barisPerHalaman(pf);
        int total = susunBaris().size();
        return Math.max(1, (int) Math.ceil(total / (double) perHalaman));
    }

    @Override
    public int print(Graphics graphics, PageFormat pf, int pageIndex) {
        int halaman = jumlahHalaman(pf);
        if (pageIndex < 0 || pageIndex >= halaman) {
            return NO_SUCH_PAGE;
        }
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.translate(pf.getImageableX(), pf.getImageableY());
            double lebar = pf.getImageableWidth();
            g.setColor(Color.BLACK);

            gambarKop(g, lebar);
            double y = TINGGI_KOP;
            double[] x = posisiKolom(lebar);
            gambarJudulTabel(g, x, y, lebar);
            y += TINGGI_JUDUL_TABEL;

            List<Baris> semua = susunBaris();
            int perHalaman = barisPerHalaman(pf);
            int awal = pageIndex * perHalaman;
            int akhir = Math.min(semua.size(), awal + perHalaman);
            for (int i = awal; i < akhir; i++) {
                gambarBaris(g, semua.get(i), x, y, lebar);
                y += TINGGI_BARIS;
            }
            gambarFooter(g, pf, lebar, pageIndex + 1, halaman);
        } finally {
            g.dispose();
        }
        return PAGE_EXISTS;
    }

    private double[] posisiKolom(double lebar) {
        double[] x = new double[LEBAR_KOLOM.length + 1];
        for (int i = 0; i < LEBAR_KOLOM.length; i++) {
            x[i + 1] = x[i] + LEBAR_KOLOM[i] * lebar;
        }
        return x;
    }

    private void gambarKop(Graphics2D g, double lebar) {
        Font judul = new Font(Font.SANS_SERIF, Font.BOLD, 15);
        Font biasa = new Font(Font.SANS_SERIF, Font.PLAIN, 9);
        g.setFont(judul);
        teksTengah(g, "LAPORAN INVENTARIS BARANG", 0, lebar, 16);
        g.setFont(biasa);
        String tgl = laporan.getTanggalCetak()
                .format(DateTimeFormatter.ofPattern("dd MMMM yyyy HH:mm", ID));
        g.drawString("Tanggal cetak", 0, 36);
        g.drawString(": " + tgl, 70, 36);
        g.drawString("Kategori", 0, 49);
        g.drawString(": " + laporan.getLabelParameter(), 70, 49);
    }

    private void gambarJudulTabel(Graphics2D g, double[] x, double y, double lebar) {
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 8));
        g.setColor(new Color(225, 225, 225));
        g.fillRect(0, (int) y, (int) Math.round(lebar), (int) TINGGI_JUDUL_TABEL);
        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(0.8f));
        g.drawRect(0, (int) y, (int) Math.round(lebar), (int) TINGGI_JUDUL_TABEL);
        for (int i = 0; i < JUDUL_KOLOM.length; i++) {
            double kiri = x[i], kanan = x[i + 1];
            if (i > 0) {
                g.drawLine((int) kiri, (int) y, (int) kiri, (int) (y + TINGGI_JUDUL_TABEL));
            }
            teksRataKolom(g, JUDUL_KOLOM[i], kiri, kanan, y + 14, perataan(i, true));
        }
    }

    private void gambarBaris(Graphics2D g, Baris b, double[] x, double y, double lebar) {
        g.setStroke(new BasicStroke(0.5f));
        g.setColor(Color.BLACK);
        double bawah = y + TINGGI_BARIS;
        if (b.jenis == Jenis.TOTAL) {
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 9));
            g.setColor(new Color(240, 240, 240));
            g.fillRect(0, (int) y, (int) Math.round(lebar), (int) TINGGI_BARIS);
            g.setColor(Color.BLACK);
            g.setStroke(new BasicStroke(0.8f));
            g.drawRect(0, (int) y, (int) Math.round(lebar), (int) TINGGI_BARIS);
            teksRataKolom(g, "TOTAL NILAI PERSEDIAAN", x[0], x[5], y + 12, 2);
            teksRataKolom(g, uang.format(laporan.getTotalNilai()), x[5], x[6], y + 12, 2);
            g.drawLine((int) x[5], (int) y, (int) x[5], (int) bawah);
            return;
        }
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 8));
        g.drawRect(0, (int) y, (int) Math.round(lebar), (int) TINGGI_BARIS);
        if (b.jenis == Jenis.KOSONG) {
            teksTengah(g, "Tidak ada data barang untuk parameter ini.", 0, lebar, y + 12);
            return;
        }
        Barang br = b.barang;
        BigDecimal nilai = LaporanInventaris.nilaiPersediaan(br);
        String[] sel = {
            String.valueOf(b.nomor), br.getKode(), br.getNama(),
            bulat.format(br.getJumlah()), uang.format(br.getHarga()), uang.format(nilai)
        };
        for (int i = 0; i < sel.length; i++) {
            if (i > 0) {
                g.drawLine((int) x[i], (int) y, (int) x[i], (int) bawah);
            }
            teksRataKolom(g, sel[i], x[i], x[i + 1], y + 12, perataan(i, false));
        }
    }

    private void gambarFooter(Graphics2D g, PageFormat pf, double lebar, int hal, int dari) {
        double y = pf.getImageableHeight() - 8;
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 8));
        g.setColor(Color.BLACK);
        g.drawLine(0, (int) (y - 12), (int) Math.round(lebar), (int) (y - 12));
        g.drawString("Inventaris Barang", 0, (int) y);
        teksRataKolom(g, "Halaman " + hal + " dari " + dari, 0, lebar, y, 2);
    }

    // ---------- util teks ----------
    /** 0 = kiri, 1 = tengah, 2 = kanan. */
    private int perataan(int kolom, boolean judul) {
        if (judul) return 1;
        return kolom >= 3 ? 2 : (kolom == 0 ? 1 : 0);
    }

    private void teksTengah(Graphics2D g, String s, double kiri, double kanan, double y) {
        teksRataKolom(g, s, kiri, kanan, y, 1);
    }

    /** Menggambar teks di dalam kolom; teks yang terlalu panjang dipotong dengan "..." (bukan keluar kolom). */
    private void teksRataKolom(Graphics2D g, String s, double kiri, double kanan, double y, int rata) {
        FontMetrics fm = g.getFontMetrics();
        double maks = (kanan - kiri) - 2 * PAD;
        String t = s;
        if (fm.stringWidth(t) > maks) {
            String elipsis = "...";
            while (t.length() > 1 && fm.stringWidth(t + elipsis) > maks) {
                t = t.substring(0, t.length() - 1);
            }
            t = t + elipsis;
        }
        double w = fm.stringWidth(t);
        double px;
        if (rata == 2) px = kanan - PAD - w;
        else if (rata == 1) px = kiri + ((kanan - kiri) - w) / 2;
        else px = kiri + PAD;
        g.drawString(t, (float) px, (float) y);
    }
}
