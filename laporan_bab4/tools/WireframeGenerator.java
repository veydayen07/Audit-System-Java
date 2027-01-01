import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Menghasilkan 16 gambar rancangan layar (wireframe) hitam-putih 300 DPI
 * dengan lebar 1654 px (14 cm cetak) dan ukuran font minimum 35 px (>= 8.4 pt cetak).
 */
public class WireframeGenerator {

    private static final int W = 1654; // 14.0 cm @ 300 DPI (1 px = 0.24 pt)
    private static final File OUT_DIR = new File("laporan_bab4/wireframes");

    private static final Font F_TITLE = new Font("SansSerif", Font.BOLD, 42); // 10.1 pt
    private static final Font F_HDR   = new Font("SansSerif", Font.BOLD, 38); // 9.1 pt
    private static final Font F_BODY  = new Font("SansSerif", Font.PLAIN, 36); // 8.6 pt
    private static final Font F_BTN   = new Font("SansSerif", Font.BOLD, 35); // 8.4 pt
    private static final Font F_LBL   = new Font("SansSerif", Font.BOLD, 35); // 8.4 pt
    private static final Font F_SMALL = new Font("SansSerif", Font.PLAIN, 35); // 8.4 pt

    private static final Stroke ST_OUTER = new BasicStroke(5.0f);
    private static final Stroke ST_BOX   = new BasicStroke(3.5f);
    private static final Stroke ST_THIN  = new BasicStroke(2.5f);

    public static void main(String[] args) throws Exception {
        OUT_DIR.mkdirs();

        drawLogin();
        drawDashboard();
        drawMasterItem();
        drawSimpleMaster("wf_04_kategori_item.png", "Kategori Item", "+ Tambah Kategori", "NAMA KATEGORI", "+ Tambah", "Daftar Kategori Item", new String[]{"ID", "Nama Kategori", "Aksi"}, new String[][]{{"1", "Seafood", "[Edit][Hapus]"}, {"2", "Dry Goods", "[Edit][Hapus]"}});
        drawSimpleMaster("wf_05_kelas_item.png", "Kelas Item", "+ Tambah Kelas Item", "NAMA KELAS ITEM", "+ Tambah", "Daftar Kelas Item", new String[]{"ID", "Nama Kelas", "Aksi"}, new String[][]{{"1", "Sushi Fish", "[Edit][Hapus]"}, {"2", "Condiments", "[Edit][Hapus]"}});
        drawSimpleMaster("wf_06_outlet.png", "Outlet", "+ Tambah Outlet Baru", "NAMA OUTLET", "+ Tambah Outlet", "Daftar Outlet (Export PDF)", new String[]{"ID", "Nama Outlet", "Aksi"}, new String[][]{{"5", "Sushi Hiro Senopati", "[Edit][Hapus]"}, {"6", "Sushi Hiro PIK", "[Edit][Hapus]"}});
        drawSimpleMaster("wf_07_uom.png", "Satuan (UOM)", "+ Tambah Satuan (UOM)", "NAMA SATUAN (UOM)", "+ Tambah", "Daftar Satuan (UOM)", new String[]{"ID", "Nama UOM", "Aksi"}, new String[][]{{"1", "KG", "[Edit][Hapus]"}, {"2", "PACK", "[Edit][Hapus]"}});
        drawManajemenUser();
        drawManajemenRole();
        drawReceiving();
        drawSoh();
        drawRecipe();
        drawSales();
        drawAudit();
        drawLaporan();
        drawCetakLaporan();

        System.out.println("ALL 16 WIREFRAMES GENERATED.");
    }

    private static void drawLogin() throws Exception {
        int H = 1380;
        BufferedImage img = newCanvas(W, H);
        Graphics2D g = prep(img);

        drawWindowFrame(g, W, H, "Masuk - AuditSystem");

        int cw = 1120, ch = 1040;
        int cx = (W - cw) / 2, cy = 200;
        drawBox(g, cx, cy, cw, ch, ST_OUTER);

        drawCenteredText(g, "AuditSystem", cx, cy + 50, cw, 65, F_TITLE);
        drawCenteredText(g, "Portal Kepatuhan & Audit Perusahaan", cx, cy + 120, cw, 55, F_BODY);

        int fx = cx + 110, fw = cw - 220;
        drawLabeledInput(g, fx, cy + 230, fw, "USERNAME", "Username");
        drawLabeledInput(g, fx, cy + 430, fw, "PASSWORD", "********");

        drawBox(g, fx, cy + 630, 44, 44, ST_BOX);
        drawLeftText(g, "Ingat saya", fx + 64, cy + 625, 400, 54, F_BODY);

        drawButton(g, fx, cy + 730, fw, 96, "Masuk", true);

        g.setStroke(ST_THIN);
        g.drawLine(fx, cy + 890, fx + fw, cy + 890);
        drawCenteredText(g, "Akses Khusus Pengguna Terdaftar", cx, cy + 920, cw, 60, F_SMALL);

        g.dispose();
        savePng(img, "wf_01_login.png");
    }

