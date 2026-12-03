package inventaris;

import inventaris.service.InventarisService;
import inventaris.ui.InventarisFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Titik masuk aplikasi Inventaris Barang (Tugas 3).
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            pasangLookAndFeel();
            InventarisService service = new InventarisService();
            service.isiDataAwal();
            InventarisFrame frame = new InventarisFrame(service);
            frame.setVisible(true);
        });
    }

    private static void pasangLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
        } catch (Exception ignored) {
            // Gunakan LookAndFeel default sistem jika Nimbus tidak tersedia.
        }
    }
}
