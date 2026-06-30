import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * LoginForm — Login & Register dengan CardLayout.
 * Fix: INSERT tanpa kolom id_user (AUTO_INCREMENT).
 * Fix: Ukuran window disesuaikan agar tidak terpotong.
 */
public class LoginForm extends JFrame {

    // ── Warna tema ──
    private static final Color BG    = new Color(33, 37, 41);
    private static final Color GREEN = new Color(40, 167, 69);
    private static final Color GRAY  = new Color(108, 117, 125);
    private static final Color INPUT = new Color(52, 58, 64);

    private static final String CARD_LOGIN    = "LOGIN";
    private static final String CARD_REGISTER = "REGISTER";

    private CardLayout cardLayout;
    private JPanel     mainPanel;

    // Login
    private JTextField     txtLoginUsername;
    private JPasswordField txtLoginPassword;
    private JButton        btnLogin;
    private JProgressBar   progressLogin;
    private JLabel         lblLoginError;

    // Register
    private JTextField     txtRegNamaLengkap;
    private JTextField     txtRegUsername;
    private JPasswordField txtRegPassword;
    private JPasswordField txtRegKonfirmasi;
    private JButton        btnRegister;
    private JProgressBar   progressRegister;
    private JLabel         lblRegError;

    public LoginForm() {

        setTitle("Bank Sampah Management");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        cardLayout = new CardLayout();
        mainPanel  = new JPanel(cardLayout);
        mainPanel.setBackground(BG);

        mainPanel.add(buildPanelLogin(),    CARD_LOGIN);
        mainPanel.add(buildPanelRegister(), CARD_REGISTER);

        setContentPane(mainPanel);
        pack();
        setLocationRelativeTo(null);
        cardLayout.show(mainPanel, CARD_LOGIN);
    }

    // ══════════════════════════════════════════════
    //  PANEL LOGIN
    // ══════════════════════════════════════════════
    private JPanel buildPanelLogin() {

        JPanel p = new JPanel(null);
        p.setBackground(BG);
        p.setPreferredSize(new Dimension(420, 420));

        // ── Header ──
        JLabel icon = new JLabel("♻");
        icon.setBounds(40, 30, 50, 50);
        icon.setFont(new Font("Segoe UI", Font.PLAIN, 36));
        icon.setForeground(GREEN);
        p.add(icon);

        JLabel title = new JLabel("LOGIN SYSTEM");
        title.setBounds(90, 38, 260, 36);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(GREEN);
        p.add(title);

        JSeparator sep = new JSeparator();
        sep.setBounds(40, 85, 340, 2);
        sep.setForeground(new Color(60, 65, 70));
        p.add(sep);

        // ── Username ──
        p.add(label("Username", 40, 100));

        txtLoginUsername = inputField();
        txtLoginUsername.setBounds(40, 122, 340, 40);
        p.add(txtLoginUsername);

        // ── Password ──
        p.add(label("Password", 40, 175));

        txtLoginPassword = new JPasswordField();
        styleInput(txtLoginPassword);
        txtLoginPassword.setBounds(40, 197, 340, 40);
        p.add(txtLoginPassword);

        // ── Error label ──
        lblLoginError = errorLabel();
        lblLoginError.setBounds(40, 244, 340, 18);
        p.add(lblLoginError);

        // ── Tombol LOGIN ──
        btnLogin = button("LOGIN", GREEN);
        btnLogin.setBounds(40, 268, 340, 44);
        p.add(btnLogin);

        // ── Progress bar ──
        progressLogin = progressBar();
        progressLogin.setBounds(40, 318, 340, 6);
        p.add(progressLogin);

        // ── Link ke Register ──
        JPanel linkPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        linkPanel.setBackground(BG);
        linkPanel.setBounds(40, 332, 340, 24);

        JLabel lblSwitch = new JLabel("Belum punya akun?");
        lblSwitch.setForeground(GRAY);
        lblSwitch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        linkPanel.add(lblSwitch);

        JButton btnKeReg = linkBtn("Daftar di sini");
        linkPanel.add(btnKeReg);
        p.add(linkPanel);

        // ── Actions ──
        btnLogin.addActionListener(e -> startLoginWorker());
        txtLoginPassword.addActionListener(e -> startLoginWorker());
        btnKeReg.addActionListener(e -> {
            clearRegisterForm();
            lblRegError.setText("");
            cardLayout.show(mainPanel, CARD_REGISTER);
        });

        return p;
    }

