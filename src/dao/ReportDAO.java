package dao;

import db.DBConnection;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
import util.Fmt;

/**
 * DAO khusus modul Reports (6 laporan + data grafik XChart).
 */
public class ReportDAO {

    public static class ChartSeriesData {
        public String barTitle = "";
        public String barXTitle = "";
        public String barYTitle = "";
        public String barSeries1Name = "Series 1";
        public String barSeries2Name = null;
        public final List<String> barCategories = new ArrayList<>();
        public final List<Number> barValues1 = new ArrayList<>();
        public final List<Number> barValues2 = new ArrayList<>();

        public String pieTitle = "";
        public final Map<String, Number> pieSlices = new LinkedHashMap<>();
    }

    public static class ReportResult {
        public final String[] columns;
        public final int[] colWidths;
        public final String[] fieldKeys;
        public final List<Map<String, ?>> rows;
        public final ChartSeriesData chart;

        public ReportResult(String[] columns, int[] colWidths, String[] fieldKeys,
                            List<Map<String, ?>> rows, ChartSeriesData chart) {
            this.columns = columns;
            this.colWidths = colWidths;
            this.fieldKeys = fieldKeys;
            this.rows = rows;
            this.chart = chart;
        }
    }

    public ReportResult loadReport(String type, int outletId, String startDate, String endDate) {
        switch (type) {
            case "audit":
                return loadAuditReport(outletId, startDate, endDate);
            case "recipe":
                return loadRecipeReport(outletId);
            case "receiving":
                return loadReceivingReport(outletId, startDate, endDate);
            case "soh":
                return loadSohReport(outletId, startDate, endDate);
            default:
                return loadSalesReport(outletId, startDate, endDate);
        }
    }

    private ReportResult loadAuditReport(int outletId, String startDate, String endDate) {
        StringBuilder sql = new StringBuilder(
                "SELECT o.outlet_name, av.item_number, mi.item_desc, DATE_FORMAT(av.periode_bulan, '%Y-%m') AS periode, "
                + "av.end_balance, av.receiving, av.sales, av.qty_pemakaian, av.qty_waste, av.soh_system, av.audit_qty "
                + "FROM audit_visit av "
                + "LEFT JOIN outlet o ON av.outlet_id = o.outlet_id "
                + "LEFT JOIN master_item mi ON av.item_number = mi.item_number WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (outletId > 0) {
            sql.append(" AND av.outlet_id = ?");
            params.add(outletId);
        }
        if (hasVal(startDate)) {
            sql.append(" AND av.periode_bulan >= ?");
            params.add(startDate);
        }
        if (hasVal(endDate)) {
            sql.append(" AND av.periode_bulan <= ?");
            params.add(endDate);
        }
        sql.append(" ORDER BY av.periode_bulan DESC, av.audit_id DESC");

        List<Map<String, ?>> rows = new ArrayList<>();
        ChartSeriesData chart = new ChartSeriesData();
        chart.barTitle = "Perbandingan SOH Sistem vs Audit (Top 10)";
        chart.barXTitle = "Item";
        chart.barYTitle = "Qty";
        chart.barSeries1Name = "SOH";
        chart.barSeries2Name = "Audit";
        chart.pieTitle = "Distribusi Nilai Absolut Variance per Outlet";

        Map<String, BigDecimal> outletVariance = new LinkedHashMap<>();

        try (Connection c = DBConnection.connect();
             PreparedStatement ps = prepare(c, sql.toString(), params);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String outlet = nvl(rs.getString("outlet_name"));
                String itemNo = nvl(rs.getString("item_number"));
                BigDecimal soh = nz(rs.getBigDecimal("soh_system"));
                BigDecimal auditQty = nz(rs.getBigDecimal("audit_qty"));
                BigDecimal variance = auditQty.subtract(soh);

                Map<String, Object> m = new LinkedHashMap<>();
                m.put("outlet_name", outlet);
                m.put("item_number", itemNo);
                m.put("item_desc", nvl(rs.getString("item_desc")));
                m.put("periode", nvl(rs.getString("periode")));
                m.put("end_balance", Fmt.dec4(rs.getBigDecimal("end_balance")));
                m.put("receiving", Fmt.dec4(rs.getBigDecimal("receiving")));
                m.put("sales", Fmt.dec4(rs.getBigDecimal("sales")));
                m.put("pemakaian", Fmt.dec4(rs.getBigDecimal("qty_pemakaian")));
                m.put("waste", Fmt.dec4(rs.getBigDecimal("qty_waste")));
                m.put("soh", Fmt.dec4(soh));
                m.put("audit_qty", Fmt.dec4(auditQty));
                m.put("variance", Fmt.dec4(variance));
                rows.add(m);

                if (chart.barCategories.size() < 10) {
                    chart.barCategories.add(itemNo + " (" + nvl(rs.getString("periode")) + ")");
                    chart.barValues1.add(soh.doubleValue());
                    chart.barValues2.add(auditQty.doubleValue());
                }
                String key = outlet.isEmpty() ? "Unknown" : outlet;
                outletVariance.merge(key, variance.abs(), BigDecimal::add);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat Report Audit: " + DBConnection.pesanError(e), e);
        }

        outletVariance.forEach((k, v) -> {
            if (v.compareTo(BigDecimal.ZERO) > 0) {
                chart.pieSlices.put(k, v.doubleValue());
            }
        });

        return new ReportResult(
                new String[]{"Outlet", "Item No", "Item Description", "Periode", "End Bal", "Receiving", "Sales", "Pemakaian", "Waste", "SOH", "Audit", "Variance"},
                new int[]{135, 95, 165, 80, 85, 85, 85, 90, 80, 90, 90, 95},
                new String[]{"outlet_name", "item_number", "item_desc", "periode", "end_balance", "receiving", "sales", "pemakaian", "waste", "soh", "audit_qty", "variance"},
                rows,
                chart
        );
    }

