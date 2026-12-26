package dao;

import db.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Receiving;

public class ReceivingDAO {

    private static final String WHERE_SEARCH =
            "WHERE pop_receipt_number LIKE ? OR po_number LIKE ? OR item_number LIKE ? "
            + "OR item_description LIKE ? OR vendor_name LIKE ?";

    public int count(String search) {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = "SELECT COUNT(*) AS total FROM receiving" + (hasSearch ? " " + WHERE_SEARCH : "");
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

    public List<Receiving> findPage(String search, int limit, int offset) {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = "SELECT * FROM receiving"
                + (hasSearch ? " " + WHERE_SEARCH : "")
                + " ORDER BY receiving_id DESC LIMIT ? OFFSET ?";
        List<Receiving> list = new ArrayList<>();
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

    public void insert(Receiving r) {
        String sql = "INSERT INTO receiving ("
                + "pop_receipt_number, pop_type, receipt_date, po_number, item_number, "
                + "item_description, qty_shipped, qty_invoiced, u_of_m, unit_cost, "
                + "extended_cost, vendor_id, vendor_name, posting_status, posted_user_id, "
                + "item_class_code, clas_flag, item_category, qty_uom, outlet, qty_return, outlet_id"
                + ") VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bindInsert(ps, r);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menambah Receiving: " + DBConnection.pesanError(e), e);
        }
    }

    public void delete(int receivingId) {
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM receiving WHERE receiving_id=?")) {
            ps.setInt(1, receivingId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus Receiving: " + DBConnection.pesanError(e), e);
        }
    }

    public int deleteAll() {
        try (Connection c = DBConnection.connect();
             Statement st = c.createStatement()) {
            return st.executeUpdate("DELETE FROM receiving");
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus semua data Receiving: " + DBConnection.pesanError(e), e);
        }
    }

    /**
     * Mengganti seluruh data receiving di dalam 1 transaksi SQL (persis seperti importReceiving di receiving.php).
     */
    public void replaceAllFromImport(List<Receiving> rows) {
        String insertSql = "INSERT INTO receiving ("
                + "pop_receipt_number, pop_type, receipt_date, po_number, item_number, "
                + "item_description, qty_shipped, qty_invoiced, u_of_m, unit_cost, "
                + "extended_cost, vendor_id, vendor_name, posting_status, posted_user_id, "
                + "item_class_code, clas_flag, item_category, qty_uom, outlet, qty_return, outlet_id"
                + ") VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = DBConnection.connect()) {
            c.setAutoCommit(false);
            try (Statement st = c.createStatement();
                 PreparedStatement ps = c.prepareStatement(insertSql)) {
                st.executeUpdate("DELETE FROM receiving");
                for (Receiving r : rows) {
                    bindInsert(ps, r);
                    ps.addBatch();
                }
                ps.executeBatch();
                c.commit();
            } catch (Exception ex) {
                try { c.rollback(); } catch (SQLException ignored) {}
                throw new RuntimeException("Gagal mengimpor file receiving: " + ex.getMessage(), ex);
            } finally {
                try { c.setAutoCommit(true); } catch (SQLException ignored) {}
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    private void bindInsert(PreparedStatement ps, Receiving r) throws SQLException {
        ps.setString(1, r.getPopReceiptNumber());
        ps.setString(2, r.getPopType());
        ps.setDate(3, r.getReceiptDate());
        ps.setString(4, r.getPoNumber());
        ps.setString(5, r.getItemNumber());
        ps.setString(6, r.getItemDescription());
        ps.setBigDecimal(7, r.getQtyShipped());
        ps.setBigDecimal(8, r.getQtyInvoiced());
        ps.setString(9, r.getUOfM());
        ps.setBigDecimal(10, r.getUnitCost());
        ps.setBigDecimal(11, r.getExtendedCost());
        ps.setString(12, r.getVendorId());
        ps.setString(13, r.getVendorName());
        ps.setString(14, r.getPostingStatus());
        ps.setString(15, r.getPostedUserId());
        ps.setString(16, r.getItemClassCode());
        ps.setString(17, r.getClasFlag());
        ps.setString(18, r.getItemCategory());
        ps.setBigDecimal(19, r.getQtyUom());
        ps.setString(20, r.getOutlet());
        ps.setBigDecimal(21, r.getQtyReturn());
        ps.setObject(22, r.getOutletId());
    }

    private int bindSearch(PreparedStatement ps, String search) throws SQLException {
        String pat = DBConnection.polaCari(search);
        for (int i = 1; i <= 5; i++) {
            ps.setString(i, pat);
        }
        return 6;
    }

    private Receiving map(ResultSet rs) throws SQLException {
        Receiving r = new Receiving();
        r.setReceivingId(rs.getInt("receiving_id"));
        r.setPopReceiptNumber(rs.getString("pop_receipt_number"));
        r.setPopType(rs.getString("pop_type"));
        r.setReceiptDate(rs.getDate("receipt_date"));
        r.setPoNumber(rs.getString("po_number"));
        r.setItemNumber(rs.getString("item_number"));
        r.setItemDescription(rs.getString("item_description"));
        r.setQtyShipped(rs.getBigDecimal("qty_shipped"));
        r.setQtyInvoiced(rs.getBigDecimal("qty_invoiced"));
        r.setUOfM(rs.getString("u_of_m"));
        r.setUnitCost(rs.getBigDecimal("unit_cost"));
        r.setExtendedCost(rs.getBigDecimal("extended_cost"));
        r.setVendorId(rs.getString("vendor_id"));
        r.setVendorName(rs.getString("vendor_name"));
        r.setPostingStatus(rs.getString("posting_status"));
        r.setPostedUserId(rs.getString("posted_user_id"));
        r.setItemClassCode(rs.getString("item_class_code"));
        r.setClasFlag(rs.getString("clas_flag"));
        r.setItemCategory(rs.getString("item_category"));
        r.setQtyUom(rs.getBigDecimal("qty_uom"));
        r.setOutlet(rs.getString("outlet"));
        r.setQtyReturn(rs.getBigDecimal("qty_return"));
        return r;
    }
}
