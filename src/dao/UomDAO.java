package dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import model.Uom;

public class UomDAO extends AbstractSimpleMasterDAO<Uom> {

    public UomDAO() {
        super("uom", "uom_id", "uom_name", "*", "UOM", " (kemungkinan masih dipakai di Master Item / Resep)");
    }

    @Override
    protected Uom map(ResultSet rs) throws SQLException {
        Uom u = new Uom();
        u.setUomId(rs.getInt("uom_id"));
        u.setUomName(rs.getString("uom_name"));
        u.setCreatedAt(rs.getTimestamp("created_at"));
        u.setUpdatedAt(rs.getTimestamp("updated_at"));
        return u;
    }
}
