import dao.ReportDAO;
import dao.UserDAO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Field;
import java.util.*;
import java.util.List;
import javax.swing.*;
import net.sf.jasperreports.view.JasperViewer;
import util.JasperReportService;
import util.SessionManager;
import util.Theme;
import view.FormLoginFrame;
import view.MainFrame;

/**
 * Helper otomatis untuk login 3 role (Superadmin, Auditor, Staff Outlet),
 * membuka seluruh menu yang diizinkan, serta menangkap area konten layar pada resolusi 2x.
 */
public class ScreenshotRunner {

    private static final int WIN_W = 1280;
    private static final double SCALE = 2.0;
    private static final File OUT_DIR = new File("laporan_bab4/screenshot");

    public static void main(String[] args) throws Exception {
        String pwd = System.getenv("AUDIT_TEST_PASS");
        if (pwd == null || pwd.isEmpty()) {
            System.err.println("ERROR: AUDIT_TEST_PASS env var not set.");
            System.exit(1);
        }
        OUT_DIR.mkdirs();

        runOnEdt(() -> Theme.setup());

        // 1. Capture Login screen
        captureLogin();

        // 2. Capture all 3 roles
        String[][] accounts = {
            {"superadmin", "dayendels", "Superadmin"},
            {"auditor", "auditor_hiro", "Auditor"},
            {"staff_outlet", "staff_pik", "Staff Outlet"}
        };

        for (String[] acc : accounts) {
            if (args.length > 0 && "--only-jasper".equals(args[0]) && !"superadmin".equals(acc[0])) continue;
            captureAccount(acc[0], acc[1], acc[2], pwd, args.length > 0 && "--only-jasper".equals(args[0]));
        }

        System.out.println("ALL SCREENSHOTS COMPLETED.");
        System.exit(0);
    }

    private static void captureLogin() throws Exception {
        final FormLoginFrame[] ref = new FormLoginFrame[1];
        runOnEdt(() -> {
            FormLoginFrame f = new FormLoginFrame();
            f.setSize(520, 560);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
            ref[0] = f;
        });
        Thread.sleep(500);
        runOnEdt(() -> {
            saveContent2x(ref[0], new File(OUT_DIR, "login.png"));
            ref[0].dispose();
        });
    }

    private static void captureAccount(String roleSlug, String username, String expectedRole, String pwd, boolean onlyJasper) throws Exception {
        UserDAO.LoginResult res = new UserDAO().login(username, pwd);
        if (res.user == null) {
            System.err.println("LOGIN FAILED for " + username + ": " + res.errorMessage);
            System.exit(2);
        }
        String actualRole = res.user.getRoleName();
        if (!expectedRole.equalsIgnoreCase(actualRole)) {
            System.err.println("ROLE MISMATCH for " + username + ": expected=" + expectedRole + ", actual=" + actualRole);
            System.exit(3);
        }
        System.out.println("Logged in: " + username + " (" + actualRole + ", outletId=" + res.user.getOutletId() + ")");

        SessionManager.get().login(res.user);
        final int targetH = "superadmin".equals(roleSlug) ? 738 : ("auditor".equals(roleSlug) ? 688 : 600);
        final MainFrame[] mfRef = new MainFrame[1];
        runOnEdt(() -> {
            MainFrame mf = new MainFrame();
            mf.setMinimumSize(new Dimension(1024, 560));
            mf.setSize(WIN_W, targetH);
            mf.setLocationRelativeTo(null);
            mf.setVisible(true);
            mfRef[0] = mf;
        });
        Thread.sleep(500);

        MainFrame mf = mfRef[0];
        if (onlyJasper) {
            captureJasperViewer(mf);
            runOnEdt(() -> {
                mf.dispose();
                SessionManager.get().logout();
            });
            return;
        }
        List<String> keys = getModuleKeys(mf);
        for (String key : keys) {
            if ("about".equals(key)) continue;
            runOnEdt(() -> mf.showModule(key));
            Thread.sleep(350);

            JPanel activePanel = getModulePanel(mf, key);
            JScrollPane outerSp = findOuterScrollPane(activePanel);

            if (outerSp == null) {
                runOnEdt(() -> saveContent2x(mf, new File(OUT_DIR, roleSlug + "_" + key + ".png")));
            } else {
                final int[] metrics = new int[2];
                runOnEdt(() -> {
                    JViewport vp = outerSp.getViewport();
                    vp.setViewPosition(new Point(0, 0));
                    mf.validate();
                    metrics[0] = vp.getViewSize().height;
                    metrics[1] = vp.getExtentSize().height;
                });
                Thread.sleep(200);

                if (metrics[0] <= metrics[1] + 120) {
                    runOnEdt(() -> saveContent2x(mf, new File(OUT_DIR, roleSlug + "_" + key + ".png")));
                } else {
                    runOnEdt(() -> saveContent2x(mf, new File(OUT_DIR, roleSlug + "_" + key + "_form.png")));
                    runOnEdt(() -> {
                        JViewport vp = outerSp.getViewport();
                        int maxY = Math.max(0, vp.getViewSize().height - vp.getExtentSize().height);
                        vp.setViewPosition(new Point(0, maxY));
                        mf.validate();
                    });
                    Thread.sleep(250);
                    runOnEdt(() -> saveContent2x(mf, new File(OUT_DIR, roleSlug + "_" + key + "_tabel.png")));
                }
            }

            if ("superadmin".equals(roleSlug) && "reports".equals(key)) {
                captureJasperViewer(mf);
            }
        }

        runOnEdt(() -> {
            mf.dispose();
            SessionManager.get().logout();
        });
        Thread.sleep(200);
    }

