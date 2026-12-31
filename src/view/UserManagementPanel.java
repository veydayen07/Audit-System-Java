package view;

import dao.OutletDAO;
import dao.RoleDAO;
import dao.UserDAO;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Outlet;
import model.Role;
import model.User;
import util.ComboItem;
import util.PaginationBar;
import util.Refreshable;
import util.SessionManager;
import util.TableActionColumn;
import util.Theme;

public class UserManagementPanel extends JPanel implements Refreshable {

    private final UserDAO userDAO = new UserDAO();
    private final RoleDAO roleDAO = new RoleDAO();
    private final OutletDAO outletDAO = new OutletDAO();
    private final JTextField txtFullName = Theme.textField("Nama lengkap");
    private final JTextField txtUsername = Theme.textField("Username");
    private final JPasswordField txtPassword = Theme.passwordField("Password");
    private final JComboBox<ComboItem> cbRole = Theme.comboBox();
    private final JComboBox<ComboItem> cbOutlet = Theme.comboBox();
    private final JComboBox<String> cbStatus = Theme.comboBox();
    private final JTextField txtSearch = Theme.textField("Cari nama, username, role...");
    private final JComboBox<Integer> cbPerPage = new JComboBox<>(new Integer[]{25, 50, 100, 200});
    private final JLabel lblRecordCount = new JLabel("0 data");
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final PaginationBar paginationBar;
    private List<User> currentRows = java.util.Collections.emptyList();
    private int currentPage = 1;
    private int perPage = 50;
    private String currentSearch = "";

    public UserManagementPanel() {
        cbStatus.addItem("Active");
        cbStatus.addItem("Inactive");
        setLayout(new BorderLayout());
        setBackground(Theme.BG_SURFACE);

        JPanel content = Theme.scrollableContentPanel();
        JPanel titleBlock = new JPanel();
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.setOpaque(false);
        titleBlock.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleBlock.add(Theme.pageTitle("Manajemen User"));
        titleBlock.add(Box.createVerticalStrut(4));
        titleBlock.add(Theme.pageSubtitle("Buat dan kelola akun pengguna aplikasi serta akses outlet."));
        content.add(titleBlock);
        content.add(Box.createVerticalStrut(18));

        JPanel formCard = Theme.cardPanel();
        formCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(Theme.cardHeader("+ Tambah User Baru", null), BorderLayout.NORTH);
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(16, 18, 14, 18));
        addPair(form, 0, "Nama Lengkap", txtFullName, "Username", txtUsername);
        addPair(form, 1, "Password", txtPassword, "Role", cbRole);
        addPair(form, 2, "Outlet", cbOutlet, "Status", cbStatus);
        cbOutlet.setToolTipText("Outlet wajib dipilih kecuali untuk role Superadmin atau Auditor.");

        JButton btnAdd = Theme.primaryButton("+ Tambah User");
        GridBagConstraints action = new GridBagConstraints();
        action.gridx = 0;
        action.gridy = 6;
        action.gridwidth = 2;
        action.anchor = GridBagConstraints.EAST;
        action.insets = new Insets(10, 8, 4, 8);
        form.add(btnAdd, action);
        formCard.add(form, BorderLayout.CENTER);
        content.add(formCard);
        content.add(Box.createVerticalStrut(18));

        JPanel tableCard = Theme.cardPanel();
        tableCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel leftTitle = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftTitle.setOpaque(false);
        JLabel tableTitle = new JLabel("Daftar User");
        tableTitle.setFont(Theme.font(Font.BOLD, 15));
        tableTitle.setForeground(Theme.PRIMARY);
        lblRecordCount.setFont(Theme.font(Font.BOLD, 11));
        lblRecordCount.setForeground(Theme.PRIMARY);
        lblRecordCount.setOpaque(true);
        lblRecordCount.setBackground(Theme.PRIMARY_SOFT);
        lblRecordCount.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        leftTitle.add(tableTitle);
        leftTitle.add(lblRecordCount);

        txtSearch.setPreferredSize(new Dimension(210, 32));
        cbPerPage.setSelectedItem(50);
        cbPerPage.setPreferredSize(new Dimension(88, 32));
        JButton btnFilter = Theme.primaryButton("Filter");
        btnFilter.setPreferredSize(new Dimension(74, 32));
        JButton btnReset = Theme.outlineButton("Reset");
        btnReset.setPreferredSize(new Dimension(66, 32));
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        controls.setOpaque(false);
        controls.add(txtSearch);
        controls.add(cbPerPage);
        controls.add(btnFilter);
        controls.add(btnReset);

