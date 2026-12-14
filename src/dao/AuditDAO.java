package dao;

import db.DBConnection;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.AuditVisit;

public class AuditDAO {

    private static final String WHERE_SEARCH =
            "WHERE o.outlet_name LIKE ? OR av.item_number LIKE ? OR mi.item_desc LIKE ? "
            + "OR u.uom_name LIKE ? OR DATE_FORMAT(av.periode_bulan, '%Y-%m') LIKE ?";

    public int count(String search) {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = "SELECT COUNT(*) AS total FROM audit_visit av "
                + "LEFT JOIN outlet o ON av.outlet_id = o.outlet_id "
                + "LEFT JOIN master_item mi ON av.item_number = mi.item_number "
                + "LEFT JOIN uom u ON mi.base_uom_id = u.uom_id "
                + (hasSearch ? WHERE_SEARCH : "");
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (hasSearch) {
                bindSearch(ps, search.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("total") : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    public List<AuditVisit> findPage(String search, int limit, int offset) {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = "SELECT av.audit_id, av.outlet_id, o.outlet_name, av.item_number, "
                + "mi.item_desc, u.uom_name AS base_uom_name, mi.qty_purch_uom, "
                + "av.periode_bulan, av.periode_start, av.periode_end, "
                + "av.end_balance, av.receiving, av.sales, av.qty_pemakaian, av.qty_waste, "
                + "av.soh_system, av.audit_qty "
                + "FROM audit_visit av "
                + "LEFT JOIN outlet o ON av.outlet_id = o.outlet_id "
                + "LEFT JOIN master_item mi ON av.item_number = mi.item_number "
                + "LEFT JOIN uom u ON mi.base_uom_id = u.uom_id "
                + (hasSearch ? WHERE_SEARCH + " " : "")
                + "ORDER BY av.audit_id DESC LIMIT ? OFFSET ?";
        List<AuditVisit> list = new ArrayList<>();
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            int idx = 1;
            if (hasSearch) {
                idx = bindSearch(ps, search.trim());
            }
            ps.setInt(idx++, limit);
            ps.setInt(idx, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    /**
     * Mengambil audit_qty dari periode 1 bulan sebelumnya berdasarkan item_number (prioritas outlet sama jika tersedia).
     */
    public BigDecimal findPreviousMonthAuditQty(int outletId, String itemNumber, Date prevPeriodeBulan) {
        String sqlOutlet = "SELECT audit_qty FROM audit_visit "
                + "WHERE outlet_id = ? AND item_number = ? AND periode_bulan = ? "
                + "ORDER BY audit_id DESC LIMIT 1";
        String sqlAny = "SELECT audit_qty FROM audit_visit "
                + "WHERE item_number = ? AND periode_bulan = ? "
                + "ORDER BY audit_id DESC LIMIT 1";
        try (Connection c = DBConnection.connect()) {
            if (outletId > 0) {
                try (PreparedStatement ps = c.prepareStatement(sqlOutlet)) {
                    ps.setInt(1, outletId);
                    ps.setString(2, itemNumber);
                    ps.setDate(3, prevPeriodeBulan);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            return rs.getBigDecimal("audit_qty");
                        }
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement(sqlAny)) {
                ps.setString(1, itemNumber);
                ps.setDate(2, prevPeriodeBulan);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getBigDecimal("audit_qty");
                    }
                }
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil End Balance sebelumnya: " + e.getMessage(), e);
        }
    }

    public BigDecimal sumReceivingByItemNumber(String itemNumber) {
        String sql = "SELECT COALESCE(SUM(qty_shipped), 0) AS total FROM receiving WHERE item_number = ?";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, itemNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? nonNull(rs.getBigDecimal("total")) : BigDecimal.ZERO;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghitung Receiving: " + e.getMessage(), e);
        }
    }

    public BigDecimal sumRecipeExtQtyByItemNumber(String itemNumber) {
        String sql = "SELECT COALESCE(SUM(COALESCE(s.total_qty, 0) * r.initial_weight), 0) AS total_ext_qty "
                + "FROM resep r "
                + "INNER JOIN master_item mi ON r.item_id = mi.item_id "
                + "LEFT JOIN (SELECT item_number, SUM(quantity) AS total_qty FROM sales GROUP BY item_number) s "
                + "ON r.item_resep_code = s.item_number "
                + "WHERE mi.item_number = ?";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, itemNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? nonNull(rs.getBigDecimal("total_ext_qty")) : BigDecimal.ZERO;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghitung Sales dari Recipe: " + e.getMessage(), e);
        }
    }

    public BigDecimal sumMovementByItemAndPeriod(String itemNumber, String remark, Date periodeStart, Date periodeEnd) {
        String sql = "SELECT COALESCE(SUM(m.qty), 0) AS total "
                + "FROM movement m "
                + "INNER JOIN master_item mi ON m.item_id = mi.item_id "
                + "WHERE mi.item_number = ? AND m.remark = ? AND m.start_date <= ? AND m.end_date >= ?";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, itemNumber);
            ps.setString(2, remark);
            ps.setDate(3, periodeEnd);
            ps.setDate(4, periodeStart);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? nonNull(rs.getBigDecimal("total")) : BigDecimal.ZERO;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghitung Movement (" + remark + "): " + e.getMessage(), e);
        }
    }

