package p10.latihan;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;

public class DemoTabelBarang {

    public static void tampilkanGUI() {
        JFrame f = new JFrame("Sistem Inventaris - Glassmorphism UI");
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setSize(820, 680);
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

                // Latar belakang gradasi Deep Navy & Slate
                GradientPaint bgGradient = new GradientPaint(
                    0, 0, new Color(11, 15, 30),
                    w, h, new Color(26, 20, 60)
                );
                g2.setPaint(bgGradient);
                g2.fillRect(0, 0, w, h);

                // Cyan Glow Orb (Kiri Atas)
                g2.setPaint(new RadialGradientPaint(
                    w * 0.15f, h * 0.2f, 260f,
                    new float[]{0f, 1f},
                    new Color[]{new Color(56, 189, 248, 80), new Color(56, 189, 248, 0)}
                ));
                g2.fillOval((int) (w * 0.15f - 260), (int) (h * 0.2f - 260), 520, 520);

                // Violet Glow Orb (Kanan Bawah)
                g2.setPaint(new RadialGradientPaint(
                    w * 0.85f, h * 0.8f, 280f,
                    new float[]{0f, 1f},
                    new Color[]{new Color(168, 85, 247, 90), new Color(168, 85, 247, 0)}
                ));
                g2.fillOval((int) (w * 0.85f - 280), (int) (h * 0.8f - 280), 560, 560);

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
        glassCard.setBorder(new EmptyBorder(22, 24, 22, 24));

        // 3. Header Title
        JPanel headerPanel = new JPanel(new BorderLayout(5, 5));
        headerPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Daftar & Manajemen Barang");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Input barang baru di bawah, atau klik header kolom untuk melakukan sorting.");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(160, 175, 205));

        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);
        glassCard.add(headerPanel, BorderLayout.NORTH);

        // 4. Inisialisasi Data Menggunakan Kelas Barang & BarangTableModel
        List<Barang> listBarang = new ArrayList<>();
        listBarang.add(new Barang(1L, "Buku", 100));
        listBarang.add(new Barang(2L, "Pensil", 20));
        listBarang.add(new Barang(3L, "Penghapus", 3));

        BarangTableModel model = new BarangTableModel(listBarang);

        JTable tabel = new JTable(model);
        tabel.setAutoCreateRowSorter(true); // Sorting otomatis
        tabel.setRowHeight(40);
        tabel.setOpaque(false);
        tabel.setBackground(new Color(0, 0, 0, 0));
        tabel.setSelectionBackground(new Color(0, 0, 0, 0));
        tabel.setSelectionForeground(Color.WHITE);
        tabel.setShowGrid(false);
        tabel.setIntercellSpacing(new Dimension(0, 0));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Custom Header Renderer
        TableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JPanel p = new JPanel(new BorderLayout()) {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                        g2.setColor(new Color(30, 41, 70, 220));
                        g2.fillRect(0, 0, getWidth(), getHeight());

                        g2.setColor(new Color(99, 102, 241, 160));
                        g2.fillRect(0, getHeight() - 2, getWidth(), 2);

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
                l.setForeground(new Color(240, 245, 255));
                l.setHorizontalAlignment(column == 1 ? SwingConstants.LEFT : SwingConstants.CENTER);
                l.setBorder(new EmptyBorder(0, 16, 0, 16));
                p.add(l, BorderLayout.CENTER);
                return p;
            }
        };

        tabel.getTableHeader().setOpaque(false);
        tabel.getTableHeader().setBackground(new Color(0, 0, 0, 0));
        tabel.getTableHeader().setPreferredSize(new Dimension(tabel.getWidth(), 40));

        // Custom Cell Renderer untuk Semua Kolom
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
                            GradientPaint selGrad = new GradientPaint(
                                0, 0, new Color(79, 70, 229, 210),
                                w, 0, new Color(139, 92, 246, 210)
                            );
                            g2.setPaint(selGrad);

                            if (column == 0) {
                                g2.fillRoundRect(6, 4, w - 6 + arc, h - 8, arc, arc);
                                g2.setColor(new Color(199, 210, 254, 180));
                                g2.drawRoundRect(6, 4, w - 6 + arc, h - 8, arc, arc);
                            } else if (column == totalCols - 1) {
                                g2.fillRoundRect(-arc, 4, w + arc - 6, h - 8, arc, arc);
                                g2.setColor(new Color(199, 210, 254, 180));
                                g2.drawRoundRect(-arc, 4, w + arc - 6, h - 8, arc, arc);
                            } else {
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

        tabel.setDefaultRenderer(Object.class, cellRenderer);
        tabel.setDefaultRenderer(Integer.class, cellRenderer);
        tabel.setDefaultRenderer(Number.class, cellRenderer);
        tabel.setDefaultRenderer(String.class, cellRenderer);

        for (int i = 0; i < tabel.getColumnModel().getColumnCount(); i++) {
            tabel.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
            tabel.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }

        JScrollPane scrollPane = new JScrollPane(tabel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getViewport().setBackground(new Color(0, 0, 0, 0));
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        glassCard.add(scrollPane, BorderLayout.CENTER);

        // 5. Bagian Bawah: Form Input "Simpan Barang" & Tombol "Lihat ID"
        JPanel bottomContainer = new JPanel();
        bottomContainer.setOpaque(false);
        bottomContainer.setLayout(new BoxLayout(bottomContainer, BoxLayout.Y_AXIS));

        // Separator Transparan
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(255, 255, 255, 30));
        sep.setBackground(new Color(255, 255, 255, 10));
        bottomContainer.add(sep);
        bottomContainer.add(Box.createVerticalStrut(14));

        // Form Baris Input
        JPanel formPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        formPanel.setOpaque(false);

        // Input ID
        JLabel lblId = createFormLabel("ID:");
        JTextField txtId = createGlassTextField(6);

        // Input Nama
        JLabel lblNama = createFormLabel("Nama Barang:");
        JTextField txtNama = createGlassTextField(12);

        // Input Stok
        JLabel lblStok = createFormLabel("Stok:");
        JTextField txtStok = createGlassTextField(6);

        // Tombol Simpan Barang (Aksen Emerald / Hijau Kaca Modern)
        JButton btnSimpan = createGlassButton("Simpan Barang", new Color(16, 185, 129), new Color(5, 150, 105));

        // Tombol Lihat ID (Aksen Indigo / Violet Kaca Modern)
        JButton btnLihat = createGlassButton("Lihat ID", new Color(79, 70, 229), new Color(139, 92, 246));

        formPanel.add(lblId);
        formPanel.add(txtId);
        formPanel.add(lblNama);
        formPanel.add(txtNama);
        formPanel.add(lblStok);
        formPanel.add(txtStok);
        formPanel.add(btnSimpan);
        formPanel.add(btnLihat);

        bottomContainer.add(formPanel);

        // Keterangan status di bawah tombol
        JLabel hintLabel = new JLabel("Tips: Isi kolom di atas untuk menyimpan barang baru, atau pilih baris lalu klik 'Lihat ID'.");
        hintLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hintLabel.setForeground(new Color(160, 175, 205));
        hintLabel.setBorder(new EmptyBorder(4, 14, 0, 0));
        bottomContainer.add(hintLabel);

        glassCard.add(bottomContainer, BorderLayout.SOUTH);

        // 6. Action Listener: Simpan Barang Baru
        btnSimpan.addActionListener(e -> {
            String strId = txtId.getText().trim();
            String nama = txtNama.getText().trim();
            String strStok = txtStok.getText().trim();

            if (strId.isEmpty() || nama.isEmpty() || strStok.isEmpty()) {
                showModernGlassDialog(f, "Input Belum Lengkap", "Silakan isi semua field (ID, Nama, dan Stok)!", null, null, null, true);
                return;
            }

            try {
                long id = Long.parseLong(strId);
                int stok = Integer.parseInt(strStok);

                // Buat objek Barang baru dan simpan ke model
                Barang barangBaru = new Barang(id, nama, stok);
                model.tambahBarang(barangBaru);

                // Bersihkan field input
                txtId.setText("");
                txtNama.setText("");
                txtStok.setText("");

                showModernGlassDialog(f, "Berhasil Disimpan", "Barang \"" + nama + "\" berhasil ditambahkan ke tabel!", id, nama, stok, false);

            } catch (NumberFormatException ex) {
                showModernGlassDialog(f, "Format Salah", "ID dan Stok harus berupa angka!", null, null, null, true);
            }
        });

        // 7. Action Listener: Lihat ID (Sesuai Logika Praktikum)
        btnLihat.addActionListener(e -> {
            int view = tabel.getSelectedRow();
            if (view < 0) {
                showModernGlassDialog(f, "Peringatan", "Pilih salah satu baris di tabel terlebih dahulu!", null, null, null, true);
                return;
            }

            // Konversi baris visual ke baris model
            int baris = tabel.convertRowIndexToModel(view);
            Barang b = model.getBarangAt(baris);

            showModernGlassDialog(f, "Detail Barang Terpilih", null, b.getId(), b.getNama(), b.getStok(), false);
        });

        backgroundPanel.add(glassCard, BorderLayout.CENTER);
        f.setContentPane(backgroundPanel);
        f.setVisible(true);
    }

    // Helper membuat Label Form
    private static JLabel createFormLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(226, 232, 240));
        return lbl;
    }

    // Helper membuat TextField Kaca Modern
    private static JTextField createGlassTextField(int columns) {
        JTextField tf = new JTextField(columns) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Latar input transparan halus
                g2.setColor(new Color(255, 255, 255, 18));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

                // Border kilau saat fokus
                g2.setColor(hasFocus() ? new Color(129, 140, 248, 200) : new Color(255, 255, 255, 45));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);

                g2.dispose();
                super.paintComponent(g);
            }
        };
        tf.setOpaque(false);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setForeground(Color.WHITE);
        tf.setCaretColor(Color.WHITE);
        tf.setBorder(new EmptyBorder(6, 10, 6, 10));
        return tf;
    }

    // Helper membuat Tombol Kaca Modern dengan Hover Animasi
    private static JButton createGlassButton(String text, Color baseColor1, Color baseColor2) {
        JButton btn = new JButton(text) {
            private boolean isHovered = false;

            {
                setOpaque(false);
                setContentAreaFilled(false);
                setFocusPainted(false);
                setBorderPainted(false);
                setCursor(new Cursor(Cursor.HAND_CURSOR));
                setFont(new Font("Segoe UI", Font.BOLD, 13));
                setForeground(Color.WHITE);
                setPreferredSize(new Dimension(135, 36));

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
                int arc = 16;

                Color c1 = isHovered ? baseColor1.brighter() : baseColor1;
                Color c2 = isHovered ? baseColor2.brighter() : baseColor2;

                GradientPaint btnGrad = new GradientPaint(0, 0, c1, w, h, c2);
                g2.setPaint(btnGrad);
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));

                g2.setColor(new Color(255, 255, 255, isHovered ? 160 : 70));
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, arc, arc));

                FontMetrics fm = g2.getFontMetrics();
                int x = (w - fm.stringWidth(getText())) / 2;
                int y = (h - fm.getHeight()) / 2 + fm.getAscent();
                g2.setColor(getForeground());
                g2.drawString(getText(), x, y);

                g2.dispose();
            }
        };
        return btn;
    }

    // Modal Dialog Bergaya Glassmorphism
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

                g2.setColor(new Color(22, 27, 46, 245));
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));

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

        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblTitle.setForeground(isWarning ? new Color(251, 191, 36) : Color.WHITE);
        panel.add(lblTitle, BorderLayout.NORTH);

        if (isWarning) {
            JLabel lblMsg = new JLabel("<html><center>" + warningMsg + "</center></html>", SwingConstants.CENTER);
            lblMsg.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            lblMsg.setForeground(new Color(226, 232, 240));
            panel.add(lblMsg, BorderLayout.CENTER);
        } else {
            JPanel infoPanel = new JPanel(new GridLayout(3, 1, 8, 8));
            infoPanel.setOpaque(false);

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
        SwingUtilities.invokeLater(DemoTabelBarang::tampilkanGUI);
    }
}