    // ══════════════════════════════════════════════
    //  PANEL REGISTER
    // ══════════════════════════════════════════════
    private JPanel buildPanelRegister() {

        JPanel p = new JPanel(null);
        p.setBackground(BG);
        p.setPreferredSize(new Dimension(420, 530));

        // ── Header ──
        JLabel icon = new JLabel("♻");
        icon.setBounds(40, 28, 50, 46);
        icon.setFont(new Font("Segoe UI", Font.PLAIN, 34));
        icon.setForeground(GREEN);
        p.add(icon);

        JLabel title = new JLabel("BUAT AKUN BARU");
        title.setBounds(90, 35, 290, 34);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(GREEN);
        p.add(title);

        JSeparator sep = new JSeparator();
        sep.setBounds(40, 80, 340, 2);
        sep.setForeground(new Color(60, 65, 70));
        p.add(sep);

        // ── Nama Lengkap ──
        p.add(label("Nama Lengkap", 40, 94));
        txtRegNamaLengkap = inputField();
        txtRegNamaLengkap.setBounds(40, 114, 340, 40);
        p.add(txtRegNamaLengkap);

        // ── Username ──
        p.add(label("Username", 40, 165));
        txtRegUsername = inputField();
        txtRegUsername.setBounds(40, 185, 340, 40);
        p.add(txtRegUsername);

        // ── Password ──
        p.add(label("Password", 40, 236));
        txtRegPassword = new JPasswordField();
        styleInput(txtRegPassword);
        txtRegPassword.setBounds(40, 256, 340, 40);
        p.add(txtRegPassword);

        // ── Konfirmasi ──
        p.add(label("Konfirmasi Password", 40, 307));
        txtRegKonfirmasi = new JPasswordField();
        styleInput(txtRegKonfirmasi);
        txtRegKonfirmasi.setBounds(40, 327, 340, 40);
        p.add(txtRegKonfirmasi);

        // ── Error label ──
        lblRegError = errorLabel();
        lblRegError.setBounds(40, 374, 340, 18);
        p.add(lblRegError);

        // ── Tombol DAFTAR ──
        btnRegister = button("DAFTAR", GREEN);
        btnRegister.setBounds(40, 396, 340, 44);
        p.add(btnRegister);

        // ── Progress bar ──
        progressRegister = progressBar();
        progressRegister.setBounds(40, 446, 340, 6);
        p.add(progressRegister);

        // ── Link ke Login ──
        JPanel linkPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        linkPanel.setBackground(BG);
        linkPanel.setBounds(40, 460, 340, 24);

        JLabel lblSwitch = new JLabel("Sudah punya akun?");
        lblSwitch.setForeground(GRAY);
        lblSwitch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        linkPanel.add(lblSwitch);

        JButton btnKeLogin = linkBtn("Masuk di sini");
        linkPanel.add(btnKeLogin);
        p.add(linkPanel);

        // ── Actions ──
        btnRegister.addActionListener(e -> startRegisterWorker());
        btnKeLogin.addActionListener(e -> cardLayout.show(mainPanel, CARD_LOGIN));

        return p;
    }

    // ══════════════════════════════════════════════
    //  WORKER: LOGIN
    // ══════════════════════════════════════════════
    private void startLoginWorker() {

        String username = txtLoginUsername.getText().trim();
        String password = new String(txtLoginPassword.getPassword());

        lblLoginError.setText("");

        if (username.isBlank() || password.isBlank()) {
            lblLoginError.setText("Username dan password wajib diisi!");
            return;
        }

        setLoginBusy(true);

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {

            String namaDb = "";

            @Override
            protected Boolean doInBackground() throws Exception {
                Connection conn = KoneksiDB.getKoneksi();
                // Gunakan kolom yg ada: id, username, password, nama_lengkap
                String sql = "SELECT nama_lengkap FROM tb_user " +
                        "WHERE username = ? AND password = ?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, username);
                ps.setString(2, password);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    namaDb = rs.getString("nama_lengkap");
                    return true;
                }
                return false;
            }

            @Override
            protected void done() {
                setLoginBusy(false);
                try {
                    if (get()) {
                        Session.username    = username;
                        Session.namaLengkap = namaDb;
                        JOptionPane.showMessageDialog(
                                LoginForm.this,
                                "Selamat datang, " + namaDb + "!",
                                "Login Berhasil",
                                JOptionPane.INFORMATION_MESSAGE);
                        new InventoryFrame().setVisible(true);
                        dispose();
                    } else {
                        lblLoginError.setText("Username atau password salah!");
                    }
                } catch (Exception ex) {
                    lblLoginError.setText("Error: " + ex.getMessage());
                }
            }
        };

