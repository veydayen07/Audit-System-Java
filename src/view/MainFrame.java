package view;

import dao.UserDAO;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;
import util.Refreshable;
import util.SessionManager;
import util.Theme;

/**
 * Frame utama aplikasi (meniru index.php beserta sidebar, collapsible Master Data dropdown, top header, dan Logout).
 */
public class MainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Map<String, JPanel> panels = new LinkedHashMap<>();
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    private final JPanel masterSubMenu = new JPanel();
    private final JButton btnMasterToggle = createNavButton("Master Data   ▾", false);
    private boolean masterExpanded = true;

    private final JButton hdrDashboard = createHeaderLink("Dashboard");
    private final JButton hdrAbout = createHeaderLink("About us");
    private final JLabel lblUser = new JLabel();

    public MainFrame() {
        setTitle("Audit System");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1280, 720);
        setMinimumSize(new Dimension(1024, 640));
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);

        JPanel rightArea = new JPanel(new BorderLayout());
        rightArea.add(buildTopHeader(), BorderLayout.NORTH);

        registerModules();
        rightArea.add(contentPanel, BorderLayout.CENTER);
        add(rightArea, BorderLayout.CENTER);

        applyAuthorization();
        updateUserBadge();
        showModule(SessionManager.get().isStaffOutlet() ? "dataUsage" : "dashboard");
        int userId = SessionManager.get().getCurrentUser().getUserId();
        Timer cekStatus = new Timer(10000, null);
        cekStatus.addActionListener(e -> {
            if (!isDisplayable()) {
                cekStatus.stop();
            } else if (!new UserDAO().isActive(userId)) {
                cekStatus.stop();
                SessionManager.get().logout();
                new FormLoginFrame().setVisible(true);
                dispose();
            }
        });
        cekStatus.start();
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(235, 670));
        sidebar.setBackground(Theme.BG_SIDEBAR);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER_CARD));

        // Brand Header
        JPanel brand = new JPanel();
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setOpaque(false);
        brand.setBorder(BorderFactory.createEmptyBorder(20, 18, 16, 18));

        JLabel title = new JLabel("Audit System");
        title.setFont(Theme.font(Font.BOLD, 19));
        title.setForeground(Theme.PRIMARY);

        JLabel sub = new JLabel("Enterprise Compliance");
        sub.setFont(Theme.font(Font.PLAIN, 12));
        sub.setForeground(Theme.TEXT_MUTED);

        brand.add(title);
        brand.add(Box.createVerticalStrut(2));
        brand.add(sub);
        sidebar.add(brand, BorderLayout.NORTH);

        // Nav Menu List
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setOpaque(false);
        menu.setBorder(BorderFactory.createEmptyBorder(4, 10, 10, 10));

        addNavItem(menu, "dashboard", "Dashboard", false);

        // Collapsible Master Data dropdown
        btnMasterToggle.addActionListener(e -> {
            masterExpanded = !masterExpanded;
            masterSubMenu.setVisible(masterExpanded);
            btnMasterToggle.setText(masterExpanded ? "Master Data   ▾" : "Master Data   ▸");
            menu.revalidate();
            menu.repaint();
        });
        menu.add(btnMasterToggle);

        masterSubMenu.setLayout(new BoxLayout(masterSubMenu, BoxLayout.Y_AXIS));
        masterSubMenu.setOpaque(false);
        masterSubMenu.setBorder(BorderFactory.createEmptyBorder(2, 18, 4, 0));
        addNavItem(masterSubMenu, "masterItem", "Master Items", true);
        addNavItem(masterSubMenu, "itemCategory", "Item Category", true);
        addNavItem(masterSubMenu, "itemClass", "Item Class", true);
        addNavItem(masterSubMenu, "outlets", "Outlets", true);
        addNavItem(masterSubMenu, "uom", "Unit of Measure", true);
        addNavItem(masterSubMenu, "userManagement", "User Management", true);
        addNavItem(masterSubMenu, "roleManagement", "Role Management", true);
        menu.add(masterSubMenu);

        addNavItem(menu, "receiving", "Receiving", false);
        addNavItem(menu, "movement", "Movement", false);
        addNavItem(menu, "soh", "Stock on Hand", false);
        addNavItem(menu, "recipe", "Recipe", false);
        addNavItem(menu, "sales", "Sales", false);
        addNavItem(menu, "dataUsage", "Data Usage", false);
        addNavItem(menu, "audit", "Audit", false);
        addNavItem(menu, "reports", "Reports", false);
        addNavItem(menu, "about", "About us", false);

        JScrollPane menuScroll = new JScrollPane(menu);
        menuScroll.setBorder(BorderFactory.createEmptyBorder());
        menuScroll.setOpaque(false);
        menuScroll.getViewport().setOpaque(false);
        sidebar.add(menuScroll, BorderLayout.CENTER);

        // Bottom Logout
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER_CARD),
                BorderFactory.createEmptyBorder(10, 12, 14, 12)));

        JButton btnLogout = new JButton("Logout");
        btnLogout.setFont(Theme.font(Font.BOLD, 13));
        btnLogout.setForeground(Theme.DANGER_DARK);
        btnLogout.setBackground(Theme.BG_SIDEBAR);
        btnLogout.setHorizontalAlignment(SwingConstants.LEFT);
        btnLogout.setBorderPainted(false);
        btnLogout.setContentAreaFilled(false);
        btnLogout.setFocusPainted(false);
        btnLogout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogout.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        btnLogout.addActionListener(e -> {
            SessionManager.get().logout();
            new FormLoginFrame().setVisible(true);
            dispose();
        });
        footer.add(btnLogout, BorderLayout.CENTER);
        sidebar.add(footer, BorderLayout.SOUTH);

        return sidebar;
    }

    private JPanel buildTopHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setPreferredSize(new Dimension(1000, 50));
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_CARD),
                BorderFactory.createEmptyBorder(0, 24, 0, 24)));

        JPanel rightGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 12));
        rightGroup.setOpaque(false);

        hdrDashboard.addActionListener(e -> showModule("dashboard"));
        hdrAbout.addActionListener(e -> showModule("about"));

        lblUser.setFont(Theme.font(Font.BOLD, 12));
        lblUser.setForeground(Theme.PRIMARY);
        lblUser.setOpaque(true);
        lblUser.setBackground(Theme.PRIMARY_SOFT);
        lblUser.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        rightGroup.add(hdrDashboard);
        rightGroup.add(hdrAbout);
        rightGroup.add(lblUser);
        header.add(rightGroup, BorderLayout.EAST);
        return header;
    }

    private void registerModules() {
        SessionManager session = SessionManager.get();
        if (session.isStaffOutlet()) {
            addModule("soh", new StockOnHandPanel());
            addModule("dataUsage", new DataUsagePanel());
            return;
        }
        if (!session.isSuperadmin() && !session.isAuditor()) return;

        addModule("dashboard", new DashboardPanel());
        addModule("masterItem", new MasterItemPanel());
        addModule("itemCategory", new ItemCategoryPanel());
        addModule("itemClass", new ItemClassPanel());
        addModule("outlets", new OutletsPanel());
        addModule("uom", new UomPanel());
        if (session.isSuperadmin()) {
            addModule("userManagement", new UserManagementPanel());
            addModule("roleManagement", new RoleManagementPanel());
        }
        addModule("receiving", new ReceivingPanel());
        addModule("movement", new MovementPanel());
        addModule("soh", new StockOnHandPanel());
        addModule("recipe", new RecipePanel());
        addModule("sales", new SalesPanel());
        addModule("dataUsage", new DataUsagePanel());
        addModule("audit", new AuditPanel());
        addModule("reports", new ReportsPanel());
        addModule("about", new AboutUsPanel());
    }

    private void addModule(String key, JPanel panel) {
        panels.put(key, panel);
        contentPanel.add(panel, key);
    }

    private void addNavItem(JPanel parent, String key, String label, boolean subItem) {
        JButton b = createNavButton(label, subItem);
        b.addActionListener(e -> showModule(key));
        navButtons.put(key, b);
        parent.add(b);
        parent.add(Box.createVerticalStrut(2));
    }

    private JButton createNavButton(String label, boolean subItem) {
        JButton b = new JButton(label);
        b.setFont(Theme.font(Font.PLAIN, subItem ? 12 : 13));
        b.setForeground(Theme.SECONDARY);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(225, subItem ? 30 : 36));
        b.setPreferredSize(new Dimension(225, subItem ? 30 : 36));
        b.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 10));
        return b;
    }

    private JButton createHeaderLink(String text) {
        JButton b = new JButton(text);
        b.setFont(Theme.font(Font.PLAIN, 13));
        b.setForeground(Theme.TEXT_MUTED);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        return b;
    }

    public void showModule(String key) {
        if (!isModuleAllowed(key)) return;
        JPanel p = panels.get(key);
        if (p == null) return;

        cardLayout.show(contentPanel, key);
        if (p instanceof Refreshable) {
            ((Refreshable) p).refreshData();
        }

        // Auto-expand Master Data dropdown jika salah satu submenu dipilih
        if ("masterItem".equals(key) || "itemCategory".equals(key) || "itemClass".equals(key)
                || "outlets".equals(key) || "uom".equals(key)
                || "userManagement".equals(key) || "roleManagement".equals(key)) {
            masterExpanded = true;
            masterSubMenu.setVisible(true);
            btnMasterToggle.setText("Master Data   ▾");
        }

        for (Map.Entry<String, JButton> e : navButtons.entrySet()) {
            boolean active = e.getKey().equals(key);
            JButton b = e.getValue();
            b.setFont(Theme.font(active ? Font.BOLD : Font.PLAIN, b.getFont().getSize()));
            b.setForeground(active ? Theme.PRIMARY : Theme.SECONDARY);
            b.setOpaque(active);
            b.setContentAreaFilled(active);
            if (active) {
                b.setBackground(Theme.PRIMARY_SOFT);
                b.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 0, 4, Theme.PRIMARY),
                        BorderFactory.createEmptyBorder(6, 12, 6, 6)));
            } else {
                b.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 10));
            }
            b.repaint();
        }

        styleHeaderLink(hdrDashboard, "dashboard".equals(key));
        styleHeaderLink(hdrAbout, "about".equals(key));
    }

    private void styleHeaderLink(JButton b, boolean active) {
        b.setFont(Theme.font(active ? Font.BOLD : Font.PLAIN, 13));
        b.setForeground(active ? Theme.PRIMARY : Theme.TEXT_MUTED);
        b.setBorderPainted(active);
        b.setBorder(active
                ? BorderFactory.createMatteBorder(0, 0, 2, 0, Theme.PRIMARY)
                : BorderFactory.createEmptyBorder(2, 4, 2, 4));
    }

    private void updateUserBadge() {
        SessionManager sm = SessionManager.get();
        if (sm.isLoggedIn()) {
            String role = sm.getRoleName().isEmpty() ? "User" : sm.getRoleName();
            lblUser.setText(sm.getCurrentUser().getFullName() + " (" + role + ")");
        } else {
            lblUser.setText("Guest");
        }
    }

    private void applyAuthorization() {
        SessionManager session = SessionManager.get();
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            entry.getValue().setVisible(isModuleAllowed(entry.getKey()));
        }
        boolean canManageMasterData = session.isSuperadmin() || session.isAuditor();
        btnMasterToggle.setVisible(canManageMasterData);
        masterSubMenu.setVisible(canManageMasterData);
        hdrDashboard.setVisible(canManageMasterData);
        hdrAbout.setVisible(canManageMasterData);
    }

    private boolean isModuleAllowed(String key) {
        SessionManager session = SessionManager.get();
        if (!session.isLoggedIn()) return false;
        if (session.isStaffOutlet()) {
            return "dataUsage".equals(key) || "soh".equals(key);
        }
        if (!session.isSuperadmin() && !session.isAuditor()) return false;
        if ("userManagement".equals(key) || "roleManagement".equals(key)) return session.isSuperadmin();
        return true;
    }
}
