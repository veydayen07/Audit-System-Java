package util;

import model.User;

public final class SessionManager {

    private static final SessionManager INSTANCE = new SessionManager();
    private User currentUser;

    private SessionManager() {}

    public static SessionManager get() { return INSTANCE; }

    public void login(User user) { this.currentUser = user; }
    public void logout() { this.currentUser = null; }

    public User getCurrentUser() { return currentUser; }
    public boolean isLoggedIn() { return currentUser != null; }

    public String getRoleName() {
        return currentUser == null ? "" : currentUser.getRoleName();
    }

    public boolean isSuperadmin() {
        return currentUser != null && currentUser.getRoleId() == 1;
    }

    public boolean isAuditor() {
        return currentUser != null && currentUser.getRoleId() == 2;
    }

    public boolean isStaffOutlet() {
        return currentUser != null && currentUser.getRoleId() == 3;
    }

    public Integer getOutletId() {
        return currentUser == null ? null : currentUser.getOutletId();
    }

    public String getFullName() {
        return currentUser == null ? "" : currentUser.getFullName();
    }
}
