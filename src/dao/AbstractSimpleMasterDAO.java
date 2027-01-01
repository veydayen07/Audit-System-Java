package dao;

import db.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO dasar untuk tabel master sederhana (ID + Nama) guna menghilangkan duplikasi CRUD.
 */
public abstract class AbstractSimpleMasterDAO<T> {

    private final String tableName;
    private final String idColumn;
    private final String nameColumn;
    private final String selectColumns;
    private final String entityLabel;
    private final String deleteExtraHint;

    protected AbstractSimpleMasterDAO(String tableName, String idColumn, String nameColumn,
                                      String selectColumns, String entityLabel) {
        this(tableName, idColumn, nameColumn, selectColumns, entityLabel, "");
    }

    protected AbstractSimpleMasterDAO(String tableName, String idColumn, String nameColumn,
                                      String selectColumns, String entityLabel, String deleteExtraHint) {
        this.tableName = tableName;
        this.idColumn = idColumn;
        this.nameColumn = nameColumn;
        this.selectColumns = selectColumns;
        this.entityLabel = entityLabel;
        this.deleteExtraHint = deleteExtraHint == null ? "" : deleteExtraHint;
    }

    public int count(String search) {
        boolean hasSearch = hasText(search);
        String sql = "SELECT COUNT(*) AS total FROM " + tableName
                + (hasSearch ? " WHERE " + nameColumn + " LIKE ? OR " + idColumn + " LIKE ?" : "");
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (hasSearch) {
                String pat = DBConnection.polaCari(search);
                ps.setString(1, pat);
                ps.setString(2, pat);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("total") : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    public List<T> findPage(String search, int limit, int offset) {
        boolean hasSearch = hasText(search);
        String sql = "SELECT " + selectColumns + " FROM " + tableName
                + (hasSearch ? " WHERE " + nameColumn + " LIKE ? OR " + idColumn + " LIKE ?" : "")
                + " ORDER BY " + idColumn + " DESC LIMIT ? OFFSET ?";
        List<T> list = new ArrayList<>();
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            int idx = 1;
            if (hasSearch) {
                String pat = DBConnection.polaCari(search);
                ps.setString(idx++, pat);
                ps.setString(idx++, pat);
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

    protected List<T> findAllMatching(String search) {
        boolean hasSearch = hasText(search);
        String sql = "SELECT " + selectColumns + " FROM " + tableName
                + (hasSearch ? " WHERE " + nameColumn + " LIKE ? OR " + idColumn + " LIKE ?" : "")
                + " ORDER BY " + idColumn + " DESC";
        List<T> list = new ArrayList<>();
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (hasSearch) {
                String pat = DBConnection.polaCari(search);
                ps.setString(1, pat);
                ps.setString(2, pat);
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

    public List<T> findAllOrderByName() {
        String sql = "SELECT " + selectColumns + " FROM " + tableName + " ORDER BY " + nameColumn;
        List<T> list = new ArrayList<>();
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

    public void insert(String name) {
        String sql = "INSERT INTO " + tableName + " (" + nameColumn + ") VALUES (?)";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menambah " + entityLabel + ": " + DBConnection.pesanError(e), e);
        }
    }

    public void update(int id, String name) {
        String sql = "UPDATE " + tableName + " SET " + nameColumn + "=? WHERE " + idColumn + "=?";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengubah " + entityLabel + ": " + DBConnection.pesanError(e), e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM " + tableName + " WHERE " + idColumn + "=?";
        try (Connection c = DBConnection.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(
                    "Gagal menghapus " + entityLabel + deleteExtraHint + ": " + DBConnection.pesanError(e), e);
        }
    }

    private boolean hasText(String s) {
        return s != null && !s.trim().isEmpty();
    }

    protected abstract T map(ResultSet rs) throws SQLException;
}
