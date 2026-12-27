package view;

import dao.AuditDAO;
import dao.MasterItemDAO;
import dao.OutletDAO;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Date;
import java.time.YearMonth;
import java.util.Collections;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import model.AuditVisit;
import model.MasterItem;
import model.Outlet;
import util.*;

/**
 * Modul Audit (audit_visit): hasil rekonsiliasi stok akhir dari End Balance, Receiving,
 * Sales (Recipe Ext Qty), Pemakaian & Waste (input manual), serta perbandingan dengan Stock on Hand.
 */
public class AuditPanel extends JPanel implements Refreshable {

    private final AuditDAO dao = new AuditDAO();
    private final OutletDAO outletDao = new OutletDAO();
    private final MasterItemDAO itemDao = new MasterItemDAO();

    private final JComboBox<ComboItem> cbOutlet = Theme.comboBox();
    private final JComboBox<ItemChoice> cbItem = Theme.comboBox();
    private final JTextField txtItemDesc = Theme.readOnlyField("Auto-fill berdasarkan Item Number");
    private final JTextField txtUom = Theme.readOnlyField("Auto-fill Base UoM");
    private final JTextField txtQtyPurchUom = Theme.readOnlyField("Auto-fill Qty Purchase UoM");
    private final MonthPickerField mpPeriode = new MonthPickerField(YearMonth.now());
    private final JTextField txtEndBalance = Theme.textField("Input manual / auto dari bulan sebelumnya");
    private final JTextField txtReceiving = Theme.readOnlyField("0");
    private final JTextField txtSales = Theme.readOnlyField("0");
    private final JTextField txtPemakaian = Theme.textField("0");
    private final JTextField txtWaste = Theme.textField("0");
    private final JTextField txtSoh = Theme.readOnlyField("0");

    private final JTextField txtSearch = Theme.textField("Search outlet, item, periode...");
    private final JComboBox<Integer> cbPerPage = new JComboBox<>(new Integer[]{25, 50, 100, 200});
    private final JLabel lblRecordCount = new JLabel("0 records");
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final PaginationBar paginationBar;

    private List<AuditVisit> currentRows = Collections.emptyList();
    private int currentPage = 1;
    private int perPage = 50;
    private String currentSearch = "";

    private boolean updatingFields = false;
    private String lastContextKey = "";
    private BigDecimal curReceiving = BigDecimal.ZERO;
    private BigDecimal curSales = BigDecimal.ZERO;
    private BigDecimal curPemakaian = BigDecimal.ZERO;
    private BigDecimal curWaste = BigDecimal.ZERO;
    private BigDecimal curSoh = BigDecimal.ZERO;

    private static class ItemChoice {
        final MasterItem item;

        ItemChoice(MasterItem item) {
            this.item = item;
        }

        @Override
        public String toString() {
            return item == null ? "-- Select Item Number --" : item.getItemNumber();
        }
    }