    /**
     * Mengambil qty dari tabel soh berdasarkan item_number (prioritas outlet sama, fallback VLOOKUP baris pertama).
     */
    public BigDecimal lookupSohQty(int outletId, String itemNumber) {
        String sqlOutlet = "SELECT s.qty FROM soh s "
                + "INNER JOIN master_item mi ON s.item_id = mi.item_id "
                + "WHERE s.outlet_id = ? AND mi.item_number = ? "
                + "ORDER BY s.soh_id DESC LIMIT 1";
        String sqlAny = "SELECT s.qty FROM soh s "
                + "INNER JOIN master_item mi ON s.item_id = mi.item_id "
                + "WHERE mi.item_number = ? "
                + "ORDER BY s.soh_id ASC LIMIT 1";
        try (Connection c = DBConnection.connect()) {
            if (outletId > 0) {
                try (PreparedStatement ps = c.prepareStatement(sqlOutlet)) {
                    ps.setInt(1, outletId);
                    ps.setString(2, itemNumber);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            return nonNull(rs.getBigDecimal("qty"));
                        }
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement(sqlAny)) {
                ps.setString(1, itemNumber);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return nonNull(rs.getBigDecimal("qty"));
                    }
                }
            }
            return BigDecimal.ZERO;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil qty SOH: " + e.getMessage(), e);
        }
    }

    public void insert(AuditVisit a) {
        String sql = "INSERT INTO audit_visit ("
                + "outlet_id, item_number, periode_bulan, periode_start, periode_end, "
                + "end_balance, receiving, sales, qty_pemakaian, qty_waste, soh_system, audit_qty"
                + ") VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, a.getOutletId());
            ps.setString(2, a.getItemNumber());
            ps.setDate(3, a.getPeriodeBulan());
            ps.setDate(4, a.getPeriodeStart());
            ps.setDate(5, a.getPeriodeEnd());
            ps.setBigDecimal(6, a.getEndBalance());
            ps.setBigDecimal(7, a.getReceiving());
            ps.setBigDecimal(8, a.getSales());
            ps.setBigDecimal(9, a.getQtyPemakaian());
            ps.setBigDecimal(10, a.getQtyWaste());
            ps.setBigDecimal(11, a.getSohSystem());
            ps.setBigDecimal(12, a.getAuditQty());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan Audit: " + e.getMessage(), e);
        }
    }

    public void delete(int auditId) {
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM audit_visit WHERE audit_id=?")) {
            ps.setInt(1, auditId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus Audit: " + e.getMessage(), e);
        }
    }

    private int bindSearch(PreparedStatement ps, String search) throws SQLException {
        String pat = "%" + search + "%";
        for (int i = 1; i <= 5; i++) {
            ps.setString(i, pat);
        }
        return 6;
    }

    private BigDecimal nonNull(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    private AuditVisit map(ResultSet rs) throws SQLException {
        AuditVisit a = new AuditVisit();
        a.setAuditId(rs.getInt("audit_id"));
        a.setOutletId(rs.getInt("outlet_id"));
        a.setOutletName(rs.getString("outlet_name"));
        a.setItemNumber(rs.getString("item_number"));
        a.setItemDesc(rs.getString("item_desc"));
        a.setBaseUomName(rs.getString("base_uom_name"));
        a.setQtyPurchUom(rs.getInt("qty_purch_uom"));
        a.setPeriodeBulan(rs.getDate("periode_bulan"));
        a.setPeriodeStart(rs.getDate("periode_start"));
        a.setPeriodeEnd(rs.getDate("periode_end"));
        a.setEndBalance(nonNull(rs.getBigDecimal("end_balance")));
        a.setReceiving(nonNull(rs.getBigDecimal("receiving")));
        a.setSales(nonNull(rs.getBigDecimal("sales")));
        a.setQtyPemakaian(nonNull(rs.getBigDecimal("qty_pemakaian")));
        a.setQtyWaste(nonNull(rs.getBigDecimal("qty_waste")));
        a.setSohSystem(nonNull(rs.getBigDecimal("soh_system")));
        a.setAuditQty(nonNull(rs.getBigDecimal("audit_qty")));
        return a;
    }
}
