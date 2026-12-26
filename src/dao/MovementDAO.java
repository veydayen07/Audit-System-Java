package dao;

import db.DBConnection;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Movement;

public class MovementDAO {

    private static final String WHERE_SEARCH =
            "WHERE mi.item_number LIKE ? OR mi.item_desc LIKE ? OR o.outlet_name LIKE ? "
            + "OR m.note LIKE ? OR m.remark LIKE ?";

    public int count(String search) {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = "SELECT COUNT(*) AS total FROM movement m "
                + "LEFT JOIN master_item mi ON m.item_id = mi.item_id "
                + "LEFT JOIN outlet o ON m.outlet_id = o.outlet_id "
                + (hasSearch ? WHERE_SEARCH : "");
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

    public List<Movement> findPage(String search, int limit, int offset) {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = "SELECT m.movement_id, m.item_id, m.outlet_id, m.start_date, m.end_date, "
                + "mi.item_number, mi.item_desc, m.qty, u.uom_name, m.note, m.remark, "
                + "mi.current_cost AS unit_cost, (mi.current_cost * m.qty) AS extended_cost, o.outlet_name "
                + "FROM movement m "
                + "LEFT JOIN master_item mi ON m.item_id = mi.item_id "
                + "LEFT JOIN uom u ON mi.base_uom_id = u.uom_id "
                + "LEFT JOIN outlet o ON m.outlet_id = o.outlet_id "
                + (hasSearch ? WHERE_SEARCH + " " : "")
                + "ORDER BY m.movement_id DESC LIMIT ? OFFSET ?";
        List<Movement> list = new ArrayList<>();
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

    public void insert(int itemId, int outletId, Date startDate, Date endDate,
                       BigDecimal qty, String note, String remark) {
        String sql = "INSERT INTO movement (item_id, outlet_id, start_date, end_date, qty, note, remark) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            ps.setInt(2, outletId);
            ps.setDate(3, startDate);
            ps.setDate(4, endDate);
            ps.setBigDecimal(5, qty);
            ps.setString(6, note);
            ps.setString(7, remark);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menambah Movement: " + DBConnection.pesanError(e), e);
        }
    }

    public void delete(int movementId) {
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM movement WHERE movement_id=?")) {
            ps.setInt(1, movementId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus Movement: " + DBConnection.pesanError(e), e);
        }
    }

    private int bindSearch(PreparedStatement ps, String search) throws SQLException {
        String pat = DBConnection.polaCari(search);
        for (int i = 1; i <= 5; i++) {
            ps.setString(i, pat);
        }
        return 6;
    }

    private Movement map(ResultSet rs) throws SQLException {
        Movement m = new Movement();
        m.setMovementId(rs.getInt("movement_id"));
        m.setItemId(rs.getInt("item_id"));
        m.setOutletId(rs.getInt("outlet_id"));
        m.setStartDate(rs.getDate("start_date"));
        m.setEndDate(rs.getDate("end_date"));
        m.setItemNumber(rs.getString("item_number"));
        m.setItemDesc(rs.getString("item_desc"));
        m.setQty(rs.getBigDecimal("qty"));
        m.setUomName(rs.getString("uom_name"));
        m.setNote(rs.getString("note"));
        m.setRemark(rs.getString("remark"));
        m.setUnitCost(rs.getBigDecimal("unit_cost"));
        m.setExtendedCost(rs.getBigDecimal("extended_cost"));
        m.setOutletName(rs.getString("outlet_name"));
        return m;
    }
}
