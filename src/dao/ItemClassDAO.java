package dao;

import db.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.ItemClass;

public class ItemClassDAO {

    public int count(String search) {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = "SELECT COUNT(*) AS total FROM item_class"
                + (hasSearch ? " WHERE itemclass_name LIKE ? OR itemclass_id LIKE ?" : "");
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

    public List<ItemClass> findPage(String search, int limit, int offset) {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = "SELECT * FROM item_class"
                + (hasSearch ? " WHERE itemclass_name LIKE ? OR itemclass_id LIKE ?" : "")
                + " ORDER BY itemclass_id DESC LIMIT ? OFFSET ?";
        List<ItemClass> list = new ArrayList<>();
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

    public List<ItemClass> findAllOrderByName() {
        String sql = "SELECT * FROM item_class ORDER BY itemclass_name";
        List<ItemClass> list = new ArrayList<>();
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
             PreparedStatement ps = c.prepareStatement("INSERT INTO item_class (itemclass_name) VALUES (?)")) {
            ps.setString(1, name.trim());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menambah Item Class: " + DBConnection.pesanError(e), e);
        }
    }

    public void update(int id, String name) {
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement("UPDATE item_class SET itemclass_name=? WHERE itemclass_id=?")) {
            ps.setString(1, name.trim());
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengubah Item Class: " + DBConnection.pesanError(e), e);
        }
    }

    public void delete(int id) {
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM item_class WHERE itemclass_id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus Item Class: " + DBConnection.pesanError(e), e);
        }
    }

    private ItemClass map(ResultSet rs) throws SQLException {
        ItemClass ic = new ItemClass();
        ic.setItemClassId(rs.getInt("itemclass_id"));
        ic.setItemClassName(rs.getString("itemclass_name"));
        ic.setCreatedAt(rs.getTimestamp("created_at"));
        ic.setUpdatedAt(rs.getTimestamp("updated_at"));
        return ic;
    }
}
