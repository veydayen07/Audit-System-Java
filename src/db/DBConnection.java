package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Koneksi JDBC ke database audit_db (sama dengan aplikasi PHP Audit-System).
 */
public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/audit_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta&zeroDateTimeBehavior=CONVERT_TO_NULL";
    private static final String USER = "root";
    private static final String PASS = "";

    public static String polaCari(String teks) {
        return "%" + teks.trim().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
    }

    public static Connection connect() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Driver MySQL tidak ditemukan: " + e.getMessage(), e);
        } catch (SQLException e) {
            throw new RuntimeException("Koneksi database audit_db gagal: " + e.getMessage(), e);
        }
    }

    public static String pesanError(SQLException e) {
        switch (e.getErrorCode()) {
            case 1062: return "data ini sudah ada.";
            case 1451: return "data ini masih dipakai di menu lain.";
            case 1406: return "isian terlalu panjang.";
            default: return e.getMessage();
        }
    }

    public static void main(String[] args) {
        try (Connection c = connect()) {
            System.out.println("DB connected: audit_db (" + c.getCatalog() + ")");
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }
}
