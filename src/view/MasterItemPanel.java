package view;

import dao.*;
import java.awt.*;
import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import model.*;
import util.*;

/**
 * Modul Master Item (meniru page/masterItem.php dan reports/export_master_item_pdf.php).
 */
public class MasterItemPanel extends JPanel implements Refreshable {

    private final MasterItemDAO dao = new MasterItemDAO();
    private final ItemClassDAO classDao = new ItemClassDAO();
    private final UomDAO uomDao = new UomDAO();
    private final ItemCategoryDAO catDao = new ItemCategoryDAO();
    private final OutletDAO outletDao = new OutletDAO();

    private final JTextField txtItemNumber = Theme.textField("Nomor Item");
    private final JTextField txtItemDesc = Theme.textField("Deskripsi Item");
    private final JComboBox<ComboItem> cbItemClass = Theme.comboBox();
    private final JComboBox<ComboItem> cbBaseUom = Theme.comboBox();
    private final JComboBox<ComboItem> cbPurchUom = Theme.comboBox();
    private final JTextField txtQtyUom = Theme.integerField("Qty UOM");
    private final JTextField txtStdCost = Theme.numericField("Biaya Standar");
    private final JTextField txtCurrCost = Theme.numericField("Biaya Saat Ini");
    private final JTextField txtPriceList = Theme.numericField("Daftar Harga");
    private final JComboBox<ComboItem> cbCategory = Theme.comboBox();
    private final MultiSelectComboBox msOutlet = new MultiSelectComboBox("Pilih Outlet");

    private final JTextField txtSearch = Theme.textField("Cari nomor, deskripsi, kelas...");
    private final JComboBox<Integer> cbPerPage = new JComboBox<>(new Integer[]{25, 50, 100, 200});
    private final JLabel lblRecordCount = new JLabel("0 data");
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final PaginationBar paginationBar;

    private List<MasterItem> currentRows = java.util.Collections.emptyList();
    private int currentPage = 1;
    private int perPage = 50;
    private String currentSearch = "";

