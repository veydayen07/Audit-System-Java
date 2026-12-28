package dao;

import db.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.MasterItem;

public class MasterItemDAO {

    private static final String BASE_SELECT =
            "SELECT m.item_id, m.item_number, m.item_desc, "
            + "m.itemclass_id, c.itemclass_name, "
            + "m.base_uom_id, bu.uom_name AS base_uom_name, "
            + "m.purch_uom_id, pu.uom_name AS purch_uom_name, "
            + "m.qty_purch_uom, m.standart_cost, m.current_cost, m.price_list, "
            + "m.item_category_id, cat.item_category_name, "
            + "m.outlet_id, o.outlet_name "
            + "FROM master_item m "
            + "LEFT JOIN item_class c ON m.itemclass_id = c.itemclass_id "
            + "LEFT JOIN uom bu ON m.base_uom_id = bu.uom_id "
            + "LEFT JOIN uom pu ON m.purch_uom_id = pu.uom_id "
            + "LEFT JOIN item_category cat ON m.item_category_id = cat.item_category_id "
            + "LEFT JOIN outlet o ON m.outlet_id = o.outlet_id ";

    private static final String WHERE_SEARCH =
            "WHERE m.item_number LIKE ? OR m.item_desc LIKE ? OR c.itemclass_name LIKE ? "
            + "OR cat.item_category_name LIKE ? OR o.outlet_name LIKE ? ";

