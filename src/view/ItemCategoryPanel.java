package view;

import dao.ItemCategoryDAO;
import java.util.ArrayList;
import java.util.List;
import model.ItemCategory;
import util.Fmt;

/**
 * Modul Item Category (meniru page/itemCategory.php).
 */
public class ItemCategoryPanel extends AbstractSimpleMasterPanel {

    private ItemCategoryDAO dao;

    private ItemCategoryDAO dao() {
        if (dao == null) dao = new ItemCategoryDAO();
        return dao;
    }

    public ItemCategoryPanel() {
        super(
            "Item Category",
            "Manage your item categories and their associated items here.",
            "New Category Registration",
            "Category Name",
            "e.g. Electronics, Office Supplies, Hardware...",
            "Add Category",
            "Existing Categories",
            "Search category name or ID...",
            "Category ID",
            "Category Name",
            "Edit Item Category",
            new String[][]{
                {"Hierarchy Rules", "Item categories organize inventory items into logical groupings for reporting and inventory audits."},
                {"Audit Trail", "Every modification to an Item Category is recorded with a timestamp and system logs."},
                {"Downstream Impact", "New categories become immediately available for Item Master categorization and tracking."}
            },
            false
        );
        loadData();
    }

    @Override protected int countRows(String search) { return dao().count(search); }

    @Override protected List<Object[]> fetchPage(String search, int limit, int offset) {
        List<Object[]> out = new ArrayList<>();
        for (ItemCategory c : dao().findPage(search, limit, offset)) {
            out.add(new Object[]{c.getItemCategoryId(), c.getItemCategoryName(), Fmt.timestamp(c.getCreatedAt())});
        }
        return out;
    }

    @Override protected void insertRow(String name) { dao().insert(name); }
    @Override protected void updateRow(int id, String name) { dao().update(id, name); }
    @Override protected void deleteRow(int id) { dao().delete(id); }
}