        worker.execute();
    }

    // ══════════════════════════════════════════════
    //  WORKER: REGISTER
    //  FIX: INSERT tanpa kolom id_user (AUTO_INCREMENT)
    // ══════════════════════════════════════════════
    private void startRegisterWorker() {

        String namaLengkap = txtRegNamaLengkap.getText().trim();
        String username    = txtRegUsername.getText().trim();
        String password    = new String(txtRegPassword.getPassword());
        String konfirmasi  = new String(txtRegKonfirmasi.getPassword());

        lblRegError.setText("");

        // ── Validasi ──
        if (namaLengkap.isBlank() || username.isBlank() || password.isBlank()) {
            lblRegError.setText("Semua field wajib diisi!");
            return;
        }
        if (username.length() < 4) {
            lblRegError.setText("Username minimal 4 karakter!");
            return;
        }
        if (password.length() < 6) {
            lblRegError.setText("Password minimal 6 karakter!");
            return;
        }
        if (!password.equals(konfirmasi)) {
            lblRegError.setText("Password dan konfirmasi tidak cocok!");
            return;
        }

        setRegisterBusy(true);

        SwingWorker<String, Void> worker = new SwingWorker<>() {

            @Override
            protected String doInBackground() throws Exception {

                Connection conn = KoneksiDB.getKoneksi();

                // Cek duplikat username
                PreparedStatement cek = conn.prepareStatement(
                        "SELECT username FROM tb_user WHERE username = ?");
                cek.setString(1, username);
                if (cek.executeQuery().next()) return "USERNAME_TAKEN";

                // INSERT — tanpa id_user, biarkan AUTO_INCREMENT
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO tb_user (username, password, nama_lengkap) " +
                                "VALUES (?, ?, ?)");
                ps.setString(1, username);
                ps.setString(2, password);
                ps.setString(3, namaLengkap);
                ps.executeUpdate();

                return "SUCCESS";
            }

            @Override
            protected void done() {
                setRegisterBusy(false);
                try {
                    String result = get();
                    if ("SUCCESS".equals(result)) {
                        JOptionPane.showMessageDialog(
                                LoginForm.this,
                                "Akun berhasil dibuat!\nSilakan login dengan akun baru kamu.",
                                "Registrasi Berhasil",
                                JOptionPane.INFORMATION_MESSAGE);
                        clearRegisterForm();
                        cardLayout.show(mainPanel, CARD_LOGIN);
                        txtLoginUsername.setText(username);
                        txtLoginPassword.requestFocus();
                    } else {
                        lblRegError.setText(
                                "Username \"" + username + "\" sudah digunakan.");
                    }
                } catch (Exception ex) {
                    lblRegError.setText("Gagal: " + ex.getMessage());
                }
            }
        };

        worker.execute();
    }

    // ── State helpers ──
    private void setLoginBusy(boolean busy) {
        btnLogin.setEnabled(!busy);
        progressLogin.setVisible(busy);
    }

    private void setRegisterBusy(boolean busy) {
        btnRegister.setEnabled(!busy);
        progressRegister.setVisible(busy);
    }

    private void clearRegisterForm() {
        txtRegNamaLengkap.setText("");
        txtRegUsername.setText("");
        txtRegPassword.setText("");
        txtRegKonfirmasi.setText("");
    }

    // ── UI factory helpers ──
    private JLabel label(String text, int x, int y) {
        JLabel lbl = new JLabel(text);
        lbl.setBounds(x, y, 260, 18);
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return lbl;
    }

    private JLabel errorLabel() {
        JLabel lbl = new JLabel("");
        lbl.setForeground(new Color(220, 53, 69));
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setHorizontalAlignment(SwingConstants.CENTER);
        return lbl;
    }

    private JTextField inputField() {
        JTextField tf = new JTextField();
        styleInput(tf);
        return tf;
    }

    private void styleInput(JTextField tf) {
        tf.setBackground(INPUT);
        tf.setForeground(Color.WHITE);
        tf.setCaretColor(Color.WHITE);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 75, 80)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
    }

    private JButton button(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton linkBtn(String text) {
        JButton btn = new JButton("<html><u>" + text + "</u></html>");
        btn.setBackground(BG);
        btn.setForeground(GREEN);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(0, 0, 0, 0));
        return btn;
    }

    private JProgressBar progressBar() {
        JProgressBar pb = new JProgressBar();
        pb.setIndeterminate(true);
        pb.setForeground(GREEN);
        pb.setBackground(new Color(52, 58, 64));
        pb.setVisible(false);
        return pb;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}
