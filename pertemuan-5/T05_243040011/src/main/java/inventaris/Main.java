package inventaris;

import inventaris.dao.BarangDao;
import inventaris.dao.InMemoryBarangDao;
import inventaris.dao.JdbcBarangDao;
import inventaris.ui.InventarisFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            pasangLookAndFeel();

            BarangDao dao = new JdbcBarangDao();
            // BarangDao dao = new inventaris.dao.InMemoryBarangDao();

            InventarisFrame frame = new InventarisFrame(dao);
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
        }
    }
}