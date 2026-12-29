package view;

import dao.OutletDAO;
import dao.ReportDAO;
import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Outlet;
import org.knowm.xchart.*;
import org.knowm.xchart.style.Styler;
import util.*;

/**
 * Halaman khusus Reports: 6 jenis laporan JasperReports (JasperViewer) + visualisasi grafik XChart.
 */
public class ReportsPanel extends JPanel implements Refreshable {

    private final ReportDAO dao = new ReportDAO();
    private final OutletDAO outletDao = new OutletDAO();

    private final JComboBox<ReportTypeOption> cbType = Theme.comboBox();
    private final JComboBox<ComboItem> cbOutlet = Theme.comboBox();
    private final DatePickerField dpStartDate = new DatePickerField(null, true);
    private final DatePickerField dpEndDate = new DatePickerField(null, true);

    private final JPanel chartsContainer = new JPanel(new GridLayout(1, 2, 14, 0));
    private final JLabel lblTableTitle = new JLabel("Report Preview");
    private final JLabel lblRecordCount = new JLabel("0 records");
    private final DefaultTableModel tableModel = new DefaultTableModel() {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(tableModel);

    private ReportDAO.ReportResult lastResult;

    private static class ReportTypeOption {
        final String key;
        final String label;
        final String jrxml;
        final String reportTitle;

        ReportTypeOption(String key, String label, String jrxml, String reportTitle) {
            this.key = key;
            this.label = label;
            this.jrxml = jrxml;
            this.reportTitle = reportTitle;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public ReportsPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG_SURFACE);

        JPanel content = Theme.scrollableContentPanel();

        // Title
        JPanel titleBlock = new JPanel();
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.setOpaque(false);
        titleBlock.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleBlock.add(Theme.pageTitle("Reports & Charts"));
        titleBlock.add(Box.createVerticalStrut(4));
        titleBlock.add(Theme.pageSubtitle("Cetak dan pratinjau 5 laporan utama dengan JasperViewer serta analisis grafik interaktif XChart."));
        content.add(titleBlock);
        content.add(Box.createVerticalStrut(16));

        // Filter Card
        JPanel filterCard = Theme.cardPanel();
        filterCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        filterCard.add(Theme.cardHeader("Filter & Cetak/Print", null), BorderLayout.NORTH);

        cbType.addItem(new ReportTypeOption("audit", "1. Report Hasil Audit", "report_audit.jrxml", "Report Hasil Audit"));
        cbType.addItem(new ReportTypeOption("recipe", "2. Report Recipe & Bahan Baku", "report_recipe.jrxml", "Report Recipe & Bahan Baku"));
        cbType.addItem(new ReportTypeOption("receiving", "3. Report Receiving", "report_receiving.jrxml", "Report Receiving"));
        cbType.addItem(new ReportTypeOption("soh", "4. Report Stock on Hand", "report_soh.jrxml", "Report Stock on Hand"));
        cbType.addItem(new ReportTypeOption("sales", "5. Report Sales", "report_sales.jrxml", "Report Sales"));

        JPanel filterGrid = new JPanel(new GridBagLayout());
        filterGrid.setBackground(Color.WHITE);
        filterGrid.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblStartDate = Theme.fieldLabel("Start Date");
        JLabel lblEndDate = Theme.fieldLabel("End Date");

        g.gridx = 0; g.gridy = 0; g.weightx = 0.28; g.insets = new Insets(0, 4, 4, 8);
        filterGrid.add(Theme.fieldLabel("Jenis Report"), g);
        g.gridx = 1; g.weightx = 0.24;
        filterGrid.add(Theme.fieldLabel("Outlet"), g);
        g.gridx = 2; g.weightx = 0.24;
        filterGrid.add(lblStartDate, g);
        g.gridx = 3; g.weightx = 0.24; g.insets = new Insets(0, 4, 4, 4);
        filterGrid.add(lblEndDate, g);

        g.gridy = 1; g.insets = new Insets(0, 4, 10, 8);
        g.gridx = 0; filterGrid.add(cbType, g);
        g.gridx = 1; filterGrid.add(cbOutlet, g);
        g.gridx = 2; filterGrid.add(dpStartDate, g);
        g.gridx = 3; g.insets = new Insets(0, 4, 10, 4); filterGrid.add(dpEndDate, g);

        JButton btnApply = Theme.outlineButton("Tampilkan Data");
        btnApply.setPreferredSize(new Dimension(135, 36));
        JButton btnJasper = Theme.primaryButton("Cetak/Print");
        btnJasper.setPreferredSize(new Dimension(Math.max(150, btnJasper.getPreferredSize().width + 12), 36));
        btnJasper.setMinimumSize(btnJasper.getPreferredSize());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setOpaque(false);
        btnRow.add(btnApply);
        btnRow.add(btnJasper);

        g.gridx = 0; g.gridy = 2; g.gridwidth = 4; g.weightx = 1.0;
        g.fill = GridBagConstraints.NONE; g.anchor = GridBagConstraints.EAST;
        g.insets = new Insets(2, 4, 0, 4);
        filterGrid.add(btnRow, g);

        filterCard.add(filterGrid, BorderLayout.CENTER);
        content.add(filterCard);
        content.add(Box.createVerticalStrut(16));

        // Charts Card
        JPanel chartsCard = Theme.cardPanel();
        chartsCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        chartsCard.add(Theme.cardHeader("Visualisasi Grafik (XChart)", null), BorderLayout.NORTH);

        chartsContainer.setBackground(Color.WHITE);
        chartsContainer.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        chartsContainer.setPreferredSize(new Dimension(800, 290));
        chartsCard.add(chartsContainer, BorderLayout.CENTER);
        content.add(chartsCard);
        content.add(Box.createVerticalStrut(16));

        // Preview Table Card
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
        sp.setPreferredSize(new Dimension(800, 270));
        tableCard.add(sp, BorderLayout.CENTER);
        content.add(tableCard);

        add(Theme.outerScrollPane(content), BorderLayout.CENTER);

        // Events
        Runnable updateDateFilterVisibility = () -> {
            ReportTypeOption opt = (ReportTypeOption) cbType.getSelectedItem();
            boolean showDates = opt == null || !"recipe".equals(opt.key);
            lblStartDate.setVisible(showDates);
            dpStartDate.setVisible(showDates);
            lblEndDate.setVisible(showDates);
            dpEndDate.setVisible(showDates);
            filterGrid.revalidate();
            filterGrid.repaint();
        };
        cbType.addActionListener(e -> {
            updateDateFilterVisibility.run();
            loadReport();
        });
        cbOutlet.addActionListener(e -> loadReport());
        btnApply.addActionListener(e -> loadReport());
        btnJasper.addActionListener(e -> openJasperViewer());

        updateDateFilterVisibility.run();
        refreshData();
    }

    @Override
    public void refreshData() {
        loadOutlets();
        loadReport();
    }

    private void loadOutlets() {
        try {
            ComboItem prev = (ComboItem) cbOutlet.getSelectedItem();
            int prevId = prev != null ? prev.getValue() : -1;

            cbOutlet.removeAllItems();
            cbOutlet.addItem(new ComboItem(-1, "Semua Outlet"));
            for (Outlet o : outletDao.findAllOrderByName()) {
                ComboItem ci = new ComboItem(o.getOutletId(), o.getOutletName());
                cbOutlet.addItem(ci);
                if (o.getOutletId() == prevId) {
                    cbOutlet.setSelectedItem(ci);
                }
            }
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void loadReport() {
        ReportTypeOption opt = (ReportTypeOption) cbType.getSelectedItem();
        if (opt == null) return;
        ComboItem out = (ComboItem) cbOutlet.getSelectedItem();
        int outletId = out != null ? out.getValue() : -1;
        boolean useDates = !"recipe".equals(opt.key);
        String start = useDates ? dpStartDate.getDateString() : "";
        String end = useDates ? dpEndDate.getDateString() : "";

        if (useDates && !start.isEmpty() && !end.isEmpty() && start.compareTo(end) > 0) {
            lastResult = null;
            Theme.showError(this, "Start Date tidak boleh lebih besar dari End Date.");
            return;
        }
        try {
            lastResult = dao.loadReport(opt.key, outletId, start, end);
            lblTableTitle.setText(opt.reportTitle);
            lblRecordCount.setText(lastResult.rows.size() + " records");

            tableModel.setColumnIdentifiers(lastResult.columns);
            tableModel.setRowCount(0);
            for (Map<String, ?> r : lastResult.rows) {
                Object[] rowArr = new Object[lastResult.fieldKeys.length];
                for (int i = 0; i < lastResult.fieldKeys.length; i++) {
                    rowArr[i] = r.get(lastResult.fieldKeys[i]);
                }
                tableModel.addRow(rowArr);
            }
            Theme.applyColumnWidths(table, lastResult.colWidths);
            renderCharts(lastResult.chart);
        } catch (RuntimeException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void renderCharts(ReportDAO.ChartSeriesData data) {
        chartsContainer.removeAll();

        // 1. Bar Chart (CategoryChart)
        CategoryChart barChart = new CategoryChartBuilder()
                .width(460)
                .height(270)
                .title(data.barTitle)
                .xAxisTitle(data.barXTitle)
                .yAxisTitle(data.barYTitle)
                .build();

        barChart.getStyler().setChartBackgroundColor(Color.WHITE);
        barChart.getStyler().setPlotBackgroundColor(new Color(0xF8, 0xFA, 0xFC));
        barChart.getStyler().setPlotBorderVisible(false);
        barChart.getStyler().setLegendPosition(Styler.LegendPosition.InsideNE);
        barChart.getStyler().setXAxisLabelRotation(20);
        barChart.getStyler().setChartTitleFont(Theme.font(Font.BOLD, 12));
        barChart.getStyler().setAxisTickLabelsFont(Theme.font(Font.PLAIN, 10));
        barChart.getStyler().setSeriesColors(new Color[]{Theme.PRIMARY, Theme.SUCCESS, new Color(0xD9, 0x77, 0x06)});

        if (data.barCategories.isEmpty()) {
            barChart.addSeries(data.barSeries1Name, Collections.singletonList("Tidak ada data"), Collections.singletonList(0.0));
        } else {
            barChart.addSeries(data.barSeries1Name, data.barCategories, data.barValues1);
            if (data.barSeries2Name != null && !data.barValues2.isEmpty()) {
                barChart.addSeries(data.barSeries2Name, data.barCategories, data.barValues2);
            }
        }
        chartsContainer.add(new XChartPanel<>(barChart));

        // 2. Pie Chart
        PieChart pieChart = new PieChartBuilder()
                .width(460)
                .height(270)
                .title(data.pieTitle)
                .build();

        pieChart.getStyler().setChartBackgroundColor(Color.WHITE);
        pieChart.getStyler().setPlotBackgroundColor(Color.WHITE);
        pieChart.getStyler().setPlotBorderVisible(false);
        pieChart.getStyler().setChartTitleFont(Theme.font(Font.BOLD, 12));
        pieChart.getStyler().setLegendFont(Theme.font(Font.PLAIN, 10));
        pieChart.getStyler().setSeriesColors(new Color[]{
            Theme.PRIMARY,
            Theme.SUCCESS,
            new Color(0xD9, 0x77, 0x06),
            Theme.DANGER,
            new Color(0x7C, 0x3A, 0xED),
            new Color(0x02, 0x84, 0xC7),
            new Color(0x0D, 0x94, 0x88),
            new Color(0x64, 0x74, 0x8B)
        });

        if (data.pieSlices.isEmpty()) {
            pieChart.addSeries("Tidak ada data", 1);
        } else {
            for (Map.Entry<String, Number> e : data.pieSlices.entrySet()) {
                pieChart.addSeries(e.getKey(), e.getValue());
            }
        }
        chartsContainer.add(new XChartPanel<>(pieChart));

        chartsContainer.revalidate();
        chartsContainer.repaint();
    }

    private void openJasperViewer() {
        ReportTypeOption opt = (ReportTypeOption) cbType.getSelectedItem();
        if (opt == null) return;
        loadReport();
        if (lastResult == null) return;

        JTextField txtNamaPenyetak = Theme.textField("Masukkan nama penyetak");
        JTextField txtJabatan = Theme.textField("Masukkan jabatan");
        String defaultRole = SessionManager.get().getRoleName();
        if (defaultRole != null && !defaultRole.trim().isEmpty()) {
            txtJabatan.setText(defaultRole.trim());
        }

        JPanel promptPanel = new JPanel(new GridBagLayout());
        promptPanel.setPreferredSize(new Dimension(340, 120));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;
        g.gridx = 0;

        g.gridy = 0; g.insets = new Insets(2, 4, 4, 4);
        promptPanel.add(Theme.fieldLabel("Nama Penyetak"), g);
        g.gridy = 1; g.insets = new Insets(0, 4, 10, 4);
        promptPanel.add(txtNamaPenyetak, g);
        g.gridy = 2; g.insets = new Insets(2, 4, 4, 4);
        promptPanel.add(Theme.fieldLabel("Jabatan"), g);
        g.gridy = 3; g.insets = new Insets(0, 4, 2, 4);
        promptPanel.add(txtJabatan, g);

        int res = JOptionPane.showConfirmDialog(
                this, promptPanel, "Konfirmasi Cetak/Print Laporan",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) {
            return;
        }

        String printerName = txtNamaPenyetak.getText().trim();
        String printerRole = txtJabatan.getText().trim();
        if (printerName.isEmpty()) {
            Theme.showError(this, "Nama penyetak wajib diisi sebelum mencetak laporan.");
            return;
        }
        if (printerRole.isEmpty()) {
            Theme.showError(this, "Jabatan wajib diisi sebelum mencetak laporan.");
            return;
        }

        ComboItem out = (ComboItem) cbOutlet.getSelectedItem();
        String outletText = out != null ? out.getLabel() : "Semua Outlet";

        String subtitle;
        if ("recipe".equals(opt.key)) {
            subtitle = "Outlet: " + outletText;
        } else {
            String start = dpStartDate.getDateString();
            String end = dpEndDate.getDateString();
            String periodeText = (!start.isEmpty() || !end.isEmpty())
                    ? (start.isEmpty() ? "..." : start) + " s/d " + (end.isEmpty() ? "..." : end)
                    : "Semua";
            subtitle = "Periode: " + periodeText + " | Outlet: " + outletText;
        }
        JasperReportService.showReport(this, opt.jrxml, opt.reportTitle, subtitle,
                printerName, printerRole, lastResult.rows);
    }
}
