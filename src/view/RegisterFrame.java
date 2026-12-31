package view;

import dao.UserDAO;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import util.Theme;

/**
 * Halaman Registrasi Superadmin (meniru register.php).
 */
public class RegisterFrame extends JFrame {

    private final JTextField txtFullName = Theme.textField("Nama Lengkap");
    private final JTextField txtUsername = Theme.textField("Username");
    private final JPasswordField txtPassword = Theme.passwordField("Password");
    private final JLabel lblStatus = new JLabel(" ");

    public RegisterFrame() {
        setTitle("Registrasi - AuditSystem");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(540, 650);
        setMinimumSize(new Dimension(480, 580));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(Theme.BG_SURFACE);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setPreferredSize(new Dimension(420, 520));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_CARD, 1),
                BorderFactory.createEmptyBorder(28, 32, 24, 32)));

        JLabel title = new JLabel("AuditSystem", SwingConstants.CENTER);
        title.setFont(Theme.font(Font.BOLD, 28));
        title.setForeground(Theme.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Portal Kepatuhan & Audit Perusahaan", SwingConstants.CENTER);
        sub.setFont(Theme.font(Font.PLAIN, 13));
        sub.setForeground(Theme.TEXT_MUTED);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblStatus.setFont(Theme.font(Font.PLAIN, 12));
        lblStatus.setForeground(Theme.DANGER);
        lblStatus.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel formFields = new JPanel(new GridBagLayout());
        formFields.setOpaque(false);
        formFields.setMaximumSize(new Dimension(360, 235));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        gbc.gridy = 0; gbc.insets = new Insets(0, 0, 4, 0);
        formFields.add(Theme.fieldLabel("Nama Lengkap"), gbc);
        gbc.gridy = 1; gbc.insets = new Insets(0, 0, 10, 0);
        txtFullName.setPreferredSize(new Dimension(340, 38));
        formFields.add(txtFullName, gbc);

        gbc.gridy = 2; gbc.insets = new Insets(0, 0, 4, 0);
        formFields.add(Theme.fieldLabel("Username"), gbc);
        gbc.gridy = 3; gbc.insets = new Insets(0, 0, 10, 0);
        txtUsername.setPreferredSize(new Dimension(340, 38));
        formFields.add(txtUsername, gbc);

        gbc.gridy = 4; gbc.insets = new Insets(0, 0, 4, 0);
        formFields.add(Theme.fieldLabel("Password"), gbc);
        gbc.gridy = 5; gbc.insets = new Insets(0, 0, 10, 0);
        txtPassword.setPreferredSize(new Dimension(340, 38));
        formFields.add(txtPassword, gbc);

        JPanel optRow = new JPanel(new BorderLayout());
        optRow.setOpaque(false);
        JCheckBox chkSuper = new JCheckBox("Registrasi Superadmin", true);
        chkSuper.setEnabled(false);
        chkSuper.setOpaque(false);
        chkSuper.setFont(Theme.font(Font.PLAIN, 12));
        JLabel loginLink = new JLabel("Sudah punya akun? Masuk");
        loginLink.setFont(Theme.font(Font.BOLD, 12));
        loginLink.setForeground(Theme.PRIMARY);
        loginLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        optRow.add(chkSuper, BorderLayout.WEST);
        optRow.add(loginLink, BorderLayout.EAST);
        gbc.gridy = 6; gbc.insets = new Insets(0, 0, 8, 0);
        formFields.add(optRow, gbc);

        JButton btnSignUp = Theme.primaryButton("Daftar");
        btnSignUp.setMaximumSize(new Dimension(360, 40));
        btnSignUp.setPreferredSize(new Dimension(340, 40));
        btnSignUp.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel secureNote = new JLabel("Akses Khusus Pengguna Terdaftar. Akses tanpa izin dilarang.", SwingConstants.CENTER);
        secureNote.setFont(Theme.font(Font.PLAIN, 12));
        secureNote.setForeground(Theme.TEXT_MUTED);
        secureNote.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(sub);
        card.add(Box.createVerticalStrut(12));
        card.add(lblStatus);
        card.add(Box.createVerticalStrut(8));
        card.add(formFields);
        card.add(Box.createVerticalStrut(8));
        card.add(btnSignUp);
        card.add(Box.createVerticalStrut(14));
        card.add(new JSeparator());
        card.add(Box.createVerticalStrut(10));
        card.add(secureNote);

        root.add(card);
        setContentPane(root);

        btnSignUp.addActionListener(e -> doRegister());
        loginLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                new FormLoginFrame().setVisible(true);
                dispose();
            }
        });
    }

    private void doRegister() {
        String fullName = txtFullName.getText().trim();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (fullName.isEmpty() || username.isEmpty() || password.isEmpty()) {
            lblStatus.setForeground(Theme.DANGER);
            lblStatus.setText("Semua field harus diisi.");
            return;
        }
        if (password.length() < 8) {
            lblStatus.setForeground(Theme.DANGER);
            lblStatus.setText("Password minimal 8 karakter.");
            return;
        }
        try {
            UserDAO dao = new UserDAO();
            if (dao.usernameExists(username)) {
                lblStatus.setForeground(Theme.DANGER);
                lblStatus.setText("Username sudah terdaftar. Silakan gunakan username lain.");
                return;
            }
            dao.registerSuperadmin(fullName, username, password);
            lblStatus.setForeground(Theme.SUCCESS);
            lblStatus.setText("Registrasi berhasil. Silakan login.");
            txtFullName.setText("");
            txtUsername.setText("");
            txtPassword.setText("");
        } catch (RuntimeException ex) {
            lblStatus.setForeground(Theme.DANGER);
            lblStatus.setText(ex.getMessage());
        }
    }
}
