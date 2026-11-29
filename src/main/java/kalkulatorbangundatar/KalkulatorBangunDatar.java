package kalkulatorbangundatar;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicComboBoxUI;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

// ==========================================
// 1. SUPERCLASS & SUBCLASS (POLIMORFISME)
// ==========================================
abstract class BangunDatar {
    public abstract double hitungLuas();
    public abstract double hitungKeliling();
}

class Persegi extends BangunDatar {
    private double sisi;
    public Persegi(double sisi) { this.sisi = sisi; }

    @Override
    public double hitungLuas() { return sisi * sisi; }

    @Override
    public double hitungKeliling() { return 4 * sisi; }
}

class PersegiPanjang extends BangunDatar {
    private double panjang, lebar;
    public PersegiPanjang(double panjang, double lebar) {
        this.panjang = panjang;
        this.lebar = lebar;
    }

    @Override
    public double hitungLuas() { return panjang * lebar; }

    @Override
    public double hitungKeliling() { return 2 * (panjang + lebar); }
}

class Lingkaran extends BangunDatar {
    private double jariJari;
    public Lingkaran(double jariJari) { this.jariJari = jariJari; }

    @Override
    public double hitungLuas() { return Math.PI * jariJari * jariJari; }

    @Override
    public double hitungKeliling() { return 2 * Math.PI * jariJari; }
}

class SegitigaSikuSiku extends BangunDatar {
    private double alas, tinggi;
    public SegitigaSikuSiku(double alas, double tinggi) {
        this.alas = alas;
        this.tinggi = tinggi;
    }

    @Override
    public double hitungLuas() { return 0.5 * alas * tinggi; }

    @Override
    public double hitungKeliling() {
        double sisiMiring = Math.sqrt((alas * alas) + (tinggi * tinggi));
        return alas + tinggi + sisiMiring;
    }
}

// ==========================================
// 2. KELAS UTAMA & CUSTOM RETRO CRT UI
// ==========================================
public class KalkulatorBangunDatar extends JFrame {
    // Palet Warna Phosphor Green CRT
    private static final Color BEZEL_DARK = new Color(24, 26, 22);
    private static final Color SCREEN_BG = new Color(10, 20, 9);
    private static final Color SCREEN_GLOW = new Color(22, 46, 18);
    private static final Color PHOSPHOR_MAIN = new Color(140, 247, 84);
    private static final Color PHOSPHOR_DIM = new Color(70, 135, 42);
    private static final Color PHOSPHOR_BRIGHT = new Color(200, 255, 165);

    private JComboBox<String> cmbBangun;
    private JLabel lblInput1, lblInput2, lblHasilLuas, lblHasilKeliling, lblStatus;
    private JTextField txtInput1, txtInput2;
    private ShapePreviewPanel previewPanel;

