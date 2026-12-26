package dao;

import db.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.Outlet;

public class OutletDAO {

    public int count(String search) {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = "SELECT COUNT(*) AS total FROM outlet"
                + (hasSearch ? " WHERE outlet_name LIKE ? OR outlet_id LIKE ?" : "");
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

    public List<Outlet> findPage(String search, int limit, int offset) {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = "SELECT * FROM outlet"
                + (hasSearch ? " WHERE outlet_name LIKE ? OR outlet_id LIKE ?" : "")
                + " ORDER BY outlet_id DESC LIMIT ? OFFSET ?";
        List<Outlet> list = new ArrayList<>();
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

    public List<Outlet> findAllForExport(String search) {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = "SELECT * FROM outlet"
                + (hasSearch ? " WHERE outlet_name LIKE ? OR outlet_id LIKE ?" : "")
                + " ORDER BY outlet_id DESC";
        List<Outlet> list = new ArrayList<>();
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (hasSearch) {
                String pat = DBConnection.polaCari(search);
                ps.setString(1, pat);
                ps.setString(2, pat);
            }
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

    public List<Outlet> findAllOrderByName() {
        String sql = "SELECT * FROM outlet ORDER BY outlet_name";
        List<Outlet> list = new ArrayList<>();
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

    public Map<String, Integer> findIdByName() {
        Map<String, Integer> ids = new HashMap<>();
        for (Outlet o : findAllOrderByName()) {
            ids.put(o.getOutletName().toLowerCase(), o.getOutletId());
        }
        return ids;
    }

    public void insert(String name) {
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement("INSERT INTO outlet (outlet_name) VALUES (?)")) {
            ps.setString(1, name.trim());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menambah Outlet: " + DBConnection.pesanError(e), e);
        }
    }

    public void update(int id, String name) {
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement("UPDATE outlet SET outlet_name=? WHERE outlet_id=?")) {
            ps.setString(1, name.trim());
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengubah Outlet: " + DBConnection.pesanError(e), e);
        }
    }

    public void delete(int id) {
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM outlet WHERE outlet_id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus Outlet: " + DBConnection.pesanError(e), e);
        }
    }

    private Outlet map(ResultSet rs) throws SQLException {
        Outlet o = new Outlet();
        o.setOutletId(rs.getInt("outlet_id"));
        o.setOutletName(rs.getString("outlet_name"));
        o.setCreatedAt(rs.getTimestamp("created_at"));
        o.setUpdatedAt(rs.getTimestamp("updated_at"));
        return o;
    }
}
