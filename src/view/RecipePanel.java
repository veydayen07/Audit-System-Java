package view;

import dao.MasterItemDAO;
import dao.RecipeDAO;
import dao.SalesDAO;
import dao.UomDAO;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.MasterItem;
import model.Recipe;
import model.Uom;
import util.*;

/**
 * Modul Recipe (meniru page/recipe.php).
 */
public class RecipePanel extends JPanel implements Refreshable {

    private final RecipeDAO dao = new RecipeDAO();
    private final SalesDAO salesDao = new SalesDAO();
    private final MasterItemDAO itemDao = new MasterItemDAO();
    private final UomDAO uomDao = new UomDAO();

    private final JComboBox<SalesMenuChoice> cbResepCode = Theme.comboBox();
    private final JTextField txtResepDesc = Theme.readOnlyField("Auto-fill berdasarkan Item Resep Code");
    private final JComboBox<ComboItem> cbMasterItem = Theme.comboBox();
    private final JTextField txtMasterItemDesc = Theme.readOnlyField("Item Description");
    private final JTextField txtInitialWeight = Theme.numericField("0.00");
    private final JTextField txtFinalWeight = Theme.numericField("0.00");
    private final JTextField txtWaste = Theme.readOnlyField("Auto-fill: (Initial - Final) / Initial x 100");
    private final JComboBox<ComboItem> cbUom = Theme.comboBox();

    private final JTextField txtSearch = Theme.textField("Search resep, item...");
    private final JComboBox<Integer> cbPerPage = new JComboBox<>(new Integer[]{25, 50, 100, 200});
    private final JLabel lblRecordCount = new JLabel("0 records");
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final PaginationBar paginationBar;

    private List<Recipe> currentRows = java.util.Collections.emptyList();
    private int currentPage = 1;
    private int perPage = 50;
    private String currentSearch = "";

    private static class SalesMenuChoice {
        final String itemNumber;
        final String itemDesc;
        SalesMenuChoice(String itemNumber, String itemDesc) {
            this.itemNumber = itemNumber;
            this.itemDesc = itemDesc == null ? "" : itemDesc;
        }
        @Override public String toString() { return itemNumber; }
    }