    public int count(String search) {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = "SELECT COUNT(*) AS total FROM master_item m "
                + "LEFT JOIN item_class c ON m.itemclass_id = c.itemclass_id "
                + "LEFT JOIN item_category cat ON m.item_category_id = cat.item_category_id "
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

    public List<MasterItem> findPage(String search, int limit, int offset) {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = BASE_SELECT + (hasSearch ? WHERE_SEARCH : "") + "ORDER BY m.item_id DESC LIMIT ? OFFSET ?";
        List<MasterItem> list = new ArrayList<>();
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

    public List<MasterItem> findAllForExport(String search) {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = BASE_SELECT + (hasSearch ? WHERE_SEARCH : "") + "ORDER BY m.item_id DESC";
        List<MasterItem> list = new ArrayList<>();
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (hasSearch) {
                bindSearch(ps, search.trim());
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

    public List<MasterItem> findAllOrderByNumber() {
        String sql = BASE_SELECT + "ORDER BY m.item_number";
        List<MasterItem> list = new ArrayList<>();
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

    public void insert(MasterItem m) {
        String sql = "INSERT INTO master_item ("
                + "item_number, item_desc, itemclass_id, base_uom_id, purch_uom_id, "
                + "standart_cost, current_cost, qty_purch_uom, price_list, item_category_id, outlet_id"
                + ") VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        String sohSql = "INSERT IGNORE INTO soh (item_id, outlet_id, qty, date_soh) VALUES (?, ?, 0.00, CURDATE())";
        try (Connection c = DBConnection.connect()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, m.getItemNumber());
                ps.setString(2, m.getItemDesc());
                ps.setInt(3, m.getItemClassId());
                ps.setInt(4, m.getBaseUomId());
                ps.setInt(5, m.getPurchUomId());
                ps.setBigDecimal(6, m.getStandartCost());
                ps.setBigDecimal(7, m.getCurrentCost());
                ps.setInt(8, m.getQtyPurchUom());
                ps.setBigDecimal(9, m.getPriceList());
                ps.setInt(10, m.getItemCategoryId());
                ps.setInt(11, m.getOutletId());
                ps.executeUpdate();

                int newItemId = -1;
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        newItemId = keys.getInt(1);
                    }
                }
                if (newItemId > 0 && m.getOutletId() > 0) {
                    try (PreparedStatement sohPs = c.prepareStatement(sohSql)) {
                        sohPs.setInt(1, newItemId);
                        sohPs.setInt(2, m.getOutletId());
                        sohPs.executeUpdate();
                    }
                }
                c.commit();
            } catch (SQLException ex) {
                try {
                    c.rollback();
                } catch (SQLException ignore) {}
                throw ex;
            } finally {
                try {
                    c.setAutoCommit(true);
                } catch (SQLException ignore) {}
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menambah Master Item: " + DBConnection.pesanError(e), e);
        }
    }

    public void update(MasterItem m) {
        String sql = "UPDATE master_item SET "
                + "item_number=?, item_desc=?, itemclass_id=?, base_uom_id=?, purch_uom_id=?, "
                + "qty_purch_uom=?, standart_cost=?, current_cost=?, price_list=?, "
                + "item_category_id=?, outlet_id=? WHERE item_id=?";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            // Kode item di receiving ikut diganti
            try (PreparedStatement recv = c.prepareStatement("UPDATE receiving r "
                    + "JOIN master_item mi ON r.item_number = mi.item_number COLLATE utf8mb4_unicode_ci "
                    + "SET r.item_number = ? WHERE mi.item_id = ?")) {
                recv.setString(1, m.getItemNumber());
                recv.setInt(2, m.getItemId());
                recv.executeUpdate();
            }
            ps.setString(1, m.getItemNumber());
            ps.setString(2, m.getItemDesc());
            ps.setInt(3, m.getItemClassId());
            ps.setInt(4, m.getBaseUomId());
            ps.setInt(5, m.getPurchUomId());
            ps.setInt(6, m.getQtyPurchUom());
            ps.setBigDecimal(7, m.getStandartCost());
            ps.setBigDecimal(8, m.getCurrentCost());
            ps.setBigDecimal(9, m.getPriceList());
            ps.setInt(10, m.getItemCategoryId());
            ps.setInt(11, m.getOutletId());
            ps.setInt(12, m.getItemId());
            ps.executeUpdate();

            if (m.getOutletId() > 0) {
                try (PreparedStatement sohPs = c.prepareStatement(
                        "INSERT IGNORE INTO soh (item_id, outlet_id, qty, date_soh) VALUES (?, ?, 0.00, CURDATE())")) {
                    sohPs.setInt(1, m.getItemId());
                    sohPs.setInt(2, m.getOutletId());
                    sohPs.executeUpdate();
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengubah Master Item: " + DBConnection.pesanError(e), e);
        }
    }

    public void delete(int itemId) {
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM master_item WHERE item_id=?")) {
            ps.setInt(1, itemId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus Master Item: " + DBConnection.pesanError(e), e);
        }
    }

    private int bindSearch(PreparedStatement ps, String search) throws SQLException {
        String pat = DBConnection.polaCari(search);
        for (int i = 1; i <= 5; i++) {
            ps.setString(i, pat);
        }
        return 6;
    }

    private MasterItem map(ResultSet rs) throws SQLException {
        MasterItem m = new MasterItem();
        m.setItemId(rs.getInt("item_id"));
        m.setItemNumber(rs.getString("item_number"));
        m.setItemDesc(rs.getString("item_desc"));
        m.setItemClassId(rs.getInt("itemclass_id"));
        m.setItemClassName(rs.getString("itemclass_name"));
        m.setBaseUomId(rs.getInt("base_uom_id"));
        m.setBaseUomName(rs.getString("base_uom_name"));
        m.setPurchUomId(rs.getInt("purch_uom_id"));
        m.setPurchUomName(rs.getString("purch_uom_name"));
        m.setQtyPurchUom(rs.getInt("qty_purch_uom"));
        m.setStandartCost(rs.getBigDecimal("standart_cost"));
        m.setCurrentCost(rs.getBigDecimal("current_cost"));
        m.setPriceList(rs.getBigDecimal("price_list"));
        m.setItemCategoryId(rs.getInt("item_category_id"));
        m.setItemCategoryName(rs.getString("item_category_name"));
        m.setOutletId(rs.getInt("outlet_id"));
        m.setOutletName(rs.getString("outlet_name"));
        return m;
    }
}
