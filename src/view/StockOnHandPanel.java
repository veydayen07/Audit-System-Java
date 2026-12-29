package view;

import dao.MasterItemDAO;
import dao.OutletDAO;
import dao.StockOnHandDAO;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.MasterItem;
import model.Outlet;
import model.StockOnHand;
import util.*;

/**
 * Modul Stock on Hand dengan mekanisme Stock In (+ qty) dan Stock Out (- qty).
 */
public class StockOnHandPanel extends JPanel implements Refreshable {

    private final StockOnHandDAO dao = new StockOnHandDAO();
    private final MasterItemDAO itemDao = new MasterItemDAO();
    private final OutletDAO outletDao = new OutletDAO();

    private final JComboBox<ComboItem> cbItem = Theme.comboBox();
    private final JTextField txtItemDesc = Theme.readOnlyField("Auto-fill item description based on item number");
    private final JComboBox<ComboItem> cbOutlet = Theme.comboBox();
    private final JRadioButton rbStockIn = new JRadioButton("Stock In (+)", true);
    private final JRadioButton rbStockOut = new JRadioButton("Stock Out (-)");
    private final JTextField txtCurrentQty = Theme.readOnlyField("0");
    private final JTextField txtQty = Theme.numericField("Masukkan qty Stock In / Out");
    private final JButton btnSubmit = Theme.primaryButton("+ Proses Stock In");
    private final boolean staffOutlet = SessionManager.get().isStaffOutlet();
    private final JPanel duplicateAlert = Theme.warningBanner("");
    private final JTextArea txtStockOutWarning = new JTextArea();
    private final JPanel stockOutWarning = buildStockOutWarningBanner();

    private final JTextField txtSearch = Theme.textField("Search item, outlet...");
    private final JComboBox<Integer> cbPerPage = new JComboBox<>(new Integer[]{25, 50, 100, 200});
    private final JLabel lblRecordCount = new JLabel("0 records");
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final PaginationBar paginationBar;

    private List<StockOnHand> currentRows = java.util.Collections.emptyList();
    private final Map<Integer, MasterItem> masterItemsById = new LinkedHashMap<>();
    private List<Outlet> allOutlets = new ArrayList<>();
    private int currentPage = 1;
    private int perPage = 50;
    private String currentSearch = "";
    private boolean updatingDropdowns = false;
    private boolean stockOutBlocked = false;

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
        titleBlock.add(Theme.pageSubtitle("Kelola penambahan (Stock In) dan pengurangan (Stock Out) stok per item dan outlet."));
        content.add(titleBlock);
        content.add(Box.createVerticalStrut(14));

        duplicateAlert.setAlignmentX(Component.LEFT_ALIGNMENT);
        duplicateAlert.setVisible(false);
        duplicateAlert.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        content.add(duplicateAlert);
        content.add(Box.createVerticalStrut(8));

        // Registration / Stock In & Stock Out Card
        JPanel regCard = Theme.cardPanel();
        regCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        regCard.add(Theme.cardHeader("Stock In / Stock Out", null), BorderLayout.NORTH);

        JPanel formBody = new JPanel(new BorderLayout(0, 8));
        formBody.setBackground(Color.WHITE);
        formBody.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        stockOutWarning.setVisible(false);
        formBody.add(stockOutWarning, BorderLayout.NORTH);

        ButtonGroup modeGroup = new ButtonGroup();
        modeGroup.add(rbStockIn);
        modeGroup.add(rbStockOut);
        rbStockIn.setOpaque(false);
        rbStockIn.setFont(Theme.font(Font.BOLD, 13));
        rbStockIn.setForeground(Theme.SUCCESS_TEXT);
        rbStockOut.setOpaque(false);
        rbStockOut.setFont(Theme.font(Font.BOLD, 13));
        rbStockOut.setForeground(Theme.DANGER_DARK);