        JPanel tableHeader = new JPanel(new BorderLayout(12, 0));
        tableHeader.setBackground(Theme.BG_CARD_HEADER);
        tableHeader.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_CARD),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)));
        tableHeader.add(leftTitle, BorderLayout.WEST);
        tableHeader.add(controls, BorderLayout.EAST);
        tableCard.add(tableHeader, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new Object[]{
            "ID User", "Nama Lengkap", "Username", "Role", "Outlet", "Status", "Aksi"
        }, 0) {
            @Override public boolean isCellEditable(int row, int column) { return column == 6; }
        };
        table = new JTable(tableModel);
        JScrollPane tableScroll = Theme.wrapTable(table);
        tableScroll.setPreferredSize(new Dimension(900, 290));
        Theme.applyColumnWidths(table, new int[]{80, 190, 140, 130, 180, 90, 140});
        TableActionColumn.attach(table, 6, this::openEditModal, this::handleDelete);
        paginationBar = new PaginationBar(page -> {
            currentPage = page;
            loadTable();
        });
        tableCard.add(tableScroll, BorderLayout.CENTER);
        tableCard.add(paginationBar, BorderLayout.SOUTH);
        content.add(tableCard);
        add(Theme.outerScrollPane(content), BorderLayout.CENTER);

        btnAdd.addActionListener(e -> handleAdd());
        txtPassword.addActionListener(e -> handleAdd());
        btnFilter.addActionListener(e -> applySearch());
        txtSearch.addActionListener(e -> applySearch());
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            currentSearch = "";
            currentPage = 1;
            loadTable();
        });
        cbPerPage.addActionListener(e -> {
            Integer selected = (Integer) cbPerPage.getSelectedItem();
            if (selected != null && selected != perPage) {
                perPage = selected;
                currentPage = 1;
                loadTable();
            }
        });
        refreshData();
    }

    private void addPair(JPanel form, int row, String label1, JComponent field1,
            String label2, JComponent field2) {
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 0.5;
        g.gridx = 0;
        g.gridy = row * 2;
        g.insets = new Insets(6, 8, 2, 12);
        form.add(Theme.fieldLabel(label1), g);
        g.gridy++;
        g.insets = new Insets(0, 8, 6, 12);
        form.add(field1, g);
        g.gridx = 1;
        g.gridy = row * 2;
        g.insets = new Insets(6, 12, 2, 8);
        form.add(Theme.fieldLabel(label2), g);
        g.gridy++;
        g.insets = new Insets(0, 12, 6, 8);
        form.add(field2, g);
    }

    private void applySearch() {
        currentSearch = txtSearch.getText().trim();
        currentPage = 1;
        loadTable();
    }

    @Override
    public void refreshData() {
        loadDropdowns();
        loadTable();
    }

    private void loadDropdowns() {
        try {
            fillRoleDropdown(cbRole, null);
            fillOutletDropdown(cbOutlet, null);
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void fillRoleDropdown(JComboBox<ComboItem> combo, Integer selectedRoleId) {
        combo.removeAllItems();
        combo.addItem(new ComboItem(-1, "-- Pilih Role --"));
        for (Role role : roleDAO.findAllOrderByName()) {
            combo.addItem(new ComboItem(role.getRoleId(), role.getRoleName()));
            if (selectedRoleId != null && selectedRoleId == role.getRoleId()) {
                combo.setSelectedIndex(combo.getItemCount() - 1);
            }
        }
    }

    private void fillOutletDropdown(JComboBox<ComboItem> combo, Integer selectedOutletId) {
        combo.removeAllItems();
        combo.addItem(new ComboItem(-1, "-- Pilih Outlet --"));
        for (Outlet outlet : outletDAO.findAllOrderByName()) {
            combo.addItem(new ComboItem(outlet.getOutletId(), outlet.getOutletName()));
            if (selectedOutletId != null && selectedOutletId == outlet.getOutletId()) {
                combo.setSelectedIndex(combo.getItemCount() - 1);
            }
        }
    }

    private void loadTable() {
        try {
            int total = userDAO.count(currentSearch);
            int totalPages = Math.max(1, (int) Math.ceil((double) total / perPage));
            if (currentPage > totalPages) currentPage = totalPages;
            int offset = Math.max(0, (currentPage - 1) * perPage);
            currentRows = userDAO.findPage(currentSearch, perPage, offset);
            tableModel.setRowCount(0);
            for (User user : currentRows) {
                tableModel.addRow(new Object[]{
                    user.getUserId(), user.getFullName(), user.getUsername(), user.getRoleName(),
                    user.getOutletName() == null ? "-" : user.getOutletName(), user.getStatus(), ""
                });
            }
            lblRecordCount.setText(total + " data");
            paginationBar.update(currentPage, perPage, total, !currentSearch.isEmpty());
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void handleAdd() {
        ComboItem role = (ComboItem) cbRole.getSelectedItem();
        ComboItem outlet = (ComboItem) cbOutlet.getSelectedItem();
        String password = new String(txtPassword.getPassword());
        if (!validateUser(txtFullName.getText(), txtUsername.getText(), password, true,
                role, outlet, cbStatus.getSelectedItem())) {
            return;
        }
        try {
            Integer outletId = outlet != null && outlet.getValue() > 0 ? outlet.getValue() : null;
            userDAO.insert(txtFullName.getText(), txtUsername.getText(), password, role.getValue(),
                    outletId, (String) cbStatus.getSelectedItem());
            txtFullName.setText("");
            txtUsername.setText("");
            txtPassword.setText("");
            cbRole.setSelectedIndex(0);
            cbOutlet.setSelectedIndex(0);
            cbStatus.setSelectedItem("Active");
            currentPage = 1;
            loadTable();
            Theme.showSuccess(this, "User berhasil disimpan.");
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void openEditModal(int row) {
        if (row < 0 || row >= currentRows.size()) return;
        User current = currentRows.get(row);
        JTextField fullName = Theme.textField("Nama lengkap");
        fullName.setText(current.getFullName());
        JTextField username = Theme.textField("Username");
        username.setText(current.getUsername());
        JPasswordField password = Theme.passwordField("Kosongkan jika tidak ingin mengganti password");
        JComboBox<ComboItem> role = Theme.comboBox();
        JComboBox<ComboItem> outlet = Theme.comboBox();
        JComboBox<String> status = Theme.comboBox();
        status.addItem("Active");
        status.addItem("Inactive");
        status.setSelectedItem(current.getStatus());
        try {
            fillRoleDropdown(role, current.getRoleId());
            fillOutletDropdown(outlet, current.getOutletId());
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
            return;
        }
        JPanel form = new JPanel(new GridBagLayout());
        form.setPreferredSize(new Dimension(580, 280));
        addPair(form, 0, "Nama Lengkap", fullName, "Username", username);
        addPair(form, 1, "Password Baru", password, "Role", role);
        addPair(form, 2, "Outlet", outlet, "Status", status);
        outlet.setToolTipText("Outlet wajib dipilih kecuali untuk role Superadmin atau Auditor.");
        int result = JOptionPane.showConfirmDialog(this, form, "Edit User",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        ComboItem selectedRole = (ComboItem) role.getSelectedItem();
        ComboItem selectedOutlet = (ComboItem) outlet.getSelectedItem();
        String newPassword = new String(password.getPassword());
        boolean akunSendiri = current.getUserId() == SessionManager.get().getCurrentUser().getUserId();
        if (akunSendiri && (selectedRole.getValue() != current.getRoleId()
                || !"Active".equals(status.getSelectedItem()))) {
            Theme.showError(this, "Role dan status akun sendiri tidak bisa diubah.");
            return;
        }
        if (!validateUser(fullName.getText(), username.getText(), newPassword, false,
                selectedRole, selectedOutlet, status.getSelectedItem())) {
            return;
        }
        try {
            Integer outletId = selectedOutlet != null && selectedOutlet.getValue() > 0
                    ? selectedOutlet.getValue() : null;
            userDAO.update(current.getUserId(), fullName.getText(), username.getText(), newPassword,
                    selectedRole.getValue(), outletId,
                    (String) status.getSelectedItem());
            loadTable();
            Theme.showSuccess(this, "User berhasil diperbarui.");
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private boolean validateUser(String fullName, String username, String password, boolean requirePassword,
            ComboItem role, ComboItem outlet, Object status) {
        if (fullName == null || fullName.trim().isEmpty()
                || username == null || username.trim().isEmpty()
                || role == null || role.getValue() <= 0
                || status == null) {
            Theme.showError(this, "Lengkapi Nama Lengkap, Username, Role, dan Status.");
            return false;
        }
        if (password == null || (requirePassword && password.isEmpty())) {
            Theme.showError(this, "Password wajib diisi.");
            return false;
        }
        if (!password.isEmpty() && password.length() < 8) {
            Theme.showError(this, "Password minimal 8 karakter.");
            return false;
        }
        if ("Superadmin".equalsIgnoreCase(role.getLabel())
                || "Auditor".equalsIgnoreCase(role.getLabel())) {
            return true;
        }
        if (outlet == null || outlet.getValue() <= 0) {
            Theme.showError(this, "Outlet wajib dipilih untuk role selain Superadmin dan Auditor.");
            return false;
        }
        return true;
    }

    private void handleDelete(int row) {
        if (row < 0 || row >= currentRows.size()) return;
        User user = currentRows.get(row);
        if (user.getUserId() == SessionManager.get().getCurrentUser().getUserId()) {
            Theme.showError(this, "Akun yang sedang dipakai tidak bisa dihapus.");
            return;
        }
        if (!Theme.confirmDelete(this, user.getFullName() + " (" + user.getUsername() + ")")) return;
        try {
            userDAO.delete(user.getUserId());
            loadTable();
            Theme.showSuccess(this, "User berhasil dihapus.");
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }
}