    private ReportResult loadRecipeReport(int outletId) {
        StringBuilder sql = new StringBuilder(
                "SELECT r.item_resep_code, r.resep_desc, mi.item_number, mi.item_desc, "
                + "r.initial_weight, r.final_weight, r.waste, u.uom_name, "
                + "COALESCE(s.total_qty, 0) AS qty_sold, "
                + "(COALESCE(s.total_qty, 0) * r.initial_weight) AS ext_qty "
                + "FROM resep r "
                + "LEFT JOIN master_item mi ON r.item_id = mi.item_id "
                + "LEFT JOIN uom u ON r.uom_id = u.uom_id "
                + "LEFT JOIN (SELECT item_number, SUM(quantity) AS total_qty FROM sales GROUP BY item_number) s "
                + "ON r.item_resep_code = s.item_number WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (outletId > 0) {
            sql.append(" AND JSON_CONTAINS(mi.outlet_id, CAST(? AS JSON))");
            params.add(String.valueOf(outletId));
        }
        sql.append(" ORDER BY ext_qty DESC, r.resep_id DESC");

        List<Map<String, ?>> rows = new ArrayList<>();
        ChartSeriesData chart = new ChartSeriesData();
        chart.barTitle = "SUMIFS Ext Qty Bahan Baku per Item Number (Top 10)";
        chart.barXTitle = "Item Number";
        chart.barYTitle = "Total Ext Qty";
        chart.barSeries1Name = "Total Ext Qty";
        chart.pieTitle = "Proporsi Waste (%) per Resep";

        Map<String, BigDecimal> extByItem = new LinkedHashMap<>();

        try (Connection c = DBConnection.connect();
             PreparedStatement ps = prepare(c, sql.toString(), params);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String resepCode = nvl(rs.getString("item_resep_code"));
                String itemNo = nvl(rs.getString("item_number"));
                BigDecimal waste = nz(rs.getBigDecimal("waste"));
                BigDecimal extQty = nz(rs.getBigDecimal("ext_qty"));

                Map<String, Object> m = new LinkedHashMap<>();
                m.put("item_resep_code", resepCode);
                m.put("resep_desc", nvl(rs.getString("resep_desc")));
                m.put("item_number", itemNo);
                m.put("item_desc", nvl(rs.getString("item_desc")));
                m.put("initial_weight", Fmt.dec4(rs.getBigDecimal("initial_weight")));
                m.put("final_weight", Fmt.dec4(rs.getBigDecimal("final_weight")));
                m.put("waste", Fmt.dec2(waste) + "%");
                m.put("uom_name", nvl(rs.getString("uom_name")));
                m.put("qty_sold", Fmt.intNum(nz(rs.getBigDecimal("qty_sold")).longValue()));
                m.put("ext_qty", Fmt.dec4(extQty));
                rows.add(m);

                if (!itemNo.isEmpty()) {
                    extByItem.merge(itemNo, extQty, BigDecimal::add);
                }
                if (chart.pieSlices.size() < 8 && waste.compareTo(BigDecimal.ZERO) > 0) {
                    chart.pieSlices.put(resepCode + " - " + itemNo, waste.doubleValue());
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat Report Recipe: " + DBConnection.pesanError(e), e);
        }

        extByItem.entrySet().stream().sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed()).limit(10).forEach(e -> {
            chart.barCategories.add(e.getKey());
            chart.barValues1.add(e.getValue().doubleValue());
        });

        return new ReportResult(
                new String[]{"Resep Code", "Resep Desc", "Item No", "Item Description", "Init Weight", "Final Weight", "Waste (%)", "UOM", "Qty Sold", "Ext Qty"},
                new int[]{110, 160, 100, 170, 95, 95, 80, 70, 80, 100},
                new String[]{"item_resep_code", "resep_desc", "item_number", "item_desc", "initial_weight", "final_weight", "waste", "uom_name", "qty_sold", "ext_qty"},
                rows,
                chart
        );
    }

