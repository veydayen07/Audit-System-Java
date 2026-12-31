package view;

import dao.DashboardDAO;
import java.awt.*;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import util.DatePickerField;
import util.Fmt;
import util.PaginationBar;
import util.PdfExportUtil;
import util.Refreshable;
import util.Theme;

/**
 * Modul Dashboard (meniru page/dashboard.php).
 */
public class DashboardPanel extends JPanel implements Refreshable {

    private final DashboardDAO dao = new DashboardDAO();

    private final JLabel valSales = new JLabel("Rp 0");
    private final JLabel subSales = new JLabel("0 transaksi penjualan");
    private final JLabel valRecv = new JLabel("Rp 0");
    private final JLabel subRecv = new JLabel("0 data penerimaan");
    private final JLabel valAudit = new JLabel("0");
    private final JLabel subAudit = new JLabel("Kunjungan audit tercatat");
    private final JLabel valSoh = new JLabel("0");
    private final JLabel subSoh = new JLabel("Total stok item aktif");

    private final JComboBox<ReportTypeOption> cbType = Theme.comboBox();
    private final DatePickerField dpStartDate = new DatePickerField(null, true);
    private final DatePickerField dpEndDate = new DatePickerField(null, true);
    private final JComboBox<Integer> cbPerPage = new JComboBox<>(new Integer[]{25, 50, 100, 200});

    private final JLabel lblTableTitle = new JLabel("Detail Laporan Sales");
    private final JLabel lblRecordCount = new JLabel("0 data");
    private final DefaultTableModel tableModel = new DefaultTableModel() {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private final PaginationBar paginationBar;

    private int currentPage = 1;
    private int perPage = 50;

    private static class ReportTypeOption {
        final String key;
        final String label;
        ReportTypeOption(String key, String label) { this.key = key; this.label = label; }
        @Override public String toString() { return label; }
    }

    public DashboardPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG_SURFACE);

        JPanel content = Theme.scrollableContentPanel();

        // Top Header + Print / Export Button
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel titleBlock = new JPanel();
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.setOpaque(false);
        titleBlock.add(Theme.pageTitle("Laporan & Analitik Sistem"));
        titleBlock.add(Box.createVerticalStrut(4));
        titleBlock.add(Theme.pageSubtitle("Ringkasan menyeluruh data sales, receiving, hasil audit, dan tingkat stok."));
        JButton btnExport = Theme.primaryButton("Cetak / Export Laporan");
        topRow.add(titleBlock, BorderLayout.WEST);
        topRow.add(btnExport, BorderLayout.EAST);
        topRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        content.add(topRow);
        content.add(Box.createVerticalStrut(18));