    private static void drawDashboard() throws Exception {
        int H = 1620;
        BufferedImage img = newCanvas(W, H);
        Graphics2D g = prep(img);

        int[] area = drawAppShell(g, W, H, "Dashboard", "Laporan & Analitik Sistem");
        int x = area[0], y = area[1], w = area[2];

        drawButton(g, x + w - 410, y - 95, 410, 82, "Cetak / Export PDF", true);

        int kw = (w - 30) / 2, kh = 185;
        drawKpiCard(g, x, y, kw, kh, "Total Nilai Sales", "Rp 12.097");
        drawKpiCard(g, x + kw + 30, y, kw, kh, "Total Nilai Receiving", "Rp 97.357.911");
        y += kh + 26;
        drawKpiCard(g, x, y, kw, kh, "Data Audit", "14 Kunjungan");
        drawKpiCard(g, x + kw + 30, y, kw, kh, "Qty Stock on Hand", "2.214 Unit");
        y += kh + 36;

        drawBox(g, x, y, w, 240, ST_BOX);
        int fw = (w - 90) / 2;
        drawLabeledDropdown(g, x + 30, y + 20, fw, "MODUL LAPORAN", "Laporan Sales");
        drawButton(g, x + 60 + fw, y + 90, fw, 82, "Tampilkan Laporan", true);
        y += 276;

        drawTableBlock(g, x, y, w, "Detail Laporan Sales",
                new String[]{"No Invoice", "Item", "Qty", "Total Harga"},
                new int[]{28, 30, 14, 28},
                new String[][]{
                    {"SHPI26120001", "SUSHI ROLL BOX", "25", "Rp 125"},
                    {"SHBD26120001", "ICED OCHA", "10", "Rp 150"},
                    {"SHBB26120001", "TIGER ROLL", "3", "Rp 390"}
                });

        g.dispose();
        savePng(img, "wf_02_dashboard.png");
    }

    private static void drawMasterItem() throws Exception {
        int H = 1880;
        BufferedImage img = newCanvas(W, H);
        Graphics2D g = prep(img);

        int[] area = drawAppShell(g, W, H, "Master Item", "Kelola Data Master Item");
        int x = area[0], y = area[1], w = area[2];

        drawBox(g, x, y, w, 900, ST_BOX);
        drawLeftText(g, "+ Tambah Master Item Baru", x + 28, y + 16, w - 56, 56, F_HDR);

        int fw = (w - 90) / 2;
        drawLabeledInput(g, x + 30, y + 86, fw, "NOMOR ITEM", "ITM-XXX");
        drawLabeledInput(g, x + 60 + fw, y + 86, fw, "DESKRIPSI ITEM", "Nama bahan...");
        drawLabeledDropdown(g, x + 30, y + 256, fw, "KELAS ITEM", "-- Pilih Kelas --");
        drawLabeledDropdown(g, x + 60 + fw, y + 256, fw, "UOM DASAR / BELI", "-- Pilih UOM --");
        drawLabeledInput(g, x + 30, y + 426, fw, "BIAYA STANDAR / LIST", "0");
        drawLabeledDropdown(g, x + 60 + fw, y + 426, fw, "KATEGORI ITEM", "-- Pilih Kategori --");
        drawLabeledDropdown(g, x + 30, y + 596, w - 60, "OUTLET (MULTI-CHECKLIST + SEARCH)", "[v] Pilih Semua | Cari Outlet");
        drawButton(g, x + w - 390, y + 785, 360, 82, "+ Tambah Item", true);
        y += 935;

        drawTableBlock(g, x, y, w, "Daftar Master Item   [Export v: PDF / Excel]",
                new String[]{"No Item", "Deskripsi", "Outlet", "Aksi"},
                new int[]{18, 32, 28, 22},
                new String[][]{
                    {"ITM-021", "Tempura Flour 1Kg", "Senopati, PIK...", "[Edit][Hapus]"},
                    {"ITM-020", "Miso Paste 1Kg", "Semua Outlet", "[Edit][Hapus]"},
                    {"ITM-019", "Unagi Roasted", "PIK, Kokas...", "[Edit][Hapus]"}
                });

        g.dispose();
        savePng(img, "wf_03_master_item.png");
    }

