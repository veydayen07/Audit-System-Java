package view;

import dao.DataUsageDAO;
import dao.MasterItemDAO;
import dao.MovementDAO;
import dao.OutletDAO;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.MasterItem;
import model.Movement;
import model.Outlet;
import util.*;

/**
 * Modul Movement (meniru page/movement.php dan ajax/get_movement_qty.php).
 */
public class MovementPanel extends JPanel implements Refreshable {

    private final MovementDAO dao = new MovementDAO();
    private final DataUsageDAO usageDao = new DataUsageDAO();
    private final MasterItemDAO itemDao = new MasterItemDAO();
    private final OutletDAO outletDao = new OutletDAO();

    private final JComboBox<ComboItem> cbItem = Theme.comboBox();
    private final JTextField txtItemDesc = Theme.readOnlyField("Auto-fill berdasarkan Item Number");
    private final JTextField txtUom = Theme.readOnlyField("Auto-fill UoM");
    private final JTextField txtStartDate = Theme.textField("YYYY-MM-DD");
    private final JTextField txtEndDate = Theme.textField("YYYY-MM-DD");
    private final JComboBox<ComboItem> cbOutlet = Theme.comboBox();
    private final JTextField txtQty = Theme.readOnlyField("Auto-fill dari Data Usage");
    private final JTextField txtNote = Theme.textField("Keterangan tambahan");
    private final JComboBox<String> cbRemark = new JComboBox<>(new String[]{"-- Pilih Remark --", "Waste", "Pemakaian"});

    private final JTextField txtSearch = Theme.textField("Search item, outlet, note...");
    private final JComboBox<Integer> cbPerPage = new JComboBox<>(new Integer[]{25, 50, 100, 200});
    private final JLabel lblRecordCount = new JLabel("0 records");
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final PaginationBar paginationBar;

    private List<Movement> currentRows = java.util.Collections.emptyList();
    private int currentPage = 1;
    private int perPage = 50;
    private String currentSearch = "";

