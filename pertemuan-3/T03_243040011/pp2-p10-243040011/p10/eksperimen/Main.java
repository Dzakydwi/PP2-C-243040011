package p10.eksperimen;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

public class Main {

    static void tampil() {
        JFrame f = new JFrame("Inventory Dashboard - Glassmorphism UI");
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setSize(720, 520);
        f.setLocationRelativeTo(null);

        // 1. Panel Background Gradien Gelap dengan Glow Orbs
        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Latar belakang gradasi Deep Navy & Indigo
                GradientPaint bgGradient = new GradientPaint(
                    0, 0, new Color(11, 15, 30),
                    w, h, new Color(26, 20, 60)
                );
                g2.setPaint(bgGradient);
                g2.fillRect(0, 0, w, h);

                // Cyan Glow Orb (Kiri Atas)
                g2.setPaint(new RadialGradientPaint(
                    w * 0.15f, h * 0.2f, 240f,
                    new float[]{0f, 1f},
                    new Color[]{new Color(56, 189, 248, 80), new Color(56, 189, 248, 0)}
                ));
                g2.fillOval((int) (w * 0.15f - 240), (int) (h * 0.2f - 240), 480, 480);

                // Violet Glow Orb (Kanan Bawah)
                g2.setPaint(new RadialGradientPaint(
                    w * 0.85f, h * 0.8f, 260f,
                    new float[]{0f, 1f},
                    new Color[]{new Color(168, 85, 247, 90), new Color(168, 85, 247, 0)}
                ));
                g2.fillOval((int) (w * 0.85f - 260), (int) (h * 0.8f - 260), 520, 520);

                g2.dispose();
            }
        };
        backgroundPanel.setLayout(new BorderLayout());
        backgroundPanel.setBorder(new EmptyBorder(25, 30, 25, 30));

        // 2. Kartu Kaca Utama (Frosted Glass Container)
        JPanel glassCard = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                int arc = 24;

                // Frosted glass background
                g2.setColor(new Color(255, 255, 255, 14));
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));

                // Border kilap kaca
                GradientPaint borderPaint = new GradientPaint(
                    0, 0, new Color(255, 255, 255, 80),
                    w, h, new Color(255, 255, 255, 20)
                );
                g2.setPaint(borderPaint);
                g2.setStroke(new BasicStroke(1.5f));
                g2.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, arc, arc));

                g2.dispose();
            }
        };
        glassCard.setOpaque(false);
        glassCard.setLayout(new BorderLayout(0, 16));
        glassCard.setBorder(new EmptyBorder(24, 24, 24, 24));

        // Header Title
        JPanel headerPanel = new JPanel(new BorderLayout(5, 5));
        headerPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Daftar Barang");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Klik header (ID, Nama, Stok) untuk sorting data secara numerik/teks.");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(160, 175, 205));

        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);
        glassCard.add(headerPanel, BorderLayout.NORTH);

        // 3. Model Data
        Object[][] data = {
            {1, "Buku", 100},
            {2, "Pensil", 20},
            {3, "Penghapus", 3}
        };

        DefaultTableModel model = new DefaultTableModel(data, new String[]{"ID", "Nama", "Stok"}) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false; // Pengujian 4: tidak dapat diedit langsung
            }

            @Override
            public Class<?> getColumnClass(int c) {
                // Poin 4: Kolom Stok & ID adalah Integer agar sorting numerik benar (3, 20, 100)
                return c == 1 ? String.class : Integer.class;
            }
        };

        JTable tabel = new JTable(model);
        tabel.setAutoCreateRowSorter(true); // Poin 2: aktifkan sorting
        tabel.setRowHeight(42);
        tabel.setOpaque(false);
        tabel.setBackground(new Color(0, 0, 0, 0));
        tabel.setSelectionBackground(new Color(0, 0, 0, 0)); // custom selection
        tabel.setSelectionForeground(Color.WHITE);
        tabel.setShowGrid(false);
        tabel.setIntercellSpacing(new Dimension(0, 0));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // 4. Custom Table Header Glass (Teks Jelas & Terlihat Kontras)
        TableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JPanel p = new JPanel(new BorderLayout()) {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                        // Header bar semi-transparan gelap modern
                        g2.setColor(new Color(30, 41, 70, 220));
                        g2.fillRect(0, 0, getWidth(), getHeight());

                        // Garis pemisah bawah header
                        g2.setColor(new Color(99, 102, 241, 160));
                        g2.fillRect(0, getHeight() - 2, getWidth(), 2);

                        // Garis pemisah antar kolom halus
                        if (column < table.getColumnCount() - 1) {
                            g2.setColor(new Color(255, 255, 255, 25));
                            g2.drawLine(getWidth() - 1, 8, getWidth() - 1, getHeight() - 10);
                        }
                        g2.dispose();
                    }
                };
                p.setOpaque(false);

                JLabel l = new JLabel(value != null ? value.toString() : "");
                l.setFont(new Font("Segoe UI", Font.BOLD, 13));
                l.setForeground(new Color(240, 245, 255)); // Putih kontras terang
                l.setHorizontalAlignment(column == 1 ? SwingConstants.LEFT : SwingConstants.CENTER);
                l.setBorder(new EmptyBorder(0, 16, 0, 16));
                p.add(l, BorderLayout.CENTER);
                return p;
            }
        };

        tabel.getTableHeader().setOpaque(false);
        tabel.getTableHeader().setBackground(new Color(0, 0, 0, 0));
        tabel.getTableHeader().setPreferredSize(new Dimension(tabel.getWidth(), 42));

        // 5. Custom Cell Renderer untuk SEMUA Kolom (ID, Nama, dan Stok)
        TableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {

                final int totalCols = table.getColumnCount();

                JPanel cellPanel = new JPanel(new BorderLayout()) {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                        int w = getWidth();
                        int h = getHeight();
                        int arc = 14;

                        if (isSelected) {
                            // Selection menyatu mulus untuk seluruh baris
                            GradientPaint selGrad = new GradientPaint(
                                0, 0, new Color(79, 70, 229, 210),
                                w, 0, new Color(139, 92, 246, 210)
                            );
                            g2.setPaint(selGrad);

                            if (column == 0) {
                                // Kolom pertama: round di sisi kiri
                                g2.fillRoundRect(6, 4, w - 6 + arc, h - 8, arc, arc);
                                g2.setColor(new Color(199, 210, 254, 180));
                                g2.drawRoundRect(6, 4, w - 6 + arc, h - 8, arc, arc);
                            } else if (column == totalCols - 1) {
                                // Kolom terakhir: round di sisi kanan
                                g2.fillRoundRect(-arc, 4, w + arc - 6, h - 8, arc, arc);
                                g2.setColor(new Color(199, 210, 254, 180));
                                g2.drawRoundRect(-arc, 4, w + arc - 6, h - 8, arc, arc);
                            } else {
                                // Kolom tengah (Nama): isi persegi lurus
                                g2.fillRect(0, 4, w, h - 8);
                                g2.setColor(new Color(199, 210, 254, 180));
                                g2.drawLine(0, 4, w, 4);
                                g2.drawLine(0, h - 5, w, h - 5);
                            }
                        } else {
                            if (row % 2 == 1) {
                                g2.setColor(new Color(255, 255, 255, 6));
                                g2.fillRect(0, 0, w, h);
                            }
                            // Garis bawah pemisah baris halus
                            g2.setColor(new Color(255, 255, 255, 15));
                            g2.drawLine(8, h - 1, w - 8, h - 1);
                        }

                        g2.dispose();
                    }
                };
                cellPanel.setOpaque(false);

                JLabel label = new JLabel(value != null ? value.toString() : "");
                label.setFont(new Font("Segoe UI", isSelected ? Font.BOLD : Font.PLAIN, 13));
                label.setForeground(isSelected ? Color.WHITE : new Color(226, 232, 240));
                label.setHorizontalAlignment(column == 1 ? SwingConstants.LEFT : SwingConstants.CENTER);
                label.setBorder(new EmptyBorder(0, 16, 0, 16));

                cellPanel.add(label, BorderLayout.CENTER);
                return cellPanel;
            }
        };

        // Pasang renderer ke SEMUA tipe class dan SEMUA kolom secara eksplisit
        tabel.setDefaultRenderer(Object.class, cellRenderer);
        tabel.setDefaultRenderer(Integer.class, cellRenderer);
        tabel.setDefaultRenderer(Number.class, cellRenderer);
        tabel.setDefaultRenderer(String.class, cellRenderer);

        for (int i = 0; i < tabel.getColumnModel().getColumnCount(); i++) {
            tabel.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
            tabel.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }

        // ScrollPane Transparan
        JScrollPane scrollPane = new JScrollPane(tabel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getViewport().setBackground(new Color(0, 0, 0, 0));
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        glassCard.add(scrollPane, BorderLayout.CENTER);

        // 6. Tombol Glassmorphic Modern
        JButton lihat = new JButton("Lihat ID") {
            private boolean isHovered = false;

            {
                setOpaque(false);
                setContentAreaFilled(false);
                setFocusPainted(false);
                setBorderPainted(false);
                setCursor(new Cursor(Cursor.HAND_CURSOR));
                setFont(new Font("Segoe UI", Font.BOLD, 13));
                setForeground(Color.WHITE);
                setPreferredSize(new Dimension(145, 42));

                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        isHovered = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        isHovered = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                int arc = 20;

                // Gradien tombol
                Color c1 = isHovered ? new Color(99, 102, 241, 240) : new Color(79, 70, 229, 200);
                Color c2 = isHovered ? new Color(168, 85, 247, 240) : new Color(139, 92, 246, 200);

                GradientPaint btnGrad = new GradientPaint(0, 0, c1, w, h, c2);
                g2.setPaint(btnGrad);
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));

                // Border kilap
                g2.setColor(new Color(255, 255, 255, isHovered ? 160 : 80));
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, arc, arc));

                // Teks
                FontMetrics fm = g2.getFontMetrics();
                int x = (w - fm.stringWidth(getText())) / 2;
                int y = (h - fm.getHeight()) / 2 + fm.getAscent();
                g2.setColor(getForeground());
                g2.drawString(getText(), x, y);

                g2.dispose();
            }
        };

        // Panel Bawah
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);

        JLabel hintLabel = new JLabel("Pilih salah satu baris, lalu klik tombol untuk melihat ID.");
        hintLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        hintLabel.setForeground(new Color(160, 175, 205));
        bottomPanel.add(hintLabel, BorderLayout.WEST);
        bottomPanel.add(lihat, BorderLayout.EAST);

        glassCard.add(bottomPanel, BorderLayout.SOUTH);

        // 7. Aksi Tombol: Tampilkan Custom Glass Modal Dialog
        lihat.addActionListener(e -> {
            int view = tabel.getSelectedRow();
            // Pengujian 3: jika view < 0, abaikan
            if (view < 0) {
                showModernGlassDialog(f, "Peringatan", "Pilih baris terlebih dahulu!", null, null, null, true);
                return;
            }

            // Poin 3: convertRowIndexToModel agar ID sesuai baris yang terlihat
            int baris = tabel.convertRowIndexToModel(view);
            Object idVal = model.getValueAt(baris, 0);
            Object namaVal = model.getValueAt(baris, 1);
            Object stokVal = model.getValueAt(baris, 2);

            showModernGlassDialog(f, "Detail Barang Terpilih", null, idVal, namaVal, stokVal, false);
        });

        backgroundPanel.add(glassCard, BorderLayout.CENTER);
        f.setContentPane(backgroundPanel);
        f.setVisible(true);
    }

    // Modal Dialog Bergaya Glassmorphism Modern
    private static void showModernGlassDialog(JFrame parent, String title, String warningMsg,
                                              Object id, Object nama, Object stok, boolean isWarning) {
        JDialog dialog = new JDialog(parent, title, true);
        dialog.setUndecorated(true);
        dialog.setBackground(new Color(0, 0, 0, 0));
        dialog.setSize(380, isWarning ? 190 : 270);
        dialog.setLocationRelativeTo(parent);

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                int arc = 22;

                // Latar belakang pop-up kaca gelap
                g2.setColor(new Color(22, 27, 46, 245));
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));

                // Border kilap aksen
                Color bColor1 = isWarning ? new Color(245, 158, 11, 200) : new Color(129, 140, 248, 200);
                Color bColor2 = isWarning ? new Color(239, 68, 68, 100) : new Color(192, 132, 252, 100);
                GradientPaint borderGrad = new GradientPaint(0, 0, bColor1, w, h, bColor2);
                g2.setPaint(borderGrad);
                g2.setStroke(new BasicStroke(1.8f));
                g2.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, arc, arc));

                g2.dispose();
            }
        };
        panel.setLayout(new BorderLayout(0, 15));
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Header Dialog
        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblTitle.setForeground(isWarning ? new Color(251, 191, 36) : Color.WHITE);
        panel.add(lblTitle, BorderLayout.NORTH);

        // Body Dialog
        if (isWarning) {
            JLabel lblMsg = new JLabel("<html><center>" + warningMsg + "</center></html>", SwingConstants.CENTER);
            lblMsg.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            lblMsg.setForeground(new Color(226, 232, 240));
            panel.add(lblMsg, BorderLayout.CENTER);
        } else {
            JPanel infoPanel = new JPanel(new GridLayout(3, 1, 8, 8));
            infoPanel.setOpaque(false);

            // Tampilkan ID dengan Card Highlight Badge Besar
            JPanel idBadge = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
            idBadge.setBackground(new Color(99, 102, 241, 50));
            idBadge.setBorder(BorderFactory.createLineBorder(new Color(129, 140, 248, 140), 1, true));
            JLabel idText = new JLabel("ID Barang: " + id);
            idText.setFont(new Font("Segoe UI", Font.BOLD, 16));
            idText.setForeground(new Color(165, 180, 252));
            idBadge.add(idText);

            JLabel namaText = new JLabel("Nama: " + nama, SwingConstants.CENTER);
            namaText.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            namaText.setForeground(new Color(241, 245, 249));

            JLabel stokText = new JLabel("Stok: " + stok, SwingConstants.CENTER);
            stokText.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            stokText.setForeground(new Color(148, 163, 184));

            infoPanel.add(idBadge);
            infoPanel.add(namaText);
            infoPanel.add(stokText);
            panel.add(infoPanel, BorderLayout.CENTER);
        }

        // Tombol Tutup Modern
        JButton btnClose = new JButton("Tutup") {
            {
                setOpaque(false);
                setContentAreaFilled(false);
                setFocusPainted(false);
                setBorderPainted(false);
                setCursor(new Cursor(Cursor.HAND_CURSOR));
                setFont(new Font("Segoe UI", Font.BOLD, 13));
                setForeground(Color.WHITE);
                setPreferredSize(new Dimension(120, 36));
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 30));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(new Color(255, 255, 255, 80));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);

                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.setColor(Color.WHITE);
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        btnClose.addActionListener(e -> dialog.dispose());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.setOpaque(false);
        btnPanel.add(btnClose);
        panel.add(btnPanel, BorderLayout.SOUTH);

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::tampil);
    }
}
