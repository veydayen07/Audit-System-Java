import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Menghasilkan diagram Dekomposisi Fungsi versi Portrait 300 DPI (lebar 1654 px = 14 cm cetak)
 * untuk halaman A4 normal (halaman 5), dengan ukuran teks cetak >= 8.6 pt.
 */
public class DecompDiagramGenerator {

    private static final int W = 1654; // 14.0 cm @ 300 DPI (1 px = 0.24 pt)
    private static final int H = 1960; // 16.59 cm @ 300 DPI (<= 18.8 cm batas tinggi Portrait)
    private static final File OUT = new File("laporan_bab4/diagrams/dekomposisi_fungsi.png");

    private static final Font F_TITLE = new Font("SansSerif", Font.BOLD, 42);   // ~10.08 pt
    private static final Font F_HDR   = new Font("SansSerif", Font.BOLD, 39);   // ~9.36 pt
    private static final Font F_BODY  = new Font("SansSerif", Font.PLAIN, 36);  // ~8.64 pt

    private static final Stroke ST_BOX  = new BasicStroke(5.0f);
    private static final Stroke ST_LINE = new BasicStroke(4.5f);

    public static void main(String[] args) throws Exception {
        OUT.getParentFile().mkdirs();
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, W, H);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(Color.BLACK);

        // Root node
        int rw = 1220, rh = 145;
        int rx = (W - rw) / 2, ry = 35;
        drawBoxText(g, rx, ry, rw, rh, F_TITLE,
                "SISTEM AUDIT PERSEDIAAN", "HIRO GROUP INDONESIA (JAVA SWING)");

        int trunkBottomY = ry + rh;
        int bus1Y = trunkBottomY + 65; // 245
        g.setStroke(ST_LINE);
        g.drawLine(W / 2, trunkBottomY, W / 2, bus1Y);

        // Row 1: 3 modules side-by-side (colW = 480, gap = 57 -> gap 1 at x=530..587, drop spine at x=558)
        int colW = 480, gap = 57, startX = 50;
        int mod1Y = bus1Y + 60; // 305
        int modH = 110;

        String[] row1Mods = {"Autentikasi", "Master Data", "Transaksi Stok"};
        String[][] row1Subs = {
            {"Masuk (Login)", "Otorisasi Role", "Keluar (Logout)"},
            {"Master Item", "Kategori & Kelas Item", "Outlet & Satuan (UOM)", "Manajemen User & Role"},
            {"Receiving", "Stock on Hand", "Recipe", "Sales"}
        };

        int c0 = startX + colW / 2;
        int c2 = startX + 2 * (colW + gap) + colW / 2;
        g.drawLine(c0, bus1Y, c2, bus1Y);

        for (int i = 0; i < 3; i++) {
            int cx = startX + i * (colW + gap);
            drawModuleTree(g, cx, mod1Y, colW, modH, bus1Y, row1Mods[i], row1Subs[i]);
        }

        // Clean vertical drop from bus1Y down through gap (x = 558) to bus2Y (y = 1110)
        int dropX = startX + colW + gap / 2; // 558
        int bus2Y = 1110;
        g.setStroke(ST_LINE);
        g.drawLine(dropX, bus1Y, dropX, bus2Y);

        // Row 2: 2 modules centered symmetrically below
        int row2ColW = 540;
        int row2X1 = 210;
        int row2X2 = 904;
        int mod2Y = bus2Y + 60; // 1170

        g.drawLine(row2X1 + row2ColW / 2, bus2Y, row2X2 + row2ColW / 2, bus2Y);
        drawModuleTree(g, row2X1, mod2Y, row2ColW, modH, bus2Y,
                "Audit Bulanan", new String[]{"Saldo Akhir (t-1)", "Rekonsiliasi SOH", "Selisih Audit"});
        drawModuleTree(g, row2X2, mod2Y, row2ColW, modH, bus2Y,
                "Laporan & Cetak", new String[]{"Dashboard KPI", "Grafik XChart", "Cetak JasperViewer", "Ekspor PDF / Excel"});

        g.dispose();
        ImageIO.write(img, "png", OUT);
        System.out.println("PORTRAIT DECOMP SAVED: " + OUT.getPath() + " (" + W + "x" + H + ")");
    }

    private static void drawModuleTree(Graphics2D g, int x, int modY, int w, int modH,
                                       int busY, String modName, String[] subs) {
        int midX = x + w / 2;
        drawArrow(g, midX, busY, midX, modY);
        drawBoxText(g, x, modY, w, modH, F_HDR, modName);

        int spineX = x + 28;
        int childX = x + 80;
        int childW = w - 80;
        int childH = 112;
        int childGap = 40;
        int firstChildY = modY + modH + 50;
        int lastChildMidY = firstChildY;

        for (int j = 0; j < subs.length; j++) {
            int cy = firstChildY + j * (childH + childGap);
            int midY = cy + childH / 2;
            lastChildMidY = midY;
            drawBoxText(g, childX, cy, childW, childH, F_BODY, wrapLines(subs[j], 19));
            drawArrow(g, spineX, midY, childX, midY);
        }
        g.setStroke(ST_LINE);
        g.drawLine(spineX, modY + modH, spineX, lastChildMidY);
    }

    private static void drawBoxText(Graphics2D g, int x, int y, int w, int h, Font f, String... lines) {
        g.setColor(Color.WHITE);
        g.fillRect(x, y, w, h);
        g.setColor(Color.BLACK);
        g.setStroke(ST_BOX);
        g.drawRect(x, y, w, h);
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics();
        int lh = fm.getHeight();
        int startY = y + (h - lines.length * lh) / 2 + fm.getAscent();
        for (int i = 0; i < lines.length; i++) {
            int sw = fm.stringWidth(lines[i]);
            g.drawString(lines[i], x + (w - sw) / 2, startY + i * lh);
        }
    }

    private static void drawArrow(Graphics2D g, int x1, int y1, int x2, int y2) {
        g.setStroke(ST_LINE);
        g.drawLine(x1, y1, x2, y2);
        double angle = Math.atan2(y2 - y1, x2 - x1);
        int len = 22;
        double a1 = angle - Math.PI / 7;
        double a2 = angle + Math.PI / 7;
        g.fillPolygon(
                new int[]{x2, (int) Math.round(x2 - len * Math.cos(a1)), (int) Math.round(x2 - len * Math.cos(a2))},
                new int[]{y2, (int) Math.round(y2 - len * Math.sin(a1)), (int) Math.round(y2 - len * Math.sin(a2))},
                3);
    }

    private static String[] wrapLines(String text, int maxChars) {
        if (text.length() <= maxChars) return new String[]{text};
        String[] words = text.split(" ");
        List<String> lines = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (String w : words) {
            if (cur.length() + w.length() + 1 > maxChars && cur.length() > 0) {
                lines.add(cur.toString());
                cur = new StringBuilder(w);
            } else {
                if (cur.length() > 0) cur.append(" ");
                cur.append(w);
            }
        }
        if (cur.length() > 0) lines.add(cur.toString());
        return lines.toArray(new String[0]);
    }
}
