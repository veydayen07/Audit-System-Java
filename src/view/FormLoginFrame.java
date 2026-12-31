package view;

import dao.UserDAO;
import java.awt.*;
import java.util.prefs.Preferences;
import javax.swing.*;
import util.SessionManager;
import util.Theme;

/**
 * Halaman Login (meniru login.php).
 */
public class FormLoginFrame extends JFrame {

    private final JTextField txtUsername = Theme.textField("Username");
    private final JPasswordField txtPassword = Theme.passwordField("Password");
    private final JCheckBox chkRemember = new JCheckBox("Ingat saya");
    private final JLabel lblError = new JLabel(" ");
    private final Preferences pref = Preferences.userNodeForPackage(FormLoginFrame.class);

    public FormLoginFrame() {
        setTitle("Masuk - AuditSystem");
        txtUsername.setText(pref.get("username", ""));
        chkRemember.setSelected(!txtUsername.getText().isEmpty());
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(540, 600);
        setMinimumSize(new Dimension(480, 540));
        setLocationRelativeTo(null);

        boolean canRegisterInitialUser = false;
        try {
            canRegisterInitialUser = !new UserDAO().hasAnyUsers();
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
        final boolean showInitialRegistration = canRegisterInitialUser;

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(Theme.BG_SURFACE);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setPreferredSize(new Dimension(420, showInitialRegistration ? 460 : 420));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_CARD, 1),
                BorderFactory.createEmptyBorder(30, 32, 26, 32)));

        // Header
        JLabel title = new JLabel("AuditSystem", SwingConstants.CENTER);
        title.setFont(Theme.font(Font.BOLD, 28));
        title.setForeground(Theme.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Portal Kepatuhan & Audit Perusahaan", SwingConstants.CENTER);
        sub.setFont(Theme.font(Font.PLAIN, 13));
        sub.setForeground(Theme.TEXT_MUTED);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblError.setFont(Theme.font(Font.PLAIN, 12));
        lblError.setForeground(Theme.DANGER);
        lblError.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel formFields = new JPanel(new GridBagLayout());
        formFields.setOpaque(false);
        formFields.setMaximumSize(new Dimension(360, 175));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 4, 0);
        formFields.add(Theme.fieldLabel("Username"), gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 12, 0);
        txtUsername.setPreferredSize(new Dimension(340, 38));
        formFields.add(txtUsername, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 4, 0);
        formFields.add(Theme.fieldLabel("Password"), gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 10, 0);
        txtPassword.setPreferredSize(new Dimension(340, 38));
        formFields.add(txtPassword, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 8, 0);
        chkRemember.setOpaque(false);
        chkRemember.setFont(Theme.font(Font.PLAIN, 12));
        chkRemember.setForeground(Theme.TEXT_MUTED);
        formFields.add(chkRemember, gbc);

        JButton btnLogin = Theme.primaryButton("Masuk");
        btnLogin.setMaximumSize(new Dimension(360, 40));
        btnLogin.setPreferredSize(new Dimension(340, 40));
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel secureNote = new JLabel("Akses Khusus Pengguna Terdaftar. Akses tanpa izin dilarang.", SwingConstants.CENTER);
        secureNote.setFont(Theme.font(Font.PLAIN, 12));
        secureNote.setForeground(Theme.TEXT_MUTED);
        secureNote.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel regRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        regRow.setOpaque(false);
        JLabel noAcc = new JLabel("Belum ada akun administrator?");
        noAcc.setFont(Theme.font(Font.PLAIN, 12));
        noAcc.setForeground(Theme.TEXT_MUTED);
        JLabel regLink = new JLabel("Daftarkan admin pertama");
        regLink.setFont(Theme.font(Font.BOLD, 12));
        regLink.setForeground(Theme.PRIMARY);
        regLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        regRow.add(noAcc);
        regRow.add(regLink);

        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(sub);
        card.add(Box.createVerticalStrut(14));
        card.add(lblError);
        card.add(Box.createVerticalStrut(8));
        card.add(formFields);
        card.add(Box.createVerticalStrut(6));
        card.add(btnLogin);
        card.add(Box.createVerticalStrut(14));
        card.add(new JSeparator());
        card.add(Box.createVerticalStrut(10));
        card.add(secureNote);
        if (showInitialRegistration) {
            card.add(Box.createVerticalStrut(8));
            card.add(regRow);
        }

        root.add(card);
        setContentPane(root);

        btnLogin.addActionListener(e -> doLogin());
        txtPassword.addActionListener(e -> doLogin());
        txtUsername.addActionListener(e -> txtPassword.requestFocusInWindow());
        if (showInitialRegistration) {
            regLink.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    new RegisterFrame().setVisible(true);
                    dispose();
                }
            });
        }
    }

    private void doLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            lblError.setText("Isi username dan password.");
            return;
        }
        try {
            UserDAO.LoginResult res = new UserDAO().login(username, password);
            if (res.user != null) {
                SessionManager.get().login(res.user);
                if (chkRemember.isSelected()) {
                    pref.put("username", username);
                } else {
                    pref.remove("username");
                }
                new MainFrame().setVisible(true);
                dispose();
            } else {
                lblError.setText(res.errorMessage);
                txtPassword.setText("");
            }
        } catch (RuntimeException ex) {
            lblError.setText("Gagal terhubung ke database.");
            Theme.showError(this, ex.getMessage());
        }
    }
}