    private static void drawSimpleMaster(String file, String menuTitle, String formTitle, String lbl, String btnText,
                                         String tblTitle, String[] cols, String[][] rows) throws Exception {
        int H = 1360;
        BufferedImage img = newCanvas(W, H);
        Graphics2D g = prep(img);

        int[] area = drawAppShell(g, W, H, menuTitle, menuTitle);
        int x = area[0], y = area[1], w = area[2];

        drawBox(g, x, y, w, 280, ST_BOX);
        drawLeftText(g, formTitle, x + 28, y + 18, w - 56, 54, F_HDR);
        drawLabeledInput(g, x + 30, y + 86, w - 410, lbl, "Masukkan data...");
        drawButton(g, x + w - 350, y + 152, 320, 84, btnText, true);
        y += 320;

        drawTableBlock(g, x, y, w, tblTitle, cols, new int[]{14, 58, 28}, rows);

        g.dispose();
        savePng(img, file);
    }

    private static void drawManajemenUser() throws Exception {
        int H = 1660;
        BufferedImage img = newCanvas(W, H);
        Graphics2D g = prep(img);

        int[] area = drawAppShell(g, W, H, "Manajemen User", "Manajemen User");
        int x = area[0], y = area[1], w = area[2];

        drawBox(g, x, y, w, 700, ST_BOX);
        drawLeftText(g, "+ Tambah User Baru", x + 28, y + 16, w - 56, 54, F_HDR);
        int fw = (w - 90) / 2;
        drawLabeledInput(g, x + 30, y + 84, fw, "NAMA LENGKAP", "Nama lengkap");
        drawLabeledInput(g, x + 60 + fw, y + 84, fw, "USERNAME", "Username");
        drawLabeledInput(g, x + 30, y + 254, fw, "PASSWORD", "Password");
        drawLabeledDropdown(g, x + 60 + fw, y + 254, fw, "ROLE", "-- Pilih Role --");
        drawLabeledDropdown(g, x + 30, y + 424, fw, "OUTLET", "-- Pilih Outlet --");
        drawLabeledDropdown(g, x + 60 + fw, y + 424, fw, "STATUS", "Active");
        drawButton(g, x + w - 380, y + 590, 350, 82, "+ Tambah User", true);
        y += 735;

        drawTableBlock(g, x, y, w, "Daftar User",
                new String[]{"Username", "Role", "Status", "Aksi"},
                new int[]{28, 26, 20, 26},
                new String[][]{
                    {"dayendels", "Superadmin", "Active", "[Edit][Hapus]"},
                    {"auditor_hiro", "Auditor", "Active", "[Edit][Hapus]"},
                    {"staff_pik", "Staff Outlet", "Active", "[Edit][Hapus]"}
                });

        g.dispose();
        savePng(img, "wf_08_manajemen_user.png");
    }

    private static void drawManajemenRole() throws Exception {
        drawSimpleMaster("wf_09_manajemen_role.png", "Manajemen Role", "+ Role Baru",
                "NAMA ROLE", "+ Tambah Role", "Daftar Role",
                new String[]{"ID", "Nama Role", "Aksi"},
                new String[][]{
                    {"1", "Superadmin", "[Edit][Hapus]"},
                    {"2", "Auditor", "[Edit][Hapus]"},
                    {"3", "Staff Outlet", "[Edit][Hapus]"}
                });
    }

