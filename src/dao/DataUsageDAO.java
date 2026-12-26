package dao;

import db.DBConnection;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.DataUsage;

public class DataUsageDAO {

    private static final String WHERE_SEARCH =
            "(mi.item_number LIKE ? OR mi.item_desc LIKE ? OR o.outlet_name LIKE ? "
            + "OR u.uom_name LIKE ? OR du.du_id LIKE ?)";

    public int count(String search) {
        return count(search, null);
    }

    public int countForOutlet(String search, int outletId) {
        requireOutletId(outletId);
        return count(search, outletId);
    }

    private int count(String search, Integer outletId) {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = "SELECT COUNT(*) AS total FROM data_usage du "
                + "LEFT JOIN master_item mi ON du.item_id = mi.item_id "
                + "LEFT JOIN uom u ON mi.base_uom_id = u.uom_id "
                + "LEFT JOIN outlet o ON du.outlet_id = o.outlet_id "
                + (outletId != null ? "WHERE du.outlet_id = ? " : "")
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

    public List<DataUsage> findPage(String search, int limit, int offset) {
        return findPage(search, limit, offset, null);
    }

    public List<DataUsage> findPageForOutlet(String search, int limit, int offset, int outletId) {
        requireOutletId(outletId);
        return findPage(search, limit, offset, outletId);
    }

    private List<DataUsage> findPage(String search, int limit, int offset, Integer outletId) {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = "SELECT du.du_id, du.item_id, du.outlet_id, mi.item_number, mi.item_desc, "
                + "u.uom_name, du.qty, o.outlet_name, du.usage_date "
                + "FROM data_usage du "
                + "LEFT JOIN master_item mi ON du.item_id = mi.item_id "
                + "LEFT JOIN uom u ON mi.base_uom_id = u.uom_id "
                + "LEFT JOIN outlet o ON du.outlet_id = o.outlet_id "
                + (outletId != null ? "WHERE du.outlet_id = ? " : "")
                + (hasSearch ? (outletId != null ? "AND " : "WHERE ") + WHERE_SEARCH + " " : "")
                + "ORDER BY du.du_id DESC LIMIT ? OFFSET ?";
        List<DataUsage> list = new ArrayList<>();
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

    /**
     * Menyamakan ajax/get_movement_qty.php: menjumlahkan qty pada data_usage sesuai item, outlet, dan rentang tanggal.
     */
    public BigDecimal sumQtyByPeriod(int itemId, int outletId, String startDate, String endDate) {
        String sql = "SELECT COALESCE(SUM(qty), 0) AS total_qty FROM data_usage "
                + "WHERE item_id = ? AND outlet_id = ? AND usage_date BETWEEN ? AND ?";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            ps.setInt(2, outletId);
            ps.setString(3, startDate);
            ps.setString(4, endDate);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getBigDecimal("total_qty") : BigDecimal.ZERO;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    public void insert(int itemId, int outletId, BigDecimal qty, Date usageDate) {
        String sql = "INSERT INTO data_usage (item_id, outlet_id, qty, usage_date) VALUES (?, ?, ?, ?)";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            ps.setInt(2, outletId);
            ps.setBigDecimal(3, qty);
            ps.setDate(4, usageDate);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menambah Data Usage: " + DBConnection.pesanError(e), e);
        }
    }

    public void insertForOutlet(int itemId, int outletId, BigDecimal qty, Date usageDate) {
        requireOutletId(outletId);
        insert(itemId, outletId, qty, usageDate);
    }

    public void update(int duId, int itemId, int outletId, BigDecimal qty, Date usageDate) {
        String sql = "UPDATE data_usage SET item_id=?, outlet_id=?, qty=?, usage_date=? WHERE du_id=?";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            ps.setInt(2, outletId);
            ps.setBigDecimal(3, qty);
            ps.setDate(4, usageDate);
            ps.setInt(5, duId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengubah Data Usage: " + DBConnection.pesanError(e), e);
        }
    }

    public void updateForOutlet(int duId, int itemId, int outletId, BigDecimal qty, Date usageDate) {
        requireOutletId(outletId);
        String sql = "UPDATE data_usage SET item_id=?, qty=?, usage_date=? WHERE du_id=? AND outlet_id=?";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            ps.setBigDecimal(2, qty);
            ps.setDate(3, usageDate);
            ps.setInt(4, duId);
            ps.setInt(5, outletId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengubah Data Usage: " + DBConnection.pesanError(e), e);
        }
    }

    public void delete(int duId) {
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM data_usage WHERE du_id=?")) {
            ps.setInt(1, duId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus Data Usage: " + DBConnection.pesanError(e), e);
        }
    }

    public void deleteForOutlet(int duId, int outletId) {
        requireOutletId(outletId);
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(
                     "DELETE FROM data_usage WHERE du_id=? AND outlet_id=?")) {
            ps.setInt(1, duId);
            ps.setInt(2, outletId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus Data Usage: " + DBConnection.pesanError(e), e);
        }
    }

    private int bindSearch(PreparedStatement ps, String search, int startIndex) throws SQLException {
        String pat = DBConnection.polaCari(search);
        for (int i = 0; i < 5; i++) {
            ps.setString(startIndex + i, pat);
        }
        return startIndex + 5;
    }

    private void requireOutletId(int outletId) {
        if (outletId <= 0) {
            throw new IllegalArgumentException("Outlet staff tidak valid.");
        }
    }

    private DataUsage map(ResultSet rs) throws SQLException {
        DataUsage d = new DataUsage();
        d.setDuId(rs.getInt("du_id"));
        d.setItemId(rs.getInt("item_id"));
        d.setOutletId(rs.getInt("outlet_id"));
        d.setItemNumber(rs.getString("item_number"));
        d.setItemDesc(rs.getString("item_desc"));
        d.setUomName(rs.getString("uom_name"));
        d.setQty(rs.getBigDecimal("qty"));
        d.setOutletName(rs.getString("outlet_name"));
        d.setUsageDate(rs.getDate("usage_date"));
        return d;
    }
}