    private ReportResult loadReceivingReport(int outletId, String startDate, String endDate) {
        StringBuilder sql = new StringBuilder(
                "SELECT receipt_date, pop_receipt_number, po_number, item_number, item_description, "
                + "qty_shipped, u_of_m, extended_cost, vendor_name "
                + "FROM receiving WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (outletId > 0) {
            sql.append(" AND outlet_id = ?");
            params.add(outletId);
        }
        if (hasVal(startDate)) {
            sql.append(" AND receipt_date >= ?");
            params.add(startDate);
        }
        if (hasVal(endDate)) {
            sql.append(" AND receipt_date <= ?");
            params.add(endDate);
        }
        sql.append(" ORDER BY receipt_date DESC, receiving_id DESC");

        List<Map<String, ?>> rows = new ArrayList<>();
        ChartSeriesData chart = new ChartSeriesData();
        chart.barTitle = "Total Qty Shipped per Item (Top 10)";
        chart.barXTitle = "Item Number";
        chart.barYTitle = "Qty Shipped";
        chart.barSeries1Name = "Qty Shipped";
        chart.pieTitle = "Distribusi Nilai Receiving per Vendor (Top 8)";

        Map<String, BigDecimal> itemQty = new LinkedHashMap<>();
        Map<String, BigDecimal> vendorCost = new LinkedHashMap<>();

        try (Connection c = DBConnection.connect();
             PreparedStatement ps = prepare(c, sql.toString(), params);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String itemNo = nvl(rs.getString("item_number"));
                String vendor = nvl(rs.getString("vendor_name"));
                BigDecimal qtyShip = nz(rs.getBigDecimal("qty_shipped"));
                BigDecimal extCost = nz(rs.getBigDecimal("extended_cost"));

                Map<String, Object> m = new LinkedHashMap<>();
                m.put("receipt_date", Fmt.date(rs.getDate("receipt_date")));
                m.put("pop_receipt_number", nvl(rs.getString("pop_receipt_number")));
                m.put("po_number", nvl(rs.getString("po_number")));
                m.put("item_number", itemNo);
                m.put("item_description", nvl(rs.getString("item_description")));
                m.put("qty_shipped", Fmt.plainDec(qtyShip));
                m.put("u_of_m", nvl(rs.getString("u_of_m")));
                m.put("extended_cost", Fmt.rupiah2(extCost));
                m.put("vendor_name", vendor);
                rows.add(m);

                if (!itemNo.isEmpty()) {
                    itemQty.merge(itemNo, qtyShip, BigDecimal::add);
                }
                if (!vendor.isEmpty()) {
                    vendorCost.merge(vendor, extCost, BigDecimal::add);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat Report Receiving: " + DBConnection.pesanError(e), e);
        }

        itemQty.entrySet().stream().sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed()).limit(10).forEach(e -> {
            chart.barCategories.add(e.getKey());
            chart.barValues1.add(e.getValue().doubleValue());
        });
        vendorCost.entrySet().stream().sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed()).limit(8).forEach(e -> {
            if (e.getValue().compareTo(BigDecimal.ZERO) > 0) {
                chart.pieSlices.put(e.getKey(), e.getValue().doubleValue());
            }
        });

