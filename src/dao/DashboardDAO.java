package dao;

import db.DBConnection;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import util.Fmt;

/**
 * DAO untuk Dashboard (page/dashboard.php): summary KPI + laporan dinamis Sales / Receiving / Movement / SOH.
 */
public class DashboardDAO {

    public static class Summary {
        public long salesCount;
        public BigDecimal salesValue = BigDecimal.ZERO;
        public long receivingCount;
        public BigDecimal receivingValue = BigDecimal.ZERO;
        public long auditCount;
        public long sohCount;
        public BigDecimal sohQty = BigDecimal.ZERO;
    }

    public Summary loadSummary() {
        Summary s = new Summary();
        try (Connection c = DBConnection.connect();
             Statement st = c.createStatement()) {
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) AS total, COALESCE(SUM(extended_price), 0) AS total_val FROM sales")) {
                if (rs.next()) {
                    s.salesCount = rs.getLong("total");
                    s.salesValue = rs.getBigDecimal("total_val");
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) AS total, COALESCE(SUM(extended_cost), 0) AS total_val FROM receiving")) {
                if (rs.next()) {
                    s.receivingCount = rs.getLong("total");
                    s.receivingValue = rs.getBigDecimal("total_val");
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) AS total FROM audit_visit")) {
                if (rs.next()) {
                    s.auditCount = rs.getLong("total");
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) AS total, COALESCE(SUM(qty), 0) AS total_qty FROM soh")) {
                if (rs.next()) {
                    s.sohCount = rs.getLong("total");
                    s.sohQty = rs.getBigDecimal("total_qty");
                }
            }
            return s;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat summary dashboard: " + DBConnection.pesanError(e), e);
        }
    }

    public int countReport(String type, String startDate, String endDate) {
        StringBuilder where = new StringBuilder();
        List<String> params = new ArrayList<>();
        String tableClause;

        if ("sales".equals(type)) {
            tableClause = "FROM sales";
            appendDateRange(where, params, "tanggal", "tanggal", startDate, endDate);
        } else if ("receiving".equals(type)) {
            tableClause = "FROM receiving";
            appendDateRange(where, params, "receipt_date", "receipt_date", startDate, endDate);
        } else if ("audit".equals(type)) {
            tableClause = "FROM audit_visit av";
            appendDateRange(where, params, "av.periode_bulan", "av.periode_bulan", startDate, endDate);
        } else {
            tableClause = "FROM soh s";
        }

        String sql = "SELECT COUNT(*) AS total " + tableClause + where;
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setString(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("total") : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    public List<String[]> findReportRows(String type, String startDate, String endDate, int limit, int offset) {
        StringBuilder where = new StringBuilder();
        List<String> params = new ArrayList<>();
        String sql;

        if ("sales".equals(type)) {
            appendDateRange(where, params, "tanggal", "tanggal", startDate, endDate);
            sql = "SELECT no_invoice, item_number, item_description, quantity, unit_price, extended_price, tanggal "
                    + "FROM sales " + where + " ORDER BY tanggal DESC, sales_id DESC LIMIT ? OFFSET ?";
        } else if ("receiving".equals(type)) {
            appendDateRange(where, params, "receipt_date", "receipt_date", startDate, endDate);
            sql = "SELECT pop_receipt_number, receipt_date, po_number, item_number, item_description, qty_invoiced, extended_cost, vendor_name "
                    + "FROM receiving " + where + " ORDER BY receipt_date DESC, receiving_id DESC LIMIT ? OFFSET ?";
        } else if ("audit".equals(type)) {
            appendDateRange(where, params, "av.periode_bulan", "av.periode_bulan", startDate, endDate);
            sql = "SELECT o.outlet_name, av.item_number, mi.item_desc, DATE_FORMAT(av.periode_bulan, '%Y-%m') AS periode, "
                    + "av.end_balance, av.receiving, av.sales, av.qty_pemakaian, av.qty_waste, av.soh_system, av.audit_qty "
                    + "FROM audit_visit av LEFT JOIN outlet o ON av.outlet_id = o.outlet_id "
                    + "LEFT JOIN master_item mi ON av.item_number = mi.item_number "
                    + where + " ORDER BY av.periode_bulan DESC, av.audit_id DESC LIMIT ? OFFSET ?";
        } else {
            sql = "SELECT s.soh_id, mi.item_number, mi.item_desc, o.outlet_name, s.qty "
                    + "FROM soh s LEFT JOIN master_item mi ON s.item_id = mi.item_id "
                    + "LEFT JOIN outlet o ON s.outlet_id = o.outlet_id "
                    + "ORDER BY s.soh_id DESC LIMIT ? OFFSET ?";
        }

        List<String[]> rows = new ArrayList<>();
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            int idx = 1;
            for (String p : params) {
                ps.setString(idx++, p);
            }
            ps.setInt(idx++, limit);
            ps.setInt(idx, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if ("sales".equals(type)) {
                        rows.add(new String[]{
                            nvl(rs.getString("no_invoice")),
                            nvl(rs.getString("item_number")),
                            nvl(rs.getString("item_description")),
                            Fmt.dec2(rs.getBigDecimal("quantity")),
                            Fmt.rupiah2(rs.getBigDecimal("unit_price")),
                            Fmt.rupiah2(rs.getBigDecimal("extended_price")),
                            Fmt.date(rs.getDate("tanggal"))
                        });
                    } else if ("receiving".equals(type)) {
                        rows.add(new String[]{
                            nvl(rs.getString("pop_receipt_number")),
                            Fmt.date(rs.getDate("receipt_date")),
                            nvl(rs.getString("po_number")),
                            nvl(rs.getString("item_number")),
                            nvl(rs.getString("item_description")),
                            Fmt.dec2(rs.getBigDecimal("qty_invoiced")),
                            Fmt.rupiah2(rs.getBigDecimal("extended_cost")),
                            nvl(rs.getString("vendor_name"))
                        });
                    } else if ("audit".equals(type)) {
                        BigDecimal sohSys = rs.getBigDecimal("soh_system");
                        BigDecimal auditQty = rs.getBigDecimal("audit_qty");
                        BigDecimal variance = (auditQty != null ? auditQty : BigDecimal.ZERO)
                                .subtract(sohSys != null ? sohSys : BigDecimal.ZERO);
                        rows.add(new String[]{
                            nvl(rs.getString("outlet_name")),
                            nvl(rs.getString("item_number")),
                            nvl(rs.getString("item_desc")),
                            nvl(rs.getString("periode")),
                            Fmt.dec4(rs.getBigDecimal("end_balance")),
                            Fmt.dec4(rs.getBigDecimal("receiving")),
                            Fmt.dec4(rs.getBigDecimal("sales")),
                            Fmt.dec4(rs.getBigDecimal("qty_pemakaian")),
                            Fmt.dec4(rs.getBigDecimal("qty_waste")),
                            Fmt.dec4(sohSys),
                            Fmt.dec4(auditQty),
                            Fmt.dec4(variance)
                        });
                    } else {
                        rows.add(new String[]{
                            String.valueOf(rs.getInt("soh_id")),
                            nvl(rs.getString("item_number")),
                            nvl(rs.getString("item_desc")),
                            nvl(rs.getString("outlet_name")),
                            Fmt.dec2(rs.getBigDecimal("qty"))
                        });
                    }
                }
            }
            return rows;
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    private void appendDateRange(StringBuilder where, List<String> params,
                                 String startCol, String endCol, String startDate, String endDate) {
        if (startDate != null && !startDate.trim().isEmpty()) {
            where.append(where.length() == 0 ? " WHERE " : " AND ").append(startCol).append(" >= ?");
            params.add(startDate.trim());
        }
        if (endDate != null && !endDate.trim().isEmpty()) {
            where.append(where.length() == 0 ? " WHERE " : " AND ").append(endCol).append(" <= ?");
            params.add(endDate.trim());
        }
    }

    private String nvl(String s) {
        return s == null ? "" : s;
    }
}
