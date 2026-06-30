import javax.swing.*;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;

public class InventoryFrame extends JFrame {

    private JComboBox<String> cmbJenisSampah;
    private JTextField        txtBerat;
    private JButton           btnTambah;
    private JButton           btnExport;
    private JButton           btnRiwayat;
    private JTextArea         areaData;
    private JLabel            lblKapasitas;
    private JLabel            lblNotifikasi;
    private JLabel            lblCountdown;
    private JProgressBar      progressGudang;
    private Gudang            gudang;

    // Countdown detik ke penyusutan berikutnya
    private int detikCountdown = 60;
    private Timer timerCountdown;
    private Timer timerPenyusutan;

    private static final Color BG       = new Color(33, 37, 41);
    private static final Color GREEN    = new Color(40, 167, 69);
    private static final Color BLUE     = new Color(23, 162, 184);
    private static final Color YELLOW   = new Color(255, 193, 7);
    private static final Color RED      = new Color(220, 53, 69);
    private static final Color INPUT    = new Color(52, 58, 64);
    private static final Color BORDER   = new Color(70, 75, 82);
    private static final Color TEXT_DIM = new Color(150, 157, 166);

    private static final String[] JENIS_SAMPAH = {
            "-- Pilih Jenis Sampah --",
            "Plastik", "Kertas / Kardus", "Kaca / Botol",
            "Logam / Kaleng", "Sampah Organik", "Elektronik (E-Waste)",
            "Tekstil / Kain", "Minyak Jelantah", "Baterai Bekas", "Lainnya"
    };

