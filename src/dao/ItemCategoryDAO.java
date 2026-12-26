package dao;

import db.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.ItemCategory;

public class ItemCategoryDAO {

    public int count(String search) {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = "SELECT COUNT(*) AS total FROM item_category"
                + (hasSearch ? " WHERE item_category_name LIKE ? OR item_category_id LIKE ?" : "");
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (hasSearch) {
                String pat = DBConnection.polaCari(search);
                ps.setString(1, pat);
                ps.setString(2, pat);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("total") : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    public List<ItemCategory> findPage(String search, int limit, int offset) {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = "SELECT * FROM item_category"
                + (hasSearch ? " WHERE item_category_name LIKE ? OR item_category_id LIKE ?" : "")
                + " ORDER BY item_category_id DESC LIMIT ? OFFSET ?";
        List<ItemCategory> list = new ArrayList<>();
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            int idx = 1;
            if (hasSearch) {
                String pat = DBConnection.polaCari(search);
                ps.setString(idx++, pat);
                ps.setString(idx++, pat);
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

    public List<ItemCategory> findAllOrderByName() {
        String sql = "SELECT * FROM item_category ORDER BY item_category_name";
        List<ItemCategory> list = new ArrayList<>();
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    public void insert(String name) {
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement("INSERT INTO item_category (item_category_name) VALUES (?)")) {
            ps.setString(1, name.trim());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menambah Item Category: " + DBConnection.pesanError(e), e);
        }
    }

    public void update(int id, String name) {
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement("UPDATE item_category SET item_category_name=? WHERE item_category_id=?")) {
            ps.setString(1, name.trim());
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengubah Item Category: " + DBConnection.pesanError(e), e);
        }
    }

    public void delete(int id) {
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM item_category WHERE item_category_id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus Item Category: " + DBConnection.pesanError(e), e);
        }
    }

    private ItemCategory map(ResultSet rs) throws SQLException {
        ItemCategory cat = new ItemCategory();
        cat.setItemCategoryId(rs.getInt("item_category_id"));
        cat.setItemCategoryName(rs.getString("item_category_name"));
        cat.setCreatedAt(rs.getTimestamp("created_at"));
        cat.setUpdatedAt(rs.getTimestamp("updated_at"));
        return cat;
    }
}
