package view;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import util.PaginationBar;
import util.Refreshable;
import util.TableActionColumn;
import util.Theme;

/**
 * Panel dasar yang dipakai bersama oleh ItemCategoryPanel, ItemClassPanel, OutletsPanel, dan UomPanel
 * agar layout, pencarian, paginasi, edit modal, dan konfirmasi hapus seragam dengan PHP Audit-System.
 */
public abstract class AbstractSimpleMasterPanel extends JPanel implements Refreshable {

    protected final JTextField txtNewName;
    protected final JTextField txtSearch;
    protected final JComboBox<Integer> cbPerPage = new JComboBox<>(new Integer[]{25, 50, 100, 200});
    protected final JLabel lblRecordCount = new JLabel("0 records");
    protected final DefaultTableModel tableModel;
    protected final JTable table;
    protected final PaginationBar paginationBar;
    private final boolean showCreatedDate;

    protected int currentPage = 1;
    protected int perPage = 50;
    protected String currentSearch = "";

    protected AbstractSimpleMasterPanel(
            String pageTitle,
            String pageSubtitle,
            String regCardTitle,
            String fieldLabel,
            String fieldPlaceholder,
            String addBtnLabel,
            String tableCardTitle,
            String searchPlaceholder,
            String idColHeader,
            String nameColHeader,
            String editModalTitle,
            String[][] infoCards,
            boolean showPdfExport) {
        this(pageTitle, pageSubtitle, regCardTitle, fieldLabel, fieldPlaceholder, addBtnLabel,
                tableCardTitle, searchPlaceholder, idColHeader, nameColHeader, editModalTitle,
                infoCards, showPdfExport, true);
    }