    public MasterItemPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG_SURFACE);

        JPanel content = Theme.scrollableContentPanel();

        // Page title
        JPanel titleBlock = new JPanel();
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.setOpaque(false);
        titleBlock.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleBlock.add(Theme.pageTitle("Master Item"));
        titleBlock.add(Box.createVerticalStrut(4));
        titleBlock.add(Theme.pageSubtitle("Kelola data master item beserta detail dan outlet terkaitnya."));
        content.add(titleBlock);
        content.add(Box.createVerticalStrut(18));

        // Registration Card
        JPanel regCard = Theme.cardPanel();
        regCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        regCard.add(Theme.cardHeader("+ Tambah Master Item Baru", null), BorderLayout.NORTH);

        JPanel formGrid = new JPanel(new GridBagLayout());
        formGrid.setBackground(Color.WHITE);
        formGrid.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        addPair(formGrid, 0, "Nomor Item", txtItemNumber, "Deskripsi Item", txtItemDesc);
        addPair(formGrid, 1, "Kelas Item", cbItemClass, "UOM Dasar", cbBaseUom);
        addPair(formGrid, 2, "UOM Pembelian", cbPurchUom, "Qty UOM", txtQtyUom);
        addPair(formGrid, 3, "Biaya Standar", txtStdCost, "Biaya Saat Ini", txtCurrCost);
        addPair(formGrid, 4, "Daftar Harga", txtPriceList, "Kategori Item", cbCategory);
        addPair(formGrid, 5, "Outlet", msOutlet, null, null);

        JButton btnAdd = Theme.primaryButton("+ Tambah Item");
        GridBagConstraints bg = new GridBagConstraints();
        bg.gridx = 0; bg.gridy = 12; bg.gridwidth = 2;
        bg.anchor = GridBagConstraints.EAST;
        bg.insets = new Insets(10, 8, 4, 8);
        formGrid.add(btnAdd, bg);

        regCard.add(formGrid, BorderLayout.CENTER);
        content.add(regCard);
        content.add(Box.createVerticalStrut(18));

        // Table Card
        JPanel tableCard = Theme.cardPanel();
        tableCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel leftTitle = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftTitle.setOpaque(false);
        JLabel tblTitle = new JLabel("Daftar Master Item");
        tblTitle.setFont(Theme.font(Font.BOLD, 15));
        tblTitle.setForeground(Theme.PRIMARY);
        lblRecordCount.setFont(Theme.font(Font.BOLD, 11));
        lblRecordCount.setForeground(Theme.PRIMARY);
        lblRecordCount.setOpaque(true);
        lblRecordCount.setBackground(Theme.PRIMARY_SOFT);
        lblRecordCount.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        leftTitle.add(tblTitle);
        leftTitle.add(lblRecordCount);

        txtSearch.setPreferredSize(new Dimension(175, 32));
        cbPerPage.setSelectedItem(50);
        cbPerPage.setPreferredSize(new Dimension(88, 32));
        JButton btnFilter = Theme.primaryButton("Filter");
        btnFilter.setPreferredSize(new Dimension(74, 32));
        JButton btnReset = Theme.outlineButton("Reset");
        btnReset.setPreferredSize(new Dimension(66, 32));
        JButton btnExport = Theme.dangerButton("Export \u25BC");
        btnExport.setPreferredSize(new Dimension(108, 32));

        JPopupMenu exportMenu = new JPopupMenu();
        JMenuItem miExportPdf = new JMenuItem("Export ke PDF (.pdf)");
        JMenuItem miExportExcel = new JMenuItem("Export ke Excel (.xlsx)");
        miExportPdf.setFont(Theme.font(Font.PLAIN, 12));
        miExportExcel.setFont(Theme.font(Font.PLAIN, 12));
        exportMenu.add(miExportPdf);
        exportMenu.add(miExportExcel);

        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        rightControls.setOpaque(false);
        rightControls.add(txtSearch);
        rightControls.add(cbPerPage);
        rightControls.add(btnFilter);
        rightControls.add(btnReset);
        rightControls.add(btnExport);

        JPanel tblHeader = new JPanel(new BorderLayout(12, 0));
        tblHeader.setBackground(Theme.BG_CARD_HEADER);
        tblHeader.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_CARD),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)));
        tblHeader.add(leftTitle, BorderLayout.WEST);
        tblHeader.add(rightControls, BorderLayout.EAST);
        tableCard.add(tblHeader, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new Object[]{
                "Nomor Item", "Deskripsi Item", "Kelas Item", "UOM Dasar", "UOM Pembelian",
                "Qty UOM Beli", "Biaya Standar", "Biaya Saat Ini", "Daftar Harga", "Kategori Item", "Nama Outlet", "Aksi"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 11; }
        };
        table = new JTable(tableModel);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        JScrollPane sp = Theme.wrapTable(table);
        sp.setPreferredSize(new Dimension(800, 300));
        int[] colWidths = {110, 180, 120, 90, 110, 110, 110, 110, 110, 130, 150, 136};
        Theme.applyColumnWidths(table, colWidths);
        TableActionColumn.attach(table, 11, this::openEditModal, this::handleDelete);

        paginationBar = new PaginationBar(p -> {
            currentPage = p;
            loadTable();
        });

        tableCard.add(sp, BorderLayout.CENTER);
        tableCard.add(paginationBar, BorderLayout.SOUTH);
        content.add(tableCard);

        add(Theme.outerScrollPane(content), BorderLayout.CENTER);

        // Events
        btnAdd.addActionListener(e -> handleAdd());
        btnFilter.addActionListener(e -> { currentSearch = txtSearch.getText().trim(); currentPage = 1; loadTable(); });
        txtSearch.addActionListener(e -> { currentSearch = txtSearch.getText().trim(); currentPage = 1; loadTable(); });
        btnReset.addActionListener(e -> { txtSearch.setText(""); currentSearch = ""; currentPage = 1; loadTable(); });
        cbPerPage.addActionListener(e -> {
            Integer sel = (Integer) cbPerPage.getSelectedItem();
            if (sel != null && sel != perPage) { perPage = sel; currentPage = 1; loadTable(); }
        });
        btnExport.addActionListener(e -> exportMenu.show(btnExport, 0, btnExport.getHeight()));
        miExportPdf.addActionListener(e -> exportData("pdf", "PDF Documents (*.pdf)", false));
        miExportExcel.addActionListener(e -> exportData("xlsx", "Excel Workbook (*.xlsx)", true));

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

        if (l2 != null && c2 != null) {
            g.gridx = 1; g.gridy = yLabel; g.insets = new Insets(6, 12, 2, 8);
            grid.add(Theme.fieldLabel(l2), g);
            g.gridy = yInput; g.insets = new Insets(0, 12, 6, 8);
            grid.add(c2, g);
        }
    }

    @Override
    public void refreshData() {
        loadDropdowns();
        loadTable();
    }

    private void loadDropdowns() {
        try {
            populateCombo(cbItemClass, "Pilih Kelas Item",
                    classDao.findAllOrderByName().stream().map(c -> new ComboItem(c.getItemClassId(), c.getItemClassName())).toList());
            List<ComboItem> uoms = uomDao.findAllOrderByName().stream().map(u -> new ComboItem(u.getUomId(), u.getUomName())).toList();
            populateCombo(cbBaseUom, "Pilih UOM Dasar", uoms);
            populateCombo(cbPurchUom, "Pilih UOM Pembelian", uoms);
            populateCombo(cbCategory, "Pilih Kategori Item",
                    catDao.findAllOrderByName().stream().map(c -> new ComboItem(c.getItemCategoryId(), c.getItemCategoryName())).toList());
            msOutlet.setItems(
                    outletDao.findAllOrderByName().stream().map(o -> new ComboItem(o.getOutletId(), o.getOutletName())).toList());
        } catch (RuntimeException ex) {
            Theme.showError(this, "Gagal memuat dropdown Master Item: " + ex.getMessage());
        }
    }

    private void populateCombo(JComboBox<ComboItem> cb, String placeholder, List<ComboItem> items) {
        cb.removeAllItems();
        cb.addItem(new ComboItem(-1, "-- " + placeholder + " --"));
        for (ComboItem ci : items) {
            cb.addItem(ci);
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
            for (MasterItem m : currentRows) {
                tableModel.addRow(new Object[]{
                    m.getItemNumber(), m.getItemDesc(), m.getItemClassName(), m.getBaseUomName(),
                    m.getPurchUomName(), m.getQtyPurchUom(), Fmt.dec2(m.getStandartCost()),
                    Fmt.dec2(m.getCurrentCost()), Fmt.dec2(m.getPriceList()),
                    m.getItemCategoryName(), m.getOutletName(), ""
                });
            }
            lblRecordCount.setText(total + " data");
            paginationBar.update(currentPage, perPage, total, !currentSearch.isEmpty());
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void handleAdd() {
        String num = txtItemNumber.getText().trim();
        String desc = txtItemDesc.getText().trim();
        ComboItem ic = (ComboItem) cbItemClass.getSelectedItem();
        ComboItem bu = (ComboItem) cbBaseUom.getSelectedItem();
        ComboItem pu = (ComboItem) cbPurchUom.getSelectedItem();
        ComboItem cat = (ComboItem) cbCategory.getSelectedItem();
        List<Integer> selectedOutlets = msOutlet.getSelectedIds();

        if (num.isEmpty() || desc.isEmpty() || ic == null || ic.getValue() <= 0
                || bu == null || bu.getValue() <= 0 || pu == null || pu.getValue() <= 0
                || cat == null || cat.getValue() <= 0 || selectedOutlets.isEmpty()) {
            Theme.showError(this, "Lengkapi semua field wajib Master Item (minimal pilih 1 outlet).");
            return;
        }
        int qtyUom;
        BigDecimal standardCost;
        BigDecimal currentCost;
        BigDecimal priceList;
        try {
            qtyUom = Fmt.wajibBulat(txtQtyUom.getText(), "Qty UOM");
            standardCost = Fmt.wajibHarga(txtStdCost.getText(), "Biaya Standar");
            currentCost = Fmt.wajibHarga(txtCurrCost.getText(), "Biaya Saat Ini");
            priceList = Fmt.wajibHarga(txtPriceList.getText(), "Daftar Harga");
        } catch (IllegalArgumentException ex) {
            Theme.showError(this, ex.getMessage());
            return;
        }
        if (qtyUom < 1) {
            Theme.showError(this, "Qty UOM minimal 1.");
            return;
        }

        MasterItem m = new MasterItem();
        m.setItemNumber(num);
        m.setItemDesc(desc);
        m.setItemClassId(ic.getValue());
        m.setBaseUomId(bu.getValue());
        m.setPurchUomId(pu.getValue());
        m.setQtyPurchUom(qtyUom);
        m.setStandartCost(standardCost);
        m.setCurrentCost(currentCost);
        m.setPriceList(priceList);
        m.setItemCategoryId(cat.getValue());
        m.setOutletIds(selectedOutlets);

        try {
            dao.insert(m);
            clearForm();
            currentPage = 1;
            loadTable();
            Theme.showSuccess(this, "Master Item berhasil ditambahkan.");
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void clearForm() {
        txtItemNumber.setText("");
        txtItemDesc.setText("");
        txtQtyUom.setText("");
        txtStdCost.setText("");
        txtCurrCost.setText("");
        txtPriceList.setText("");
        cbItemClass.setSelectedIndex(0);
        cbBaseUom.setSelectedIndex(0);
        cbPurchUom.setSelectedIndex(0);
        cbCategory.setSelectedIndex(0);
        msOutlet.clearSelection();
    }

    private void openEditModal(int row) {
        if (row < 0 || row >= currentRows.size()) return;
        MasterItem cur = currentRows.get(row);

        JTextField eNum = Theme.textField("Nomor Item"); eNum.setText(cur.getItemNumber());
        JTextField eDesc = Theme.textField("Deskripsi Item"); eDesc.setText(cur.getItemDesc());
        JComboBox<ComboItem> eClass = cloneCombo(cbItemClass, cur.getItemClassId());
        JComboBox<ComboItem> eBaseUom = cloneCombo(cbBaseUom, cur.getBaseUomId());
        JComboBox<ComboItem> ePurchUom = cloneCombo(cbPurchUom, cur.getPurchUomId());
        JTextField eQtyUom = Theme.integerField("Qty UOM"); eQtyUom.setText(String.valueOf(cur.getQtyPurchUom()));
        JTextField eStd = Theme.numericField("Biaya Standar"); eStd.setText(Fmt.plainDec(cur.getStandartCost()));
        JTextField eCurr = Theme.numericField("Biaya Saat Ini"); eCurr.setText(Fmt.plainDec(cur.getCurrentCost()));
        JTextField ePrice = Theme.numericField("Daftar Harga"); ePrice.setText(Fmt.plainDec(cur.getPriceList()));
        JComboBox<ComboItem> eCat = cloneCombo(cbCategory, cur.getItemCategoryId());
        List<Outlet> allOutlets = outletDao.findAllOrderByName();
        Map<Integer, String> outletNameMap = new LinkedHashMap<>();
        for (Outlet o : allOutlets) {
            outletNameMap.put(o.getOutletId(), o.getOutletName());
        }
        MultiSelectComboBox eOutlet = new MultiSelectComboBox("Pilih Outlet");
        eOutlet.setItems(allOutlets.stream()
                .map(o -> new ComboItem(o.getOutletId(), o.getOutletName())).toList());
        List<Integer> oldOutletIds = new ArrayList<>(cur.getOutletIds());
        eOutlet.setSelectedIds(oldOutletIds);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setPreferredSize(new Dimension(640, 380));
        addPair(grid, 0, "Nomor Item", eNum, "Deskripsi Item", eDesc);
        addPair(grid, 1, "Kelas Item", eClass, "UOM Dasar", eBaseUom);
        addPair(grid, 2, "UOM Pembelian", ePurchUom, "Qty UOM", eQtyUom);
        addPair(grid, 3, "Biaya Standar", eStd, "Biaya Saat Ini", eCurr);
        addPair(grid, 4, "Daftar Harga", ePrice, "Kategori Item", eCat);
        addPair(grid, 5, "Outlet", eOutlet, null, null);

        int res = JOptionPane.showConfirmDialog(this, grid, "Edit Master Item", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            ComboItem ic = (ComboItem) eClass.getSelectedItem();
            ComboItem bu = (ComboItem) eBaseUom.getSelectedItem();
            ComboItem pu = (ComboItem) ePurchUom.getSelectedItem();
            ComboItem cat = (ComboItem) eCat.getSelectedItem();
            List<Integer> selectedOutlets = eOutlet.getSelectedIds();
            if (eNum.getText().trim().isEmpty() || eDesc.getText().trim().isEmpty()
                    || ic == null || ic.getValue() <= 0 || bu == null || bu.getValue() <= 0
                    || pu == null || pu.getValue() <= 0 || cat == null || cat.getValue() <= 0
                    || selectedOutlets.isEmpty()) {
                Theme.showError(this, "Lengkapi semua field yang wajib diisi (minimal pilih 1 outlet).");
                return;
            }
            int qtyUom;
            BigDecimal stdCost;
            BigDecimal currCost;
            BigDecimal priceList;
            try {
                qtyUom = Math.max(1, Fmt.wajibBulat(eQtyUom.getText(), "Qty UOM"));
                stdCost = Fmt.wajibHarga(eStd.getText(), "Biaya Standar");
                currCost = Fmt.wajibHarga(eCurr.getText(), "Biaya Saat Ini");
                priceList = Fmt.wajibHarga(ePrice.getText(), "Daftar Harga");
            } catch (IllegalArgumentException ex) {
                Theme.showError(this, ex.getMessage());
                loadTable();
                return;
            }

            List<Integer> removedOutletIds = new ArrayList<>();
            List<String> removedOutletNames = new ArrayList<>();
            for (Integer oldId : oldOutletIds) {
                if (!selectedOutlets.contains(oldId)) {
                    removedOutletIds.add(oldId);
                    removedOutletNames.add(outletNameMap.getOrDefault(oldId, "Outlet #" + oldId));
                }
            }
            if (!removedOutletIds.isEmpty()) {
                List<String> impact = dao.findConnectedFeaturesForOutlets(
                        cur.getItemId(), cur.getItemNumber(), removedOutletIds);
                StringBuilder msg = new StringBuilder();
                msg.append("Peringatan: Anda melepaskan (uncheck) outlet berikut dari item ")
                   .append(cur.getItemNumber()).append(":\n- ")
                   .append(String.join(", ", removedOutletNames))
                   .append("\n\nDampak pada fitur yang terhubung:\n");
                for (String line : impact) {
                    msg.append("• ").append(line).append("\n");
                }
                msg.append("\nData Stock on Hand (SOH) untuk outlet yang di-uncheck akan otomatis dihapus.\nLanjutkan menyimpan perubahan?");
                int confirm = JOptionPane.showConfirmDialog(
                        this, msg.toString(), "Peringatan Perubahan Outlet",
                        JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            cur.setQtyPurchUom(qtyUom);
            cur.setStandartCost(stdCost);
            cur.setCurrentCost(currCost);
            cur.setPriceList(priceList);
            cur.setItemNumber(eNum.getText().trim());
            cur.setItemDesc(eDesc.getText().trim());
            cur.setItemClassId(ic.getValue());
            cur.setBaseUomId(bu.getValue());
            cur.setPurchUomId(pu.getValue());
            cur.setItemCategoryId(cat.getValue());
            cur.setOutletIds(selectedOutlets);
            try {
                dao.update(cur);
                loadTable();
                Theme.showSuccess(this, "Master Item berhasil diperbarui.");
            } catch (RuntimeException ex) {
                Theme.showError(this, ex.getMessage());
            }
        }
    }

    private JComboBox<ComboItem> cloneCombo(JComboBox<ComboItem> source, int selectedId) {
        JComboBox<ComboItem> copy = Theme.comboBox();
        for (int i = 0; i < source.getItemCount(); i++) {
            ComboItem item = source.getItemAt(i);
            copy.addItem(item);
            if (item.getValue() == selectedId) {
                copy.setSelectedIndex(i);
            }
        }
        return copy;
    }

    private void handleDelete(int row) {
        if (row < 0 || row >= currentRows.size()) return;
        MasterItem cur = currentRows.get(row);
        List<String> connected = dao.findConnectedFeatures(cur.getItemId(), cur.getItemNumber());
        StringBuilder msg = new StringBuilder();
        msg.append("Anda akan menghapus Master Item:\n")
           .append(cur.getItemNumber()).append(" - ").append(cur.getItemDesc())
           .append("\n\nPeringatan! Item Number ini terhubung dengan fitur-fitur berikut:\n");
        for (String line : connected) {
            msg.append("• ").append(line).append("\n");
        }
        msg.append("\nApakah Anda yakin ingin tetap menghapus Master Item ini?");
        int confirm = JOptionPane.showConfirmDialog(
                this, msg.toString(), "Peringatan Hapus Master Item",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                dao.delete(cur.getItemId());
                loadTable();
                Theme.showSuccess(this, "Master Item berhasil dihapus.");
            } catch (RuntimeException ex) {
                Theme.showError(this, ex.getMessage());
            }
        }
    }

    private void exportData(String ext, String filterDesc, boolean isExcel) {
        String label = isExcel ? "Excel" : "PDF";
        try {
            JFileChooser fc = new JFileChooser();
            String defName = "Master_Item_Report_"
                    + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
                    + "." + ext;
            fc.setSelectedFile(new File(defName));
            fc.setFileFilter(new FileNameExtensionFilter(isExcel ? "File Excel (*.xlsx)" : "Dokumen PDF (*.pdf)", ext));
            if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
            File out = fc.getSelectedFile();
            if (!out.getName().toLowerCase().endsWith("." + ext)) {
                out = new File(out.getAbsolutePath() + "." + ext);
            }
            List<MasterItem> rows = dao.findAllForExport(currentSearch);
            if (isExcel) {
                ExcelExportUtil.exportMasterItems(rows, currentSearch, out);
            } else {
                PdfExportUtil.exportMasterItems(rows, currentSearch, out);
            }
            Theme.showSuccess(this, label + " berhasil diekspor ke:\n" + out.getAbsolutePath());
        } catch (Exception ex) {
            Theme.showError(this, "Gagal ekspor " + label + ": " + ex.getMessage());
        }
    }
}
