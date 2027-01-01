package dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import model.ItemCategory;

public class ItemCategoryDAO extends AbstractSimpleMasterDAO<ItemCategory> {

    public ItemCategoryDAO() {
        super("item_category", "item_category_id", "item_category_name", "*", "Item Category");
    }

    @Override
    protected ItemCategory map(ResultSet rs) throws SQLException {
        ItemCategory cat = new ItemCategory();
        cat.setItemCategoryId(rs.getInt("item_category_id"));
        cat.setItemCategoryName(rs.getString("item_category_name"));
        cat.setCreatedAt(rs.getTimestamp("created_at"));
        cat.setUpdatedAt(rs.getTimestamp("updated_at"));
        return cat;
    }
}
