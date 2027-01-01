package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Koneksi JDBC dan helper transaksi ke database audit_db.
 */
public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/audit_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta&zeroDateTimeBehavior=CONVERT_TO_NULL";
    private static final String USER = "root";
    private static final String PASS = "";

    @FunctionalInterface
    public interface SqlWork<T> {
        T execute(Connection c) throws SQLException;
    }

    @FunctionalInterface
    public interface SqlAction {
        void execute(Connection c) throws SQLException;
    }

    public static String polaCari(String teks) {
        if (teks == null) return "%%";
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

    /**
     * Menjalankan operasi SQL dalam satu transaksi dengan commit/rollback otomatis.
     */
    public static <T> T inTransaction(SqlWork<T> work) throws SQLException {
        try (Connection c = connect()) {
            c.setAutoCommit(false);
            try {
                T result = work.execute(c);
                c.commit();
                return result;
            } catch (SQLException | RuntimeException ex) {
                try {
                    c.rollback();
                } catch (SQLException ignore) {}
                throw ex;
            } finally {
                try {
                    c.setAutoCommit(true);
                } catch (SQLException ignore) {}
            }
        }
    }

    public static void inTransaction(SqlAction action) throws SQLException {
        inTransaction(c -> {
            action.execute(c);
            return null;
        });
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