    private static void drawReceiving() throws Exception {
        int H = 1860;
        BufferedImage img = newCanvas(W, H);
        Graphics2D g = prep(img);

        int[] area = drawAppShell(g, W, H, "Receiving", "Receiving (Penerimaan Barang)");
        int x = area[0], y = area[1], w = area[2];

        drawBox(g, x, y, w, 890, ST_BOX);
        drawLeftText(g, "+ Tambah Data Receiving Baru", x + 28, y + 16, w - 56, 54, F_HDR);
        int fw = (w - 90) / 2;
        drawLabeledInput(g, x + 30, y + 84, fw, "NO. POP RECEIPT / PO", "Nomor receipt");
        drawLabeledInput(g, x + 60 + fw, y + 84, fw, "TANGGAL RECEIPT", "YYYY-MM-DD");
        drawLabeledDropdown(g, x + 30, y + 254, fw, "NOMOR ITEM", "-- Pilih Nomor Item --");
        drawLabeledInput(g, x + 60 + fw, y + 254, fw, "DESKRIPSI ITEM", "Otomatis");
        drawLabeledInput(g, x + 30, y + 424, fw, "QTY DIKIRIM / DITAGIH", "0");
        drawLabeledInput(g, x + 60 + fw, y + 424, fw, "HARGA & TOTAL BIAYA", "0.00");
        drawLabeledDropdown(g, x + 30, y + 594, fw, "OUTLET", "-- Pilih Outlet --");
        drawLabeledInput(g, x + 60 + fw, y + 594, fw, "NAMA VENDOR", "Vendor");
        drawButton(g, x + w - 760, y + 780, 340, 82, "Impor Excel", false);
        drawButton(g, x + w - 400, y + 780, 370, 82, "+ Tambah Receiving", true);
        y += 925;

        drawTableBlock(g, x, y, w, "Daftar Receiving",
                new String[]{"No Receipt", "Item", "Qty", "Outlet"},
                new int[]{26, 30, 14, 30},
                new String[][]{
                    {"POP261201", "ITM-008 Salmon", "30", "Sushi Hiro Senopati"},
                    {"POP261202", "ITM-018 Roll Box", "400", "Sushi Hiro PIK"}
                });

        g.dispose();
        savePng(img, "wf_10_receiving.png");
    }

    private static void drawSoh() throws Exception {
        int H = 1660;
        BufferedImage img = newCanvas(W, H);
        Graphics2D g = prep(img);

        int[] area = drawAppShell(g, W, H, "Stock on Hand", "Stock on Hand (Transfer In / Out)");
        int x = area[0], y = area[1], w = area[2];

        drawBox(g, x, y, w, 700, ST_BOX);
        drawLeftText(g, "Transfer In / Transfer Out", x + 28, y + 16, w - 56, 54, F_HDR);
        int fw = (w - 90) / 2;
        drawLabeledDropdown(g, x + 30, y + 84, fw, "NOMOR ITEM", "-- Pilih Nomor Item --");
        drawLabeledInput(g, x + 60 + fw, y + 84, fw, "DESKRIPSI ITEM", "Otomatis");
        drawLabeledDropdown(g, x + 30, y + 254, fw, "OUTLET (TERFILTER)", "-- Pilih Outlet --");
        drawLabeledInput(g, x + 60 + fw, y + 254, fw, "STOK SAAT INI (SOH)", "0");
        drawLeftText(g, "TIPE TRANSAKSI", x + 30, y + 424, fw, 42, F_LBL);
        drawBox(g, x + 30, y + 474, fw, 86, ST_THIN);
        drawLeftText(g, "(o) Transfer In   ( ) Transfer Out", x + 40, y + 482, fw - 20, 70, F_SMALL);
        drawLabeledInput(g, x + 60 + fw, y + 424, fw, "QTY TRANSAKSI", "Qty Transfer");
        drawButton(g, x + w - 420, y + 590, 390, 82, "+ Proses Transfer", true);
        y += 735;

        drawTableBlock(g, x, y, w, "Daftar Stock on Hand",
                new String[]{"ID", "No Item", "Outlet", "Qty"},
                new int[]{12, 22, 46, 20},
                new String[][]{
                    {"70", "ITM-019", "Sushi Hiro PIK Pantjoran", "20"},
                    {"69", "ITM-018", "Sushi Hiro PIK Pantjoran", "350"},
                    {"55", "ITM-008", "Sushi Hiro PIK Pantjoran", "18"}
                });

        g.dispose();
        savePng(img, "wf_11_soh.png");
    }