        return new ReportResult(
                new String[]{"Receipt Date", "POP Receipt No", "PO Number", "Item No", "Item Description", "Qty Shipped", "UOM", "Extended Cost", "Vendor Name"},
                new int[]{95, 130, 120, 110, 180, 90, 65, 125, 170},
                new String[]{"receipt_date", "pop_receipt_number", "po_number", "item_number", "item_description", "qty_shipped", "u_of_m", "extended_cost", "vendor_name"},
                rows,
                chart
        );
    }

    private ReportResult loadSohReport(int outletId, String startDate, String endDate) {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT o.outlet_name, mi.item_number, mi.item_desc, s.date_soh, s.qty AS soh_qty, "
                + "mi.current_cost, (s.qty * mi.current_cost) AS stock_value "
                + "FROM soh s "
                + "LEFT JOIN master_item mi ON s.item_id = mi.item_id "
                + "LEFT JOIN outlet o ON s.outlet_id = o.outlet_id WHERE 1=1");
        if (outletId > 0) {
            sql.append(" AND s.outlet_id = ?");
            params.add(outletId);
        }
        if (hasVal(startDate)) {
            sql.append(" AND s.date_soh >= ?");
            params.add(startDate);
        }
        if (hasVal(endDate)) {
            sql.append(" AND s.date_soh <= ?");
            params.add(endDate);
        }
        sql.append(" ORDER BY stock_value DESC, s.soh_id DESC");

        List<Map<String, ?>> rows = new ArrayList<>();
        ChartSeriesData chart = new ChartSeriesData();
        chart.barTitle = "Top 10 Item Stock on Hand (Qty)";
        chart.barXTitle = "Item";
        chart.barYTitle = "SOH Qty";
        chart.barSeries1Name = "SOH Qty";
        chart.pieTitle = "Valuasi Persediaan per Outlet (Rp)";

        Map<String, BigDecimal> outletVal = new LinkedHashMap<>();

        try (Connection c = DBConnection.connect();
             PreparedStatement ps = prepare(c, sql.toString(), params);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String outlet = nvl(rs.getString("outlet_name"));
                String itemNo = nvl(rs.getString("item_number"));
                BigDecimal sohQty = nz(rs.getBigDecimal("soh_qty"));
                BigDecimal val = nz(rs.getBigDecimal("stock_value"));

                Map<String, Object> m = new LinkedHashMap<>();
                m.put("outlet_name", outlet);
                m.put("item_number", itemNo);
                m.put("item_desc", nvl(rs.getString("item_desc")));
                m.put("date_soh", Fmt.date(rs.getDate("date_soh")));
                m.put("soh_qty", Fmt.dec2(sohQty));
                m.put("current_cost", Fmt.rupiah2(nz(rs.getBigDecimal("current_cost"))));
                m.put("stock_value", Fmt.rupiah2(val));
                rows.add(m);

                if (chart.barCategories.size() < 10) {
                    chart.barCategories.add(itemNo + (outlet.isEmpty() ? "" : " (" + outlet + ")"));
                    chart.barValues1.add(sohQty.doubleValue());
                }
                String key = outlet.isEmpty() ? "Unknown" : outlet;
                outletVal.merge(key, val, BigDecimal::add);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat Report Stock on Hand: " + DBConnection.pesanError(e), e);
        }

        outletVal.forEach((k, v) -> {
            if (v.compareTo(BigDecimal.ZERO) > 0) {
                chart.pieSlices.put(k, v.doubleValue());
            }
        });

        return new ReportResult(
                new String[]{"Outlet", "Item No", "Item Description", "SOH Date", "SOH Qty", "Current Cost", "Stock Value"},
                new int[]{165, 115, 220, 105, 105, 135, 145},
                new String[]{"outlet_name", "item_number", "item_desc", "date_soh", "soh_qty", "current_cost", "stock_value"},
                rows,
                chart
        );
    }

    private ReportResult loadSalesReport(int outletId, String startDate, String endDate) {
        StringBuilder sql = new StringBuilder(
                "SELECT tanggal, no_invoice, item_number, item_description, quantity, unit_price, extended_price "
                + "FROM sales WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (outletId > 0) {
            sql.append(" AND outlet_id = ?");
            params.add(outletId);
        }
        if (hasVal(startDate)) {
            sql.append(" AND tanggal >= ?");
            params.add(startDate);
        }
        if (hasVal(endDate)) {
            sql.append(" AND tanggal <= ?");
            params.add(endDate);
        }
        sql.append(" ORDER BY tanggal DESC, sales_id DESC");

        List<Map<String, ?>> rows = new ArrayList<>();
        ChartSeriesData chart = new ChartSeriesData();
        chart.barTitle = "Top 10 Menu/Item Terlaris (Qty Terjual)";
        chart.barXTitle = "Item Number";
        chart.barYTitle = "Quantity";
        chart.barSeries1Name = "Qty Sold";
        chart.pieTitle = "Kontribusi Omzet Sales per Item (Top 8)";

        Map<String, Long> qtyByItem = new LinkedHashMap<>();
        Map<String, BigDecimal> omzetByItem = new LinkedHashMap<>();

        try (Connection c = DBConnection.connect();
             PreparedStatement ps = prepare(c, sql.toString(), params);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String itemNo = nvl(rs.getString("item_number"));
                long qty = rs.getLong("quantity");
                BigDecimal extPrice = nz(rs.getBigDecimal("extended_price"));

                Map<String, Object> m = new LinkedHashMap<>();
                m.put("tanggal", Fmt.date(rs.getDate("tanggal")));
                m.put("no_invoice", nvl(rs.getString("no_invoice")));
                m.put("item_number", itemNo);
                m.put("item_description", nvl(rs.getString("item_description")));
                m.put("quantity", Fmt.intNum(qty));
                m.put("unit_price", Fmt.rupiah2(nz(rs.getBigDecimal("unit_price"))));
                m.put("extended_price", Fmt.rupiah2(extPrice));
                rows.add(m);

                if (!itemNo.isEmpty()) {
                    qtyByItem.merge(itemNo, qty, Long::sum);
                    omzetByItem.merge(itemNo, extPrice, BigDecimal::add);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat Report Sales: " + DBConnection.pesanError(e), e);
        }

        qtyByItem.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .forEach(e -> {
                    chart.barCategories.add(e.getKey());
                    chart.barValues1.add(e.getValue());
                });

        omzetByItem.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .limit(8)
                .forEach(e -> {
                    if (e.getValue().compareTo(BigDecimal.ZERO) > 0) {
                        chart.pieSlices.put(e.getKey(), e.getValue().doubleValue());
                    }
                });

        return new ReportResult(
                new String[]{"Tanggal", "No Invoice", "Item Number", "Item Description", "Quantity", "Unit Price", "Extended Price"},
                new int[]{95, 140, 110, 260, 85, 120, 130},
                new String[]{"tanggal", "no_invoice", "item_number", "item_description", "quantity", "unit_price", "extended_price"},
                rows,
                chart
        );
    }

    private PreparedStatement prepare(Connection c, String sql, List<Object> params) throws SQLException {
        PreparedStatement ps = c.prepareStatement(sql);
        for (int i = 0; i < params.size(); i++) {
            Object p = params.get(i);
            if (p instanceof Integer) {
                ps.setInt(i + 1, (Integer) p);
            } else {
                ps.setString(i + 1, String.valueOf(p));
            }
        }
        return ps;
    }

    private boolean hasVal(String s) {
        return s != null && !s.trim().isEmpty();
    }

    private String nvl(String s) {
        return s == null ? "" : s;
    }

    private BigDecimal nz(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }
}
