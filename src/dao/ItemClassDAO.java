package dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import model.ItemClass;

public class ItemClassDAO extends AbstractSimpleMasterDAO<ItemClass> {

    public ItemClassDAO() {
        super("item_class", "itemclass_id", "itemclass_name", "*", "Item Class");
    }

    @Override
    protected ItemClass map(ResultSet rs) throws SQLException {
        ItemClass ic = new ItemClass();
        ic.setItemClassId(rs.getInt("itemclass_id"));
        ic.setItemClassName(rs.getString("itemclass_name"));
        ic.setCreatedAt(rs.getTimestamp("created_at"));
        ic.setUpdatedAt(rs.getTimestamp("updated_at"));
        return ic;
    }
}