    private static void drawRecipe() throws Exception {
        int H = 1660;
        BufferedImage img = newCanvas(W, H);
        Graphics2D g = prep(img);

        int[] area = drawAppShell(g, W, H, "Recipe", "Recipe & Perhitungan Waste");
        int x = area[0], y = area[1], w = area[2];

        drawBox(g, x, y, w, 700, ST_BOX);
        drawLeftText(g, "+ Tambah Recipe Baru", x + 28, y + 16, w - 56, 54, F_HDR);
        int fw = (w - 90) / 2;
        drawLabeledDropdown(g, x + 30, y + 84, fw, "KODE ITEM RESEP", "-- Pilih Kode Resep --");
        drawLabeledDropdown(g, x + 60 + fw, y + 84, fw, "ITEM (MASTER ITEM)", "-- Nomor Item --");
        drawLabeledInput(g, x + 30, y + 254, fw, "BERAT AWAL / AKHIR", "0.00");
        drawLabeledInput(g, x + 60 + fw, y + 254, fw, "WASTE (%)", "(Awal-Akhir)/Awal x 100");
        drawLabeledDropdown(g, x + 30, y + 424, fw, "UOM", "-- Pilih UOM --");
        drawButton(g, x + w - 380, y + 590, 350, 82, "+ Tambah Recipe", true);
        y += 735;

        drawTableBlock(g, x, y, w, "Daftar Recipe",
                new String[]{"Kode Resep", "No Item", "Waste %", "Aksi"},
                new int[]{24, 24, 20, 32},
                new String[][]{
                    {"SH00365", "ITM-021", "20%", "[Edit][Hapus]"},
                    {"SH00063", "ITM-020", "10%", "[Edit][Hapus]"},
                    {"SH00530", "ITM-018", "0%", "[Edit][Hapus]"}
                });

        g.dispose();
        savePng(img, "wf_12_recipe.png");
    }

    private static void drawSales() throws Exception {
        int H = 1660;
        BufferedImage img = newCanvas(W, H);
        Graphics2D g = prep(img);

        int[] area = drawAppShell(g, W, H, "Sales", "Sales (Penjualan)");
        int x = area[0], y = area[1], w = area[2];

        drawBox(g, x, y, w, 700, ST_BOX);
        drawLeftText(g, "+ Tambah Data Sales Baru", x + 28, y + 16, w - 56, 54, F_HDR);
        int fw = (w - 90) / 2;
        drawLabeledInput(g, x + 30, y + 84, fw, "NO. INVOICE", "Nomor invoice");
        drawLabeledInput(g, x + 60 + fw, y + 84, fw, "NOMOR & DESKRIPSI ITEM", "Kode menu");
        drawLabeledInput(g, x + 30, y + 254, fw, "QTY & HARGA SATUAN", "0");
        drawLabeledInput(g, x + 60 + fw, y + 254, fw, "TOTAL HARGA", "Qty x Harga");
        drawLabeledInput(g, x + 30, y + 424, fw, "TANGGAL", "YYYY-MM-DD");
        drawLabeledDropdown(g, x + 60 + fw, y + 424, fw, "OUTLET", "-- Pilih Outlet --");
        drawButton(g, x + w - 730, y + 590, 330, 82, "Impor Excel", false);
        drawButton(g, x + w - 380, y + 590, 350, 82, "+ Tambah Sales", true);
        y += 735;

        drawTableBlock(g, x, y, w, "Daftar Sales",
                new String[]{"No Invoice", "Menu", "Qty", "Total"},
                new int[]{28, 34, 14, 24},
                new String[][]{
                    {"SHPI26120001", "SUSHI ROLL BOX", "25", "125"},
                    {"SHBD26120001", "ICED OCHA", "10", "150"},
                    {"SHBB26120001", "TIGER ROLL", "3", "390"}
                });

        g.dispose();
        savePng(img, "wf_13_sales.png");
    }

