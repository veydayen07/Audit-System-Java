package view;

import dao.MasterItemDAO;
import dao.OutletDAO;
import dao.ReceivingDAO;
import java.awt.*;
import java.io.File;
import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import model.MasterItem;
import model.Outlet;
import model.Receiving;
import util.*;

/**
 * Modul Receiving (meniru page/receiving.php termasuk fitur Import Excel .xlsx/.xls/.csv).
 */
public class ReceivingPanel extends JPanel implements Refreshable {

    private final ReceivingDAO dao = new ReceivingDAO();

    private final JTextField txtPopReceipt = Theme.textField("Masukkan nomor POP receipt");
    private final JTextField txtPopType = Theme.textField("Masukkan tipe POP");
    private final DatePickerField dpReceiptDate = new DatePickerField(LocalDate.now(), false);
    private final JTextField txtPoNumber = Theme.textField("Masukkan nomor PO");
    private final JComboBox<ComboItem> cbItem = Theme.comboBox();
    private final JTextField txtItemDesc = Theme.textField("Masukkan deskripsi item");
    private final JTextField txtQtyShipped = Theme.numericField("0");
    private final JTextField txtQtyInvoiced = Theme.numericField("0");
    private final JTextField txtUom = Theme.textField("cth. PCS, KG, BOX");
    private final JTextField txtUnitCost = Theme.numericField("0.00");
    private final JTextField txtExtendedCost = Theme.readOnlyField("Otomatis: qty x harga satuan");
    private final JTextField txtVendorId = Theme.textField("Masukkan ID vendor");
    private final JTextField txtVendorName = Theme.textField("Masukkan nama vendor");
    private final JTextField txtPostingStatus = Theme.textField("Masukkan status posting");
    private final JTextField txtPostedUser = Theme.textField("Masukkan ID user posting");
    private final JTextField txtItemClassCode = Theme.textField("Masukkan kode kelas item");
    private final JTextField txtClassFlag = Theme.textField("Masukkan penanda kelas");
    private final JTextField txtItemCategory = Theme.textField("Masukkan kategori item");
    private final JTextField txtQtyUom = Theme.numericField("1.0000");
    private final JComboBox<ComboItem> cbOutlet = Theme.comboBox();
    private final JTextField txtQtyReturn = Theme.numericField("0");

    private final JTextField txtSearch = Theme.textField("Cari receipt / PO / item...");
    private final JComboBox<Integer> cbPerPage = new JComboBox<>(new Integer[]{25, 50, 100, 200});
    private final JLabel lblRecordCount = new JLabel("0 data");
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final PaginationBar paginationBar;

    private List<Receiving> currentRows = Collections.emptyList();
    private int currentPage = 1;
    private int perPage = 50;
    private String currentSearch = "";

