package dao;

import db.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Role;

public class RoleDAO {

    public int count(String search) {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = "SELECT COUNT(*) AS total FROM roles"
                + (hasSearch ? " WHERE role_name LIKE ? OR role_id LIKE ?" : "");
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (hasSearch) {
                String pattern = DBConnection.polaCari(search);
                ps.setString(1, pattern);
                ps.setString(2, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("total") : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghitung role: " + DBConnection.pesanError(e), e);
        }
    }

    public List<Role> findPage(String search, int limit, int offset) {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = "SELECT role_id, role_name FROM roles"
                + (hasSearch ? " WHERE role_name LIKE ? OR role_id LIKE ?" : "")
                + " ORDER BY role_id DESC LIMIT ? OFFSET ?";
        List<Role> roles = new ArrayList<>();
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            int idx = 1;
            if (hasSearch) {
                String pattern = DBConnection.polaCari(search);
                ps.setString(idx++, pattern);
                ps.setString(idx++, pattern);
            }
            ps.setInt(idx++, limit);
            ps.setInt(idx, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    roles.add(map(rs));
                }
            }
            return roles;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil daftar role: " + DBConnection.pesanError(e), e);
        }
    }

    public List<Role> findAllOrderByName() {
        List<Role> roles = new ArrayList<>();
        String sql = "SELECT role_id, role_name FROM roles ORDER BY role_name";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                roles.add(map(rs));
            }
            return roles;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil role: " + DBConnection.pesanError(e), e);
        }
    }

    public void insert(String roleName) {
        String sql = "INSERT INTO roles (role_name) VALUES (?)";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, roleName.trim());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menambah role: " + DBConnection.pesanError(e), e);
        }
    }

    public void update(int roleId, String roleName) {
        String sql = "UPDATE roles SET role_name=? WHERE role_id=?";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, roleName.trim());
            ps.setInt(2, roleId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengubah role: " + DBConnection.pesanError(e), e);
        }
    }

    public void delete(int roleId) {
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM roles WHERE role_id=?")) {
            ps.setInt(1, roleId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus role: " + DBConnection.pesanError(e), e);
        }
    }

    private Role map(ResultSet rs) throws SQLException {
        Role role = new Role();
        role.setRoleId(rs.getInt("role_id"));
        role.setRoleName(rs.getString("role_name"));
        return role;
    }
}