    private static void drawAudit() throws Exception {
        int H = 1860;
        BufferedImage img = newCanvas(W, H);
        Graphics2D g = prep(img);

        int[] area = drawAppShell(g, W, H, "Audit", "Audit Bulanan & Rekonsiliasi");
        int x = area[0], y = area[1], w = area[2];

        drawBox(g, x, y, w, 890, ST_BOX);
        drawLeftText(g, "+ Tambah Audit Baru", x + 28, y + 16, w - 56, 54, F_HDR);
        int fw = (w - 90) / 2;
        drawLabeledDropdown(g, x + 30, y + 84, fw, "NAMA OUTLET", "-- Pilih Outlet --");
        drawLabeledDropdown(g, x + 60 + fw, y + 84, fw, "NOMOR ITEM", "-- Pilih Nomor Item --");
        drawLabeledInput(g, x + 30, y + 254, fw, "UOM / QTY BELI", "Otomatis");
        drawLabeledInput(g, x + 60 + fw, y + 254, fw, "PERIODE BULAN", "MM - YYYY");
        drawLabeledInput(g, x + 30, y + 424, fw, "SALDO AKHIR & RECEIVING", "Otomatis");
        drawLabeledInput(g, x + 60 + fw, y + 424, fw, "SALES (RECIPE)", "Otomatis");
        drawLabeledInput(g, x + 30, y + 594, fw, "PEMAKAIAN & WASTE", "Input manual");
        drawLabeledInput(g, x + 60 + fw, y + 594, fw, "SOH & AUDIT FISIK", "Hitung Selisih");
        drawButton(g, x + w - 430, y + 780, 400, 82, "+ Tambah Data Audit", true);
        y += 925;

        drawTableBlock(g, x, y, w, "Daftar Data Audit",
                new String[]{"Outlet", "No Item", "SOH", "Selisih"},
                new int[]{34, 22, 22, 22},
                new String[][]{
                    {"Sushi Hiro Senopati", "ITM-008", "24.5", "-0.5"},
                    {"Outlet Surabaya", "ITM-005", "7.0", "0"},
                    {"Sushi Hiro PIK", "ITM-018", "355", "-5"}
                });

        g.dispose();
        savePng(img, "wf_14_audit.png");
    }

    private static void drawLaporan() throws Exception {
        int H = 1860;
        BufferedImage img = newCanvas(W, H);
        Graphics2D g = prep(img);

        int[] area = drawAppShell(g, W, H, "Laporan", "Laporan & Grafik");
        int x = area[0], y = area[1], w = area[2];

        drawBox(g, x, y, w, 380, ST_BOX);
        drawLeftText(g, "Filter & Cetak/Print", x + 28, y + 16, w - 56, 54, F_HDR);
        int fw = (w - 90) / 2;
        drawLabeledDropdown(g, x + 30, y + 84, fw, "JENIS LAPORAN", "1. Laporan Hasil Audit");
        drawLabeledDropdown(g, x + 60 + fw, y + 84, fw, "OUTLET", "Semua Outlet");
        drawButton(g, x + w - 740, y + 270, 340, 82, "Tampilkan Data", false);
        drawButton(g, x + w - 370, y + 270, 340, 82, "Cetak/Print", true);
        y += 410;

        drawBox(g, x, y, w, 460, ST_BOX);
        drawLeftText(g, "Visualisasi Grafik (XChart)", x + 28, y + 16, w - 56, 54, F_HDR);
        int cw = (w - 90) / 2;
        drawBox(g, x + 30, y + 88, cw, 340, ST_THIN);
        drawCenteredText(g, "[Grafik Batang SOH vs Audit]", x + 30, y + 180, cw, 120, F_BODY);
        drawBox(g, x + 60 + cw, y + 88, cw, 340, ST_THIN);
        drawCenteredText(g, "[Diagram Pie Variance]", x + 60 + cw, y + 180, cw, 120, F_BODY);
        y += 490;

        drawTableBlock(g, x, y, w, "Tabel Laporan",
                new String[]{"Outlet", "No Item", "SOH", "Selisih"},
                new int[]{34, 22, 22, 22},
                new String[][]{
                    {"Sushi Hiro Senopati", "ITM-008", "24.5", "-0.5"},
                    {"Outlet Surabaya", "ITM-005", "7.0", "0"},
                    {"Sushi Hiro PIK", "ITM-018", "355", "-5"}
                });

        g.dispose();
        savePng(img, "wf_15_laporan.png");
    }

