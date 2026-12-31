package view;

import dao.OutletDAO;
import dao.SalesDAO;
import java.awt.*;
import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import model.Outlet;
import model.Sales;
import util.*;

/**
 * Modul Sales (meniru page/sales.php termasuk fitur Import Excel .xlsx/.xls/.csv).
 */
public class SalesPanel extends JPanel implements Refreshable {

    private final SalesDAO dao = new SalesDAO();

    private final JTextField txtNoInvoice = Theme.textField("Enter invoice number");
    private final JTextField txtItemNumber = Theme.textField("Enter item number");
    private final JTextField txtItemDesc = Theme.textField("Enter item description");
    private final JTextField txtQuantity = Theme.integerField("Enter quantity");
    private final JTextField txtUnitPrice = Theme.numericField("Enter unit price");
    private final JTextField txtExtPrice = Theme.readOnlyField("Auto-fill extended price based on qty & unit price");
    private final DatePickerField dpTanggal = new DatePickerField(LocalDate.now(), false);
    private final JComboBox<ComboItem> cbOutlet = Theme.comboBox();

    private final JTextField txtSearch = Theme.textField("Search invoice / item...");
    private final JComboBox<Integer> cbPerPage = new JComboBox<>(new Integer[]{25, 50, 100, 200});
    private final JLabel lblRecordCount = new JLabel("0 records");
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final PaginationBar paginationBar;

    private List<Sales> currentRows = Collections.emptyList();
    private int currentPage = 1;
    private int perPage = 50;
    private String currentSearch = "";