    public RecipePanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG_SURFACE);

        JPanel content = Theme.scrollableContentPanel();

        JPanel titleBlock = new JPanel();
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.setOpaque(false);
        titleBlock.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleBlock.add(Theme.pageTitle("Recipe"));
        titleBlock.add(Box.createVerticalStrut(4));
        titleBlock.add(Theme.pageSubtitle("Kelola data resep item, berat awal, berat akhir, dan persentase waste untuk analisis bahan baku."));
        content.add(titleBlock);
        content.add(Box.createVerticalStrut(18));

        // Registration Card
        JPanel regCard = Theme.cardPanel();
        regCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        regCard.add(Theme.cardHeader("+ New Recipe", null), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setBackground(Color.WHITE);
        grid.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel itemPair = new JPanel(new GridLayout(1, 2, 6, 0));
        itemPair.setOpaque(false);
        itemPair.add(cbMasterItem);
        itemPair.add(txtMasterItemDesc);

        addTriple(grid, 0, "Item Resep Code (Sales)", cbResepCode, "Item Description", txtResepDesc, "Item (Master Item)", itemPair);
        addTriple(grid, 1, "Initial Weight", txtInitialWeight, "Final Weight", txtFinalWeight, "Waste (%)", txtWaste);

        GridBagConstraints gUom = new GridBagConstraints();
        gUom.fill = GridBagConstraints.HORIZONTAL;
        gUom.weightx = 0.333;
        gUom.gridx = 0; gUom.gridy = 4; gUom.insets = new Insets(6, 6, 2, 10);
        grid.add(Theme.fieldLabel("UOM"), gUom);
        gUom.gridy = 5; gUom.insets = new Insets(0, 6, 6, 10);
        grid.add(cbUom, gUom);

        JButton btnAdd = Theme.primaryButton("+ Add Recipe");
        GridBagConstraints gBtn = new GridBagConstraints();
        gBtn.gridx = 1; gBtn.gridy = 5; gBtn.gridwidth = 2; gBtn.anchor = GridBagConstraints.EAST;
        gBtn.insets = new Insets(0, 10, 6, 6);
        grid.add(btnAdd, gBtn);

        regCard.add(grid, BorderLayout.CENTER);
        content.add(regCard);
        content.add(Box.createVerticalStrut(18));

        // Table Card
        JPanel tableCard = Theme.cardPanel();
        tableCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel leftTitle = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftTitle.setOpaque(false);
        JLabel tblTitle = new JLabel("Recipe Records");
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
                "Item Resep Code", "Resep Desc", "Item Number", "Item Description",
                "Initial Weight", "Final Weight", "Waste (%)", "UOM", "Qty Sold", "Ext Qty", "Actions"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 10; }
        };
        table = new JTable(tableModel);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        JScrollPane sp = Theme.wrapTable(table);
        sp.setPreferredSize(new Dimension(800, 290));
        Theme.applyColumnWidths(table, new int[]{120, 160, 110, 170, 105, 105, 90, 75, 85, 105, 136});
        table.getColumnModel().getColumn(6).setCellRenderer(new WasteBadgeRenderer());
        TableActionColumn.attach(table, 10, this::openEditModal, this::handleDelete);

        paginationBar = new PaginationBar(p -> { currentPage = p; loadTable(); });
        tableCard.add(sp, BorderLayout.CENTER);
        tableCard.add(paginationBar, BorderLayout.SOUTH);
        content.add(tableCard);

        add(Theme.outerScrollPane(content), BorderLayout.CENTER);

        // Events
        cbResepCode.addActionListener(e -> {
            SalesMenuChoice sel = (SalesMenuChoice) cbResepCode.getSelectedItem();
            txtResepDesc.setText(sel != null && !sel.itemNumber.startsWith("--") ? sel.itemDesc : "");
        });
        cbMasterItem.addActionListener(e -> {
            ComboItem sel = (ComboItem) cbMasterItem.getSelectedItem();
            txtMasterItemDesc.setText(sel != null && sel.getValue() > 0 ? sel.getExtra1() : "");
        });
        attachWasteCalc(txtInitialWeight, txtFinalWeight, txtWaste);

        btnAdd.addActionListener(e -> handleAdd());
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

    private void attachWasteCalc(JTextField initF, JTextField finalF, JTextField wasteF) {
        DocumentListener dl = new DocumentListener() {
            void update() {
                try {
                    double i = Double.parseDouble(initF.getText().trim());
                    double f = Double.parseDouble(finalF.getText().trim());
                    BigDecimal w = BigDecimal.valueOf((i - f) / i * 100).setScale(2, RoundingMode.HALF_UP);
                    wasteF.setText(Fmt.plainDec(w));
                } catch (NumberFormatException ex) {
                    wasteF.setText("");
                }
            }
            @Override public void insertUpdate(DocumentEvent e) { update(); }
            @Override public void removeUpdate(DocumentEvent e) { update(); }
            @Override public void changedUpdate(DocumentEvent e) { update(); }
        };
        initF.getDocument().addDocumentListener(dl);
        finalF.getDocument().addDocumentListener(dl);
    }

    @Override
    public void refreshData() {
        loadDropdowns();
        loadTable();
    }

    private void loadDropdowns() {
        try {
            cbResepCode.removeAllItems();
            cbResepCode.addItem(new SalesMenuChoice("-- Select Item Resep Code --", ""));
            for (String[] row : salesDao.findDistinctMenuItems()) {
                cbResepCode.addItem(new SalesMenuChoice(row[0], row[1]));
            }
            cbMasterItem.removeAllItems();
            cbMasterItem.addItem(new ComboItem(-1, "-- Item Number --"));
            for (MasterItem m : itemDao.findAllOrderByNumber()) {
                cbMasterItem.addItem(new ComboItem(m.getItemId(), m.getItemNumber(), m.getItemDesc()));
            }
            cbUom.removeAllItems();
            cbUom.addItem(new ComboItem(-1, "-- Select UOM --"));
            for (Uom u : uomDao.findAllOrderByName()) {
                cbUom.addItem(new ComboItem(u.getUomId(), u.getUomName()));
            }
            txtResepDesc.setText("");
            txtMasterItemDesc.setText("");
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
            for (Recipe r : currentRows) {
                tableModel.addRow(new Object[]{
                    r.getItemResepCode(), r.getResepDesc(), r.getItemNumber(), r.getItemDesc(),
                    Fmt.dec4(r.getInitialWeight()), Fmt.dec4(r.getFinalWeight()),
                    Fmt.dec2(r.getWaste()) + "%", r.getUomName(),
                    Fmt.intNum(r.getQtySold().longValue()), Fmt.dec4(r.getExtQty()), ""
                });
            }
            lblRecordCount.setText(total + " records");
            paginationBar.update(currentPage, perPage, total, !currentSearch.isEmpty());
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private boolean beratValid(String teksAwal, String teksAkhir) {
        try {
            BigDecimal awal = Fmt.wajibAngka(teksAwal, "Initial Weight");
            BigDecimal akhir = Fmt.wajibAngka(teksAkhir, "Final Weight");
            if (awal.signum() > 0 && akhir.compareTo(awal) <= 0) return true;
            Theme.showError(this, "Initial Weight harus lebih dari 0 dan tidak boleh lebih kecil dari Final Weight.");
        } catch (IllegalArgumentException ex) {
            Theme.showError(this, ex.getMessage());
        }
        return false;
    }

    private void handleAdd() {
        SalesMenuChoice rc = (SalesMenuChoice) cbResepCode.getSelectedItem();
        ComboItem mi = (ComboItem) cbMasterItem.getSelectedItem();
        ComboItem uom = (ComboItem) cbUom.getSelectedItem();
        if (rc == null || rc.itemNumber.startsWith("--") || mi == null || mi.getValue() <= 0
                || uom == null || uom.getValue() <= 0
                || txtInitialWeight.getText().trim().isEmpty() || txtFinalWeight.getText().trim().isEmpty()) {
            Theme.showError(this, "Lengkapi Item Resep Code, Master Item, Initial/Final Weight, dan UOM.");
            return;
        }
        if (!beratValid(txtInitialWeight.getText(), txtFinalWeight.getText())) return;
        Recipe r = new Recipe();
        r.setItemResepCode(rc.itemNumber);
        r.setResepDesc(txtResepDesc.getText().trim());
        r.setItemId(mi.getValue());
        r.setInitialWeight(Fmt.parseDecimal(txtInitialWeight.getText(), BigDecimal.ZERO));
        r.setFinalWeight(Fmt.parseDecimal(txtFinalWeight.getText(), BigDecimal.ZERO));
        r.setWaste(Fmt.parseDecimal(txtWaste.getText(), BigDecimal.ZERO));
        r.setUomId(uom.getValue());

        try {
            dao.insert(r);
            cbResepCode.setSelectedIndex(0);
            cbMasterItem.setSelectedIndex(0);
            cbUom.setSelectedIndex(0);
            txtInitialWeight.setText("");
            txtFinalWeight.setText("");
            txtWaste.setText("");
            currentPage = 1;
            loadTable();
            Theme.showSuccess(this, "Data recipe berhasil disimpan.");
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void openEditModal(int row) {
        if (row < 0 || row >= currentRows.size()) return;
        Recipe cur = currentRows.get(row);

        JComboBox<SalesMenuChoice> eResepCode = Theme.comboBox();
        for (int i = 0; i < cbResepCode.getItemCount(); i++) {
            SalesMenuChoice opt = cbResepCode.getItemAt(i);
            eResepCode.addItem(opt);
            if (opt.itemNumber.equals(cur.getItemResepCode())) eResepCode.setSelectedIndex(i);
        }
        JTextField eResepDesc = Theme.readOnlyField(""); eResepDesc.setText(cur.getResepDesc());
        eResepCode.addActionListener(ev -> {
            SalesMenuChoice s = (SalesMenuChoice) eResepCode.getSelectedItem();
            if (s != null && !s.itemNumber.startsWith("--")) eResepDesc.setText(s.itemDesc);
        });

        JComboBox<ComboItem> eItem = Theme.comboBox();
        for (int i = 0; i < cbMasterItem.getItemCount(); i++) {
            ComboItem ci = cbMasterItem.getItemAt(i);
            eItem.addItem(ci);
            if (ci.getValue() == cur.getItemId()) eItem.setSelectedIndex(i);
        }
        JTextField eItemDesc = Theme.readOnlyField(""); eItemDesc.setText(cur.getItemDesc());
        eItem.addActionListener(ev -> {
            ComboItem s = (ComboItem) eItem.getSelectedItem();
            if (s != null && s.getValue() > 0) eItemDesc.setText(s.getExtra1());
        });

        JTextField eInit = Theme.numericField("Initial Weight"); eInit.setText(Fmt.plainDec(cur.getInitialWeight()));
        JTextField eFinal = Theme.numericField("Final Weight"); eFinal.setText(Fmt.plainDec(cur.getFinalWeight()));
        JTextField eWaste = Theme.readOnlyField("Waste (%)"); eWaste.setText(Fmt.plainDec(cur.getWaste()));
        attachWasteCalc(eInit, eFinal, eWaste);

        JComboBox<ComboItem> eUom = Theme.comboBox();
        for (int i = 0; i < cbUom.getItemCount(); i++) {
            ComboItem ci = cbUom.getItemAt(i);
            eUom.addItem(ci);
            if (ci.getValue() == cur.getUomId()) eUom.setSelectedIndex(i);
        }

        JPanel itemPair = new JPanel(new GridLayout(1, 2, 6, 0));
        itemPair.add(eItem); itemPair.add(eItemDesc);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setPreferredSize(new Dimension(720, 230));
        addTriple(grid, 0, "Item Resep Code", eResepCode, "Item Description", eResepDesc, "Item (Master Item)", itemPair);
        addTriple(grid, 1, "Initial Weight", eInit, "Final Weight", eFinal, "Waste (%)", eWaste);
        GridBagConstraints gUom = new GridBagConstraints();
        gUom.fill = GridBagConstraints.HORIZONTAL; gUom.weightx = 0.333;
        gUom.gridx = 0; gUom.gridy = 4; gUom.insets = new Insets(6, 6, 2, 10);
        grid.add(Theme.fieldLabel("UOM"), gUom);
        gUom.gridy = 5; gUom.insets = new Insets(0, 6, 6, 10);
        grid.add(eUom, gUom);

        int res = JOptionPane.showConfirmDialog(this, grid, "Edit Recipe", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            SalesMenuChoice rc = (SalesMenuChoice) eResepCode.getSelectedItem();
            ComboItem mi = (ComboItem) eItem.getSelectedItem();
            ComboItem uom = (ComboItem) eUom.getSelectedItem();
            if (rc == null || rc.itemNumber.startsWith("--") || mi == null || mi.getValue() <= 0
                    || uom == null || uom.getValue() <= 0) {
                Theme.showError(this, "Lengkapi semua pilihan dropdown.");
                return;
            }
            if (!beratValid(eInit.getText(), eFinal.getText())) return;
            cur.setItemResepCode(rc.itemNumber);
            cur.setResepDesc(eResepDesc.getText().trim());
            cur.setItemId(mi.getValue());
            cur.setInitialWeight(Fmt.parseDecimal(eInit.getText(), BigDecimal.ZERO));
            cur.setFinalWeight(Fmt.parseDecimal(eFinal.getText(), BigDecimal.ZERO));
            cur.setWaste(Fmt.parseDecimal(eWaste.getText(), BigDecimal.ZERO));
            cur.setUomId(uom.getValue());
            try {
                dao.update(cur);
                loadTable();
                Theme.showSuccess(this, "Data recipe berhasil diperbarui.");
            } catch (RuntimeException ex) {
                Theme.showError(this, ex.getMessage());
            }
        }
    }

    private void handleDelete(int row) {
        if (row < 0 || row >= currentRows.size()) return;
        Recipe cur = currentRows.get(row);
        if (Theme.confirmDelete(this, "Recipe #" + cur.getResepId() + " - " + cur.getItemResepCode())) {
            try {
                dao.delete(cur.getResepId());
                loadTable();
                Theme.showSuccess(this, "Data recipe berhasil dihapus.");
            } catch (RuntimeException ex) {
                Theme.showError(this, ex.getMessage());
            }
        }
    }

    private void handleDeleteAll() {
        try {
            int total = dao.count("");
            if (total <= 0) {
                Theme.showError(this, "Tidak ada data recipe untuk dihapus.");
                return;
            }
            if (Theme.confirmDeleteAll(this, "recipe", total)) {
                int deleted = dao.deleteAll();
                txtSearch.setText("");
                currentSearch = "";
                currentPage = 1;
                loadTable();
                Theme.showSuccess(this, "Seluruh data recipe (" + Fmt.intNum(deleted) + " baris) berhasil dihapus.");
            }
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private static class WasteBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
            setHorizontalAlignment(CENTER);
            setText(Fmt.cleanTableText(v));
            if (!sel && v != null) {
                String txt = v.toString().replace("%", "").replace(",", "").trim();
                try {
                    double val = Double.parseDouble(txt);
                    if (val > 10.0) {
                        c.setBackground(new Color(0xFE, 0xE2, 0xE2));
                        c.setForeground(new Color(0xB9, 0x1C, 0x1C));
                    } else if (val > 5.0) {
                        c.setBackground(new Color(0xFE, 0xF9, 0xC3));
                        c.setForeground(new Color(0xA1, 0x62, 0x07));
                    } else {
                        c.setBackground(new Color(0xDC, 0xFC, 0xE7));
                        c.setForeground(new Color(0x15, 0x80, 0x3D));
                    }
                } catch (NumberFormatException ignored) {
                }
            }
            return c;
        }
    }
}