    private static void drawCetakLaporan() throws Exception {
        int H = 1520;
        BufferedImage img = newCanvas(W, H);
        Graphics2D g = prep(img);

        drawWindowFrame(g, W, H, "Cetak/Print - Laporan Hasil Audit (JasperViewer)");

        drawBox(g, 30, 120, W - 60, 90, ST_BOX);
        drawLeftText(g, "[Simpan] [Cetak] | [<] [>] [1] | [Zoom: 75% v]", 60, 130, W - 120, 70, F_BODY);

        int px = 60, py = 240, pw = W - 120, ph = H - 280;
        drawBox(g, px, py, pw, ph, ST_OUTER);

        drawBox(g, px + 36, py + 32, 160, 140, ST_BOX);
        drawCenteredText(g, "LOGO", px + 36, py + 62, 160, 80, F_BTN);

        drawCenteredText(g, "Hiro Group Indonesia", px + 220, py + 24, pw - 440, 56, F_TITLE);
        drawCenteredText(g, "Jl. Pluit Selatan Raya No.1 Lt.9, Jakarta Utara", px + 220, py + 82, pw - 440, 48, F_SMALL);
        drawCenteredText(g, "Telp. (021) 22677673 | Email: hello@hirogroup.co.id", px + 220, py + 128, pw - 440, 48, F_SMALL);
        drawRightText(g, "Dicetak tgl: DD/MM/YYYY", px + pw - 520, py + 185, 480, 48, F_SMALL);

        g.setStroke(ST_OUTER);
        g.drawLine(px + 30, py + 240, px + pw - 30, py + 240);

        drawCenteredText(g, "LAPORAN HASIL AUDIT", px, py + 258, pw, 54, F_HDR);

        drawTableBlock(g, px + 30, py + 330, pw - 60, "",
                new String[]{"Outlet", "No Item", "Periode", "SOH", "Audit", "Selisih"},
                new int[]{24, 16, 16, 14, 14, 16},
                new String[][]{
                    {"Senopati", "ITM-008", "2026-11", "24.5", "24", "-0.5"},
                    {"Surabaya", "ITM-005", "2026-11", "7", "7", "0"},
                    {"PIK", "ITM-018", "2026-11", "355", "350", "-5"}
                });

        int sy = py + ph - 260;
        drawLeftText(g, "Jakarta Utara, DD Bulan YYYY", px + 40, sy, 680, 48, F_SMALL);
        drawLeftText(g, "[Jabatan Penyetak],", px + 40, sy + 52, 680, 48, F_SMALL);
        drawLeftText(g, "[Nama Penyetak]", px + 40, sy + 175, 680, 48, F_SMALL);
        drawRightText(g, "Halaman 1", px + pw - 320, sy + 175, 280, 48, F_SMALL);

        g.dispose();
        savePng(img, "wf_16_cetak_laporan.png");
    }

    private static int[] drawAppShell(Graphics2D g, int w, int h, String activeNav, String pageTitle) {
        drawWindowFrame(g, w, h, "Audit System");

        int sbW = 370;
        drawBox(g, 20, 110, sbW, h - 135, ST_BOX);
        drawLeftText(g, "Audit System", 42, 130, sbW - 40, 56, F_HDR);

        String[] nav = {
            "Dashboard", "Master Item", "Kategori Item", "Kelas Item",
            "Outlet", "Satuan (UOM)", "Manajemen User", "Manajemen Role",
            "Receiving", "Stock on Hand", "Recipe", "Sales", "Audit", "Laporan"
        };
        int ny = 210;
        for (String item : nav) {
            if (item.equals(activeNav)) {
                drawBox(g, 32, ny, sbW - 24, 62, ST_BOX);
                drawLeftText(g, "> " + item, 46, ny + 4, sbW - 50, 54, F_LBL);
            } else {
                drawLeftText(g, item, 46, ny + 4, sbW - 50, 54, F_SMALL);
            }
            ny += 66;
        }
        g.drawLine(32, h - 115, 20 + sbW - 12, h - 115);
        drawLeftText(g, "Keluar", 46, h - 102, sbW - 50, 56, F_LBL);

        int cx = 20 + sbW + 24;
        int cw = w - cx - 24;
        drawBox(g, cx, 110, cw, 90, ST_BOX);
        drawRightText(g, "Dashboard | Tentang Kami | [Pengguna (Role)]", cx, 122, cw - 20, 66, F_SMALL);

        drawLeftText(g, pageTitle, cx, 224, cw - 420, 72, F_TITLE);

        return new int[]{cx, 320, cw};
    }

    private static void drawWindowFrame(Graphics2D g, int w, int h, String title) {
        drawBox(g, 10, 10, w - 20, h - 20, ST_OUTER);
        drawBox(g, 10, 10, w - 20, 86, ST_OUTER);
        drawLeftText(g, title, 34, 18, w - 260, 70, F_HDR);
        drawRightText(g, "[ _ ]  [ [] ]  [ X ]", w - 340, 18, 310, 70, F_HDR);
    }

    private static void drawKpiCard(Graphics2D g, int x, int y, int w, int h, String title, String value) {
        drawBox(g, x, y, w, h, ST_BOX);
        drawLeftText(g, title, x + 22, y + 18, w - 44, 52, F_LBL);
        drawLeftText(g, value, x + 22, y + 84, w - 44, 72, F_TITLE);
    }

