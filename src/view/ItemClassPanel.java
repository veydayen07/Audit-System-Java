package view;

import dao.ItemClassDAO;
import java.util.ArrayList;
import java.util.List;
import model.ItemClass;
import util.Fmt;

/**
 * Modul Item Class (meniru page/itemClass.php).
 */
public class ItemClassPanel extends AbstractSimpleMasterPanel {

    private ItemClassDAO dao;

    private ItemClassDAO dao() {
        if (dao == null) dao = new ItemClassDAO();
        return dao;
    }

    public ItemClassPanel() {
        super(
            "Kelas Item",
            "Kelola dan kelompokkan item audit berdasarkan struktur kelas item.",
            "Tambah Kelas Baru",
            "Nama Kelas Item",
            "cth. Bahan Baku, Perlengkapan, Aset...",
            "Tambah Kelas",
            "Daftar Kelas Item",
            "Cari nama atau ID kelas...",
            "ID Kelas",
            "Nama Kelas",
            "Edit Kelas Item",
            new String[][]{
                {"Hierarchy Rules", "Class names must be unique within the organization registry. Changes to class IDs require system administrator approval."},
                {"Audit Trail", "Every modification to an Item Class is recorded with a timestamp and modifying auditor."},
                {"Downstream Impact", "New classes become immediately available for Item Master categorization and Risk Assessment protocols."}
            },
            false
        );
        loadData();
    }

    @Override protected int countRows(String search) { return dao().count(search); }

    @Override protected List<Object[]> fetchPage(String search, int limit, int offset) {
        List<Object[]> out = new ArrayList<>();
        for (ItemClass c : dao().findPage(search, limit, offset)) {
            out.add(new Object[]{c.getItemClassId(), c.getItemClassName(), Fmt.timestamp(c.getCreatedAt())});
        }
        return out;
    }

    @Override protected void insertRow(String name) { dao().insert(name); }
    @Override protected void updateRow(int id, String name) { dao().update(id, name); }
    @Override protected void deleteRow(int id) { dao().delete(id); }
}