    protected AbstractSimpleMasterPanel(
            String pageTitle,
            String pageSubtitle,
            String regCardTitle,
            String fieldLabel,
            String fieldPlaceholder,
            String addBtnLabel,
            String tableCardTitle,
            String searchPlaceholder,
            String idColHeader,
            String nameColHeader,
            String editModalTitle,
            String[][] infoCards,
            boolean showPdfExport,
            boolean showCreatedDate) {

        this.showCreatedDate = showCreatedDate;
        setLayout(new BorderLayout());
        setBackground(Theme.BG_SURFACE);

        txtNewName = Theme.textField(fieldPlaceholder);
        txtSearch = Theme.textField(searchPlaceholder);
        txtSearch.setPreferredSize(new Dimension(175, 32));
        cbPerPage.setSelectedItem(50);
        cbPerPage.setPreferredSize(new Dimension(88, 32));

        JPanel content = Theme.scrollableContentPanel();

        // Title block
        JPanel titleBlock = new JPanel();
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.setOpaque(false);
        titleBlock.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleBlock.add(Theme.pageTitle(pageTitle));
        titleBlock.add(Box.createVerticalStrut(4));
        titleBlock.add(Theme.pageSubtitle(pageSubtitle));
        content.add(titleBlock);
        content.add(Box.createVerticalStrut(18));

        // Registration card
        JPanel regCard = Theme.cardPanel();
        regCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        regCard.add(Theme.cardHeader("+ " + regCardTitle, null), BorderLayout.NORTH);

        JPanel regBody = new JPanel(new GridBagLayout());
        regBody.setBackground(Color.WHITE);
        regBody.setBorder(BorderFactory.createEmptyBorder(16, 18, 14, 18));

        txtNewName.setPreferredSize(new Dimension(360, 36));
        JButton btnAdd = Theme.primaryButton("+ " + addBtnLabel);
        btnAdd.setPreferredSize(new Dimension(160, 36));

        GridBagConstraints rg = new GridBagConstraints();
        rg.gridx = 0; rg.gridy = 0; rg.gridwidth = 2;
        rg.anchor = GridBagConstraints.WEST;
        rg.insets = new Insets(0, 0, 4, 0);
        regBody.add(Theme.fieldLabel(fieldLabel), rg);

        rg.gridy = 1; rg.gridwidth = 1;
        rg.fill = GridBagConstraints.HORIZONTAL;
        rg.weightx = 0.45;
        rg.insets = new Insets(0, 0, 8, 12);
        regBody.add(txtNewName, rg);

        rg.gridx = 1; rg.fill = GridBagConstraints.NONE;
        rg.weightx = 0.0;
        rg.insets = new Insets(0, 0, 8, 0);
        regBody.add(btnAdd, rg);

        rg.gridx = 2; rg.weightx = 0.55;
        rg.fill = GridBagConstraints.HORIZONTAL;
        regBody.add(Box.createHorizontalGlue(), rg);

        JLabel helper = new JLabel("Helper Text: Use standardized industry naming conventions for audit clarity.");
        helper.setFont(Theme.font(Font.PLAIN, 11));
        helper.setForeground(Theme.TEXT_MUTED);
        rg.gridx = 0; rg.gridy = 2; rg.gridwidth = 3;
        rg.weightx = 1.0;
        rg.insets = new Insets(0, 0, 0, 0);
        regBody.add(helper, rg);

        regCard.add(regBody, BorderLayout.CENTER);
        regCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 165));
        content.add(regCard);
        content.add(Box.createVerticalStrut(18));

        // Table card
        JPanel tableCard = Theme.cardPanel();
        tableCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel leftTitle = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftTitle.setOpaque(false);
        JLabel tblTitle = new JLabel(tableCardTitle);
        tblTitle.setFont(Theme.font(Font.BOLD, 15));
        tblTitle.setForeground(Theme.PRIMARY);
        lblRecordCount.setFont(Theme.font(Font.BOLD, 11));
        lblRecordCount.setForeground(Theme.PRIMARY);
        lblRecordCount.setOpaque(true);
        lblRecordCount.setBackground(Theme.PRIMARY_SOFT);
        lblRecordCount.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        leftTitle.add(tblTitle);
        leftTitle.add(lblRecordCount);

        JPanel rightFilter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        rightFilter.setOpaque(false);
        JButton btnFilter = Theme.primaryButton("Filter");
        btnFilter.setPreferredSize(new Dimension(76, 32));
        JButton btnReset = Theme.outlineButton("Reset");
        btnReset.setPreferredSize(new Dimension(68, 32));
        rightFilter.add(txtSearch);
        rightFilter.add(cbPerPage);
        rightFilter.add(btnFilter);
        rightFilter.add(btnReset);
        if (showPdfExport) {
            JButton btnPdf = Theme.dangerButton("Export PDF");
            btnPdf.setPreferredSize(new Dimension(112, 32));
            btnPdf.addActionListener(e -> onExportPdf(currentSearch));
            rightFilter.add(btnPdf);
        }

        JPanel tblHeader = new JPanel(new BorderLayout(12, 0));
        tblHeader.setBackground(Theme.BG_CARD_HEADER);
        tblHeader.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_CARD),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)));
        tblHeader.add(leftTitle, BorderLayout.WEST);
        tblHeader.add(rightFilter, BorderLayout.EAST);
        tableCard.add(tblHeader, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(showCreatedDate
                ? new Object[]{idColHeader, nameColHeader, "Created Date", "Actions"}
                : new Object[]{idColHeader, nameColHeader, "Actions"}, 0) {
            @Override public boolean isCellEditable(int r, int c) {
                return c == (showCreatedDate ? 3 : 2);
            }
        };
        table = new JTable(tableModel);
        JScrollPane sp = Theme.wrapTable(table);
        sp.setPreferredSize(new Dimension(800, 290));
        Theme.applyColumnWidths(table, showCreatedDate
                ? new int[]{110, 440, 280, 150}
                : new int[]{110, 590, 150});
        TableActionColumn.attach(table, showCreatedDate ? 3 : 2,
                row -> openEditDialog(row, editModalTitle, nameColHeader),
                row -> handleDelete(row));

        paginationBar = new PaginationBar(p -> {
            currentPage = p;
            loadData();
        });

        tableCard.add(sp, BorderLayout.CENTER);
        tableCard.add(paginationBar, BorderLayout.SOUTH);
        content.add(tableCard);
        content.add(Box.createVerticalStrut(18));

        if (infoCards != null && infoCards.length > 0) {
            JPanel info = Theme.infoGrid(infoCards);
            info.setAlignmentX(Component.LEFT_ALIGNMENT);
            info.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
            content.add(info);
        }

        add(Theme.outerScrollPane(content), BorderLayout.CENTER);

        // Events
        btnAdd.addActionListener(e -> handleAdd());
        txtNewName.addActionListener(e -> handleAdd());
        btnFilter.addActionListener(e -> {
            currentSearch = txtSearch.getText().trim();
            currentPage = 1;
            loadData();
        });
        txtSearch.addActionListener(e -> {
            currentSearch = txtSearch.getText().trim();
            currentPage = 1;
            loadData();
        });
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            currentSearch = "";
            currentPage = 1;
            loadData();
        });
        cbPerPage.addActionListener(e -> {
            Integer sel = (Integer) cbPerPage.getSelectedItem();
            if (sel != null && sel != perPage) {
                perPage = sel;
                currentPage = 1;
                loadData();
            }
        });
    }

    @Override
    public void refreshData() {
        loadData();
    }

    protected void loadData() {
        try {
            int total = countRows(currentSearch);
            int totalPages = Math.max(1, (int) Math.ceil((double) total / perPage));
            if (currentPage > totalPages) currentPage = totalPages;
            int offset = Math.max(0, (currentPage - 1) * perPage);

            List<Object[]> rows = fetchPage(currentSearch, perPage, offset);
            tableModel.setRowCount(0);
            for (Object[] r : rows) {
                tableModel.addRow(showCreatedDate
                        ? new Object[]{r[0], r[1], r[2], ""}
                        : new Object[]{r[0], r[1], ""});
            }
            lblRecordCount.setText(total + " records");
            paginationBar.update(currentPage, perPage, total, !currentSearch.isEmpty());
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void handleAdd() {
        String name = txtNewName.getText().trim();
        if (name.isEmpty()) {
            Theme.showError(this, "Nama tidak boleh kosong.");
            return;
        }
        try {
            insertRow(name);
            txtNewName.setText("");
            currentPage = 1;
            loadData();
            Theme.showSuccess(this, "Data berhasil disimpan.");
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void openEditDialog(int row, String dialogTitle, String label) {
        int id = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        String oldName = tableModel.getValueAt(row, 1).toString();

        JTextField editField = Theme.textField(label);
        editField.setText(oldName);
        editField.setPreferredSize(new Dimension(320, 38));

        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.add(Theme.fieldLabel(label), BorderLayout.NORTH);
        panel.add(editField, BorderLayout.CENTER);

        int res = JOptionPane.showConfirmDialog(this, panel, dialogTitle, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            String newName = editField.getText().trim();
            if (newName.isEmpty()) {
                Theme.showError(this, "Nama tidak boleh kosong.");
                return;
            }
            try {
                updateRow(id, newName);
                loadData();
                Theme.showSuccess(this, "Data berhasil diperbarui.");
            } catch (RuntimeException ex) {
                Theme.showError(this, ex.getMessage());
            }
        }
    }

    private void handleDelete(int row) {
        int id = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        String name = tableModel.getValueAt(row, 1).toString();
        if (Theme.confirmDelete(this, name)) {
            try {
                deleteRow(id);
                loadData();
                Theme.showSuccess(this, "Data berhasil dihapus.");
            } catch (RuntimeException ex) {
                Theme.showError(this, ex.getMessage());
            }
        }
    }

    protected abstract int countRows(String search);
    protected abstract List<Object[]> fetchPage(String search, int limit, int offset);
    protected abstract void insertRow(String name);
    protected abstract void updateRow(int id, String name);
    protected abstract void deleteRow(int id);
    protected void onExportPdf(String search) {}
}