    private static void drawLabeledInput(Graphics2D g, int x, int y, int w, String label, String placeholder) {
        drawLeftText(g, label, x, y, w, 46, F_LBL);
        drawBox(g, x, y + 52, w, 86, ST_BOX);
        drawLeftText(g, placeholder, x + 18, y + 58, w - 36, 74, F_BODY);
    }

    private static void drawLabeledDropdown(Graphics2D g, int x, int y, int w, String label, String placeholder) {
        drawLeftText(g, label, x, y, w, 46, F_LBL);
        drawBox(g, x, y + 52, w, 86, ST_BOX);
        drawLeftText(g, placeholder, x + 18, y + 58, w - 85, 74, F_BODY);
        drawRightText(g, "[v]", x + w - 80, y + 58, 65, 74, F_BTN);
    }

    private static void drawButton(Graphics2D g, int x, int y, int w, int h, String text, boolean primary) {
        drawBox(g, x, y, w, h, primary ? ST_OUTER : ST_BOX);
        drawCenteredText(g, text, x + 8, y, w - 16, h, F_BTN);
    }

    private static void drawTableBlock(Graphics2D g, int x, int y, int w, String title,
                                       String[] cols, int[] pctWidths, String[][] rows) {
        int headerY = y;
        if (title != null && !title.isEmpty()) {
            drawLeftText(g, title, x, y, w, 58, F_HDR);
            headerY = y + 66;
        }
        int rowH = 74;
        int totalH = (1 + rows.length) * rowH;
        drawBox(g, x, headerY, w, totalH, ST_BOX);

        g.setStroke(ST_BOX);
        g.drawLine(x, headerY + rowH, x + w, headerY + rowH);
        g.setStroke(ST_THIN);
        for (int r = 1; r < rows.length; r++) {
            g.drawLine(x, headerY + (r + 1) * rowH, x + w, headerY + (r + 1) * rowH);
        }
        int curX = x;
        for (int c = 0; c < cols.length; c++) {
            int cw = (c == cols.length - 1) ? (x + w - curX) : (w * pctWidths[c] / 100);
            if (c > 0) {
                g.setStroke(ST_THIN);
                g.drawLine(curX, headerY, curX, headerY + totalH);
            }
            drawLeftText(g, cols[c], curX + 12, headerY + 4, cw - 20, rowH - 8, F_LBL);
            for (int r = 0; r < rows.length; r++) {
                String val = c < rows[r].length ? rows[r][c] : "";
                drawLeftText(g, val, curX + 12, headerY + (r + 1) * rowH + 4, cw - 20, rowH - 8, F_SMALL);
            }
            curX += cw;
        }
    }

    private static void drawBox(Graphics2D g, int x, int y, int w, int h, Stroke st) {
        g.setColor(Color.WHITE);
        g.fillRect(x, y, w, h);
        g.setColor(Color.BLACK);
        g.setStroke(st);
        g.drawRect(x, y, w, h);
    }

    private static BufferedImage newCanvas(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, w, h);
        g.dispose();
        return img;
    }

    private static Graphics2D prep(BufferedImage img) {
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(Color.BLACK);
        return g;
    }

    private static void drawLeftText(Graphics2D g, String t, int x, int y, int w, int h, Font f) {
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics();
        int ty = y + (h - fm.getHeight()) / 2 + fm.getAscent();
        g.drawString(t, x, ty);
    }

    private static void drawRightText(Graphics2D g, String t, int x, int y, int w, int h, Font f) {
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics();
        int sw = fm.stringWidth(t);
        int ty = y + (h - fm.getHeight()) / 2 + fm.getAscent();
        g.drawString(t, x + w - sw, ty);
    }

    private static void drawCenteredText(Graphics2D g, String t, int x, int y, int w, int h, Font f) {
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics();
        int sw = fm.stringWidth(t);
        int ty = y + (h - fm.getHeight()) / 2 + fm.getAscent();
        g.drawString(t, x + (w - sw) / 2, ty);
    }

    private static void savePng(BufferedImage img, String name) throws Exception {
        File f = new File(OUT_DIR, name);
        ImageIO.write(img, "png", f);
        System.out.println("WIREFRAME: " + f.getPath() + " (" + img.getWidth() + "x" + img.getHeight() + ")");
    }
}
