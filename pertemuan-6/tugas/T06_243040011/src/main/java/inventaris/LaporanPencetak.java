package inventaris;

import java.awt.Component;
import java.awt.GraphicsEnvironment;
import java.awt.print.PageFormat;
import java.awt.print.PrinterAbortException;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import javax.swing.JOptionPane;

public final class LaporanPencetak {

    public enum Hasil { SELESAI, DIBATALKAN, GAGAL }

    private LaporanPencetak() {
    }

    public static Hasil cetak(LaporanPrintable printable, PageFormat pf, Component parent) {
        if (GraphicsEnvironment.isHeadless()) {
            return gagal(parent, "Lingkungan tanpa layar (headless) tidak dapat membuka dialog cetak.");
        }
        try {
            PrinterJob job = PrinterJob.getPrinterJob();
            if (PrinterJob.lookupPrintServices().length == 0) {
                return gagal(parent, "Tidak ada printer terpasang. Gunakan printer virtual, "
                        + "mis. \"Microsoft Print to PDF\".");
            }
            job.setJobName("Laporan Inventaris");
            job.setPrintable(printable, pf);
            if (!job.printDialog()) {
                return Hasil.DIBATALKAN;           
            }
            job.setPrintable(printable, job.validatePage(pf)); 
            job.print();
            return Hasil.SELESAI;
        } catch (PrinterAbortException ex) {
            return Hasil.DIBATALKAN;               
        } catch (PrinterException | SecurityException ex) {
            return gagal(parent, "Pencetakan gagal: " + ex.getMessage());
        }
    }

    private static Hasil gagal(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Cetak Laporan", JOptionPane.WARNING_MESSAGE);
        return Hasil.GAGAL;
    }
}