        // 4 Bento KPI Cards
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        kpiGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));
        kpiGrid.add(buildKpiCard("Total Nilai Sales", valSales, subSales, Theme.PRIMARY));
        kpiGrid.add(buildKpiCard("Total Nilai Receiving", valRecv, subRecv, new Color(0x04, 0x78, 0x57)));
        kpiGrid.add(buildKpiCard("Data Audit", valAudit, subAudit, new Color(0x1D, 0x4E, 0xD8)));
        kpiGrid.add(buildKpiCard("Qty Stock on Hand", valSoh, subSoh, new Color(0xB4, 0x53, 0x09)));
        content.add(kpiGrid);
        content.add(Box.createVerticalStrut(18));

        // Filter Card
        JPanel filterCard = Theme.cardPanel();
        filterCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        filterCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));

        cbType.addItem(new ReportTypeOption("sales", "Laporan Sales"));
        cbType.addItem(new ReportTypeOption("receiving", "Laporan Receiving"));
        cbType.addItem(new ReportTypeOption("audit", "Laporan Audit"));
        cbType.addItem(new ReportTypeOption("soh", "Laporan Stock on Hand"));
        cbType.setPreferredSize(new Dimension(160, 36));
        dpStartDate.setPreferredSize(new Dimension(150, 36));
        dpEndDate.setPreferredSize(new Dimension(150, 36));
        cbPerPage.setSelectedItem(50);
        cbPerPage.setPreferredSize(new Dimension(80, 36));

        JPanel filterBody = new JPanel(new GridBagLayout());
        filterBody.setBackground(Color.WHITE);
        filterBody.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0; g.weightx = 0.26; g.insets = new Insets(0, 4, 4, 8);
        filterBody.add(Theme.fieldLabel("Modul Laporan"), g);
        g.gridx = 1; g.weightx = 0.22;
        filterBody.add(Theme.fieldLabel("Tanggal Mulai"), g);
        g.gridx = 2; g.weightx = 0.22;
        filterBody.add(Theme.fieldLabel("Tanggal Akhir"), g);
        g.gridx = 3; g.weightx = 0.12;
        filterBody.add(Theme.fieldLabel("Per Halaman"), g);
        g.gridx = 4; g.weightx = 0.18;
        filterBody.add(new JLabel(""), g);

        g.gridy = 1; g.insets = new Insets(0, 4, 0, 8);
        g.gridx = 0; filterBody.add(cbType, g);
        g.gridx = 1; filterBody.add(dpStartDate, g);
        g.gridx = 2; filterBody.add(dpEndDate, g);
        g.gridx = 3; filterBody.add(cbPerPage, g);
        JButton btnGen = Theme.primaryButton("Tampilkan Laporan");
        g.gridx = 4; g.insets = new Insets(0, 4, 0, 4);
        filterBody.add(btnGen, g);

        filterCard.add(filterBody, BorderLayout.CENTER);
        content.add(filterCard);
        content.add(Box.createVerticalStrut(18));

        // Report Table Card
        JPanel tableCard = Theme.cardPanel();
        tableCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel leftTitle = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftTitle.setOpaque(false);
        lblTableTitle.setFont(Theme.font(Font.BOLD, 15));
        lblTableTitle.setForeground(Theme.PRIMARY);
        lblRecordCount.setFont(Theme.font(Font.BOLD, 11));
        lblRecordCount.setForeground(Theme.PRIMARY);
        lblRecordCount.setOpaque(true);
        lblRecordCount.setBackground(Theme.PRIMARY_SOFT);
        lblRecordCount.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        leftTitle.add(lblTableTitle);
        leftTitle.add(lblRecordCount);

        JPanel tblHeader = new JPanel(new BorderLayout());
        tblHeader.setBackground(Theme.BG_CARD_HEADER);
        tblHeader.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_CARD),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)));
        tblHeader.add(leftTitle, BorderLayout.WEST);
        tableCard.add(tblHeader, BorderLayout.NORTH);

        JScrollPane sp = Theme.wrapTable(table);
        sp.setPreferredSize(new Dimension(800, 300));
        paginationBar = new PaginationBar(p -> {
            currentPage = p;
            loadReportTable();
        });
        tableCard.add(sp, BorderLayout.CENTER);
        tableCard.add(paginationBar, BorderLayout.SOUTH);
        content.add(tableCard);

        add(Theme.outerScrollPane(content), BorderLayout.CENTER);

        btnGen.addActionListener(e -> { currentPage = 1; loadReportTable(); });
        cbType.addActionListener(e -> { currentPage = 1; loadReportTable(); });
        cbPerPage.addActionListener(e -> {
            Integer sel = (Integer) cbPerPage.getSelectedItem();
            if (sel != null && sel != perPage) { perPage = sel; currentPage = 1; loadReportTable(); }
        });
        btnExport.addActionListener(e -> exportPdf());

        refreshData();
    }

    private JPanel buildKpiCard(String title, JLabel valLabel, JLabel subLabel, Color accent) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_CARD, 1),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));

        JLabel t = new JLabel(title);
        t.setFont(Theme.font(Font.BOLD, 12));
        t.setForeground(Theme.TEXT_MUTED);
        valLabel.setFont(Theme.font(Font.BOLD, 20));
        valLabel.setForeground(accent);
        subLabel.setFont(Theme.font(Font.PLAIN, 11));
        subLabel.setForeground(Theme.TEXT_MUTED);

        card.add(t);
        card.add(Box.createVerticalStrut(6));
        card.add(valLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(subLabel);
        return card;
    }

    @Override
    public void refreshData() {
        try {
            DashboardDAO.Summary s = dao.loadSummary();
            valSales.setText(Fmt.rupiah(s.salesValue));
            subSales.setText(Fmt.intNum(s.salesCount) + " transaksi penjualan");
            valRecv.setText(Fmt.rupiah(s.receivingValue));
            subRecv.setText(Fmt.intNum(s.receivingCount) + " data penerimaan");
            valAudit.setText(Fmt.intNum(s.auditCount));
            subAudit.setText("Kunjungan audit tercatat");
            valSoh.setText(Fmt.intNum(s.sohQty.longValue()));
            subSoh.setText("Total stok item aktif");
            loadReportTable();
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private String[] columnsFor(String type) {
        switch (type) {
            case "sales":
                return new String[]{"No Invoice", "Nomor Item", "Deskripsi Item", "Qty", "Harga Satuan", "Total Harga", "Tanggal"};
            case "receiving":
                return new String[]{"No. Receipt", "Tanggal", "No. PO", "Nomor Item", "Deskripsi", "Qty Invoiced", "Total Biaya", "Vendor"};
            case "audit":
                return new String[]{"Outlet", "Nomor Item", "Deskripsi Item", "Periode", "Saldo Akhir", "Receiving", "Sales", "Pemakaian", "Waste", "SOH", "Audit", "Selisih"};
            default:
                return new String[]{"ID SOH", "Nomor Item", "Deskripsi Item", "Outlet", "Qty Stok"};
        }
    }

    private int[] columnWidthsFor(String type) {
        switch (type) {
            case "sales":
                return new int[]{150, 120, 260, 100, 130, 140, 110};
            case "receiving":
                return new int[]{150, 105, 140, 120, 230, 110, 140, 180};
            case "audit":
                return new int[]{140, 100, 180, 80, 95, 95, 95, 95, 85, 95, 95, 95};
            default:
                return new int[]{100, 150, 300, 240, 140};
        }
    }

    private void loadReportTable() {
        ReportTypeOption opt = (ReportTypeOption) cbType.getSelectedItem();
        if (opt == null) return;
        String type = opt.key;
        String start = dpStartDate.getDateString();
        String end = dpEndDate.getDateString();

        lblTableTitle.setText("Detail " + opt.label);
        String[] cols = columnsFor(type);
        tableModel.setColumnIdentifiers(cols);
        Theme.applyColumnWidths(table, columnWidthsFor(type));

        if (!start.isEmpty() && !end.isEmpty() && start.compareTo(end) > 0) {
            Theme.showError(this, "Tanggal Mulai tidak boleh lebih besar dari Tanggal Akhir.");
            return;
        }
        try {
            int total = dao.countReport(type, start, end);
            int totalPages = Math.max(1, (int) Math.ceil((double) total / perPage));
            if (currentPage > totalPages) currentPage = totalPages;
            int offset = Math.max(0, (currentPage - 1) * perPage);

            List<String[]> rows = dao.findReportRows(type, start, end, perPage, offset);
            tableModel.setRowCount(0);
            for (String[] r : rows) {
                tableModel.addRow(r);
            }
            lblRecordCount.setText(total + " data");
            paginationBar.update(currentPage, perPage, total, !start.isEmpty() || !end.isEmpty());
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void exportPdf() {
        ReportTypeOption opt = (ReportTypeOption) cbType.getSelectedItem();
        if (opt == null) return;
        try {
            JFileChooser fc = new JFileChooser();
            String defName = "Dashboard_" + opt.key + "_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".pdf";
            fc.setSelectedFile(new File(defName));
            fc.setFileFilter(new FileNameExtensionFilter("Dokumen PDF (*.pdf)", "pdf"));
            if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
            File out = fc.getSelectedFile();
            if (!out.getName().toLowerCase().endsWith(".pdf")) {
                out = new File(out.getAbsolutePath() + ".pdf");
            }

            List<String[]> rows = dao.findReportRows(opt.key, dpStartDate.getDateString(), dpEndDate.getDateString(), Integer.MAX_VALUE, 0);
            String[] kpiTitles = {"TOTAL NILAI SALES", "TOTAL NILAI RECEIVING", "DATA AUDIT", "QTY STOCK ON HAND"};
            String[] kpiValues = {valSales.getText(), valRecv.getText(), valAudit.getText(), valSoh.getText()};
            PdfExportUtil.exportDashboardReport(opt.label, columnsFor(opt.key), rows, kpiTitles, kpiValues, out);
            Theme.showSuccess(this, "Laporan PDF berhasil disimpan:\n" + out.getAbsolutePath());
        } catch (Exception ex) {
            Theme.showError(this, "Gagal ekspor PDF: " + ex.getMessage());
        }
    }
}
