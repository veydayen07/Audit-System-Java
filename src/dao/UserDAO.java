package dao;

import db.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.User;
import org.mindrot.jbcrypt.BCrypt;

/**
 * DAO untuk autentikasi (login.php) dan registrasi (register.php) pada tabel users & roles.
 */
public class UserDAO {

    public static class LoginResult {
        public final User user;
        public final String errorMessage;

        public LoginResult(User user, String errorMessage) {
            this.user = user;
            this.errorMessage = errorMessage;
        }
    }

    public LoginResult login(String username, String password) {
        String sql = "SELECT u.user_id, u.username, u.password, u.full_name, u.role_id, r.role_name, u.outlet_id, u.status "
                + "FROM users u LEFT JOIN roles r ON u.role_id = r.role_id "
                + "WHERE u.username = ? LIMIT 1";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String status = rs.getString("status");
                    if (!"Active".equalsIgnoreCase(status)) {
                        return new LoginResult(null, "Akun tidak aktif. Hubungi administrator.");
                    }
                    int outletId = rs.getInt("outlet_id");
                    boolean hasOutlet = !rs.wasNull();
                    String roleName = rs.getString("role_name");
                    String hash = rs.getString("password");
                    if (verifyPhpCompatibleBcrypt(password, hash)) {
                        int roleId = rs.getInt("role_id");
                        if (roleId < 1 || roleId > 3) {
                            return new LoginResult(null, "Role ini belum punya akses menu. Hubungi administrator.");
                        }
                        if ("Staff Outlet".equalsIgnoreCase(roleName) && !hasOutlet) {
                            return new LoginResult(null, "Akun Staff Outlet belum memiliki outlet.");
                        }
                        User u = new User();
                        u.setUserId(rs.getInt("user_id"));
                        u.setUsername(rs.getString("username"));
                        u.setPassword(hash);
                        u.setFullName(rs.getString("full_name"));
                        u.setRoleId(rs.getInt("role_id"));
                        u.setRoleName(roleName);
                        u.setOutletId(hasOutlet ? outletId : null);
                        u.setStatus(status);
                        return new LoginResult(u, null);
                    }
                }
            }
            return new LoginResult(null, "Username atau password salah.");
        } catch (SQLException e) {
            throw new RuntimeException("Login gagal: " + DBConnection.pesanError(e), e);
        }
    }

    public boolean isActive(int userId) {
        String sql = "SELECT 1 FROM users WHERE user_id = ? AND status = 'Active'";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException | RuntimeException e) {
            return true; // koneksi bermasalah, jangan keluarkan user
        }
    }

    public boolean usernameExists(String username) {
        String sql = "SELECT user_id FROM users WHERE username = ? LIMIT 1";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memeriksa username: " + DBConnection.pesanError(e), e);
        }
    }

    public boolean hasAnyUsers() {
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement("SELECT 1 FROM users LIMIT 1");
             ResultSet rs = ps.executeQuery()) {
            return rs.next();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memeriksa akun awal: " + DBConnection.pesanError(e), e);
        }
    }

    public int count(String search) {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = "SELECT COUNT(*) AS total FROM users u "
                + "LEFT JOIN roles r ON u.role_id = r.role_id "
                + "LEFT JOIN outlet o ON u.outlet_id = o.outlet_id "
                + (hasSearch ? "WHERE u.full_name LIKE ? OR u.username LIKE ? OR r.role_name LIKE ? "
                        + "OR o.outlet_name LIKE ? OR u.status LIKE ? OR u.user_id LIKE ?" : "");
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (hasSearch) {
                bindSearch(ps, search.trim(), 1);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("total") : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghitung user: " + DBConnection.pesanError(e), e);
        }
    }

    public List<User> findPage(String search, int limit, int offset) {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = "SELECT u.user_id, u.username, u.full_name, u.role_id, r.role_name, "
                + "u.outlet_id, o.outlet_name, u.status FROM users u "
                + "LEFT JOIN roles r ON u.role_id = r.role_id "
                + "LEFT JOIN outlet o ON u.outlet_id = o.outlet_id "
                + (hasSearch ? "WHERE (u.full_name LIKE ? OR u.username LIKE ? OR r.role_name LIKE ? "
                        + "OR o.outlet_name LIKE ? OR u.status LIKE ? OR u.user_id LIKE ?) " : "")
                + "ORDER BY u.user_id DESC LIMIT ? OFFSET ?";
        List<User> users = new ArrayList<>();
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            int idx = hasSearch ? bindSearch(ps, search.trim(), 1) : 1;
            ps.setInt(idx++, limit);
            ps.setInt(idx, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    users.add(mapUser(rs));
                }
            }
            return users;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil daftar user: " + DBConnection.pesanError(e), e);
        }
    }

    public void insert(String fullName, String username, String plainPassword,
            int roleId, Integer outletId, String status) {
        String hash = BCrypt.hashpw(plainPassword, BCrypt.gensalt(10));
        String sql = "INSERT INTO users (full_name, username, password, role_id, outlet_id, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, fullName.trim());
            ps.setString(2, username.trim());
            ps.setString(3, hash);
            ps.setInt(4, roleId);
            setNullableInt(ps, 5, outletId);
            ps.setString(6, status);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menambah user: " + DBConnection.pesanError(e), e);
        }
    }

    public void update(int userId, String fullName, String username, String plainPassword,
            int roleId, Integer outletId, String status) {
        boolean changePassword = plainPassword != null && !plainPassword.isEmpty();
        String sql = "UPDATE users SET full_name=?, username=?, role_id=?, outlet_id=?, status=?"
                + (changePassword ? ", password=?" : "") + " WHERE user_id=?";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            int idx = 1;
            ps.setString(idx++, fullName.trim());
            ps.setString(idx++, username.trim());
            ps.setInt(idx++, roleId);
            setNullableInt(ps, idx++, outletId);
            ps.setString(idx++, status);
            if (changePassword) {
                ps.setString(idx++, BCrypt.hashpw(plainPassword, BCrypt.gensalt(10)));
            }
            ps.setInt(idx, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengubah user: " + DBConnection.pesanError(e), e);
        }
    }

    public void delete(int userId) {
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM users WHERE user_id=?")) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus user: " + DBConnection.pesanError(e), e);
        }
    }

    /**
     * Registrasi akun baru dengan role Superadmin (role_id = 1) dan status Active,
     * persis seperti register.php.
     */
    public void registerSuperadmin(String fullName, String username, String plainPassword) {
        String hash = BCrypt.hashpw(plainPassword, BCrypt.gensalt(10));
        String sql = "INSERT INTO users (username, password, full_name, role_id, outlet_id, status) "
                + "SELECT ?, ?, ?, 1, NULL, 'Active' FROM DUAL "
                + "WHERE NOT EXISTS (SELECT 1 FROM users)";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, hash);
            ps.setString(3, fullName);
            if (ps.executeUpdate() == 0) {
                throw new IllegalStateException(
                        "A superadmin account already exists. Ask a superadmin to create your account.");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Terjadi kesalahan saat menyimpan data: " + DBConnection.pesanError(e), e);
        }
    }

    private boolean verifyPhpCompatibleBcrypt(String plain, String hash) {
        if (plain == null || hash == null || hash.isEmpty()) return false;
        // PHP password_hash() memakai prefix $2y$, jBCrypt memakai $2a$
        String normalized = hash.startsWith("$2y$") ? "$2a$" + hash.substring(4)
                : (hash.startsWith("$2b$") ? "$2a$" + hash.substring(4) : hash);
        try {
            return BCrypt.checkpw(plain, normalized);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private int bindSearch(PreparedStatement ps, String search, int startIndex) throws SQLException {
        String pattern = DBConnection.polaCari(search);
        for (int i = 0; i < 6; i++) {
            ps.setString(startIndex + i, pattern);
        }
        return startIndex + 6;
    }

    private void setNullableInt(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.INTEGER);
        } else {
            ps.setInt(index, value);
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setFullName(rs.getString("full_name"));
        user.setRoleId(rs.getInt("role_id"));
        user.setRoleName(rs.getString("role_name"));
        int outletId = rs.getInt("outlet_id");
        user.setOutletId(rs.wasNull() ? null : outletId);
        user.setOutletName(rs.getString("outlet_name"));
        user.setStatus(rs.getString("status"));
        return user;
    }
}
