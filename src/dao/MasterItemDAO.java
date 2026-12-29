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
            + "m.outlet_id, COALESCE(GROUP_CONCAT(o.outlet_name ORDER BY o.outlet_name SEPARATOR ', '), '') AS outlet_name "
            + "FROM master_item m "
            + "LEFT JOIN item_class c ON m.itemclass_id = c.itemclass_id "
            + "LEFT JOIN uom bu ON m.base_uom_id = bu.uom_id "
            + "LEFT JOIN uom pu ON m.purch_uom_id = pu.uom_id "
            + "LEFT JOIN item_category cat ON m.item_category_id = cat.item_category_id "
            + "LEFT JOIN outlet o ON JSON_CONTAINS(m.outlet_id, CAST(o.outlet_id AS JSON)) ";

    private static final String WHERE_SEARCH =
            "WHERE m.item_number LIKE ? OR m.item_desc LIKE ? OR c.itemclass_name LIKE ? "
            + "OR cat.item_category_name LIKE ? OR o.outlet_name LIKE ? ";

    public int count(String search) {
        boolean hasSearch = search != null && !search.trim().isEmpty();
        String sql = "SELECT COUNT(DISTINCT m.item_id) AS total FROM master_item m "
                + "LEFT JOIN item_class c ON m.itemclass_id = c.itemclass_id "
                + "LEFT JOIN item_category cat ON m.item_category_id = cat.item_category_id "
                + "LEFT JOIN outlet o ON JSON_CONTAINS(m.outlet_id, CAST(o.outlet_id AS JSON)) "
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
        String sql = BASE_SELECT + (hasSearch ? WHERE_SEARCH : "") + "GROUP BY m.item_id ORDER BY m.item_id DESC LIMIT ? OFFSET ?";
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
        String sql = BASE_SELECT + (hasSearch ? WHERE_SEARCH : "") + "GROUP BY m.item_id ORDER BY m.item_id DESC";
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
        String sql = BASE_SELECT + "GROUP BY m.item_id ORDER BY m.item_number";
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
                ps.setString(11, toOutletIdsJson(m.getOutletIds()));
                ps.executeUpdate();

                int newItemId = -1;
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        newItemId = keys.getInt(1);
                    }
                }
                if (newItemId > 0 && !m.getOutletIds().isEmpty()) {
                    try (PreparedStatement sohPs = c.prepareStatement(sohSql)) {
                        for (int outletId : m.getOutletIds()) {
                            if (outletId > 0) {
                                sohPs.setInt(1, newItemId);
                                sohPs.setInt(2, outletId);
                                sohPs.addBatch();
                            }
                        }
                        sohPs.executeBatch();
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
        try (Connection c = DBConnection.connect()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(sql)) {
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
                ps.setString(11, toOutletIdsJson(m.getOutletIds()));
                ps.setInt(12, m.getItemId());
                ps.executeUpdate();

                if (!m.getOutletIds().isEmpty()) {
                    StringBuilder inPlaceholders = new StringBuilder();
                    for (int i = 0; i < m.getOutletIds().size(); i++) {
                        if (i > 0) inPlaceholders.append(",");
                        inPlaceholders.append("?");
                    }
                    try (PreparedStatement delSohPs = c.prepareStatement(
                            "DELETE FROM soh WHERE item_id = ? AND outlet_id NOT IN (" + inPlaceholders + ")")) {
                        delSohPs.setInt(1, m.getItemId());
                        for (int i = 0; i < m.getOutletIds().size(); i++) {
                            delSohPs.setInt(i + 2, m.getOutletIds().get(i));
                        }
                        delSohPs.executeUpdate();
                    }

                    try (PreparedStatement sohPs = c.prepareStatement(
                            "INSERT IGNORE INTO soh (item_id, outlet_id, qty, date_soh) VALUES (?, ?, 0.00, CURDATE())")) {
                        for (int outletId : m.getOutletIds()) {
                            if (outletId > 0) {
                                sohPs.setInt(1, m.getItemId());
                                sohPs.setInt(2, outletId);
                                sohPs.addBatch();
                            }
                        }
                        sohPs.executeBatch();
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

    public List<String> findConnectedFeatures(int itemId, String itemNumber) {
        List<String> info = new ArrayList<>();
        try (Connection c = DBConnection.connect()) {
            int soh = countByInt(c, "SELECT COUNT(*) FROM soh WHERE item_id = ?", itemId);
            int resep = countByInt(c, "SELECT COUNT(*) FROM resep WHERE item_id = ?", itemId);
            int audit = countByStr(c, "SELECT COUNT(*) FROM audit_visit WHERE item_number = ?", itemNumber);
            int recv = countByStr(c, "SELECT COUNT(*) FROM receiving WHERE item_number = ?", itemNumber);
            int sales = countByStr(c, "SELECT COUNT(*) FROM sales WHERE item_number = ?", itemNumber);

            info.add("Stock on Hand (SOH): " + soh + " data");
            info.add("Recipe & Bahan Baku (termasuk Report Recipe): " + resep + " data");
            info.add("Audit Visit (termasuk Report Hasil Audit): " + audit + " data");
            info.add("Receiving (termasuk Report Receiving): " + recv + " data");
            info.add("Sales (termasuk Report Sales): " + sales + " data");
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memeriksa keterhubungan item: " + DBConnection.pesanError(e), e);
        }
        return info;
    }

    public List<String> findConnectedFeaturesForOutlets(int itemId, String itemNumber, List<Integer> removedOutletIds) {
        List<String> info = new ArrayList<>();
        if (removedOutletIds == null || removedOutletIds.isEmpty()) {
            return info;
        }
        StringBuilder placeholders = new StringBuilder();
        for (int i = 0; i < removedOutletIds.size(); i++) {
            if (i > 0) placeholders.append(",");
            placeholders.append("?");
        }
        String inClause = "(" + placeholders + ")";
        try (Connection c = DBConnection.connect()) {
            int soh = countByIdAndOutlets(c, "SELECT COUNT(*) FROM soh WHERE item_id = ? AND outlet_id IN " + inClause, itemId, removedOutletIds);
            int audit = countByStrAndOutlets(c, "SELECT COUNT(*) FROM audit_visit WHERE item_number = ? AND outlet_id IN " + inClause, itemNumber, removedOutletIds);
            int recv = countByStrAndOutlets(c, "SELECT COUNT(*) FROM receiving WHERE item_number = ? AND outlet_id IN " + inClause, itemNumber, removedOutletIds);
            int resep = countByInt(c, "SELECT COUNT(*) FROM resep WHERE item_id = ?", itemId);

            info.add("Stock on Hand (SOH) yang akan terhapus otomatis: " + soh + " data");
            info.add("Audit Visit pada outlet terkait: " + audit + " data");
            info.add("Receiving pada outlet terkait: " + recv + " data");
            info.add("Recipe & Report Recipe & Bahan Baku: " + resep + " data resep terkait item ini");
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memeriksa keterhubungan outlet item: " + DBConnection.pesanError(e), e);
        }
        return info;
    }

    private int countByInt(Connection c, String sql, int val) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, val);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private int countByStr(Connection c, String sql, String val) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, val);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private int countByIdAndOutlets(Connection c, String sql, int itemId, List<Integer> outletIds) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            for (int i = 0; i < outletIds.size(); i++) {
                ps.setInt(i + 2, outletIds.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private int countByStrAndOutlets(Connection c, String sql, String itemNumber, List<Integer> outletIds) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, itemNumber);
            for (int i = 0; i < outletIds.size(); i++) {
                ps.setInt(i + 2, outletIds.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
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
        m.setOutletIds(parseOutletIdsJson(rs.getString("outlet_id")));
        m.setOutletName(rs.getString("outlet_name"));
        return m;
    }

    private String toOutletIdsJson(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return "[]";
        }
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Integer id : ids) {
            if (id != null && id > 0) {
                if (!first) sb.append(",");
                sb.append(id);
                first = false;
            }
        }
        sb.append("]");
        return sb.toString();
    }

    private List<Integer> parseOutletIdsJson(String raw) {
        List<Integer> ids = new ArrayList<>();
        if (raw == null) return ids;
        String s = raw.trim();
        if (s.isEmpty()) return ids;
        if (s.startsWith("[") && s.endsWith("]")) {
            s = s.substring(1, s.length() - 1).trim();
        }
        if (s.isEmpty()) return ids;
        for (String part : s.split(",")) {
            String p = part.trim().replace("\"", "");
            if (!p.isEmpty()) {
                try {
                    int id = Integer.parseInt(p);
                    if (id > 0 && !ids.contains(id)) {
                        ids.add(id);
                    }
                } catch (NumberFormatException ignore) {}
            }
        }
        return ids;
    }
}