    public MovementPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG_SURFACE);

        txtStartDate.setText(LocalDate.now().withDayOfMonth(1).toString());
        txtEndDate.setText(LocalDate.now().toString());

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Theme.BG_SURFACE);
        content.setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        JPanel titleBlock = new JPanel();
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.setOpaque(false);
        titleBlock.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleBlock.add(Theme.pageTitle("Movement"));
        titleBlock.add(Box.createVerticalStrut(4));
        titleBlock.add(Theme.pageSubtitle("Kelola data pergerakan item (Waste & Pemakaian) beserta periode dan biaya terkait."));
        content.add(titleBlock);
        content.add(Box.createVerticalStrut(18));

        // Registration Card (3-column grid)
        JPanel regCard = Theme.cardPanel();
        regCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        regCard.add(Theme.cardHeader("+ New Movement", null), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setBackground(Color.WHITE);
        grid.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel qtyWrap = new JPanel(new BorderLayout(6, 0));
        qtyWrap.setOpaque(false);
        JButton btnFetchQty = Theme.outlineButton("Refresh Qty");
        btnFetchQty.setToolTipText("Ambil total qty dari Data Usage");
        qtyWrap.add(txtQty, BorderLayout.CENTER);
        qtyWrap.add(btnFetchQty, BorderLayout.EAST);

        addTriple(grid, 0, "Item Number", cbItem, "Item Description", txtItemDesc, "UoM", txtUom);
        addTriple(grid, 1, "Start Date (YYYY-MM-DD)", txtStartDate, "End Date (YYYY-MM-DD)", txtEndDate, "Outlet", cbOutlet);
        addTriple(grid, 2, "Qty (Auto-fill Data Usage)", qtyWrap, "Note / Keterangan", txtNote, "Remark", cbRemark);

        JButton btnAdd = Theme.primaryButton("+ Add Movement");
        GridBagConstraints bg = new GridBagConstraints();
        bg.gridx = 0; bg.gridy = 6; bg.gridwidth = 3; bg.anchor = GridBagConstraints.EAST;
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
        JLabel tblTitle = new JLabel("Movement Records");
        tblTitle.setFont(Theme.font(Font.BOLD, 15));
        tblTitle.setForeground(Theme.PRIMARY);
        lblRecordCount.setFont(Theme.font(Font.BOLD, 11));
        lblRecordCount.setForeground(Theme.PRIMARY);
        lblRecordCount.setOpaque(true);
        lblRecordCount.setBackground(Theme.PRIMARY_SOFT);
        lblRecordCount.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        leftTitle.add(tblTitle);
        leftTitle.add(lblRecordCount);

        txtSearch.setPreferredSize(new Dimension(200, 32));
        cbPerPage.setSelectedItem(50);
        cbPerPage.setPreferredSize(new Dimension(95, 32));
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
                "Periode Tanggal", "Item Number", "Item Description", "Qty", "UoM",
                "Keterangan", "Remark", "Unit Cost", "Extended Cost", "Outlet", "Actions"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 10; }
        };
        table = new JTable(tableModel);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        JScrollPane sp = Theme.wrapTable(table);
        sp.setPreferredSize(new Dimension(900, 320));
        int[] widths = {175, 110, 175, 85, 70, 180, 95, 105, 120, 140, 78};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        TableActionColumn.attach(table, 10, null, this::handleDelete);

        paginationBar = new PaginationBar(p -> { currentPage = p; loadTable(); });
        tableCard.add(sp, BorderLayout.CENTER);
        tableCard.add(paginationBar, BorderLayout.SOUTH);
        content.add(tableCard);
        content.add(Box.createVerticalStrut(18));

        JPanel info = Theme.infoGrid(new String[][]{
            {"Periode", "Setiap record movement mencakup periode start date hingga end date untuk pelaporan akurat."},
            {"Waste vs Pemakaian", "Waste mencatat barang yang terbuang/rusak, Pemakaian mencatat penggunaan operasional harian."},
            {"Extended Cost", "Extended Cost dihitung otomatis dari Current Cost x Qty untuk analisis biaya movement."}
        });
        info.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.setMaximumSize(new Dimension(Integer.MAX_VALUE, 115));
        content.add(info);

        JScrollPane outer = new JScrollPane(content);
        outer.setBorder(BorderFactory.createEmptyBorder());
        outer.getVerticalScrollBar().setUnitIncrement(16);
        add(outer, BorderLayout.CENTER);

        // Events
        cbItem.addActionListener(e -> {
            ComboItem sel = (ComboItem) cbItem.getSelectedItem();
            if (sel != null && sel.getValue() > 0) {
                txtItemDesc.setText(sel.getExtra1());
                txtUom.setText(sel.getExtra2());
            } else {
                txtItemDesc.setText("");
                txtUom.setText("");
            }
            fetchQtyFromDataUsage();
        });
        cbOutlet.addActionListener(e -> fetchQtyFromDataUsage());
        btnFetchQty.addActionListener(e -> fetchQtyFromDataUsage());
        FocusAdapter dateFocus = new FocusAdapter() {
            @Override public void focusLost(FocusEvent e) { fetchQtyFromDataUsage(); }
        };
        txtStartDate.addFocusListener(dateFocus);
        txtEndDate.addFocusListener(dateFocus);
        txtStartDate.addActionListener(e -> fetchQtyFromDataUsage());
        txtEndDate.addActionListener(e -> fetchQtyFromDataUsage());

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
        try {
            cbItem.removeAllItems();
            cbItem.addItem(new ComboItem(-1, "-- Select Item Number --"));
            for (MasterItem m : itemDao.findAllOrderByNumber()) {
                cbItem.addItem(new ComboItem(m.getItemId(), m.getItemNumber(), m.getItemDesc(), m.getBaseUomName()));
            }
            cbOutlet.removeAllItems();
            cbOutlet.addItem(new ComboItem(-1, "-- Select Outlet --"));
            for (Outlet o : outletDao.findAllOrderByName()) {
                cbOutlet.addItem(new ComboItem(o.getOutletId(), o.getOutletName()));
            }
            txtItemDesc.setText("");
            txtUom.setText("");
            txtQty.setText("");
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void fetchQtyFromDataUsage() {
        ComboItem it = (ComboItem) cbItem.getSelectedItem();
        ComboItem out = (ComboItem) cbOutlet.getSelectedItem();
        String start = txtStartDate.getText().trim();
        String end = txtEndDate.getText().trim();
        if (it == null || it.getValue() <= 0 || out == null || out.getValue() <= 0 || start.isEmpty() || end.isEmpty()) {
            return;
        }
        try {
            Date.valueOf(start);
            Date.valueOf(end);
            BigDecimal total = usageDao.sumQtyByPeriod(it.getValue(), out.getValue(), start, end);
            txtQty.setText(total.toPlainString());
        } catch (Exception ignored) {
        }
    }

    private void loadTable() {
        try {
            int total = dao.count(currentSearch);
            int totalPages = Math.max(1, (int) Math.ceil((double) total / perPage));
            if (currentPage > totalPages) currentPage = totalPages;
            int offset = Math.max(0, (currentPage - 1) * perPage);

            currentRows = dao.findPage(currentSearch, perPage, offset);
            tableModel.setRowCount(0);
            for (Movement m : currentRows) {
                tableModel.addRow(new Object[]{
                    Fmt.date(m.getStartDate()) + " - " + Fmt.date(m.getEndDate()),
                    m.getItemNumber(), m.getItemDesc(), Fmt.dec2(m.getQty()), m.getUomName(),
                    m.getNote(), m.getRemark(), Fmt.rupiah2(m.getUnitCost()),
                    Fmt.rupiah2(m.getExtendedCost()), m.getOutletName(), ""
                });
            }
            lblRecordCount.setText(total + " records");
            paginationBar.update(currentPage, perPage, total, !currentSearch.isEmpty());
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void handleAdd() {
        ComboItem it = (ComboItem) cbItem.getSelectedItem();
        ComboItem out = (ComboItem) cbOutlet.getSelectedItem();
        String remark = (String) cbRemark.getSelectedItem();
        if (it == null || it.getValue() <= 0 || out == null || out.getValue() <= 0
                || remark == null || remark.startsWith("--")) {
            Theme.showError(this, "Item, Outlet, Start/End Date, dan Remark wajib dipilih.");
            return;
        }
        try {
            Date start = Date.valueOf(txtStartDate.getText().trim());
            Date end = Date.valueOf(txtEndDate.getText().trim());
            fetchQtyFromDataUsage();
            BigDecimal qty = Fmt.parseDecimal(txtQty.getText(), BigDecimal.ZERO);
            dao.insert(it.getValue(), out.getValue(), start, end, qty, txtNote.getText().trim(), remark);

            cbItem.setSelectedIndex(0);
            cbOutlet.setSelectedIndex(0);
            cbRemark.setSelectedIndex(0);
            txtNote.setText("");
            txtQty.setText("");
            currentPage = 1;
            loadTable();
            Theme.showSuccess(this, "Data movement berhasil disimpan.");
        } catch (IllegalArgumentException ex) {
            Theme.showError(this, "Format tanggal harus YYYY-MM-DD.");
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void handleDelete(int row) {
        if (row < 0 || row >= currentRows.size()) return;
        Movement cur = currentRows.get(row);
        if (Theme.confirmDelete(this, "Movement #" + cur.getMovementId() + " - " + cur.getItemNumber())) {
            try {
                dao.delete(cur.getMovementId());
                loadTable();
                Theme.showSuccess(this, "Data movement berhasil dihapus.");
            } catch (RuntimeException ex) {
                Theme.showError(this, ex.getMessage());
            }
        }
    }
}
