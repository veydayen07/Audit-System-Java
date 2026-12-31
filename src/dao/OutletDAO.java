package dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.Outlet;

public class OutletDAO extends AbstractSimpleMasterDAO<Outlet> {

    public OutletDAO() {
        super("outlet", "outlet_id", "outlet_name", "*", "Outlet");
    }

    public List<Outlet> findAllForExport(String search) {
        return findAllMatching(search);
    }

    public Map<String, Integer> findIdByName() {
        Map<String, Integer> ids = new HashMap<>();
        for (Outlet o : findAllOrderByName()) {
            ids.put(o.getOutletName().toLowerCase(), o.getOutletId());
        }
        return ids;
    }

    @Override
    protected Outlet map(ResultSet rs) throws SQLException {
        Outlet o = new Outlet();
        o.setOutletId(rs.getInt("outlet_id"));
        o.setOutletName(rs.getString("outlet_name"));
        o.setCreatedAt(rs.getTimestamp("created_at"));
        o.setUpdatedAt(rs.getTimestamp("updated_at"));
        return o;
    }
}