    public KalkulatorBangunDatar() {
        setTitle("CRT-OS // KALKULATOR BANGUN DATAR");
        setSize(580, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Panel luar sebagai Bezel Monitor
        JPanel bezelPanel = new JPanel(new BorderLayout());
        bezelPanel.setBackground(BEZEL_DARK);
        bezelPanel.setBorder(new EmptyBorder(18, 22, 18, 22));

        // Panel Layar CRT dengan efek Scanline & Glow
        CRTScreenPanel screenPanel = new CRTScreenPanel();
        screenPanel.setLayout(new BorderLayout(10, 10));
        screenPanel.setBorder(new EmptyBorder(16, 20, 16, 20));

        // --- HEADER HUD ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel lblTopMeta = new JLabel("SYS.MODE: POLYMORPHISM   //   PHOSPHOR GREEN v2.0");
        lblTopMeta.setFont(new Font("Monospaced", Font.PLAIN, 10));
        lblTopMeta.setForeground(PHOSPHOR_DIM);

        JLabel lblTitle = new JLabel("== KALKULATOR BANGUN DATAR ==", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Monospaced", Font.BOLD, 20));
        lblTitle.setForeground(PHOSPHOR_MAIN);
        lblTitle.setBorder(new EmptyBorder(8, 0, 8, 0));

        headerPanel.add(lblTopMeta, BorderLayout.NORTH);
        headerPanel.add(lblTitle, BorderLayout.CENTER);
        headerPanel.add(createSeparator(), BorderLayout.SOUTH);

        screenPanel.add(headerPanel, BorderLayout.NORTH);

        // --- KONTEN TENGAH (FORM + PREVIEW) ---
        JPanel centerContainer = new JPanel(new GridBagLayout());
        centerContainer.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Pilih Bangun Datar
        gbc.gridx = 0; gbc.gridy = 0;
        centerContainer.add(createRetroLabel("> PILIH OBJEK:"), gbc);

        String[] daftarBangun = {"PERSEGI", "PERSEGI PANJANG", "LINGKARAN", "SEGITIGA SIKU-SIKU"};
        cmbBangun = createRetroComboBox(daftarBangun);
        gbc.gridx = 1; gbc.gridy = 0;
        centerContainer.add(cmbBangun, gbc);

        // Input 1
        lblInput1 = createRetroLabel("> SISI:");
        gbc.gridx = 0; gbc.gridy = 1;
        centerContainer.add(lblInput1, gbc);

        txtInput1 = createRetroTextField();
        gbc.gridx = 1; gbc.gridy = 1;
        centerContainer.add(txtInput1, gbc);

        // Input 2
        lblInput2 = createRetroLabel("> PARAMETER 2:");
        gbc.gridx = 0; gbc.gridy = 2;
        centerContainer.add(lblInput2, gbc);

        txtInput2 = createRetroTextField();
        gbc.gridx = 1; gbc.gridy = 2;
        centerContainer.add(txtInput2, gbc);

        // Kotak Pratinjau Bangun Datar (Kanan)
        previewPanel = new ShapePreviewPanel();
        gbc.gridx = 2; gbc.gridy = 0;
        gbc.gridheight = 3;
        gbc.insets = new Insets(6, 14, 6, 4);
        centerContainer.add(previewPanel, gbc);

        // Tombol Aksi
        gbc.gridheight = 1;
        gbc.insets = new Insets(12, 6, 12, 6);
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panelTombol.setOpaque(false);

        JButton btnHitung = createRetroButton("[ EKSEKUSI HITUNG ]");
        JButton btnReset = createRetroButton("[ RESET ]");
        panelTombol.add(btnHitung);
        panelTombol.add(btnReset);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 3;
        centerContainer.add(panelTombol, gbc);

        // Panel Output Hasil
        JPanel outputBox = new JPanel(new GridLayout(2, 2, 10, 8));
        outputBox.setOpaque(false);
        outputBox.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(PHOSPHOR_DIM, 1),
            new EmptyBorder(10, 12, 10, 12)
        ));

        outputBox.add(createRetroLabel("OUTPUT_LUAS     :"));
        lblHasilLuas = createRetroLabel("0.00");
        lblHasilLuas.setFont(new Font("Monospaced", Font.BOLD, 16));
        lblHasilLuas.setForeground(PHOSPHOR_BRIGHT);
        outputBox.add(lblHasilLuas);

        outputBox.add(createRetroLabel("OUTPUT_KELILING :"));
        lblHasilKeliling = createRetroLabel("0.00");
        lblHasilKeliling.setFont(new Font("Monospaced", Font.BOLD, 16));
        lblHasilKeliling.setForeground(PHOSPHOR_BRIGHT);
        outputBox.add(lblHasilKeliling);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 3;
        gbc.insets = new Insets(4, 6, 4, 6);
        centerContainer.add(outputBox, gbc);

        screenPanel.add(centerContainer, BorderLayout.CENTER);

        // --- FOOTER TELEMETRY BAR ---
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setOpaque(false);
        footerPanel.add(createSeparator(), BorderLayout.NORTH);

        lblStatus = new JLabel("STATUS: MENUNGGU INPUT PARAMETER...");
        lblStatus.setFont(new Font("Monospaced", Font.PLAIN, 11));
        lblStatus.setForeground(PHOSPHOR_DIM);
        lblStatus.setBorder(new EmptyBorder(6, 0, 0, 0));

        JLabel lblFooterRight = new JLabel("CRT-60Hz [OK]");
        lblFooterRight.setFont(new Font("Monospaced", Font.BOLD, 11));
        lblFooterRight.setForeground(PHOSPHOR_MAIN);
        lblFooterRight.setBorder(new EmptyBorder(6, 0, 0, 0));

        footerPanel.add(lblStatus, BorderLayout.WEST);
        footerPanel.add(lblFooterRight, BorderLayout.EAST);

        screenPanel.add(footerPanel, BorderLayout.SOUTH);
        bezelPanel.add(screenPanel, BorderLayout.CENTER);
        add(bezelPanel);

        // Event Listeners
        cmbBangun.addActionListener(e -> sesuaikanFormInput());
        btnHitung.addActionListener(e -> prosesHitung());
        btnReset.addActionListener(e -> resetForm());

        sesuaikanFormInput();
    }

