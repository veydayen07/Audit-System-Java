package view;

import dao.MasterItemDAO;
import dao.OutletDAO;
import dao.StockOnHandDAO;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.MasterItem;
import model.Outlet;
import model.StockOnHand;
import util.*;

/**
 * Modul Stock on Hand (meniru page/soh.php).
 */
public class StockOnHandPanel extends JPanel implements Refreshable {

    private final StockOnHandDAO dao = new StockOnHandDAO();
    private final MasterItemDAO itemDao = new MasterItemDAO();
    private final OutletDAO outletDao = new OutletDAO();

    private final JComboBox<ComboItem> cbItem = Theme.comboBox();
    private final JTextField txtItemDesc = Theme.readOnlyField("Auto-fill item description based on item number");
    private final JComboBox<ComboItem> cbOutlet = Theme.comboBox();
    private final JTextField txtQty = Theme.textField("Qty SoH");
    private final boolean staffOutlet = SessionManager.get().isStaffOutlet();
    private final JPanel duplicateAlert = Theme.warningBanner("");

    private final JTextField txtSearch = Theme.textField("Search item, outlet...");
    private final JComboBox<Integer> cbPerPage = new JComboBox<>(new Integer[]{25, 50, 100, 200});
    private final JLabel lblRecordCount = new JLabel("0 records");
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final PaginationBar paginationBar;

    private List<StockOnHand> currentRows = java.util.Collections.emptyList();
    private int currentPage = 1;
    private int perPage = 50;
    private String currentSearch = "";

