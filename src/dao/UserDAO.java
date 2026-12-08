package dao;

import db.DBConnection;
import java.sql.*;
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
                    String hash = rs.getString("password");
                    if (verifyPhpCompatibleBcrypt(password, hash)) {
                        User u = new User();
                        u.setUserId(rs.getInt("user_id"));
                        u.setUsername(rs.getString("username"));
                        u.setPassword(hash);
                        u.setFullName(rs.getString("full_name"));
                        u.setRoleId(rs.getInt("role_id"));
                        u.setRoleName(rs.getString("role_name"));
                        int oid = rs.getInt("outlet_id");
                        u.setOutletId(rs.wasNull() ? null : oid);
                        u.setStatus(status);
                        return new LoginResult(u, null);
                    }
                }
            }
            return new LoginResult(null, "Username atau password salah.");
        } catch (SQLException e) {
            throw new RuntimeException("Login gagal: " + e.getMessage(), e);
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
            throw new RuntimeException("Gagal memeriksa username: " + e.getMessage(), e);
        }
    }

    /**
     * Registrasi akun baru dengan role Superadmin (role_id = 1) dan status Active,
     * persis seperti register.php.
     */
    public void registerSuperadmin(String fullName, String username, String plainPassword) {
        String hash = BCrypt.hashpw(plainPassword, BCrypt.gensalt(10));
        String sql = "INSERT INTO users (username, password, full_name, role_id, outlet_id, status) VALUES (?, ?, ?, 1, NULL, 'Active')";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, hash);
            ps.setString(3, fullName);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Terjadi kesalahan saat menyimpan data: " + e.getMessage(), e);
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
}
