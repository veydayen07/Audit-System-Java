package util;

import java.awt.Component;
import java.awt.Image;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import javax.imageio.ImageIO;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import net.sf.jasperreports.view.JasperViewer;

/**
 * Helper kompilasi JRXML dan tampilan Cetak/Print JasperViewer.
 */
public final class JasperReportService {

    private static final Map<String, JasperReport> CACHE = new HashMap<>();
    private static final Locale ID_LOCALE = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter PRINT_DATE_FMT =
            DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", ID_LOCALE);

    private JasperReportService() {}

    public static void showReport(Component parent, String jrxmlName, String title,
                                  String subtitle, String printerName, String printerRole,
                                  List<Map<String, ?>> rows) {
        try {
            JasperReport compiled = getCompiled(jrxmlName);
            Map<String, Object> params = new HashMap<>();
            params.put("REPORT_TITLE", title);
            params.put("REPORT_SUBTITLE", subtitle);
            params.put("PRINT_DATE", LocalDate.now().format(PRINT_DATE_FMT));
            params.put("PRINTER_NAME", printerName == null ? "" : printerName.trim());
            params.put("PRINTER_ROLE", printerRole == null ? "" : printerRole.trim());
            params.put("LOGO_IMAGE", loadLogoImage());

            List<Map<String, ?>> safeRows = rows == null ? Collections.emptyList() : rows;
            JRDataSource ds = new JRMapCollectionDataSource(safeRows);
            JasperPrint print = JasperFillManager.fillReport(compiled, params, ds);

            JasperViewer viewer = new JasperViewer(print, false);
            viewer.setTitle("Cetak/Print - " + title);
            viewer.setZoomRatio(0.75f);
            viewer.setLocationRelativeTo(parent);
            viewer.setVisible(true);
        } catch (Exception ex) {
            Theme.showError(parent, "Gagal membuka Cetak/Print laporan: " + ex.getMessage());
        }
    }

    private static Image loadLogoImage() {
        try (InputStream cp = JasperReportService.class.getResourceAsStream("/assets/logo-hiro-group.png")) {
            if (cp != null) {
                return ImageIO.read(cp);
            }
        } catch (Exception ignore) {}

        String[] candidates = {
            "assets/logo-hiro-group.png",
            "../assets/logo-hiro-group.png"
        };
        for (String path : candidates) {
            File f = new File(path);
            if (f.exists()) {
                try {
                    return ImageIO.read(f);
                } catch (Exception ignore) {}
            }
        }
        return null;
    }

    private static synchronized JasperReport getCompiled(String jrxmlName) throws Exception {
        if (CACHE.containsKey(jrxmlName)) {
            return CACHE.get(jrxmlName);
        }
        try (InputStream is = openTemplate(jrxmlName)) {
            if (is == null) {
                throw new IllegalStateException("Template laporan tidak ditemukan: " + jrxmlName);
            }
            JasperReport report = JasperCompileManager.compileReport(is);
            CACHE.put(jrxmlName, report);
            return report;
        }
    }

    private static InputStream openTemplate(String jrxmlName) throws Exception {
        InputStream cp = JasperReportService.class.getResourceAsStream("/reports/" + jrxmlName);
        if (cp != null) {
            return cp;
        }
        File f = new File("src/reports/" + jrxmlName);
        if (f.exists()) {
            return new FileInputStream(f);
        }
        return null;
    }
}
