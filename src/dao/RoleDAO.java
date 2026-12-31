package dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import model.Role;

public class RoleDAO extends AbstractSimpleMasterDAO<Role> {

    public RoleDAO() {
        super("roles", "role_id", "role_name", "role_id, role_name", "role");
    }

    @Override
    protected Role map(ResultSet rs) throws SQLException {
        Role role = new Role();
        role.setRoleId(rs.getInt("role_id"));
        role.setRoleName(rs.getString("role_name"));
        return role;
    }
}