    public SalesPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG_SURFACE);

        JPanel content = Theme.scrollableContentPanel();

        JPanel titleBlock = new JPanel();
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.setOpaque(false);
        titleBlock.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleBlock.add(Theme.pageTitle("Sales"));
        titleBlock.add(Box.createVerticalStrut(4));
        titleBlock.add(Theme.pageSubtitle("Manage Sales"));
        content.add(titleBlock);
        content.add(Box.createVerticalStrut(18));

        // Registration Card
        JPanel regCard = Theme.cardPanel();
        regCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        regCard.add(Theme.cardHeader("+ New Sales Registration", null), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setBackground(Color.WHITE);
        grid.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        addPair(grid, 0, "No Invoice", txtNoInvoice, "Item Number", txtItemNumber);
        addPair(grid, 1, "Item Description", txtItemDesc, "Qty", txtQuantity);
        addPair(grid, 2, "Unit Price", txtUnitPrice, "Extended Price", txtExtPrice);
        addPair(grid, 3, "Tanggal", dpTanggal, "Outlet", cbOutlet);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);
        JButton btnImport = Theme.successButton("Import Excel");
        JButton btnAdd = Theme.primaryButton("+ Add Sale");
        btnRow.add(btnImport);
        btnRow.add(btnAdd);

        GridBagConstraints bg = new GridBagConstraints();
        bg.gridx = 0; bg.gridy = 8; bg.gridwidth = 2; bg.anchor = GridBagConstraints.EAST;
        bg.insets = new Insets(10, 8, 4, 8);
        grid.add(btnRow, bg);

        regCard.add(grid, BorderLayout.CENTER);
        content.add(regCard);
        content.add(Box.createVerticalStrut(18));

        // Table Card
        JPanel tableCard = Theme.cardPanel();
        tableCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel leftTitle = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftTitle.setOpaque(false);
        JLabel tblTitle = new JLabel("Sales List");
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
        JButton btnDeleteAll = Theme.dangerButton("Delete All");
        btnDeleteAll.setPreferredSize(new Dimension(Math.max(108, btnDeleteAll.getPreferredSize().width), 32));

        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        rightControls.setOpaque(false);
        rightControls.add(txtSearch);
        rightControls.add(cbPerPage);
        rightControls.add(btnFilter);
        rightControls.add(btnReset);
        rightControls.add(btnDeleteAll);

        JPanel tblHeader = new JPanel(new BorderLayout(12, 0));
        tblHeader.setBackground(Theme.BG_CARD_HEADER);
        tblHeader.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_CARD),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)));
        tblHeader.add(leftTitle, BorderLayout.WEST);
        tblHeader.add(rightControls, BorderLayout.EAST);
        tableCard.add(tblHeader, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new Object[]{
                "No Invoice", "Item Number", "Item Description", "Quantity",
                "Unit Price", "Extended Price", "Tanggal", "Actions"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 7; }
        };
        table = new JTable(tableModel);
        JScrollPane sp = Theme.wrapTable(table);
        sp.setPreferredSize(new Dimension(800, 290));
        Theme.applyColumnWidths(table, new int[]{150, 120, 260, 90, 120, 130, 110, 100});
        TableActionColumn.attach(table, 7, null, this::handleDelete);

        paginationBar = new PaginationBar(p -> { currentPage = p; loadTable(); });
        tableCard.add(sp, BorderLayout.CENTER);
        tableCard.add(paginationBar, BorderLayout.SOUTH);
        content.add(tableCard);

        add(Theme.outerScrollPane(content), BorderLayout.CENTER);

        DocumentListener calcListener = new DocumentListener() {
            void recalc() {
                int qty = Fmt.parseInt(txtQuantity.getText(), 0);
                BigDecimal price = Fmt.parseDecimal(Fmt.rapikanHarga(txtUnitPrice.getText()), BigDecimal.ZERO);
                txtExtPrice.setText(Fmt.plainDec(price.multiply(BigDecimal.valueOf(qty)).setScale(2, RoundingMode.HALF_UP)));
            }
            @Override public void insertUpdate(DocumentEvent e) { recalc(); }
            @Override public void removeUpdate(DocumentEvent e) { recalc(); }
            @Override public void changedUpdate(DocumentEvent e) { recalc(); }
        };
        txtQuantity.getDocument().addDocumentListener(calcListener);
        txtUnitPrice.getDocument().addDocumentListener(calcListener);

        btnAdd.addActionListener(e -> handleAdd());
        btnImport.addActionListener(e -> openImportDialog());
        btnFilter.addActionListener(e -> { currentSearch = txtSearch.getText().trim(); currentPage = 1; loadTable(); });
        txtSearch.addActionListener(e -> { currentSearch = txtSearch.getText().trim(); currentPage = 1; loadTable(); });
        btnReset.addActionListener(e -> { txtSearch.setText(""); currentSearch = ""; currentPage = 1; loadTable(); });
        btnDeleteAll.addActionListener(e -> handleDeleteAll());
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

    @Override
    public void refreshData() {
        loadOutlets();
        loadTable();
    }

    private void loadOutlets() {
        try {
            cbOutlet.removeAllItems();
            cbOutlet.addItem(new ComboItem(-1, "-- Select Outlet --"));
            for (Outlet o : new OutletDAO().findAllOrderByName()) {
                cbOutlet.addItem(new ComboItem(o.getOutletId(), o.getOutletName()));
            }
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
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
            for (Sales s : currentRows) {
                tableModel.addRow(new Object[]{
                    s.getNoInvoice(), s.getItemNumber(), s.getItemDescription(),
                    s.getQuantity(), Fmt.dec2(s.getUnitPrice()), Fmt.dec2(s.getExtendedPrice()),
                    Fmt.date(s.getTanggal()), ""
                });
            }
            lblRecordCount.setText(total + " records");
            paginationBar.update(currentPage, perPage, total, !currentSearch.isEmpty());
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void handleAdd() {
        String inv = txtNoInvoice.getText().trim();
        String itemNo = txtItemNumber.getText().trim();
        if (inv.isEmpty() || itemNo.isEmpty() || txtQuantity.getText().trim().isEmpty() || txtUnitPrice.getText().trim().isEmpty()) {
            Theme.showError(this, "No Invoice, Item Number, Qty, dan Unit Price wajib diisi.");
            return;
        }
        ComboItem outlet = (ComboItem) cbOutlet.getSelectedItem();
        if (outlet == null || outlet.getValue() <= 0 || dpTanggal.getSqlDate() == null) {
            Theme.showError(this, "Tanggal dan Outlet wajib dipilih.");
            return;
        }
        int qty;
        BigDecimal price;
        try {
            qty = Fmt.wajibBulat(txtQuantity.getText(), "Qty");
            price = Fmt.wajibHarga(txtUnitPrice.getText(), "Unit Price");
        } catch (IllegalArgumentException ex) {
            Theme.showError(this, ex.getMessage());
            return;
        }
        Sales s = new Sales();
        s.setNoInvoice(inv);
        s.setItemNumber(itemNo);
        s.setItemDescription(txtItemDesc.getText().trim());
        s.setTanggal(dpTanggal.getSqlDate());
        s.setOutletId(outlet.getValue());
        s.setQuantity(qty);
        s.setUnitPrice(price);
        s.setExtendedPrice(price.multiply(BigDecimal.valueOf(qty)));
        try {
            dao.insert(s);
            txtNoInvoice.setText("");
            txtItemNumber.setText("");
            txtItemDesc.setText("");
            txtQuantity.setText("");
            txtUnitPrice.setText("");
            txtExtPrice.setText("");
            dpTanggal.setLocalDate(LocalDate.now());
            cbOutlet.setSelectedIndex(0);
            currentPage = 1;
            loadTable();
            Theme.showSuccess(this, "Data sales berhasil disimpan.");
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void handleDelete(int row) {
        if (row < 0 || row >= currentRows.size()) return;
        Sales cur = currentRows.get(row);
        if (Theme.confirmDelete(this, "Sales #" + cur.getSalesId() + " - " + cur.getItemNumber())) {
            try {
                dao.delete(cur.getSalesId());
                loadTable();
                Theme.showSuccess(this, "Data sales berhasil dihapus.");
            } catch (RuntimeException ex) {
                Theme.showError(this, ex.getMessage());
            }
        }
    }

    private void handleDeleteAll() {
        try {
            int total = dao.count("");
            if (total <= 0) {
                Theme.showError(this, "Tidak ada data sales untuk dihapus.");
                return;
            }
            if (Theme.confirmDeleteAll(this, "sales", total)) {
                int deleted = dao.deleteAll();
                txtSearch.setText("");
                currentSearch = "";
                currentPage = 1;
                loadTable();
                Theme.showSuccess(this, "Seluruh data sales (" + Fmt.intNum(deleted) + " baris) berhasil dihapus.");
            }
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void openImportDialog() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(520, 270));

        JPanel warn = Theme.warningBanner(
                "<b>Perhatian:</b> Mengimpor file ini akan <b><u>menghapus secara permanen seluruh data sales lama</u></b> dan menggantikannya dengan isi file Excel baru.");
        warn.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(warn);
        panel.add(Box.createVerticalStrut(10));

        JLabel guide = new JLabel("<html><b>Format Kolom Excel (Baris 1 = Header):</b><br>"
                + "A: No Invoice &nbsp;|&nbsp; B: Item Number &nbsp;|&nbsp; C: Item Description &nbsp;|&nbsp; D: Quantity<br>"
                + "E: Unit Price &nbsp;|&nbsp; F: Extended Price &nbsp;|&nbsp; G: Tanggal (YYYY-MM-DD) &nbsp;|&nbsp; H: Outlet</html>");
        guide.setFont(Theme.font(Font.PLAIN, 11));
        guide.setForeground(Theme.TEXT_MUTED);
        guide.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_CARD, 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        guide.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(guide);
        panel.add(Box.createVerticalStrut(12));

        JPanel fileRow = new JPanel(new BorderLayout(8, 0));
        fileRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        fileRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        JTextField txtPath = Theme.readOnlyField("Pilih file .xlsx, .xls, atau .csv...");
        JButton btnBrowse = Theme.outlineButton("Pilih File...");
        final File[] chosen = {null};
        btnBrowse.addActionListener(ev -> {
            JFileChooser fc = new JFileChooser();
            fc.setFileFilter(new FileNameExtensionFilter("Excel & CSV (*.xlsx, *.xls, *.csv)", "xlsx", "xls", "csv"));
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                chosen[0] = fc.getSelectedFile();
                txtPath.setText(chosen[0].getAbsolutePath());
            }
        });
        fileRow.add(txtPath, BorderLayout.CENTER);
        fileRow.add(btnBrowse, BorderLayout.EAST);
        panel.add(fileRow);

        int res = JOptionPane.showConfirmDialog(this, panel, "Import Sales Excel", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;
        if (chosen[0] == null) {
            Theme.showError(this, "Silakan pilih file untuk diimpor.");
            return;
        }
        try {
            Map<Integer, Map<String, Object>> rows = ExcelImportUtil.readFile(chosen[0]);
            Map<String, List<String>> aliases = new LinkedHashMap<>();
            aliases.put("no_invoice", Arrays.asList("no_invoice", "invoice_no", "invoice_number"));
            aliases.put("item_number", Arrays.asList("item_number", "item_no"));
            aliases.put("item_description", Arrays.asList("item_description", "item_desc", "description"));
            aliases.put("quantity", Arrays.asList("quantity", "qty"));
            aliases.put("unit_price", List.of("unit_price"));
            aliases.put("extended_price", Arrays.asList("extended_price", "ext_price"));
            aliases.put("tanggal", Arrays.asList("tanggal", "date"));
            aliases.put("outlet", Arrays.asList("outlet", "outlet_name"));

            Map<String, String> defaults = new LinkedHashMap<>();
            defaults.put("no_invoice", "A"); defaults.put("item_number", "B");
            defaults.put("item_description", "C"); defaults.put("quantity", "D");
            defaults.put("unit_price", "E"); defaults.put("extended_price", "F");
            defaults.put("tanggal", "G");
            defaults.put("outlet", "H");

            ExcelImportUtil.validateExactColumns(rows.get(1), aliases,
                    "no_invoice", "item_number", "item_description", "quantity",
                    "unit_price", "extended_price", "tanggal", "outlet");
            Map<String, String> colMap = ExcelImportUtil.buildColumnMap(rows.get(1), aliases, defaults);
            List<Sales> parsed = new ArrayList<>();
            Map<String, Integer> outletIds = new OutletDAO().findIdByName();
            for (Map.Entry<Integer, Map<String, Object>> entry : rows.entrySet()) {
                if (entry.getKey() == 1) continue;
                int rowNum = entry.getKey();
                Map<String, Object> row = entry.getValue();
                String inv = ExcelImportUtil.getStr(row, colMap.get("no_invoice"));
                String itemNo = ExcelImportUtil.getStr(row, colMap.get("item_number"));
                if (inv.isEmpty() && itemNo.isEmpty()) continue;

                int qty = ExcelImportUtil.parseStrictInt(row.get(colMap.get("quantity")), 0, "Quantity", rowNum);
                BigDecimal unitPrice = ExcelImportUtil.parseStrictDecimal(row.get(colMap.get("unit_price")), BigDecimal.ZERO, "Unit Price", rowNum);
                BigDecimal parsedExt = ExcelImportUtil.parseStrictDecimal(row.get(colMap.get("extended_price")), BigDecimal.ZERO, "Extended Price", rowNum);
                BigDecimal extPrice = parsedExt.compareTo(BigDecimal.ZERO) > 0 ? parsedExt : unitPrice.multiply(BigDecimal.valueOf(qty));

                Sales s = new Sales();
                s.setNoInvoice(inv);
                s.setItemNumber(itemNo);
                s.setItemDescription(ExcelImportUtil.getStr(row, colMap.get("item_description")));
                s.setQuantity(qty);
                s.setUnitPrice(unitPrice);
                s.setExtendedPrice(extPrice);
                String namaOutlet = ExcelImportUtil.getStr(row, colMap.get("outlet"));
                s.setOutletId(namaOutlet.isEmpty() ? null : outletIds.get(namaOutlet.toLowerCase()));
                s.setTanggal(ExcelImportUtil.parseExcelDate(row.get(colMap.get("tanggal"))));
                if (s.getTanggal() == null) {
                    throw new IllegalArgumentException("Baris " + rowNum + ": Tanggal tidak terbaca atau format tanggal tidak valid.");
                }
                parsed.add(s);
            }

            if (parsed.isEmpty()) {
                throw new IllegalArgumentException("File tidak berisi data. Data lama tidak diubah.");
            }
            dao.replaceAllFromImport(parsed);
            currentPage = 1;
            loadTable();
            Theme.showSuccess(this, "Berhasil mengimpor " + parsed.size() + " baris data sales.");
        } catch (Exception ex) {
            Theme.showError(this, "Gagal impor file: " + ex.getMessage());
        }
    }
}