    public AuditPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG_SURFACE);

        JPanel content = Theme.scrollableContentPanel();

        JPanel titleBlock = new JPanel();
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.setOpaque(false);
        titleBlock.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleBlock.add(Theme.pageTitle("Audit"));
        titleBlock.add(Box.createVerticalStrut(4));
        titleBlock.add(Theme.pageSubtitle("Rekonsiliasi akhir stok berdasarkan End Balance, Receiving, Sales (Recipe), Pemakaian (Manual), Waste (Manual), dan Stock on Hand."));
        content.add(titleBlock);
        content.add(Box.createVerticalStrut(18));

        // Registration Card (3-column grid, 4 rows)
        JPanel regCard = Theme.cardPanel();
        regCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        regCard.add(Theme.cardHeader("+ New Audit", null), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setBackground(Color.WHITE);
        grid.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        addTriple(grid, 0, "Outlet Name", cbOutlet, "Item Number", cbItem, "Item Description", txtItemDesc);
        addTriple(grid, 1, "UoM", txtUom, "Qty Purchase UoM", txtQtyPurchUom, "Periode Bulan", mpPeriode);
        addTriple(grid, 2, "End Balance", txtEndBalance, "Receiving", txtReceiving, "Sales", txtSales);
        addTriple(grid, 3, "Pemakaian", txtPemakaian, "Waste", txtWaste, "SOH", txtSoh);

        JButton btnAdd = Theme.primaryButton("+ Add New Audit");
        btnAdd.setPreferredSize(new Dimension(Math.max(185, btnAdd.getPreferredSize().width + 12), 36));
        btnAdd.setMinimumSize(btnAdd.getPreferredSize());
        GridBagConstraints bg = new GridBagConstraints();
        bg.gridx = 0; bg.gridy = 8; bg.gridwidth = 3; bg.anchor = GridBagConstraints.EAST;
        bg.insets = new Insets(10, 6, 4, 6);
        grid.add(btnAdd, bg);

        regCard.add(grid, BorderLayout.CENTER);
        content.add(regCard);
        content.add(Box.createVerticalStrut(18));

        // Table Card
        JPanel tableCard = Theme.cardPanel();
        tableCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel leftTitle = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftTitle.setOpaque(false);
        JLabel tblTitle = new JLabel("Audit Records");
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
                "No", "Outlet Name", "Item Number", "Item Description", "UoM", "Qty Purchase UoM",
                "Periode Bulan", "End Balance", "Receiving", "Sales", "Pemakaian", "Waste", "SOH", "Audit", "Variance", "Actions"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 15; }
        };
        table = new JTable(tableModel);
        JScrollPane sp = Theme.wrapTable(table);
        sp.setPreferredSize(new Dimension(800, 290));
        Theme.applyColumnWidths(table, new int[]{
                55, 150, 110, 180, 75, 115, 125, 105, 105, 105, 105, 105, 110, 110, 110, 78
        });
        table.getColumnModel().getColumn(14).setHeaderRenderer((tbl, val, sel, foc, row, col) -> {
            JLabel lbl = new JLabel(val == null ? "" : val.toString(), SwingConstants.CENTER);
            lbl.setOpaque(true);
            lbl.setBackground(new Color(0xFF, 0xEB, 0x3B));
            lbl.setForeground(Theme.TEXT_PRIMARY);
            lbl.setFont(Theme.font(Font.BOLD, 11));
            lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, Theme.TABLE_GRID));
            return lbl;
        });
        TableActionColumn.attach(table, 15, null, this::handleDelete);

        paginationBar = new PaginationBar(p -> { currentPage = p; loadTable(); });
        tableCard.add(sp, BorderLayout.CENTER);
        tableCard.add(paginationBar, BorderLayout.SOUTH);
        content.add(tableCard);

        add(Theme.outerScrollPane(content), BorderLayout.CENTER);

        // Events
        cbOutlet.addActionListener(e -> {
            if (!updatingFields) recalculateFormValues();
        });
        cbItem.addActionListener(e -> {
            if (updatingFields) return;
            onItemSelected();
        });
        mpPeriode.addChangeListener(() -> {
            if (!updatingFields) recalculateFormValues();
        });
        DocumentListener sohRecalcListener = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { if (!updatingFields) recalcSoh(); }
            @Override public void removeUpdate(DocumentEvent e) { if (!updatingFields) recalcSoh(); }
            @Override public void changedUpdate(DocumentEvent e) { if (!updatingFields) recalcSoh(); }
        };
        txtEndBalance.getDocument().addDocumentListener(sohRecalcListener);
        installNumericFilter(txtPemakaian);
        installNumericFilter(txtWaste);
        txtPemakaian.getDocument().addDocumentListener(sohRecalcListener);
        txtWaste.getDocument().addDocumentListener(sohRecalcListener);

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

    private void addTriple(JPanel grid, int row, String l1, JComponent c1,
                           String l2, JComponent c2, String l3, JComponent c3) {
        int yLabel = row * 2;
        int yInput = yLabel + 1;
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 0.333;

        g.gridx = 0; g.gridy = yLabel; g.insets = new Insets(6, 6, 2, 10);
        grid.add(Theme.fieldLabel(l1), g);
        g.gridy = yInput; g.insets = new Insets(0, 6, 6, 10);
        grid.add(c1, g);

        g.gridx = 1; g.gridy = yLabel; g.insets = new Insets(6, 10, 2, 10);
        grid.add(Theme.fieldLabel(l2), g);
        g.gridy = yInput; g.insets = new Insets(0, 10, 6, 10);
        grid.add(c2, g);

        g.gridx = 2; g.gridy = yLabel; g.insets = new Insets(6, 10, 2, 6);
        grid.add(Theme.fieldLabel(l3), g);
        g.gridy = yInput; g.insets = new Insets(0, 10, 6, 6);
        grid.add(c3, g);
    }

    @Override
    public void refreshData() {
        loadDropdowns();
        loadTable();
    }

    private void loadDropdowns() {
        updatingFields = true;
        try {
            ComboItem prevOut = (ComboItem) cbOutlet.getSelectedItem();
            ItemChoice prevItem = (ItemChoice) cbItem.getSelectedItem();
            int prevOutletId = prevOut != null ? prevOut.getValue() : -1;
            String prevItemNo = (prevItem != null && prevItem.item != null) ? prevItem.item.getItemNumber() : null;

            cbOutlet.removeAllItems();
            cbOutlet.addItem(new ComboItem(-1, "-- Select Outlet --"));
            for (Outlet o : outletDao.findAllOrderByName()) {
                ComboItem ci = new ComboItem(o.getOutletId(), o.getOutletName());
                cbOutlet.addItem(ci);
                if (o.getOutletId() == prevOutletId) {
                    cbOutlet.setSelectedItem(ci);
                }
            }

            cbItem.removeAllItems();
            cbItem.addItem(new ItemChoice(null));
            for (MasterItem m : itemDao.findAllOrderByNumber()) {
                ItemChoice ic = new ItemChoice(m);
                cbItem.addItem(ic);
                if (prevItemNo != null && prevItemNo.equals(m.getItemNumber())) {
                    cbItem.setSelectedItem(ic);
                }
            }
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        } finally {
            updatingFields = false;
        }
        onItemSelected();
    }

    private void onItemSelected() {
        ItemChoice sel = (ItemChoice) cbItem.getSelectedItem();
        if (sel == null || sel.item == null) {
            txtItemDesc.setText("");
            txtUom.setText("");
            txtQtyPurchUom.setText("");
        } else {
            txtItemDesc.setText(sel.item.getItemDesc());
            txtUom.setText(sel.item.getBaseUomName());
            txtQtyPurchUom.setText(String.valueOf(sel.item.getQtyPurchUom()));
        }
        recalculateFormValues();
    }

    private void recalculateFormValues() {
        ItemChoice sel = (ItemChoice) cbItem.getSelectedItem();
        ComboItem out = (ComboItem) cbOutlet.getSelectedItem();
        int outletId = out != null ? out.getValue() : -1;

        if (sel == null || sel.item == null) {
            updatingFields = true;
            try {
                lastContextKey = "";
                curReceiving = BigDecimal.ZERO;
                curSales = BigDecimal.ZERO;
                curPemakaian = BigDecimal.ZERO;
                curWaste = BigDecimal.ZERO;
                curSoh = BigDecimal.ZERO;
                txtEndBalance.setText("");
                setEndBalanceEditable(true);
                txtReceiving.setText("");
                txtSales.setText("");
                txtPemakaian.setText("");
                txtWaste.setText("");
                txtSoh.setText("");
            } finally {
                updatingFields = false;
            }
            return;
        }

        String itemNumber = sel.item.getItemNumber();
        YearMonth ym = mpPeriode.getYearMonth();
        String contextKey = outletId + "|" + itemNumber + "|" + ym;

        try {
            Date prevMonth = Date.valueOf(ym.minusMonths(1).atDay(1));
            BigDecimal prevAuditQty = dao.findPreviousMonthAuditQty(outletId, itemNumber, prevMonth);

            Date mulai = mpPeriode.getPeriodeStartSqlDate();
            Date akhir = mpPeriode.getPeriodeEndSqlDate();
            curReceiving = dao.sumReceivingByItemNumber(itemNumber, outletId, mulai, akhir);
            curSales = dao.sumRecipeExtQtyByItemNumber(itemNumber, outletId, mulai, akhir);

            updatingFields = true;
            try {
                if (prevAuditQty != null) {
                    txtEndBalance.setText(Fmt.plainDec(prevAuditQty));
                    setEndBalanceEditable(false);
                } else {
                    if (!contextKey.equals(lastContextKey) || !txtEndBalance.isEditable()) {
                        txtEndBalance.setText("");
                    }
                    setEndBalanceEditable(true);
                }
                if (!contextKey.equals(lastContextKey)) {
                    txtPemakaian.setText("");
                    txtWaste.setText("");
                }
                lastContextKey = contextKey;

                txtReceiving.setText(Fmt.dec4(curReceiving));
                txtSales.setText(Fmt.dec4(curSales));
                recalcSoh();
            } finally {
                updatingFields = false;
            }
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void setEndBalanceEditable(boolean editable) {
        txtEndBalance.setEditable(editable);
        txtEndBalance.setBackground(editable ? Color.WHITE : Theme.BG_READONLY);
        txtEndBalance.setForeground(editable ? Theme.TEXT_PRIMARY : Theme.TEXT_MUTED);
    }

    private void installNumericFilter(JTextField field) {
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                String cur = fb.getDocument().getText(0, fb.getDocument().getLength());
                String next = cur.substring(0, offset) + (text == null ? "" : text) + cur.substring(offset + length);
                if (isValidNumericInput(next)) {
                    super.replace(fb, offset, length, text, attrs);
                }
            }

            @Override
            public void insertString(FilterBypass fb, int offset, String text, AttributeSet attrs) throws BadLocationException {
                replace(fb, offset, 0, text, attrs);
            }
        });
    }

    private boolean isValidNumericInput(String text) {
        return text.isEmpty() || text.matches("\\d*(\\.\\d*)?");
    }

    private void recalcSoh() {
        BigDecimal endBalance = Fmt.parseDecimal(txtEndBalance.getText(), BigDecimal.ZERO);
        curPemakaian = Fmt.parseDecimal(txtPemakaian.getText(), BigDecimal.ZERO);
        curWaste = Fmt.parseDecimal(txtWaste.getText(), BigDecimal.ZERO);
        BigDecimal inflow = endBalance.add(curReceiving);
        BigDecimal outflow = curSales.add(curPemakaian).add(curWaste);
        curSoh = inflow.subtract(outflow);
        txtSoh.setText(Fmt.dec4(curSoh));
    }

    private void loadTable() {
        try {
            int total = dao.count(currentSearch);
            int totalPages = Math.max(1, (int) Math.ceil((double) total / perPage));
            if (currentPage > totalPages) currentPage = totalPages;
            int offset = Math.max(0, (currentPage - 1) * perPage);

            currentRows = dao.findPage(currentSearch, perPage, offset);
            tableModel.setRowCount(0);
            for (int i = 0; i < currentRows.size(); i++) {
                AuditVisit a = currentRows.get(i);
                BigDecimal variance = a.getAuditQty().subtract(a.getSohSystem());
                tableModel.addRow(new Object[]{
                    offset + i + 1,
                    a.getOutletName(),
                    a.getItemNumber(),
                    a.getItemDesc(),
                    a.getBaseUomName(),
                    a.getQtyPurchUom(),
                    MonthPickerField.formatIndonesian(a.getPeriodeBulan()),
                    Fmt.dec4(a.getEndBalance()),
                    Fmt.dec4(a.getReceiving()),
                    Fmt.dec4(a.getSales()),
                    Fmt.dec4(a.getQtyPemakaian()),
                    Fmt.dec4(a.getQtyWaste()),
                    Fmt.dec4(a.getSohSystem()),
                    Fmt.dec4(a.getAuditQty()),
                    Fmt.dec4(variance),
                    ""
                });
            }
            lblRecordCount.setText(total + " records");
            paginationBar.update(currentPage, perPage, total, !currentSearch.isEmpty());
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void handleAdd() {
        ComboItem out = (ComboItem) cbOutlet.getSelectedItem();
        ItemChoice itemChoice = (ItemChoice) cbItem.getSelectedItem();
        if (out == null || out.getValue() <= 0 || itemChoice == null || itemChoice.item == null) {
            Theme.showError(this, "Outlet Name dan Item Number wajib dipilih.");
            return;
        }
        String rawEnd = txtEndBalance.getText().trim();
        if (rawEnd.isEmpty()) {
            Theme.showError(this, "End Balance wajib diisi.");
            return;
        }
        BigDecimal endBalance;
        try {
            endBalance = new BigDecimal(rawEnd.replace(",", ""));
        } catch (NumberFormatException ex) {
            Theme.showError(this, "Format End Balance harus berupa angka yang valid.");
            return;
        }
        String rawPemakaian = txtPemakaian.getText().trim();
        String rawWaste = txtWaste.getText().trim();
        try {
            if (!rawPemakaian.isEmpty()) new BigDecimal(rawPemakaian);
            if (!rawWaste.isEmpty()) new BigDecimal(rawWaste);
        } catch (NumberFormatException ex) {
            Theme.showError(this, "Format Pemakaian dan Waste harus berupa angka yang valid.");
            return;
        }

        try {
            recalcSoh();
            String itemNumber = itemChoice.item.getItemNumber();
            BigDecimal sohTableQty = dao.lookupSohQty(out.getValue(), itemNumber);
            if (sohTableQty == null) {
                Theme.showError(this, "Stock on Hand untuk item dan outlet ini belum diisi.");
                return;
            }
            BigDecimal auditQty = sohTableQty;
            BigDecimal variance = auditQty.subtract(curSoh);

            AuditVisit a = new AuditVisit();
            a.setOutletId(out.getValue());
            a.setItemNumber(itemNumber);
            a.setPeriodeBulan(mpPeriode.getPeriodeBulanSqlDate());
            a.setPeriodeStart(mpPeriode.getPeriodeStartSqlDate());
            a.setPeriodeEnd(mpPeriode.getPeriodeEndSqlDate());
            a.setEndBalance(endBalance);
            a.setReceiving(curReceiving);
            a.setSales(curSales);
            a.setQtyPemakaian(curPemakaian);
            a.setQtyWaste(curWaste);
            a.setSohSystem(curSoh);
            a.setAuditQty(auditQty);

            dao.insert(a);

            updatingFields = true;
            try {
                cbOutlet.setSelectedIndex(0);
                cbItem.setSelectedIndex(0);
            } finally {
                updatingFields = false;
            }
            onItemSelected();
            currentPage = 1;
            loadTable();
            Theme.showSuccess(this, "Data Audit berhasil disimpan (Audit: " + Fmt.dec4(auditQty)
                    + ", Variance: " + Fmt.dec4(variance) + ").");
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void handleDelete(int row) {
        if (row < 0 || row >= currentRows.size()) return;
        AuditVisit cur = currentRows.get(row);
        if (Theme.confirmDelete(this, "Audit #" + cur.getAuditId() + " (" + cur.getItemNumber() + " - " + cur.getOutletName() + ")")) {
            try {
                dao.delete(cur.getAuditId());
                recalculateFormValues();
                loadTable();
                Theme.showSuccess(this, "Data Audit berhasil dihapus.");
            } catch (RuntimeException ex) {
                Theme.showError(this, ex.getMessage());
            }
        }
    }
}
