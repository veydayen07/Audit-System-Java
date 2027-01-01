import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Menghasilkan ulang Use Case Diagram (300 DPI Portrait 1654x2160 px)
 * dengan posisi aktor Auditor di sisi kanan sesuai permintaan revisi.
 */
public class UseCaseDiagramUpdater {

    private static final int W = 1654;
    private static final int H = 2160;
    private static final File OUT = new File("laporan_bab4/diagrams/use_case.png");

    private static final Font F_HDR   = new Font("SansSerif", Font.BOLD, 40);
    private static final Font F_BODY  = new Font("SansSerif", Font.PLAIN, 38);
    private static final Stroke ST_BOX  = new BasicStroke(5.0f);
    private static final Stroke ST_LINE = new BasicStroke(4.5f);

    public static void main(String[] args) throws Exception {
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, W, H);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(Color.BLACK);

        // System boundary centered cleanly between left (Superadmin) and right (Staff Outlet & Auditor)
        int bx = 370, by = 50, bw = 820, bh = H - 100;
        g.setStroke(ST_BOX);
        g.drawRect(bx, by, bw, bh);
        drawCenteredText(g, "Sistem Audit Persediaan Hiro Group", bx, by + 18, bw, 55, F_HDR);

        String[] ucs = {
            "Masuk & Keluar (Login/Logout)",
            "Kelola Manajemen User & Role",
            "Lihat Dashboard KPI",
            "Kelola Master Item & Kategori",
            "Kelola Kelas, Outlet & UOM",
            "Kelola Receiving & Sales",
            "Kelola Recipe & Hitung Waste",
            "Kelola Stock on Hand",
            "Proses Audit Bulanan",
            "Cetak & Ekspor Laporan"
        };
        int ucW = 650, ucH = 140;
        int ucX = bx + (bw - ucW) / 2;
        int ucStartY = by + 100;
        int ucStep = 192;

        int[][] centers = new int[ucs.length][3];
        for (int i = 0; i < ucs.length; i++) {
            int uy = ucStartY + i * ucStep;
            drawOvalText(g, ucX, uy, ucW, ucH, F_BODY, ucs[i]);
            centers[i] = new int[]{ucX, ucX + ucW, uy + ucH / 2};
        }

        // Actors:
        // Left: Superadmin (centered vertically -> 0 crossings!)
        int[] saPos = {145, 960};
        // Right top: Staff Outlet (y near oval 0/1, connects to oval 0 and oval 7)
        // Wait: if Staff Outlet is at right-bottom (y=1560) vs right-top (y=260), let's place Auditor at mid-right (y=1150)
        // and Staff Outlet at far-right-top (x=1510, y=190) OR right-top/bottom with clean bus offsets so zero label clash!
        int[] soPos = {1485, 190};
        int[] auPos = {1455, 1180};

        drawActor(g, saPos[0], saPos[1], "Superadmin");
        drawActor(g, soPos[0], soPos[1], "Staff Outlet");
        drawActor(g, auPos[0], auPos[1], "Auditor");

        g.setStroke(ST_LINE);

        // Superadmin (left) -> ALL 10 ovals (0..9)
        int saHubX = 275, saHubY = saPos[1] + 55;
        g.drawLine(saPos[0] + 54, saHubY, saHubX, saHubY);
        for (int i = 0; i < ucs.length; i++) {
            g.drawLine(saHubX, saHubY, centers[i][0], centers[i][2]);
        }

        // Staff Outlet (right-top) -> Oval 0 (Login/Logout) & Oval 7 (Stock on Hand)
        int soHubX = 1365, soHubY = soPos[1] + 55;
        g.drawLine(soPos[0] - 54, soHubY, soHubX, soHubY);
        g.drawLine(soHubX, soHubY, centers[0][1], centers[0][2]);
        // Route Staff Outlet -> Oval 7 cleanly along x=1365 outer lane or straight without hitting Auditor head
        g.drawLine(soHubX, soHubY, 1345, centers[7][2] - 12);
        g.drawLine(1345, centers[7][2] - 12, centers[7][1], centers[7][2] - 8);

        // Auditor (right-lower) -> Ovals 0, 2, 3, 4, 5, 6, 7, 8, 9 (ALL except index 1 = Kelola Manajemen User & Role!)
        int auHubX = 1315, auHubY = auPos[1] + 55;
        g.drawLine(auPos[0] - 54, auHubY, auHubX, auHubY);
        for (int i = 0; i < ucs.length; i++) {
            if (i == 1) continue; // exclude Kelola Manajemen User & Role
            int targetY = (i == 7) ? centers[i][2] + 10 : centers[i][2];
            if (i == 0) {
                // Route cleanly via inner bus x=1260 up to oval 0 bottom-right so clearly distinct from oval 1 and Staff Outlet
                g.drawLine(auHubX, auHubY, 1255, auHubY);
                g.drawLine(1255, auHubY, 1255, centers[0][2] + 24);
                g.drawLine(1255, centers[0][2] + 24, centers[0][1] - 8, centers[0][2] + 20);
            } else {
                g.drawLine(auHubX, auHubY, centers[i][1], targetY);
            }
        }

        g.dispose();
        ImageIO.write(img, "png", OUT);
        System.out.println("USE CASE UPDATED: " + OUT.getPath() + " (" + W + "x" + H + ")");
    }

    private static void drawActor(Graphics2D g, int cx, int topY, String label) {
        g.setColor(Color.BLACK);
        g.setStroke(ST_BOX);
        int r = 34;
        g.drawOval(cx - r, topY, r * 2, r * 2);
        int neck = topY + r * 2;
        int hip = neck + 62;
        g.drawLine(cx, neck, cx, hip);
        g.drawLine(cx - 52, neck + 24, cx + 52, neck + 24);
        g.drawLine(cx, hip, cx - 44, hip + 56);
        g.drawLine(cx, hip, cx + 44, hip + 56);
        drawCenteredText(g, label, cx - 140, hip + 62, 280, 50, F_HDR);
    }

    private static void drawOvalText(Graphics2D g, int x, int y, int w, int h, Font f, String text) {
        g.setColor(Color.WHITE);
        g.fillOval(x, y, w, h);
        g.setColor(Color.BLACK);
        g.setStroke(ST_BOX);
        g.drawOval(x, y, w, h);
        String[] words = text.split(" ");
        java.util.List<String> lines = new java.util.ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (String w2 : words) {
            if (cur.length() + w2.length() + 1 > 24 && cur.length() > 0) {
                lines.add(cur.toString());
                cur = new StringBuilder(w2);
            } else {
                if (cur.length() > 0) cur.append(" ");
                cur.append(w2);
            }
        }
        if (cur.length() > 0) lines.add(cur.toString());
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics();
        int lh = fm.getHeight();
        int startY = y + (h - lines.size() * lh) / 2 + fm.getAscent();
        for (int i = 0; i < lines.size(); i++) {
            int sw = fm.stringWidth(lines.get(i));
            g.drawString(lines.get(i), x + (w - sw) / 2, startY + i * lh);
        }
    }

    private static void drawCenteredText(Graphics2D g, String text, int x, int y, int w, int h, Font f) {
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics();
        int sw = fm.stringWidth(text);
        int startY = y + (h - fm.getHeight()) / 2 + fm.getAscent();
        g.drawString(text, x + (w - sw) / 2, startY);
    }
}