    public ReceivingPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG_SURFACE);

        txtQtyUom.setText("1");
        txtQtyReturn.setText("0");

        JPanel content = Theme.scrollableContentPanel();

        JPanel titleBlock = new JPanel();
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.setOpaque(false);
        titleBlock.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleBlock.add(Theme.pageTitle("Receiving"));
        titleBlock.add(Box.createVerticalStrut(4));
        titleBlock.add(Theme.pageSubtitle("Kelola Data Penerimaan Barang (Receiving)"));
        content.add(titleBlock);
        content.add(Box.createVerticalStrut(18));

        // Registration Card (3-column grid, 7 rows)
        JPanel regCard = Theme.cardPanel();
        regCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        regCard.add(Theme.cardHeader("+ Tambah Data Receiving Baru", null), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setBackground(Color.WHITE);
        grid.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        addTriple(grid, 0, "No. POP Receipt", txtPopReceipt, "Tipe POP", txtPopType, "Tanggal Receipt", dpReceiptDate);
        addTriple(grid, 1, "No. PO", txtPoNumber, "Nomor Item", cbItem, "Deskripsi Item", txtItemDesc);
        addTriple(grid, 2, "Qty Dikirim", txtQtyShipped, "Qty Ditagih", txtQtyInvoiced, "Satuan (UOM)", txtUom);
        addTriple(grid, 3, "Harga Satuan", txtUnitCost, "Total Biaya", txtExtendedCost, "ID Vendor", txtVendorId);
        addTriple(grid, 4, "Nama Vendor", txtVendorName, "Status Posting", txtPostingStatus, "ID User Posting", txtPostedUser);
        addTriple(grid, 5, "Kode Kelas Item", txtItemClassCode, "Penanda Kelas", txtClassFlag, "Kategori Item", txtItemCategory);
        addTriple(grid, 6, "Qty UOM", txtQtyUom, "Outlet", cbOutlet, "Qty Retur", txtQtyReturn);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);
        JButton btnImport = Theme.successButton("Impor Excel");
        JButton btnAdd = Theme.primaryButton("+ Tambah Receiving");
        btnRow.add(btnImport);
        btnRow.add(btnAdd);

        GridBagConstraints bg = new GridBagConstraints();
        bg.gridx = 0; bg.gridy = 14; bg.gridwidth = 3; bg.anchor = GridBagConstraints.EAST;
        bg.insets = new Insets(12, 6, 4, 6);
        grid.add(btnRow, bg);

        regCard.add(grid, BorderLayout.CENTER);
        content.add(regCard);
        content.add(Box.createVerticalStrut(18));

        // Table Card
        JPanel tableCard = Theme.cardPanel();
        tableCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel leftTitle = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftTitle.setOpaque(false);
        JLabel tblTitle = new JLabel("Daftar Receiving");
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
        JButton btnDeleteAll = Theme.dangerButton("Hapus Semua");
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
                "No. POP Receipt", "Tipe POP", "Tgl Receipt", "No. PO", "Nomor Item",
                "Deskripsi Item", "Qty Dikirim", "Qty Ditagih", "UOM", "Harga Satuan",
                "Total Biaya", "ID Vendor", "Nama Vendor", "Status Posting", "User Posting",
                "Kelas Item", "Penanda Kelas", "Kategori Item", "Qty UOM", "Outlet", "Qty Retur", "Aksi"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 21; }
        };
        table = new JTable(tableModel);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        JScrollPane sp = Theme.wrapTable(table);
        sp.setPreferredSize(new Dimension(800, 290));
        Theme.applyColumnWidths(table, new int[]{140, 115, 95, 130, 115, 180, 90, 90, 65, 105, 115, 80, 165, 100, 105, 95, 85, 105, 75, 80, 80, 78});
        TableActionColumn.attach(table, 21, null, this::handleDelete);

        paginationBar = new PaginationBar(p -> { currentPage = p; loadTable(); });
        tableCard.add(sp, BorderLayout.CENTER);
        tableCard.add(paginationBar, BorderLayout.SOUTH);
        content.add(tableCard);

        add(Theme.outerScrollPane(content), BorderLayout.CENTER);

        // Live preview calculation
        DocumentListener calcListener = new DocumentListener() {
            void recalc() {
                BigDecimal qty = Fmt.parseDecimal(txtQtyInvoiced.getText(), BigDecimal.ZERO);
                if (qty.compareTo(BigDecimal.ZERO) == 0) {
                    qty = Fmt.parseDecimal(txtQtyShipped.getText(), BigDecimal.ZERO);
                }
                BigDecimal cost = Fmt.parseDecimal(Fmt.rapikanHarga(txtUnitCost.getText()), BigDecimal.ZERO);
                txtExtendedCost.setText(Fmt.plainDec(qty.multiply(cost).setScale(2, java.math.RoundingMode.HALF_UP)));
            }
            @Override public void insertUpdate(DocumentEvent e) { recalc(); }
            @Override public void removeUpdate(DocumentEvent e) { recalc(); }
            @Override public void changedUpdate(DocumentEvent e) { recalc(); }
        };
        txtQtyShipped.getDocument().addDocumentListener(calcListener);
        txtQtyInvoiced.getDocument().addDocumentListener(calcListener);
        txtUnitCost.getDocument().addDocumentListener(calcListener);
        cbItem.addActionListener(e -> {
            ComboItem item = (ComboItem) cbItem.getSelectedItem();
            boolean dipilih = item != null && item.getValue() > 0;
            txtItemDesc.setText(dipilih ? item.getExtra1() : "");
            txtUom.setText(dipilih ? item.getExtra2() : "");
        });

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

    private void addTriple(JPanel grid, int row, String l1, JComponent c1,
                           String l2, JComponent c2, String l3, JComponent c3) {
        int yLabel = row * 2;
        int yInput = yLabel + 1;
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 0.333;

        g.gridx = 0; g.gridy = yLabel; g.insets = new Insets(5, 6, 2, 10);
        grid.add(Theme.fieldLabel(l1), g);
        g.gridy = yInput; g.insets = new Insets(0, 6, 5, 10);
        grid.add(c1, g);

        g.gridx = 1; g.gridy = yLabel; g.insets = new Insets(5, 10, 2, 10);
        grid.add(Theme.fieldLabel(l2), g);
        g.gridy = yInput; g.insets = new Insets(0, 10, 5, 10);
        grid.add(c2, g);

        g.gridx = 2; g.gridy = yLabel; g.insets = new Insets(5, 10, 2, 6);
        grid.add(Theme.fieldLabel(l3), g);
        g.gridy = yInput; g.insets = new Insets(0, 10, 5, 6);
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
            cbItem.addItem(new ComboItem(-1, "-- Pilih Nomor Item --"));
            for (MasterItem m : new MasterItemDAO().findAllOrderByNumber()) {
                cbItem.addItem(new ComboItem(m.getItemId(), m.getItemNumber(), m.getItemDesc(), m.getBaseUomName()));
            }
            cbOutlet.removeAllItems();
            cbOutlet.addItem(new ComboItem(-1, "-- Pilih Outlet --"));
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
            for (Receiving r : currentRows) {
                tableModel.addRow(new Object[]{
                    r.getPopReceiptNumber(), r.getPopType(), Fmt.date(r.getReceiptDate()), r.getPoNumber(),
                    r.getItemNumber(), r.getItemDescription(), Fmt.plainDec(r.getQtyShipped()),
                    Fmt.plainDec(r.getQtyInvoiced()), r.getUOfM(), Fmt.dec2(r.getUnitCost()),
                    Fmt.dec2(r.getExtendedCost()), r.getVendorId(), r.getVendorName(),
                    r.getPostingStatus(), r.getPostedUserId(), r.getItemClassCode(),
                    r.getClasFlag(), r.getItemCategory(), Fmt.plainDec(r.getQtyUom()),
                    r.getOutlet(), Fmt.plainDec(r.getQtyReturn()), ""
                });
            }
            lblRecordCount.setText(total + " data");
            paginationBar.update(currentPage, perPage, total, !currentSearch.isEmpty());
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void handleAdd() {
        if (txtPopReceipt.getText().trim().isEmpty() || txtPopType.getText().trim().isEmpty()
                || txtPoNumber.getText().trim().isEmpty() || cbItem.getSelectedIndex() <= 0
                || txtItemDesc.getText().trim().isEmpty() || txtUom.getText().trim().isEmpty()
                || txtVendorId.getText().trim().isEmpty() || txtVendorName.getText().trim().isEmpty()
                || txtPostingStatus.getText().trim().isEmpty() || txtPostedUser.getText().trim().isEmpty()
                || cbOutlet.getSelectedIndex() <= 0) {
            Theme.showError(this, "Lengkapi semua field wajib Receiving.");
            return;
        }
        Date receiptDate = dpReceiptDate.getSqlDate();
        if (receiptDate == null) {
            Theme.showError(this, "Tanggal Receipt wajib dipilih.");
            return;
        }
        try {
            Receiving r = new Receiving();
            r.setPopReceiptNumber(txtPopReceipt.getText().trim());
            r.setPopType(txtPopType.getText().trim());
            r.setReceiptDate(receiptDate);
            r.setPoNumber(txtPoNumber.getText().trim());
            r.setItemNumber(((ComboItem) cbItem.getSelectedItem()).getLabel());
            r.setItemDescription(txtItemDesc.getText().trim());
            r.setQtyShipped(Fmt.wajibAngka(txtQtyShipped.getText(), "Qty Shipped"));
            BigDecimal qtyInvoiced = Fmt.wajibAngka(txtQtyInvoiced.getText(), "Qty Invoiced");
            r.setQtyInvoiced(qtyInvoiced);
            r.setUOfM(txtUom.getText().trim());
            BigDecimal unitCost = Fmt.wajibHarga(txtUnitCost.getText(), "Unit Cost");
            r.setUnitCost(unitCost);
            BigDecimal qtyHitung = qtyInvoiced.signum() == 0 ? r.getQtyShipped() : qtyInvoiced;
            r.setExtendedCost(qtyHitung.multiply(unitCost));
            r.setVendorId(txtVendorId.getText().trim());
            r.setVendorName(txtVendorName.getText().trim());
            r.setPostingStatus(txtPostingStatus.getText().trim());
            r.setPostedUserId(txtPostedUser.getText().trim());
            r.setItemClassCode(txtItemClassCode.getText().trim());
            r.setClasFlag(txtClassFlag.getText().trim());
            r.setItemCategory(txtItemCategory.getText().trim());
            r.setQtyUom(Fmt.wajibAngka(txtQtyUom.getText(), "Qty UOM"));
            ComboItem outlet = (ComboItem) cbOutlet.getSelectedItem();
            r.setOutlet(outlet.getLabel());
            r.setOutletId(outlet.getValue());
            r.setQtyReturn(Fmt.wajibAngka(txtQtyReturn.getText(), "Qty Return"));

            dao.insert(r);
            clearForm();
            currentPage = 1;
            loadTable();
            Theme.showSuccess(this, "Data receiving berhasil disimpan.");
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void clearForm() {
        txtPopReceipt.setText(""); txtPopType.setText(""); dpReceiptDate.setLocalDate(LocalDate.now()); txtPoNumber.setText("");
        cbItem.setSelectedIndex(0); txtItemDesc.setText(""); txtQtyShipped.setText("");
        txtQtyInvoiced.setText(""); txtUom.setText(""); txtUnitCost.setText("");
        txtExtendedCost.setText(""); txtVendorId.setText(""); txtVendorName.setText("");
        txtPostingStatus.setText(""); txtPostedUser.setText(""); txtItemClassCode.setText("");
        txtClassFlag.setText(""); txtItemCategory.setText(""); txtQtyUom.setText("1");
        cbOutlet.setSelectedIndex(0); txtQtyReturn.setText("0");
    }

    private void handleDelete(int row) {
        if (row < 0 || row >= currentRows.size()) return;
        Receiving cur = currentRows.get(row);
        if (Theme.confirmDelete(this, "Receiving #" + cur.getReceivingId() + " - " + cur.getPopReceiptNumber())) {
            try {
                dao.delete(cur.getReceivingId());
                loadTable();
                Theme.showSuccess(this, "Data receiving berhasil dihapus.");
            } catch (RuntimeException ex) {
                Theme.showError(this, ex.getMessage());
            }
        }
    }

    private void handleDeleteAll() {
        try {
            int total = dao.count("");
            if (total <= 0) {
                Theme.showError(this, "Tidak ada data receiving untuk dihapus.");
                return;
            }
            if (Theme.confirmDeleteAll(this, "receiving", total)) {
                int deleted = dao.deleteAll();
                txtSearch.setText("");
                currentSearch = "";
                currentPage = 1;
                loadTable();
                Theme.showSuccess(this, "Seluruh data receiving (" + Fmt.intNum(deleted) + " baris) berhasil dihapus.");
            }
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void openImportDialog() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(560, 320));

        JPanel warn = Theme.warningBanner(
                "<b>Perhatian:</b> Mengimpor file ini akan <b><u>menghapus secara permanen seluruh data receiving lama</u></b> dan menggantikannya dengan isi file Excel baru.");
        warn.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(warn);
        panel.add(Box.createVerticalStrut(10));

        JLabel guide = new JLabel("<html><b>Format Kolom Excel (Baris 1 = Header):</b><br>"
                + "A: POP Receipt No | B: POP Type | C: Receipt Date | D: PO Number | E: Item Number | "
                + "F: Item Description | G: Qty Shipped | H: Qty Invoiced | I: U of M | J: Unit Cost | "
                + "K: Extended Cost | L: Vendor ID | M: Vendor Name | N: Posting Status | O: Posted User ID | "
                + "P: Item Class Code | Q: Class Flag | R: Item Category | S: Qty UOM | T: Outlet | U: Qty Return</html>");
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

        int res = JOptionPane.showConfirmDialog(this, panel, "Impor Excel Receiving", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;
        if (chosen[0] == null) {
            Theme.showError(this, "Silakan pilih file untuk diimpor.");
            return;
        }
        try {
            Map<Integer, Map<String, Object>> rows = ExcelImportUtil.readFile(chosen[0]);
            Map<String, List<String>> aliases = new LinkedHashMap<>();
            aliases.put("pop_receipt_number", Arrays.asList("pop_receipt_number", "pop_receipt_no", "receipt_no"));
            aliases.put("pop_type", List.of("pop_type"));
            aliases.put("receipt_date", List.of("receipt_date"));
            aliases.put("po_number", Arrays.asList("po_number", "po_no"));
            aliases.put("item_number", Arrays.asList("item_number", "item_no"));
            aliases.put("item_description", Arrays.asList("item_description", "item_desc", "description"));
            aliases.put("qty_shipped", List.of("qty_shipped"));
            aliases.put("qty_invoiced", List.of("qty_invoiced"));
            aliases.put("u_of_m", Arrays.asList("u_of_m", "uom", "uofm"));
            aliases.put("unit_cost", List.of("unit_cost"));
            aliases.put("extended_cost", Arrays.asList("extended_cost", "ext_cost"));
            aliases.put("vendor_id", List.of("vendor_id"));
            aliases.put("vendor_name", List.of("vendor_name"));
            aliases.put("posting_status", List.of("posting_status"));
            aliases.put("posted_user_id", Arrays.asList("posted_user_id", "posted_user"));
            aliases.put("item_class_code", Arrays.asList("item_class_code", "item_class"));
            aliases.put("clas_flag", Arrays.asList("clas_flag", "class_flag"));
            aliases.put("item_category", List.of("item_category"));
            aliases.put("qty_uom", List.of("qty_uom"));
            aliases.put("outlet", Arrays.asList("outlet", "outlet_name"));
            aliases.put("qty_return", List.of("qty_return"));

            Map<String, String> defaults = new LinkedHashMap<>();
            defaults.put("pop_receipt_number", "A"); defaults.put("pop_type", "B"); defaults.put("receipt_date", "C");
            defaults.put("po_number", "D"); defaults.put("item_number", "E"); defaults.put("item_description", "F");
            defaults.put("qty_shipped", "G"); defaults.put("qty_invoiced", "H"); defaults.put("u_of_m", "I");
            defaults.put("unit_cost", "J"); defaults.put("extended_cost", "K"); defaults.put("vendor_id", "L");
            defaults.put("vendor_name", "M"); defaults.put("posting_status", "N"); defaults.put("posted_user_id", "O");
            defaults.put("item_class_code", "P"); defaults.put("clas_flag", "Q"); defaults.put("item_category", "R");
            defaults.put("qty_uom", "S"); defaults.put("outlet", "T"); defaults.put("qty_return", "U");

            ExcelImportUtil.validateExactColumns(rows.get(1), aliases,
                    "pop_receipt_number", "pop_type", "receipt_date", "po_number", "item_number",
                    "item_description", "qty_shipped", "qty_invoiced", "u_of_m", "unit_cost",
                    "extended_cost", "vendor_id", "vendor_name", "posting_status", "posted_user_id",
                    "item_class_code", "clas_flag", "item_category", "qty_uom", "outlet", "qty_return");
            Map<String, String> colMap = ExcelImportUtil.buildColumnMap(rows.get(1), aliases, defaults);
            List<Receiving> parsed = new ArrayList<>();
            Map<String, Integer> outletIds = new OutletDAO().findIdByName();
            for (Map.Entry<Integer, Map<String, Object>> entry : rows.entrySet()) {
                if (entry.getKey() == 1) continue;
                int rowNum = entry.getKey();
                Map<String, Object> row = entry.getValue();
                String popNo = ExcelImportUtil.getStr(row, colMap.get("pop_receipt_number"));
                String itemNo = ExcelImportUtil.getStr(row, colMap.get("item_number"));
                if (popNo.isEmpty() && itemNo.isEmpty()) continue;

                Receiving r = new Receiving();
                r.setPopReceiptNumber(popNo);
                r.setPopType(ExcelImportUtil.getStr(row, colMap.get("pop_type")));
                r.setReceiptDate(ExcelImportUtil.parseExcelDate(row.get(colMap.get("receipt_date"))));
                if (r.getReceiptDate() == null) {
                    throw new IllegalArgumentException("Baris " + rowNum + ": Receipt Date tidak terbaca atau format tanggal tidak valid.");
                }
                r.setPoNumber(ExcelImportUtil.getStr(row, colMap.get("po_number")));
                r.setItemNumber(itemNo);
                r.setItemDescription(ExcelImportUtil.getStr(row, colMap.get("item_description")));
                r.setQtyShipped(ExcelImportUtil.parseStrictDecimal(row.get(colMap.get("qty_shipped")), BigDecimal.ZERO, "Qty Shipped", rowNum));
                BigDecimal qtyInv = ExcelImportUtil.parseStrictDecimal(row.get(colMap.get("qty_invoiced")), BigDecimal.ZERO, "Qty Invoiced", rowNum);
                r.setQtyInvoiced(qtyInv);
                r.setUOfM(ExcelImportUtil.getStr(row, colMap.get("u_of_m")));
                BigDecimal unitCost = ExcelImportUtil.parseStrictDecimal(row.get(colMap.get("unit_cost")), BigDecimal.ZERO, "Unit Cost", rowNum);
                r.setUnitCost(unitCost);
                BigDecimal parsedExt = ExcelImportUtil.parseStrictDecimal(row.get(colMap.get("extended_cost")), BigDecimal.ZERO, "Extended Cost", rowNum);
                BigDecimal qtyHitung = qtyInv.signum() == 0 ? r.getQtyShipped() : qtyInv;
                r.setExtendedCost(parsedExt.compareTo(BigDecimal.ZERO) > 0 ? parsedExt : qtyHitung.multiply(unitCost));
                r.setVendorId(ExcelImportUtil.getStr(row, colMap.get("vendor_id")));
                r.setVendorName(ExcelImportUtil.getStr(row, colMap.get("vendor_name")));
                r.setPostingStatus(ExcelImportUtil.getStr(row, colMap.get("posting_status")));
                r.setPostedUserId(ExcelImportUtil.getStr(row, colMap.get("posted_user_id")));
                r.setItemClassCode(ExcelImportUtil.getStr(row, colMap.get("item_class_code")));
                r.setClasFlag(ExcelImportUtil.getStr(row, colMap.get("clas_flag")));
                r.setItemCategory(ExcelImportUtil.getStr(row, colMap.get("item_category")));
                r.setQtyUom(ExcelImportUtil.parseStrictDecimal(row.get(colMap.get("qty_uom")), BigDecimal.ONE, "Qty UOM", rowNum));
                String namaOutlet = ExcelImportUtil.getStr(row, colMap.get("outlet"));
                r.setOutlet(namaOutlet);
                r.setOutletId(namaOutlet.isEmpty() ? null : outletIds.get(namaOutlet.toLowerCase()));
                r.setQtyReturn(ExcelImportUtil.parseStrictDecimal(row.get(colMap.get("qty_return")), BigDecimal.ZERO, "Qty Return", rowNum));
                parsed.add(r);
            }

            if (parsed.isEmpty()) {
                throw new IllegalArgumentException("File tidak berisi data. Data lama tidak diubah.");
            }
            dao.replaceAllFromImport(parsed);
            currentPage = 1;
            loadTable();
            Theme.showSuccess(this, "Berhasil mengimpor " + parsed.size() + " baris data receiving.");
        } catch (Exception ex) {
            Theme.showError(this, "Gagal impor file: " + ex.getMessage());
        }
    }
}