    // --- HELPER KOMPONEN RETRO ---
    private JLabel createRetroLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Monospaced", Font.BOLD, 13));
        lbl.setForeground(PHOSPHOR_MAIN);
        return lbl;
    }

    private JTextField createRetroTextField() {
        JTextField tf = new JTextField(12);
        tf.setFont(new Font("Monospaced", Font.BOLD, 14));
        tf.setBackground(new Color(14, 30, 12));
        tf.setForeground(PHOSPHOR_BRIGHT);
        tf.setCaretColor(PHOSPHOR_BRIGHT);
        tf.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(PHOSPHOR_MAIN, 1),
            new EmptyBorder(4, 6, 4, 6)
        ));
        return tf;
    }

    private JButton createRetroButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Monospaced", Font.BOLD, 13));
        btn.setBackground(SCREEN_BG);
        btn.setForeground(PHOSPHOR_MAIN);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(PHOSPHOR_MAIN, 1),
            new EmptyBorder(6, 12, 6, 12)
        ));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(PHOSPHOR_MAIN);
                btn.setForeground(SCREEN_BG);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(SCREEN_BG);
                btn.setForeground(PHOSPHOR_MAIN);
            }
        });
        return btn;
    }

    private JComboBox<String> createRetroComboBox(String[] items) {
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setFont(new Font("Monospaced", Font.BOLD, 13));
        combo.setBackground(new Color(14, 30, 12));
        combo.setForeground(PHOSPHOR_MAIN);
        combo.setBorder(new LineBorder(PHOSPHOR_MAIN, 1));
        combo.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton btn = new JButton("▼");
                btn.setFont(new Font("Monospaced", Font.PLAIN, 10));
                btn.setBackground(SCREEN_BG);
                btn.setForeground(PHOSPHOR_MAIN);
                btn.setBorder(new LineBorder(PHOSPHOR_MAIN, 1));
                return btn;
            }
        });
        return combo;
    }

    private JSeparator createSeparator() {
        JSeparator sep = new JSeparator();
        sep.setForeground(PHOSPHOR_DIM);
        sep.setBackground(SCREEN_BG);
        return sep;
    }

    // --- LOGIKA FORM & POLIMORFISME ---
    private void sesuaikanFormInput() {
        String pilihan = (String) cmbBangun.getSelectedItem();
        resetForm();
        previewPanel.setShapeType(pilihan);

        switch (pilihan) {
            case "PERSEGI":
                lblInput1.setText("> SISI:");
                lblInput2.setVisible(false);
                txtInput2.setVisible(false);
                break;
            case "PERSEGI PANJANG":
                lblInput1.setText("> PANJANG:");
                lblInput2.setText("> LEBAR:");
                lblInput2.setVisible(true);
                txtInput2.setVisible(true);
                break;
            case "LINGKARAN":
                lblInput1.setText("> JARI-JARI:");
                lblInput2.setVisible(false);
                txtInput2.setVisible(false);
                break;
            case "SEGITIGA SIKU-SIKU":
                lblInput1.setText("> ALAS:");
                lblInput2.setText("> TINGGI:");
                lblInput2.setVisible(true);
                txtInput2.setVisible(true);
                break;
        }
        lblStatus.setText("STATUS: OBJEK [" + pilihan + "] DIMUAT.");
    }

    private void prosesHitung() {
        try {
            String pilihan = (String) cmbBangun.getSelectedItem();
            double nilai1 = Double.parseDouble(txtInput1.getText());
            double nilai2 = txtInput2.isVisible() ? Double.parseDouble(txtInput2.getText()) : 0;

            if (nilai1 <= 0 || (txtInput2.isVisible() && nilai2 <= 0)) {
                lblStatus.setText("ERR: NILAI DIMENSI HARUS > 0!");
                return;
            }

            BangunDatar bangun = null;

            switch (pilihan) {
                case "PERSEGI":
                    bangun = new Persegi(nilai1);
                    break;
                case "PERSEGI PANJANG":
                    bangun = new PersegiPanjang(nilai1, nilai2);
                    break;
                case "LINGKARAN":
                    bangun = new Lingkaran(nilai1);
                    break;
                case "SEGITIGA SIKU-SIKU":
                    bangun = new SegitigaSikuSiku(nilai1, nilai2);
                    break;
            }

            if (bangun != null) {
                lblHasilLuas.setText(String.format("%.2f", bangun.hitungLuas()));
                lblHasilKeliling.setText(String.format("%.2f", bangun.hitungKeliling()));
                lblStatus.setText("STATUS: KALKULASI [" + pilihan + "] SELESAI.");
            }

        } catch (NumberFormatException ex) {
            lblStatus.setText("ERR: INPUT BUKAN ANGKA VALID!");
        }
    }

    private void resetForm() {
        txtInput1.setText("");
        txtInput2.setText("");
        lblHasilLuas.setText("0.00");
        lblHasilKeliling.setText("0.00");
        lblStatus.setText("STATUS: MEMORI DIBERSIHKAN.");
    }

    // --- PANEL LAYAR CRT DENGAN EFEK SCANLINE & GLOW ---
    private static class CRTScreenPanel extends JPanel {
        public CRTScreenPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            RoundRectangle2D screenShape = new RoundRectangle2D.Float(0, 0, w - 1, h - 1, 36, 36);
            g2.setClip(screenShape);

            RadialGradientPaint glow = new RadialGradientPaint(
                new Point(w / 2, h / 2),
                Math.max(w, h) * 0.7f,
                new float[]{0.0f, 1.0f},
                new Color[]{SCREEN_GLOW, SCREEN_BG}
            );
            g2.setPaint(glow);
            g2.fill(screenShape);

            g2.setColor(PHOSPHOR_DIM);
            g2.setStroke(new BasicStroke(2f));
            g2.draw(screenShape);

            g2.dispose();
            super.paintComponent(g);
        }

        @Override
        protected void paintChildren(Graphics g) {
            super.paintChildren(g);

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(new Color(0, 0, 0, 55));
            for (int y = 0; y < getHeight(); y += 3) {
                g2.drawLine(0, y, getWidth(), y);
            }
            g2.dispose();
        }
    }

    // --- PANEL PRATINJAU GEOMETRIS DENGAN ANIMASI MINECRAFT DROP ---
    private static class ShapePreviewPanel extends JPanel {
        private String shapeType = "PERSEGI";
        private double phase = 0.0; // Sudut gelombang untuk gerakan naik-turun

        public ShapePreviewPanel() {
            setPreferredSize(new Dimension(115, 115));
            setOpaque(false);

            // Timer 16ms (~60 FPS) untuk animasi melayang halus
            Timer animTimer = new Timer(16, e -> {
                phase += 0.08;
                if (phase > Math.PI * 2) {
                    phase -= Math.PI * 2;
                }
                repaint();
            });
            animTimer.start();
        }

        public void setShapeType(String shapeType) {
            this.shapeType = shapeType;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Bingkai radar/pratinjau
            g2.setColor(new Color(14, 30, 12));
            g2.fillRect(0, 0, w - 1, h - 1);
            g2.setColor(PHOSPHOR_DIM);
            g2.drawRect(0, 0, w - 1, h - 1);

            // Garis bantu silang (crosshair)
            g2.setColor(new Color(40, 80, 25));
            g2.drawLine(w / 2, 4, w / 2, h - 4);
            g2.drawLine(4, h / 2, w - 4, h / 2);

            // Hitung offset naik-turun (amplitudo 7 piksel)
            double sinVal = Math.sin(phase);
            int yOffset = (int) Math.round(sinVal * 7);

            // Bayangan di bawah item (mengecil saat item naik, membesar saat turun)
            int shadowWidth = (int) (36 + (sinVal * 10));
            int shadowHeight = 6;
            int shadowX = (w - shadowWidth) / 2;
            int shadowY = h - 16;
            g2.setColor(new Color(70, 135, 42, 110));
            g2.fillOval(shadowX, shadowY, shadowWidth, shadowHeight);

            // Geser kanvas secara vertikal sesuai yOffset agar bangun melayang
            g2.translate(0, yOffset - 4);

            // Gambar bentuk bangun datar dengan efek wireframe fosfor
            g2.setColor(PHOSPHOR_MAIN);
            g2.setStroke(new BasicStroke(2f));

            switch (shapeType) {
                case "PERSEGI":
                    g2.drawRect(32, 28, 50, 50);
                    break;
                case "PERSEGI PANJANG":
                    g2.drawRect(22, 35, 70, 36);
                    break;
                case "LINGKARAN":
                    g2.drawOval(30, 26, 54, 54);
                    break;
                case "SEGITIGA SIKU-SIKU":
                    int[] xPoints = {32, 32, 82};
                    int[] yPoints = {26, 78, 78};
                    g2.drawPolygon(xPoints, yPoints, 3);
                    break;
            }

            g2.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new KalkulatorBangunDatar().setVisible(true);
        });
    }
}