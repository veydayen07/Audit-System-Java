package model;

public class User {
    private int userId;
    private String username;
    private String password;
    private String fullName;
    private int roleId;
    private String roleName;
    private Integer outletId;
    private String outletName;
    private String status;

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public int getRoleId() { return roleId; }
    public void setRoleId(int roleId) { this.roleId = roleId; }

    public String getRoleName() { return roleName; }
    public void setRoleName(String roleName) { this.roleName = roleName; }

    public Integer getOutletId() { return outletId; }
    public void setOutletId(Integer outletId) { this.outletId = outletId; }

    public String getOutletName() { return outletName; }
    public void setOutletName(String outletName) { this.outletName = outletName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
