package dao;

import db.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Sales;

public class SalesDAO {

    private static final String WHERE_SEARCH =
            "WHERE no_invoice LIKE ? OR item_number LIKE ? OR item_description LIKE ?";

    public int count(String search) {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = "SELECT COUNT(*) AS total FROM sales" + (hasSearch ? " " + WHERE_SEARCH : "");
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

    public List<Sales> findPage(String search, int limit, int offset) {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = "SELECT * FROM sales"
                + (hasSearch ? " " + WHERE_SEARCH : "")
                + " ORDER BY sales_id DESC LIMIT ? OFFSET ?";
        List<Sales> list = new ArrayList<>();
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

    /**
     * Mengambil daftar unik item_number + item_description dari sales untuk dropdown Recipe.
     */
    public List<String[]> findDistinctMenuItems() {
        String sql = "SELECT DISTINCT item_number, item_description FROM sales ORDER BY item_number";
        List<String[]> list = new ArrayList<>();
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new String[]{rs.getString("item_number"), rs.getString("item_description")});
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    public void insert(Sales s) {
        String sql = "INSERT INTO sales (no_invoice, item_number, item_description, quantity, unit_price, extended_price, tanggal, outlet_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getNoInvoice());
            ps.setString(2, s.getItemNumber());
            ps.setString(3, s.getItemDescription());
            ps.setInt(4, s.getQuantity());
            ps.setBigDecimal(5, s.getUnitPrice());
            ps.setBigDecimal(6, s.getExtendedPrice());
            ps.setDate(7, s.getTanggal());
            ps.setObject(8, s.getOutletId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menambah Sales: " + DBConnection.pesanError(e), e);
        }
    }

    public void delete(int salesId) {
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM sales WHERE sales_id=?")) {
            ps.setInt(1, salesId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus Sales: " + DBConnection.pesanError(e), e);
        }
    }

    public int deleteAll() {
        try (Connection c = DBConnection.connect();
             Statement st = c.createStatement()) {
            return st.executeUpdate("DELETE FROM sales");
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus semua data Sales: " + DBConnection.pesanError(e), e);
        }
    }

    /**
     * Mengganti seluruh data sales di dalam 1 transaksi SQL (persis seperti importSales di sales.php).
     */
    public void replaceAllFromImport(List<Sales> rows) {
        String insertSql = "INSERT INTO sales (no_invoice, item_number, item_description, quantity, unit_price, extended_price, tanggal, outlet_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.connect()) {
            c.setAutoCommit(false);
            try (Statement st = c.createStatement();
                 PreparedStatement ps = c.prepareStatement(insertSql)) {
                st.executeUpdate("DELETE FROM sales");
                for (Sales s : rows) {
                    ps.setString(1, s.getNoInvoice());
                    ps.setString(2, s.getItemNumber());
                    ps.setString(3, s.getItemDescription());
                    ps.setInt(4, s.getQuantity());
                    ps.setBigDecimal(5, s.getUnitPrice());
                    ps.setBigDecimal(6, s.getExtendedPrice());
                    ps.setDate(7, s.getTanggal());
                    ps.setObject(8, s.getOutletId());
                    ps.addBatch();
                }
                ps.executeBatch();
                c.commit();
            } catch (Exception ex) {
                try { c.rollback(); } catch (SQLException ignored) {}
                throw new RuntimeException("Gagal mengimpor file sales: " + ex.getMessage(), ex);
            } finally {
                try { c.setAutoCommit(true); } catch (SQLException ignored) {}
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    private int bindSearch(PreparedStatement ps, String search) throws SQLException {
        String pat = DBConnection.polaCari(search);
        ps.setString(1, pat);
        ps.setString(2, pat);
        ps.setString(3, pat);
        return 4;
    }

    private Sales map(ResultSet rs) throws SQLException {
        Sales s = new Sales();
        s.setSalesId(rs.getInt("sales_id"));
        s.setNoInvoice(rs.getString("no_invoice"));
        s.setItemNumber(rs.getString("item_number"));
        s.setItemDescription(rs.getString("item_description"));
        s.setQuantity(rs.getInt("quantity"));
        s.setUnitPrice(rs.getBigDecimal("unit_price"));
        s.setExtendedPrice(rs.getBigDecimal("extended_price"));
        s.setTanggal(rs.getDate("tanggal"));
        return s;
    }
}
