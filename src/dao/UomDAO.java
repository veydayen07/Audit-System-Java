package dao;

import db.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Uom;

public class UomDAO {

    public int count(String search) {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = "SELECT COUNT(*) AS total FROM uom"
                + (hasSearch ? " WHERE uom_name LIKE ? OR uom_id LIKE ?" : "");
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

    public List<Uom> findPage(String search, int limit, int offset) {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = "SELECT * FROM uom"
                + (hasSearch ? " WHERE uom_name LIKE ? OR uom_id LIKE ?" : "")
                + " ORDER BY uom_id DESC LIMIT ? OFFSET ?";
        List<Uom> list = new ArrayList<>();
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

    public List<Uom> findAllOrderByName() {
        String sql = "SELECT * FROM uom ORDER BY uom_name";
        List<Uom> list = new ArrayList<>();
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
             PreparedStatement ps = c.prepareStatement("INSERT INTO uom (uom_name) VALUES (?)")) {
            ps.setString(1, name.trim());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menambah UOM: " + DBConnection.pesanError(e), e);
        }
    }

    public void update(int id, String name) {
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement("UPDATE uom SET uom_name=? WHERE uom_id=?")) {
            ps.setString(1, name.trim());
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengubah UOM: " + DBConnection.pesanError(e), e);
        }
    }

    public void delete(int id) {
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM uom WHERE uom_id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus UOM (kemungkinan masih dipakai di Master Item / Resep): " + DBConnection.pesanError(e), e);
        }
    }

    private Uom map(ResultSet rs) throws SQLException {
        Uom u = new Uom();
        u.setUomId(rs.getInt("uom_id"));
        u.setUomName(rs.getString("uom_name"));
        u.setCreatedAt(rs.getTimestamp("created_at"));
        u.setUpdatedAt(rs.getTimestamp("updated_at"));
        return u;
    }
}
