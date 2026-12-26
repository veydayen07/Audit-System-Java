package view;

import dao.RoleDAO;
import java.util.ArrayList;
import java.util.List;
import model.Role;

public class RoleManagementPanel extends AbstractSimpleMasterPanel {

    private final RoleDAO dao = new RoleDAO();

    public RoleManagementPanel() {
        super(
            "Role Management",
            "Manage application roles used to authorize users.",
            "New Role",
            "Role Name",
            "e.g. Auditor",
            "Add Role",
            "Existing Roles",
            "Search role name or ID...",
            "Role ID",
            "Role Name",
            "Edit Role",
            null,
            false,
            false
        );
    }

    @Override protected int countRows(String search) {
        return dao.count(search);
    }

    @Override protected List<Object[]> fetchPage(String search, int limit, int offset) {
        List<Object[]> rows = new ArrayList<>();
        for (Role role : dao.findPage(search, limit, offset)) {
            rows.add(new Object[]{role.getRoleId(), role.getRoleName()});
        }
        return rows;
    }

    @Override protected void insertRow(String name) {
        dao.insert(name);
    }

    @Override protected void updateRow(int id, String name) {
        if (id <= 3) throw new IllegalArgumentException("Role bawaan tidak bisa diubah.");
        dao.update(id, name);
    }

    @Override protected void deleteRow(int id) {
        if (id <= 3) throw new IllegalArgumentException("Role bawaan tidak bisa dihapus.");
        dao.delete(id);
    }
}