    private static void captureJasperViewer(MainFrame mf) throws Exception {
        Set<Window> before = new HashSet<>(Arrays.asList(Window.getWindows()));
        ReportDAO.ReportResult rr = new ReportDAO().loadReport("audit", -1, "", "");
        runOnEdt(() -> JasperReportService.showReport(
                mf, "report_audit.jrxml", "Laporan Hasil Audit",
                "Periode: Semua | Outlet: Semua Outlet",
                "Veydayen Fatzla Al Fiansyach", "Superadmin", rr.rows));
        Thread.sleep(900);

        Window viewerWin = null;
        for (Window w : Window.getWindows()) {
            if (!before.contains(w) && w.isVisible() && w instanceof JasperViewer) {
                viewerWin = w;
                break;
            }
        }
        if (viewerWin == null) {
            for (Window w : Window.getWindows()) {
                if (!before.contains(w) && w.isVisible() && w instanceof JFrame) {
                    viewerWin = w;
                    break;
                }
            }
        }
        if (viewerWin != null) {
            final Window vw = viewerWin;
            runOnEdt(() -> {
                vw.setSize(1020, 540);
                vw.setLocationRelativeTo(null);
                setJrViewerZoom(vw, 0.86f);
                vw.validate();
            });
            Thread.sleep(600);
            runOnEdt(() -> {
                saveContent2x(vw, new File(OUT_DIR, "superadmin_cetak_laporan_atas.png"));
                scrollJrViewerBottom(vw);
                vw.validate();
            });
            Thread.sleep(300);
            runOnEdt(() -> {
                saveContent2x(vw, new File(OUT_DIR, "superadmin_cetak_laporan_bawah.png"));
                vw.dispose();
            });
        } else {
            System.err.println("WARNING: JasperViewer window not detected!");
        }
    }

    private static void setJrViewerZoom(Container root, float zoom) {
        for (Component c : root.getComponents()) {
            if (c.getClass().getName().endsWith("JRViewer")) {
                try {
                    c.getClass().getMethod("setZoomRatio", float.class).invoke(c, zoom);
                } catch (Exception ignore) {}
                return;
            }
            if (c instanceof Container sub) {
                setJrViewerZoom(sub, zoom);
            }
        }
    }

    private static void scrollJrViewerBottom(Container root) {
        for (Component c : root.getComponents()) {
            if (c instanceof JScrollPane sp) {
                JViewport vp = sp.getViewport();
                int maxY = Math.max(0, vp.getViewSize().height - vp.getExtentSize().height);
                if (maxY > 0) {
                    vp.setViewPosition(new Point(0, maxY));
                    return;
                }
            }
            if (c instanceof Container sub) {
                scrollJrViewerBottom(sub);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static List<String> getModuleKeys(MainFrame mf) throws Exception {
        Field f = MainFrame.class.getDeclaredField("panels");
        f.setAccessible(true);
        Map<String, JPanel> map = (Map<String, JPanel>) f.get(mf);
        return new ArrayList<>(map.keySet());
    }

    @SuppressWarnings("unchecked")
    private static JPanel getModulePanel(MainFrame mf, String key) throws Exception {
        Field f = MainFrame.class.getDeclaredField("panels");
        f.setAccessible(true);
        Map<String, JPanel> map = (Map<String, JPanel>) f.get(mf);
        return map.get(key);
    }

    private static JScrollPane findOuterScrollPane(JPanel panel) {
        if (panel == null) return null;
        for (Component c : panel.getComponents()) {
            if (c instanceof JScrollPane sp) {
                return sp;
            }
        }
        return null;
    }

    private static void saveContent2x(Window win, File outFile) {
        JComponent cp = (win instanceof RootPaneContainer rpc && rpc.getContentPane() instanceof JComponent jc)
                ? jc : null;
        int w = cp != null && cp.getWidth() > 0 ? cp.getWidth() : win.getWidth();
        int h = cp != null && cp.getHeight() > 0 ? cp.getHeight() : win.getHeight();
        int iw = (int) Math.round(w * SCALE);
        int ih = (int) Math.round(h * SCALE);
        BufferedImage img = new BufferedImage(iw, ih, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.scale(SCALE, SCALE);
        if (cp != null) {
            cp.printAll(g2);
        } else {
            win.printAll(g2);
        }
        g2.dispose();
        try {
            javax.imageio.ImageIO.write(img, "png", outFile);
            System.out.println("SAVED: " + outFile.getPath() + " (" + iw + "x" + ih + ")");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void runOnEdt(Runnable r) throws Exception {
        if (SwingUtilities.isEventDispatchThread()) {
            r.run();
        } else {
            SwingUtilities.invokeAndWait(r);
        }
    }
}
