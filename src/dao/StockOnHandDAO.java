package dao;

import db.DBConnection;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.StockOnHand;

public class StockOnHandDAO {

    private static final String WHERE_SEARCH =
            "(m.item_number LIKE ? OR m.item_desc LIKE ? OR o.outlet_name LIKE ? OR s.soh_id LIKE ?)";

    public int count(String search) {
        return count(search, null);
    }

    public int countForOutlet(String search, int outletId) {
        requireOutletId(outletId);
        return count(search, outletId);
    }

    private int count(String search, Integer outletId) {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = "SELECT COUNT(*) AS total FROM soh s "
                + "LEFT JOIN master_item m ON s.item_id = m.item_id "
                + "LEFT JOIN outlet o ON s.outlet_id = o.outlet_id "
                + (outletId != null ? "WHERE s.outlet_id = ? " : "")
                + (hasSearch ? (outletId != null ? "AND " : "WHERE ") + WHERE_SEARCH : "");
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            int idx = 1;
            if (outletId != null) {
                ps.setInt(idx++, outletId);
            }
            if (hasSearch) {
                bindSearch(ps, search.trim(), idx);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("total") : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    public List<StockOnHand> findPage(String search, int limit, int offset) {
        return findPage(search, limit, offset, null);
    }

    public List<StockOnHand> findPageForOutlet(String search, int limit, int offset, int outletId) {
        requireOutletId(outletId);
        return findPage(search, limit, offset, outletId);
    }

    private List<StockOnHand> findPage(String search, int limit, int offset, Integer outletId) {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = "SELECT s.soh_id, s.item_id, s.outlet_id, m.item_number, m.item_desc, o.outlet_name, s.qty, s.date_soh "
                + "FROM soh s "
                + "LEFT JOIN master_item m ON s.item_id = m.item_id "
                + "LEFT JOIN outlet o ON s.outlet_id = o.outlet_id "
                + (outletId != null ? "WHERE s.outlet_id = ? " : "")
                + (hasSearch ? (outletId != null ? "AND " : "WHERE ") + WHERE_SEARCH + " " : "")
                + "ORDER BY s.soh_id DESC LIMIT ? OFFSET ?";
        List<StockOnHand> list = new ArrayList<>();
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            int idx = 1;
            if (outletId != null) {
                ps.setInt(idx++, outletId);
            }
            if (hasSearch) {
                idx = bindSearch(ps, search.trim(), idx);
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

    public Integer findDuplicateSohId(int itemId, int outletId, Integer excludeSohId) {
        String sql = "SELECT soh_id FROM soh WHERE item_id = ? AND outlet_id = ?"
                + (excludeSohId != null ? " AND soh_id != ?" : "") + " LIMIT 1";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            ps.setInt(2, outletId);
            if (excludeSohId != null) {
                ps.setInt(3, excludeSohId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("soh_id") : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    public Integer findDuplicateSohIdForOutlet(int itemId, int outletId, Integer excludeSohId) {
        requireOutletId(outletId);
        return findDuplicateSohId(itemId, outletId, excludeSohId);
    }

    public BigDecimal findCurrentQty(int itemId, int outletId) {
        String sql = "SELECT qty FROM soh WHERE item_id = ? AND outlet_id = ? LIMIT 1";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            ps.setInt(2, outletId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal q = rs.getBigDecimal("qty");
                    return q == null ? BigDecimal.ZERO : q;
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memeriksa qty Stock on Hand: " + DBConnection.pesanError(e), e);
        }
    }

    public BigDecimal findCurrentQtyForOutlet(int itemId, int outletId) {
        requireOutletId(outletId);
        return findCurrentQty(itemId, outletId);
    }

    public BigDecimal stockIn(int itemId, int outletId, BigDecimal qty) {
        requirePositiveQty(qty);
        try (Connection c = DBConnection.connect()) {
            c.setAutoCommit(false);
            try {
                int updated;
                try (PreparedStatement up = c.prepareStatement(
                        "UPDATE soh SET qty = qty + ?, date_soh = CURDATE() WHERE item_id = ? AND outlet_id = ?")) {
                    up.setBigDecimal(1, qty);
                    up.setInt(2, itemId);
                    up.setInt(3, outletId);
                    updated = up.executeUpdate();
                }
                if (updated == 0) {
                    try (PreparedStatement ins = c.prepareStatement(
                            "INSERT INTO soh (item_id, outlet_id, qty, date_soh) VALUES (?, ?, ?, CURDATE())")) {
                        ins.setInt(1, itemId);
                        ins.setInt(2, outletId);
                        ins.setBigDecimal(3, qty);
                        ins.executeUpdate();
                    }
                }
                BigDecimal newQty = fetchQtyLocked(c, itemId, outletId);
                c.commit();
                return newQty == null ? qty : newQty;
            } catch (SQLException | RuntimeException ex) {
                try { c.rollback(); } catch (SQLException ignore) {}
                throw ex;
            } finally {
                try { c.setAutoCommit(true); } catch (SQLException ignore) {}
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal melakukan Stock In: " + DBConnection.pesanError(e), e);
        }
    }

    public BigDecimal stockInForOutlet(int itemId, int outletId, BigDecimal qty) {
        requireOutletId(outletId);
        return stockIn(itemId, outletId, qty);
    }

    public BigDecimal stockOut(int itemId, int outletId, BigDecimal qty) {
        requirePositiveQty(qty);
        try (Connection c = DBConnection.connect()) {
            c.setAutoCommit(false);
            try {
                BigDecimal curQty = fetchQtyLocked(c, itemId, outletId);
                if (curQty == null || curQty.compareTo(BigDecimal.ZERO) <= 0) {
                    throw new IllegalStateException("Stok saat ini kosong (0 qty), tidak dapat melakukan Stock Out.");
                }
                if (curQty.compareTo(qty) < 0) {
                    throw new IllegalStateException("Qty Stock Out (" + qty.stripTrailingZeros().toPlainString()
                            + ") melebihi stok tersedia (" + curQty.stripTrailingZeros().toPlainString() + ").");
                }
                try (PreparedStatement up = c.prepareStatement(
                        "UPDATE soh SET qty = qty - ?, date_soh = CURDATE() WHERE item_id = ? AND outlet_id = ? AND qty >= ?")) {
                    up.setBigDecimal(1, qty);
                    up.setInt(2, itemId);
                    up.setInt(3, outletId);
                    up.setBigDecimal(4, qty);
                    if (up.executeUpdate() == 0) {
                        throw new IllegalStateException("Stok tidak mencukupi untuk Stock Out.");
                    }
                }
                BigDecimal newQty = fetchQtyLocked(c, itemId, outletId);
                c.commit();
                return newQty == null ? BigDecimal.ZERO : newQty;
            } catch (SQLException | RuntimeException ex) {
                try { c.rollback(); } catch (SQLException ignore) {}
                throw ex;
            } finally {
                try { c.setAutoCommit(true); } catch (SQLException ignore) {}
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal melakukan Stock Out: " + DBConnection.pesanError(e), e);
        }
    }

    public BigDecimal stockOutForOutlet(int itemId, int outletId, BigDecimal qty) {
        requireOutletId(outletId);
        return stockOut(itemId, outletId, qty);
    }

    private BigDecimal fetchQtyLocked(Connection c, int itemId, int outletId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT qty FROM soh WHERE item_id = ? AND outlet_id = ? FOR UPDATE")) {
            ps.setInt(1, itemId);
            ps.setInt(2, outletId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal q = rs.getBigDecimal("qty");
                    return q == null ? BigDecimal.ZERO : q;
                }
                return null;
            }
        }
    }

    private void requirePositiveQty(BigDecimal qty) {
        if (qty == null || qty.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Qty Stock In/Out harus lebih besar dari 0.");
        }
    }

    public void insert(int itemId, int outletId, BigDecimal qty) {
        String sql = "INSERT INTO soh (item_id, outlet_id, qty, date_soh) VALUES (?, ?, ?, CURDATE())";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            ps.setInt(2, outletId);
            ps.setBigDecimal(3, qty);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menambah Stock on Hand: " + DBConnection.pesanError(e), e);
        }
    }

    public void insertForOutlet(int itemId, int outletId, BigDecimal qty) {
        requireOutletId(outletId);
        insert(itemId, outletId, qty);
    }

    public void update(int sohId, int itemId, int outletId, BigDecimal qty) {
        String sql = "UPDATE soh SET item_id=?, outlet_id=?, qty=?, date_soh=CURDATE() WHERE soh_id=?";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            ps.setInt(2, outletId);
            ps.setBigDecimal(3, qty);
            ps.setInt(4, sohId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengubah Stock on Hand: " + DBConnection.pesanError(e), e);
        }
    }

    public void updateForOutlet(int sohId, int itemId, int outletId, BigDecimal qty) {
        requireOutletId(outletId);
        String sql = "UPDATE soh SET item_id=?, qty=?, date_soh=CURDATE() WHERE soh_id=? AND outlet_id=?";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            ps.setBigDecimal(2, qty);
            ps.setInt(3, sohId);
            ps.setInt(4, outletId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengubah Stock on Hand: " + DBConnection.pesanError(e), e);
        }
    }

    public void delete(int sohId) {
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM soh WHERE soh_id=?")) {
            ps.setInt(1, sohId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus Stock on Hand: " + DBConnection.pesanError(e), e);
        }
    }

    public void deleteForOutlet(int sohId, int outletId) {
        requireOutletId(outletId);
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM soh WHERE soh_id=? AND outlet_id=?")) {
            ps.setInt(1, sohId);
            ps.setInt(2, outletId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus Stock on Hand: " + DBConnection.pesanError(e), e);
        }
    }

    private int bindSearch(PreparedStatement ps, String search, int startIndex) throws SQLException {
        String pat = DBConnection.polaCari(search);
        for (int i = 0; i < 4; i++) {
            ps.setString(startIndex + i, pat);
        }
        return startIndex + 4;
    }

    private void requireOutletId(int outletId) {
        if (outletId <= 0) {
            throw new IllegalArgumentException("Outlet staff tidak valid.");
        }
    }

    private StockOnHand map(ResultSet rs) throws SQLException {
        StockOnHand s = new StockOnHand();
        s.setSohId(rs.getInt("soh_id"));
        s.setItemId(rs.getInt("item_id"));
        s.setOutletId(rs.getInt("outlet_id"));
        s.setItemNumber(rs.getString("item_number"));
        s.setItemDesc(rs.getString("item_desc"));
        s.setOutletName(rs.getString("outlet_name"));
        s.setQty(rs.getBigDecimal("qty"));
        s.setDateSoh(rs.getDate("date_soh"));
        return s;
    }
}