        JPanel modePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 4));
        modePanel.setBackground(Theme.BG_CARD_HEADER);
        modePanel.setBorder(BorderFactory.createLineBorder(Theme.BORDER_INPUT, 1));
        modePanel.setPreferredSize(new Dimension(180, 36));
        modePanel.add(rbStockIn);
        modePanel.add(rbStockOut);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setBackground(Color.WHITE);
        addPair(grid, 0, "Item Number", cbItem, "Item Description", txtItemDesc);
        if (staffOutlet) {
            addPair(grid, 1, "Tipe Transaksi", modePanel, "Stok Saat Ini (SOH)", txtCurrentQty);
            addSingle(grid, 2, "Qty Transaksi", txtQty);
        } else {
            addPair(grid, 1, "Outlet", cbOutlet, "Tipe Transaksi", modePanel);
            addPair(grid, 2, "Stok Saat Ini (SOH)", txtCurrentQty, "Qty Transaksi", txtQty);
        }

        btnSubmit.setPreferredSize(new Dimension(185, 38));
        GridBagConstraints bg = new GridBagConstraints();
        bg.gridx = 0; bg.gridy = 6; bg.gridwidth = 2; bg.anchor = GridBagConstraints.EAST;
        bg.insets = new Insets(10, 8, 2, 8);
        grid.add(btnSubmit, bg);

        formBody.add(grid, BorderLayout.CENTER);
        regCard.add(formBody, BorderLayout.CENTER);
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
            if (updatingDropdowns) return;
            ComboItem sel = (ComboItem) cbItem.getSelectedItem();
            int itemId = sel != null ? sel.getValue() : -1;
            txtItemDesc.setText(itemId > 0 ? sel.getExtra1() : "");
            if (!staffOutlet) {
                updatingDropdowns = true;
                try {
                    ComboItem prevOut = (ComboItem) cbOutlet.getSelectedItem();
                    int prevOutId = prevOut != null ? prevOut.getValue() : -1;
                    populateOutletComboForItem(cbOutlet, itemId, prevOutId);
                } finally {
                    updatingDropdowns = false;
                }
            }
            updateCurrentStockState();
        });
        cbOutlet.addActionListener(e -> {
            if (!updatingDropdowns) updateCurrentStockState();
        });
        rbStockIn.addActionListener(e -> updateCurrentStockState());
        rbStockOut.addActionListener(e -> updateCurrentStockState());
        btnSubmit.addActionListener(e -> handleSubmit());
        txtQty.addActionListener(e -> {
            if (!stockOutBlocked) handleSubmit();
        });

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
        updateCurrentStockState();
    }

    private void loadDropdowns() {
        updatingDropdowns = true;
        try {
            ComboItem prevItem = (ComboItem) cbItem.getSelectedItem();
            ComboItem prevOut = staffOutlet ? null : (ComboItem) cbOutlet.getSelectedItem();
            int prevItemId = prevItem != null ? prevItem.getValue() : -1;
            int prevOutId = prevOut != null ? prevOut.getValue() : -1;

            cbItem.removeAllItems();
            cbItem.addItem(new ComboItem(-1, "-- Select Item Number --"));
            masterItemsById.clear();
            for (MasterItem m : itemDao.findAllOrderByNumber()) {
                masterItemsById.put(m.getItemId(), m);
                ComboItem ci = new ComboItem(m.getItemId(), m.getItemNumber(), m.getItemDesc());
                cbItem.addItem(ci);
                if (m.getItemId() == prevItemId) {
                    cbItem.setSelectedItem(ci);
                    txtItemDesc.setText(m.getItemDesc());
                }
            }
            if (cbItem.getSelectedIndex() <= 0) {
                txtItemDesc.setText("");
            }
            if (!staffOutlet) {
                allOutlets = outletDao.findAllOrderByName();
                ComboItem selectedItem = (ComboItem) cbItem.getSelectedItem();
                int selectedItemId = selectedItem != null ? selectedItem.getValue() : -1;
                populateOutletComboForItem(cbOutlet, selectedItemId, prevOutId);
            }
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        } finally {
            updatingDropdowns = false;
        }
    }

    private void updateCurrentStockState() {
        boolean isOut = rbStockOut.isSelected();
        btnSubmit.setText(isOut ? "- Proses Stock Out" : "+ Proses Stock In");
        btnSubmit.setBackground(isOut ? Theme.DANGER : Theme.PRIMARY);

        ComboItem it = (ComboItem) cbItem.getSelectedItem();
        ComboItem out = staffOutlet ? null : (ComboItem) cbOutlet.getSelectedItem();

        boolean hasSelection = it != null && it.getValue() > 0
                && (staffOutlet || (out != null && out.getValue() > 0));

        if (!hasSelection) {
            txtCurrentQty.setText("");
            setStockOutLocked(false, null);
            return;
        }

        try {
            int outletId = staffOutlet ? requiredOutletId() : out.getValue();
            BigDecimal current = staffOutlet
                    ? dao.findCurrentQtyForOutlet(it.getValue(), outletId)
                    : dao.findCurrentQty(it.getValue(), outletId);
            BigDecimal effective = current == null ? BigDecimal.ZERO : current;
            txtCurrentQty.setText(Fmt.dec2(effective));

            boolean lockOut = isOut && effective.compareTo(BigDecimal.ZERO) <= 0;
            String itemLabel = it.getLabel();
            setStockOutLocked(lockOut, itemLabel);
        } catch (RuntimeException ex) {
            txtCurrentQty.setText("0");
            setStockOutLocked(false, null);
            Theme.showError(this, ex.getMessage());
        }
    }

    private JPanel buildStockOutWarningBanner() {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setBackground(Theme.WARNING_BG);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.WARNING_BORDER, 1),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        txtStockOutWarning.setFont(Theme.font(Font.BOLD, 12));
        txtStockOutWarning.setForeground(Theme.WARNING_TEXT);
        txtStockOutWarning.setLineWrap(true);
        txtStockOutWarning.setWrapStyleWord(true);
        txtStockOutWarning.setEditable(false);
        txtStockOutWarning.setFocusable(false);
        txtStockOutWarning.setOpaque(false);
        p.add(txtStockOutWarning, BorderLayout.CENTER);
        return p;
    }

    private void setStockOutLocked(boolean locked, String itemLabel) {
        this.stockOutBlocked = locked;
        boolean isOut = rbStockOut.isSelected();
        if (locked) {
            txtStockOutWarning.setText("Peringatan: Stok item " + itemLabel
                    + " kosong (0 qty). Fitur Stock Out tidak dapat digunakan.\n"
                    + "Input dan tombol proses dinonaktifkan — pilih Stock In (+) untuk menambah stok atau pilih item lain.");
            stockOutWarning.setVisible(true);
            txtQty.setText("");
            txtQty.putClientProperty("JTextField.placeholderText", "Form dinonaktifkan (stok 0 qty)");
            txtQty.setEditable(false);
            txtQty.setEnabled(false);
            txtQty.setBackground(Theme.BG_READONLY);
            btnSubmit.setEnabled(false);
            btnSubmit.setBackground(Theme.BORDER_INPUT);
            btnSubmit.setForeground(Theme.TEXT_MUTED);
            btnSubmit.setCursor(Cursor.getDefaultCursor());
        } else {
            stockOutWarning.setVisible(false);
            txtQty.putClientProperty("JTextField.placeholderText", "Masukkan qty Stock In / Out");
            txtQty.setEditable(true);
            txtQty.setEnabled(true);
            txtQty.setBackground(Color.WHITE);
            btnSubmit.setEnabled(true);
            btnSubmit.setBackground(isOut ? Theme.DANGER : Theme.PRIMARY);
            btnSubmit.setForeground(Color.WHITE);
            btnSubmit.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        revalidate();
        repaint();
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

    private void handleSubmit() {
        if (stockOutBlocked) {
            return;
        }
        ComboItem it = (ComboItem) cbItem.getSelectedItem();
        ComboItem out = staffOutlet ? null : (ComboItem) cbOutlet.getSelectedItem();
        if (it == null || it.getValue() <= 0
                || (!staffOutlet && (out == null || out.getValue() <= 0))
                || txtQty.getText().trim().isEmpty()) {
            Theme.showError(this, staffOutlet
                    ? "Item dan Qty Transaksi wajib diisi."
                    : "Item, Outlet, dan Qty Transaksi wajib diisi.");
            return;
        }
        try {
            int outletId = staffOutlet ? requiredOutletId() : out.getValue();
            BigDecimal delta = Fmt.wajibAngka(txtQty.getText(), "Qty Transaksi");
            if (delta.compareTo(BigDecimal.ZERO) <= 0) {
                Theme.showError(this, "Qty Stock In / Stock Out harus lebih besar dari 0.");
                return;
            }
            duplicateAlert.setVisible(false);
            boolean isOut = rbStockOut.isSelected();
            BigDecimal newQty;
            if (isOut) {
                newQty = staffOutlet
                        ? dao.stockOutForOutlet(it.getValue(), outletId, delta)
                        : dao.stockOut(it.getValue(), outletId, delta);
            } else {
                newQty = staffOutlet
                        ? dao.stockInForOutlet(it.getValue(), outletId, delta)
                        : dao.stockIn(it.getValue(), outletId, delta);
            }
            txtQty.setText("");
            currentPage = 1;
            loadTable();
            updateCurrentStockState();
            Theme.showSuccess(this, (isOut ? "Stock Out" : "Stock In")
                    + " berhasil diproses. Stok terbaru: " + Fmt.dec2(newQty));
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
            updateCurrentStockState();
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
        JComboBox<ComboItem> eOutlet = staffOutlet ? null : Theme.comboBox();
        if (!staffOutlet) {
            populateOutletComboForItem(eOutlet, cur.getItemId(), cur.getOutletId());
        }
        eItem.addActionListener(ev -> {
            ComboItem s = (ComboItem) eItem.getSelectedItem();
            int selItemId = s != null ? s.getValue() : -1;
            eDesc.setText(selItemId > 0 ? s.getExtra1() : "");
            if (!staffOutlet) {
                ComboItem curOut = (ComboItem) eOutlet.getSelectedItem();
                int curOutId = curOut != null ? curOut.getValue() : -1;
                populateOutletComboForItem(eOutlet, selItemId, curOutId);
            }
        });
        JTextField eQty = Theme.numericField("Qty SoH");
        eQty.setText(Fmt.plainDec(cur.getQty()));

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
                            Fmt.wajibAngka(eQty.getText(), "Qty SoH"));
                } else {
                    dao.update(cur.getSohId(), it.getValue(), outletId,
                            Fmt.wajibAngka(eQty.getText(), "Qty SoH"));
                }
                loadTable();
                updateCurrentStockState();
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
                updateCurrentStockState();
                Theme.showSuccess(this, "Data Stock on Hand berhasil dihapus.");
            } catch (RuntimeException ex) {
                Theme.showError(this, ex.getMessage());
            }
        }
    }

    private void populateOutletComboForItem(JComboBox<ComboItem> target, int itemId, int preferredOutletId) {
        target.removeAllItems();
        target.addItem(new ComboItem(-1, "-- Select Outlet --"));
        if (itemId <= 0) {
            return;
        }
        MasterItem mi = masterItemsById.get(itemId);
        List<Integer> allowedIds = mi != null ? mi.getOutletIds() : java.util.Collections.emptyList();
        for (Outlet o : allOutlets) {
            if (allowedIds.contains(o.getOutletId())) {
                ComboItem co = new ComboItem(o.getOutletId(), o.getOutletName());
                target.addItem(co);
                if (o.getOutletId() == preferredOutletId) {
                    target.setSelectedItem(co);
                }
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