    public InventoryFrame() {
        gudang = new Gudang("G01", "Gudang Utama", 100);

        setTitle("Dashboard Bank Sampah  —  " + Session.namaLengkap);
        setSize(620, 790);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setResizable(false);
        setLayout(null);
        getContentPane().setBackground(BG);

        buildUI();
        updateUIKapasitas();
        startTimers();

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                stopTimers();
                dispose();
            }
        });
    }

    // ══════════════════════════════════════════════
    //  TIMER — penyusutan tiap 60 detik + countdown
    // ══════════════════════════════════════════════
    private void startTimers() {

        // Countdown label update tiap 1 detik
        timerCountdown = new Timer(1000, e -> {
            detikCountdown--;
            if (detikCountdown < 0) detikCountdown = 60;
            lblCountdown.setText("Penyusutan berikutnya: " + detikCountdown + " detik");
        });
        timerCountdown.start();

        // Penyusutan 10 KG tiap 60 detik — update DB + refresh UI
        timerPenyusutan = new Timer(60_000, e -> {
            detikCountdown = 60;
            terapkanPenyusutan();
        });
        timerPenyusutan.start();
    }

    private void stopTimers() {
        if (timerCountdown  != null) timerCountdown.stop();
        if (timerPenyusutan != null) timerPenyusutan.stop();
    }

    private void terapkanPenyusutan() {
        // loadDariDB() di Gudang sudah menghitung dan menyimpan penyusutan
        gudang.loadDariDB();
        updateUIKapasitas();
        areaData.append("[PENYUSUTAN] -10 KG otomatis | Sisa: "
                + String.format("%.1f", gudang.getBeratSekarang()) + " KG\n");
        areaData.setCaretPosition(areaData.getDocument().getLength());
    }

    // ══════════════════════════════════════════════
    //  BUILD UI
    // ══════════════════════════════════════════════
    private void buildUI() {

        // Header
        JLabel icon = new JLabel("♻");
        icon.setBounds(30, 20, 50, 42);
        icon.setFont(new Font("Segoe UI", Font.PLAIN, 34));
        icon.setForeground(GREEN);
        add(icon);

        JLabel title = new JLabel("INPUT SETOR SAMPAH");
        title.setBounds(80, 22, 380, 38);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(GREEN);
        add(title);

        JLabel lblUser = new JLabel("👤 " + Session.namaLengkap);
        lblUser.setBounds(380, 28, 210, 20);
        lblUser.setForeground(TEXT_DIM);
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblUser.setHorizontalAlignment(SwingConstants.RIGHT);
        add(lblUser);

        addSep(30, 68, 560);

        // Jenis sampah
        add(fieldLabel("Jenis Sampah", 30, 82));
        cmbJenisSampah = buildComboBox();
        cmbJenisSampah.setBounds(30, 106, 560, 44);
        add(cmbJenisSampah);

        // Berat
        add(fieldLabel("Berat Sampah (KG)", 30, 164));
        txtBerat = new JTextField();
        txtBerat.setBounds(30, 186, 560, 44);
        styleInput(txtBerat);
        add(txtBerat);

        // Tombol
        btnTambah = btn("Tambah Setoran", GREEN);
        btnTambah.setBounds(30, 252, 560, 46);
        add(btnTambah);

        btnExport = btn("Export Laporan CSV", BLUE);
        btnExport.setBounds(30, 312, 272, 42);
        add(btnExport);

        btnRiwayat = btn("Riwayat Pergerakan Stok", new Color(80, 86, 94));
        btnRiwayat.setBounds(318, 312, 272, 42);
        add(btnRiwayat);

        addSep(30, 370, 560);

        // Kapasitas header
        lblKapasitas = new JLabel("Total Gudang : 0,0 / 100,0 KG");
        lblKapasitas.setBounds(30, 380, 350, 24);
        lblKapasitas.setForeground(Color.WHITE);
        lblKapasitas.setFont(new Font("Segoe UI", Font.BOLD, 14));
        add(lblKapasitas);

        JLabel lblLive = new JLabel("● LIVE");
        lblLive.setBounds(498, 383, 92, 18);
        lblLive.setForeground(GREEN);
        lblLive.setFont(new Font("Segoe UI", Font.BOLD, 11));
        add(lblLive);

        // Progress bar — teks putih
        progressGudang = new JProgressBar(0, 100) {
            @Override
            public void updateUI() {
                setUI(new javax.swing.plaf.basic.BasicProgressBarUI() {
                    @Override protected Color getSelectionForeground() { return Color.WHITE; }
                    @Override protected Color getSelectionBackground() { return Color.WHITE; }
                });
            }
        };
        progressGudang.setBounds(30, 412, 560, 26);
        progressGudang.setStringPainted(true);
        progressGudang.setString("0%");
        progressGudang.setFont(new Font("Segoe UI", Font.BOLD, 11));
        progressGudang.setForeground(GREEN);
        progressGudang.setBackground(new Color(52, 58, 64));
        progressGudang.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        add(progressGudang);

        lblNotifikasi = new JLabel("Memuat kapasitas gudang...");
        lblNotifikasi.setBounds(30, 443, 560, 20);
        lblNotifikasi.setForeground(TEXT_DIM);
        lblNotifikasi.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        add(lblNotifikasi);

        // Countdown penyusutan
        lblCountdown = new JLabel("Penyusutan berikutnya: 60 detik");
        lblCountdown.setBounds(30, 466, 560, 18);
        lblCountdown.setForeground(new Color(100, 108, 120));
        lblCountdown.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        add(lblCountdown);

        addSep(30, 494, 560);

        // Log aktivitas
        JLabel lblLog = new JLabel("Log Aktivitas");
        lblLog.setBounds(30, 502, 200, 20);
        lblLog.setForeground(TEXT_DIM);
        lblLog.setFont(new Font("Segoe UI", Font.BOLD, 13));
        add(lblLog);

        areaData = new JTextArea();
        areaData.setEditable(false);
        areaData.setBackground(new Color(43, 48, 53));
        areaData.setForeground(new Color(200, 210, 220));
        areaData.setFont(new Font("Consolas", Font.PLAIN, 13));
        areaData.setLineWrap(true);
        areaData.setWrapStyleWord(true);
        areaData.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JScrollPane scroll = new JScrollPane(areaData);
        scroll.setBounds(30, 528, 560, 210);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.getViewport().setBackground(new Color(43, 48, 53));
        add(scroll);

        // Actions
        btnTambah.addActionListener(e  -> handleTambah());
        btnExport.addActionListener(e  -> new ExportFrame().setVisible(true));
        btnRiwayat.addActionListener(e -> tampilkanRiwayat());
    }

    // ══════════════════════════════════════════════
    //  HANDLE TAMBAH SETORAN
    // ══════════════════════════════════════════════
    private void handleTambah() {

        if (cmbJenisSampah.getSelectedIndex() == 0) {
            tunjukError("Pilih jenis sampah terlebih dahulu!"); return;
        }

        String nama = (String) cmbJenisSampah.getSelectedItem();
        double berat;

        try {
            berat = Double.parseDouble(txtBerat.getText().trim());
            if (berat <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            tunjukError("Berat harus angka lebih dari 0!"); return;
        }

        try {
            gudang.tambahSampah(berat);

            Connection conn = KoneksiDB.getKoneksi();
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO tb_stok_sampah " +
                            "(id_gudang, jenis_sampah, berat_sekarang, username) VALUES (?,?,?,?)");
            ps.setString(1, "G01");
            ps.setString(2, nama);
            ps.setDouble(3, berat);
            ps.setString(4, Session.username);
            ps.executeUpdate();

            areaData.append("[TAMBAH] " + Session.username
                    + " | " + nama + " | +" + berat + " KG\n");
            areaData.setCaretPosition(areaData.getDocument().getLength());

            updateUIKapasitas();
            cmbJenisSampah.setSelectedIndex(0);
            txtBerat.setText("");
            txtBerat.requestFocus();

        } catch (WarehouseFullException ex) {
            tunjukError(ex.getMessage());
        } catch (Exception ex) {
            tunjukError("Error: " + ex.getMessage());
        }
    }

    // ══════════════════════════════════════════════
    //  UPDATE UI KAPASITAS
    // ══════════════════════════════════════════════
    private void updateUIKapasitas() {

        double berat  = gudang.getBeratSekarang();
        double maks   = gudang.getKapasitasMaksimal();
        double sisaKg = maks - berat;
        int persen    = (int) Math.min(100, (berat / maks) * 100);

        lblKapasitas.setText(String.format("Total Gudang : %.1f / %.1f KG", berat, maks));
        progressGudang.setValue(persen);
        progressGudang.setString(persen + "%");

        switch (gudang.getStatusKapasitas()) {
            case WARNING:
                progressGudang.setForeground(YELLOW);
                lblNotifikasi.setForeground(YELLOW);
                lblNotifikasi.setText(String.format(
                        "⚠ WARNING — Kapasitas tersisa %.1f KG (%d%% terpakai)", sisaKg, persen));
                break;
            case DANGER:
                progressGudang.setForeground(RED);
                lblNotifikasi.setForeground(RED);
                lblNotifikasi.setText(String.format(
                        "🚨 DANGER — Kapasitas tersisa %.1f KG (%d%% terpakai)", sisaKg, persen));
                break;
            case PENUH:
                progressGudang.setForeground(new Color(180, 30, 30));
                lblNotifikasi.setForeground(RED);
                lblNotifikasi.setText("🚫 GUDANG PENUH — Tidak ada kapasitas tersisa!");
                break;
            default:
                progressGudang.setForeground(GREEN);
                lblNotifikasi.setForeground(TEXT_DIM);
                lblNotifikasi.setText(String.format(
                        "Kapasitas gudang: %.1f / %.1f KG (%d%% terpakai)", berat, maks, persen));
                break;
        }
    }

    // ══════════════════════════════════════════════
    //  RIWAYAT
    // ══════════════════════════════════════════════
    private void tampilkanRiwayat() {

        TransaksiDAOImpl dao = new TransaksiDAOImpl();
        List<LogGudang> logs = dao.getRiwayatPergerakan("G01");

        if (logs.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Belum ada riwayat.", "Riwayat Stok",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-20s %-16s %10s %11s %10s%n",
                "Waktu", "Aktivitas", "Sebelum", "Perubahan", "Sesudah"));
        sb.append("─".repeat(72)).append("\n");

        for (LogGudang log : logs) {
            sb.append(String.format("%-20s %-16s %8.2f KG %+9.2f KG %8.2f KG%n",
                    log.getWaktuLog().toString().replace("T", " ").substring(0, 19),
                    log.getJenisAktivitas(),
                    log.getBeratSebelum(),
                    log.getPerubahanBerat(),
                    log.getBeratSesudah()));
        }

        JTextArea ta = new JTextArea(sb.toString());
        ta.setEditable(false);
        ta.setFont(new Font("Consolas", Font.PLAIN, 12));
        ta.setBackground(new Color(43, 48, 53));
        ta.setForeground(new Color(200, 210, 220));

        JScrollPane sp = new JScrollPane(ta);
        sp.setPreferredSize(new Dimension(700, 340));
        JOptionPane.showMessageDialog(this, sp,
                "Riwayat Pergerakan Stok — G01", JOptionPane.PLAIN_MESSAGE);
    }

    // ══════════════════════════════════════════════
    //  COMBOBOX CUSTOM
    // ══════════════════════════════════════════════
    private JComboBox<String> buildComboBox() {

        JComboBox<String> cmb = new JComboBox<>(JENIS_SAMPAH);
        cmb.setBackground(INPUT);
        cmb.setForeground(Color.WHITE);
        cmb.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cmb.setFocusable(false);
        cmb.setBorder(BorderFactory.createLineBorder(BORDER, 1));

        cmb.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton a = new JButton("▾");
                a.setBackground(new Color(64, 70, 78));
                a.setForeground(new Color(180, 186, 194));
                a.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                a.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, BORDER));
                a.setFocusPainted(false);
                a.setContentAreaFilled(false);
                a.setOpaque(true);
                a.setPreferredSize(new Dimension(36, 44));
                return a;
            }

            @Override
            protected ComboPopup createPopup() {
                BasicComboPopup p = new BasicComboPopup(comboBox) {
                    @Override protected void configurePopup() {
                        super.configurePopup();
                        setBorder(BorderFactory.createLineBorder(BORDER));
                    }
                };
                p.getList().setBackground(INPUT);
                p.getList().setForeground(Color.WHITE);
                p.getList().setSelectionBackground(new Color(64, 70, 78));
                p.getList().setSelectionForeground(Color.WHITE);
                p.getList().setFont(new Font("Segoe UI", Font.PLAIN, 14));
                return p;
            }

            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle b, boolean f) {
                g.setColor(INPUT);
                g.fillRect(b.x, b.y, b.width, b.height);
            }
        });

        cmb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBackground(isSelected ? new Color(64, 70, 78) : INPUT);
                setForeground(index == 0 ? TEXT_DIM : Color.WHITE);
                setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
                return this;
            }
        });

        return cmb;
    }

    // ── Helpers ──
    private void tunjukError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Perhatian", JOptionPane.ERROR_MESSAGE);
    }

    private void addSep(int x, int y, int w) {
        JSeparator s = new JSeparator();
        s.setBounds(x, y, w, 1);
        s.setForeground(BORDER);
        add(s);
    }

    private JLabel fieldLabel(String text, int x, int y) {
        JLabel l = new JLabel(text);
        l.setBounds(x, y, 300, 18);
        l.setForeground(TEXT_DIM);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return l;
    }

    private void styleInput(JTextField tf) {
        tf.setBackground(INPUT);
        tf.setForeground(Color.WHITE);
        tf.setCaretColor(Color.WHITE);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
    }

    private JButton btn(String text, Color color) {
        JButton b = new JButton(text);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
}
