package view;

import dao.RoleDAO;
import java.util.ArrayList;
import java.util.List;
import model.Role;

public class RoleManagementPanel extends AbstractSimpleMasterPanel {

    private final RoleDAO dao = new RoleDAO();

    public RoleManagementPanel() {
        super(
            "Manajemen Role",
            "Kelola role aplikasi yang digunakan untuk hak akses pengguna.",
            "Role Baru",
            "Nama Role",
            "cth. Auditor",
            "Tambah Role",
            "Daftar Role",
            "Cari nama atau ID role...",
            "ID Role",
            "Nama Role",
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