    public StockOnHandPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG_SURFACE);

        JPanel content = Theme.scrollableContentPanel();

        JPanel titleBlock = new JPanel();
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.setOpaque(false);
        titleBlock.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleBlock.add(Theme.pageTitle("Stock on Hand"));
        titleBlock.add(Box.createVerticalStrut(4));
        titleBlock.add(Theme.pageSubtitle("Manage Stock on Hand"));
        content.add(titleBlock);
        content.add(Box.createVerticalStrut(14));

        duplicateAlert.setAlignmentX(Component.LEFT_ALIGNMENT);
        duplicateAlert.setVisible(false);
        duplicateAlert.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        content.add(duplicateAlert);
        content.add(Box.createVerticalStrut(10));

        // Registration Card
        JPanel regCard = Theme.cardPanel();
        regCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        regCard.add(Theme.cardHeader("+ New SoH Registration", null), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setBackground(Color.WHITE);
        grid.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        addPair(grid, 0, "Item Number", cbItem, "Item Description", txtItemDesc);
        if (staffOutlet) {
            addSingle(grid, 1, "Qty SoH", txtQty);
        } else {
            addPair(grid, 1, "Outlet", cbOutlet, "Qty SoH", txtQty);
        }

        JButton btnAdd = Theme.primaryButton("+ Add Stock on Hand");
        GridBagConstraints bg = new GridBagConstraints();
        bg.gridx = 0; bg.gridy = 4; bg.gridwidth = 2; bg.anchor = GridBagConstraints.EAST;
        bg.insets = new Insets(10, 8, 4, 8);
        grid.add(btnAdd, bg);
        regCard.add(grid, BorderLayout.CENTER);
        content.add(regCard);
        content.add(Box.createVerticalStrut(18));

        // Table Card
        JPanel tableCard = Theme.cardPanel();
        tableCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel leftTitle = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftTitle.setOpaque(false);
        JLabel tblTitle = new JLabel("Stock on Hand List");
        tblTitle.setFont(Theme.font(Font.BOLD, 15));
        tblTitle.setForeground(Theme.PRIMARY);
        lblRecordCount.setFont(Theme.font(Font.BOLD, 11));
        lblRecordCount.setForeground(Theme.PRIMARY);
        lblRecordCount.setOpaque(true);
        lblRecordCount.setBackground(Theme.PRIMARY_SOFT);
        lblRecordCount.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        leftTitle.add(tblTitle);
        leftTitle.add(lblRecordCount);

        txtSearch.setPreferredSize(new Dimension(180, 32));
        cbPerPage.setSelectedItem(50);
        cbPerPage.setPreferredSize(new Dimension(88, 32));
        JButton btnFilter = Theme.primaryButton("Filter");
        btnFilter.setPreferredSize(new Dimension(74, 32));
        JButton btnReset = Theme.outlineButton("Reset");
        btnReset.setPreferredSize(new Dimension(66, 32));

        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        rightControls.setOpaque(false);
        rightControls.add(txtSearch);
        rightControls.add(cbPerPage);
        rightControls.add(btnFilter);
        rightControls.add(btnReset);

        JPanel tblHeader = new JPanel(new BorderLayout(12, 0));
        tblHeader.setBackground(Theme.BG_CARD_HEADER);
        tblHeader.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_CARD),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)));
        tblHeader.add(leftTitle, BorderLayout.WEST);
        tblHeader.add(rightControls, BorderLayout.EAST);
        tableCard.add(tblHeader, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new Object[]{
                "SOH ID", "Item Number", "Item Description", "Outlet", "Qty", "Actions"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 5; }
        };
        table = new JTable(tableModel);
        JScrollPane sp = Theme.wrapTable(table);
        sp.setPreferredSize(new Dimension(800, 290));
        Theme.applyColumnWidths(table, new int[]{90, 140, 280, 220, 120, 140});
        TableActionColumn.attach(table, 5, this::openEditModal, this::handleDelete);

        paginationBar = new PaginationBar(p -> { currentPage = p; loadTable(); });
        tableCard.add(sp, BorderLayout.CENTER);
        tableCard.add(paginationBar, BorderLayout.SOUTH);
        content.add(tableCard);

        add(Theme.outerScrollPane(content), BorderLayout.CENTER);

        cbItem.addActionListener(e -> {
            ComboItem sel = (ComboItem) cbItem.getSelectedItem();
            txtItemDesc.setText(sel != null && sel.getValue() > 0 ? sel.getExtra1() : "");
        });
        btnAdd.addActionListener(e -> handleAdd());
        btnFilter.addActionListener(e -> { currentSearch = txtSearch.getText().trim(); currentPage = 1; loadTable(); });
        txtSearch.addActionListener(e -> { currentSearch = txtSearch.getText().trim(); currentPage = 1; loadTable(); });
        btnReset.addActionListener(e -> { txtSearch.setText(""); currentSearch = ""; currentPage = 1; loadTable(); });
        cbPerPage.addActionListener(e -> {
            Integer sel = (Integer) cbPerPage.getSelectedItem();
            if (sel != null && sel != perPage) { perPage = sel; currentPage = 1; loadTable(); }
        });

        refreshData();
    }

    private void addPair(JPanel grid, int row, String l1, JComponent c1, String l2, JComponent c2) {
        int yLabel = row * 2;
        int yInput = yLabel + 1;
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 0.5;
        g.gridx = 0; g.gridy = yLabel; g.insets = new Insets(6, 8, 2, 12);
        grid.add(Theme.fieldLabel(l1), g);
        g.gridy = yInput; g.insets = new Insets(0, 8, 6, 12);
        grid.add(c1, g);
        g.gridx = 1; g.gridy = yLabel; g.insets = new Insets(6, 12, 2, 8);
        grid.add(Theme.fieldLabel(l2), g);
        g.gridy = yInput; g.insets = new Insets(0, 12, 6, 8);
        grid.add(c2, g);
    }

    private void addSingle(JPanel grid, int row, String label, JComponent field) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = row * 2;
        g.gridwidth = 2;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(6, 8, 2, 8);
        grid.add(Theme.fieldLabel(label), g);
        g.gridy++;
        g.insets = new Insets(0, 8, 6, 8);
        grid.add(field, g);
    }

    @Override
    public void refreshData() {
        duplicateAlert.setVisible(false);
        loadDropdowns();
        loadTable();
    }

    private void loadDropdowns() {
        try {
            cbItem.removeAllItems();
            cbItem.addItem(new ComboItem(-1, "-- Select Item Number --"));
            for (MasterItem m : itemDao.findAllOrderByNumber()) {
                cbItem.addItem(new ComboItem(m.getItemId(), m.getItemNumber(), m.getItemDesc()));
            }
            if (!staffOutlet) {
                cbOutlet.removeAllItems();
                cbOutlet.addItem(new ComboItem(-1, "-- Select Outlet --"));
                for (Outlet o : outletDao.findAllOrderByName()) {
                    cbOutlet.addItem(new ComboItem(o.getOutletId(), o.getOutletName()));
                }
            }
            txtItemDesc.setText("");
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void loadTable() {
        try {
            int total = staffOutlet ? dao.countForOutlet(currentSearch, requiredOutletId()) : dao.count(currentSearch);
            int totalPages = Math.max(1, (int) Math.ceil((double) total / perPage));
            if (currentPage > totalPages) currentPage = totalPages;
            int offset = Math.max(0, (currentPage - 1) * perPage);

            currentRows = staffOutlet
                    ? dao.findPageForOutlet(currentSearch, perPage, offset, requiredOutletId())
                    : dao.findPage(currentSearch, perPage, offset);
            tableModel.setRowCount(0);
            for (StockOnHand s : currentRows) {
                tableModel.addRow(new Object[]{
                    s.getSohId(), s.getItemNumber(), s.getItemDesc(), s.getOutletName(), Fmt.dec2(s.getQty()), ""
                });
            }
            lblRecordCount.setText(total + " records");
            paginationBar.update(currentPage, perPage, total, !currentSearch.isEmpty());
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void showDuplicateBanner(int existingId) {
        JLabel lbl = (JLabel) duplicateAlert.getComponent(0);
        lbl.setText("<html>Data Stock on Hand untuk kombinasi <b>Item</b> dan <b>Outlet</b> tersebut sudah terdaftar "
                + "(SOH ID #" + existingId + "). Silakan gunakan tombol <b>Edit</b> pada tabel di bawah untuk mengubah qty, atau pilih kombinasi lain.</html>");
        duplicateAlert.setVisible(true);
    }

    private void handleAdd() {
        ComboItem it = (ComboItem) cbItem.getSelectedItem();
        ComboItem out = (ComboItem) cbOutlet.getSelectedItem();
        if (it == null || it.getValue() <= 0
                || (!staffOutlet && (out == null || out.getValue() <= 0))
                || txtQty.getText().trim().isEmpty()) {
            Theme.showError(this, staffOutlet
                    ? "Item dan Qty SoH wajib diisi."
                    : "Item, Outlet, dan Qty SoH wajib diisi.");
            return;
        }
        try {
            int outletId = staffOutlet ? requiredOutletId() : out.getValue();
            Integer dupId = staffOutlet
                    ? dao.findDuplicateSohIdForOutlet(it.getValue(), outletId, null)
                    : dao.findDuplicateSohId(it.getValue(), outletId, null);
            if (dupId != null) {
                showDuplicateBanner(dupId);
                return;
            }
            duplicateAlert.setVisible(false);
            BigDecimal qty = Fmt.parseDecimal(txtQty.getText(), BigDecimal.ZERO);
            if (staffOutlet) {
                dao.insertForOutlet(it.getValue(), outletId, qty);
            } else {
                dao.insert(it.getValue(), outletId, qty);
            }
            cbItem.setSelectedIndex(0);
            if (!staffOutlet) cbOutlet.setSelectedIndex(0);
            txtQty.setText("");
            currentPage = 1;
            loadTable();
            Theme.showSuccess(this, "Data Stock on Hand berhasil disimpan.");
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void openEditModal(int row) {
        if (row < 0 || row >= currentRows.size()) return;
        StockOnHand cur = currentRows.get(row);

        JComboBox<ComboItem> eItem = Theme.comboBox();
        for (int i = 0; i < cbItem.getItemCount(); i++) {
            ComboItem ci = cbItem.getItemAt(i);
            eItem.addItem(ci);
            if (ci.getValue() == cur.getItemId()) eItem.setSelectedIndex(i);
        }
        JTextField eDesc = Theme.readOnlyField("");
        eDesc.setText(cur.getItemDesc());
        eItem.addActionListener(ev -> {
            ComboItem s = (ComboItem) eItem.getSelectedItem();
            eDesc.setText(s != null && s.getValue() > 0 ? s.getExtra1() : "");
        });

        JComboBox<ComboItem> eOutlet = null;
        if (!staffOutlet) {
            eOutlet = Theme.comboBox();
            for (int i = 0; i < cbOutlet.getItemCount(); i++) {
                ComboItem ci = cbOutlet.getItemAt(i);
                eOutlet.addItem(ci);
                if (ci.getValue() == cur.getOutletId()) eOutlet.setSelectedIndex(i);
            }
        }
        JTextField eQty = Theme.textField("Qty SoH");
        eQty.setText(cur.getQty().toPlainString());

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setPreferredSize(new Dimension(520, 170));
        addPair(grid, 0, "Item Number", eItem, "Item Description", eDesc);
        if (staffOutlet) {
            addSingle(grid, 1, "Qty SoH", eQty);
        } else {
            addPair(grid, 1, "Outlet", eOutlet, "Qty SoH", eQty);
        }

        int res = JOptionPane.showConfirmDialog(this, grid, "Edit Stock on Hand", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            ComboItem it = (ComboItem) eItem.getSelectedItem();
            ComboItem out = staffOutlet ? null : (ComboItem) eOutlet.getSelectedItem();
            if (it == null || it.getValue() <= 0
                    || (!staffOutlet && (out == null || out.getValue() <= 0))) {
                Theme.showError(this, "Pilih Item dan Outlet yang valid.");
                return;
            }
            int outletId = staffOutlet ? requiredOutletId() : out.getValue();
            Integer dupId = staffOutlet
                    ? dao.findDuplicateSohIdForOutlet(it.getValue(), outletId, cur.getSohId())
                    : dao.findDuplicateSohId(it.getValue(), outletId, cur.getSohId());
            if (dupId != null) {
                showDuplicateBanner(dupId);
                return;
            }
            duplicateAlert.setVisible(false);
            try {
                if (staffOutlet) {
                    dao.updateForOutlet(cur.getSohId(), it.getValue(), outletId,
                            Fmt.parseDecimal(eQty.getText(), BigDecimal.ZERO));
                } else {
                    dao.update(cur.getSohId(), it.getValue(), outletId,
                            Fmt.parseDecimal(eQty.getText(), BigDecimal.ZERO));
                }
                loadTable();
                Theme.showSuccess(this, "Data Stock on Hand berhasil diperbarui.");
            } catch (RuntimeException ex) {
                Theme.showError(this, ex.getMessage());
            }
        }
    }

    private void handleDelete(int row) {
        if (row < 0 || row >= currentRows.size()) return;
        StockOnHand cur = currentRows.get(row);
        if (Theme.confirmDelete(this, "SOH #" + cur.getSohId() + " (" + cur.getItemNumber() + " - " + cur.getOutletName() + ")")) {
            try {
                if (staffOutlet) {
                    dao.deleteForOutlet(cur.getSohId(), requiredOutletId());
                } else {
                    dao.delete(cur.getSohId());
                }
                loadTable();
                Theme.showSuccess(this, "Data Stock on Hand berhasil dihapus.");
            } catch (RuntimeException ex) {
                Theme.showError(this, ex.getMessage());
            }
        }
    }

    private int requiredOutletId() {
        Integer outletId = SessionManager.get().getOutletId();
        if (outletId == null || outletId <= 0) {
            throw new IllegalStateException("Akun Staff Outlet belum memiliki outlet yang valid.");
        }
        return outletId;
    }
}
