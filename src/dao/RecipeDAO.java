package dao;

import db.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Recipe;

public class RecipeDAO {

    private static final String WHERE_SEARCH =
            "WHERE r.item_resep_code LIKE ? OR r.resep_desc LIKE ? OR mi.item_number LIKE ? "
            + "OR mi.item_desc LIKE ? OR u.uom_name LIKE ?";

    public int count(String search) {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = "SELECT COUNT(*) AS total FROM resep r "
                + "LEFT JOIN master_item mi ON r.item_id = mi.item_id "
                + "LEFT JOIN uom u ON r.uom_id = u.uom_id "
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

    public List<Recipe> findPage(String search, int limit, int offset) {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = "SELECT r.resep_id, r.item_resep_code, r.resep_desc, r.item_id, mi.item_number, mi.item_desc, "
                + "r.final_weight, r.initial_weight, r.waste, r.uom_id, u.uom_name, "
                + "COALESCE(s.total_qty, 0) AS qty_sold, "
                + "(COALESCE(s.total_qty, 0) * r.initial_weight) AS ext_qty "
                + "FROM resep r "
                + "LEFT JOIN master_item mi ON r.item_id = mi.item_id "
                + "LEFT JOIN uom u ON r.uom_id = u.uom_id "
                + "LEFT JOIN (SELECT item_number, SUM(quantity) AS total_qty FROM sales GROUP BY item_number) s "
                + "ON r.item_resep_code = s.item_number "
                + (hasSearch ? WHERE_SEARCH + " " : "")
                + "ORDER BY r.resep_id DESC LIMIT ? OFFSET ?";
        List<Recipe> list = new ArrayList<>();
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

    public void insert(Recipe r) {
        String sql = "INSERT INTO resep (item_resep_code, resep_desc, item_id, initial_weight, final_weight, waste, uom_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, r.getItemResepCode());
            ps.setString(2, r.getResepDesc());
            ps.setInt(3, r.getItemId());
            ps.setBigDecimal(4, r.getInitialWeight());
            ps.setBigDecimal(5, r.getFinalWeight());
            ps.setBigDecimal(6, r.getWaste());
            ps.setInt(7, r.getUomId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menambah Recipe: " + DBConnection.pesanError(e), e);
        }
    }

    public void update(Recipe r) {
        String sql = "UPDATE resep SET item_resep_code=?, resep_desc=?, item_id=?, "
                + "initial_weight=?, final_weight=?, waste=?, uom_id=? WHERE resep_id=?";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, r.getItemResepCode());
            ps.setString(2, r.getResepDesc());
            ps.setInt(3, r.getItemId());
            ps.setBigDecimal(4, r.getInitialWeight());
            ps.setBigDecimal(5, r.getFinalWeight());
            ps.setBigDecimal(6, r.getWaste());
            ps.setInt(7, r.getUomId());
            ps.setInt(8, r.getResepId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengubah Recipe: " + DBConnection.pesanError(e), e);
        }
    }

    public void delete(int resepId) {
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM resep WHERE resep_id=?")) {
            ps.setInt(1, resepId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus Recipe: " + DBConnection.pesanError(e), e);
        }
    }

    public int deleteAll() {
        try (Connection c = DBConnection.connect();
             Statement st = c.createStatement()) {
            return st.executeUpdate("DELETE FROM resep");
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus semua data Recipe: " + DBConnection.pesanError(e), e);
        }
    }

    private int bindSearch(PreparedStatement ps, String search) throws SQLException {
        String pat = DBConnection.polaCari(search);
        for (int i = 1; i <= 5; i++) {
            ps.setString(i, pat);
        }
        return 6;
    }

    private Recipe map(ResultSet rs) throws SQLException {
        Recipe r = new Recipe();
        r.setResepId(rs.getInt("resep_id"));
        r.setItemResepCode(rs.getString("item_resep_code"));
        r.setResepDesc(rs.getString("resep_desc"));
        r.setItemId(rs.getInt("item_id"));
        r.setItemNumber(rs.getString("item_number"));
        r.setItemDesc(rs.getString("item_desc"));
        r.setInitialWeight(rs.getBigDecimal("initial_weight"));
        r.setFinalWeight(rs.getBigDecimal("final_weight"));
        r.setWaste(rs.getBigDecimal("waste"));
        r.setUomId(rs.getInt("uom_id"));
        r.setUomName(rs.getString("uom_name"));
        r.setQtySold(rs.getBigDecimal("qty_sold"));
        r.setExtQty(rs.getBigDecimal("ext_qty"));
        return r;
    }
}
