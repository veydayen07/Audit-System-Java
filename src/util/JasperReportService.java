package util;

import java.awt.Component;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.*;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import net.sf.jasperreports.view.JasperViewer;

/**
 * Helper kompilasi JRXML dan tampilan JasperViewer.
 */
public final class JasperReportService {

    private static final Map<String, JasperReport> CACHE = new HashMap<>();

    private JasperReportService() {}

    public static void showReport(Component parent, String jrxmlName, String title,
                                  String subtitle, List<Map<String, ?>> rows) {
        try {
            JasperReport compiled = getCompiled(jrxmlName);
            Map<String, Object> params = new HashMap<>();
            params.put("REPORT_TITLE", title);
            params.put("REPORT_SUBTITLE", subtitle);

            List<Map<String, ?>> safeRows = rows == null ? Collections.emptyList() : rows;
            JRDataSource ds = new JRMapCollectionDataSource(safeRows);
            JasperPrint print = JasperFillManager.fillReport(compiled, params, ds);

            JasperViewer viewer = new JasperViewer(print, false);
            viewer.setTitle("JasperViewer");
            viewer.setZoomRatio(0.75f);
            viewer.setLocationRelativeTo(parent);
            viewer.setVisible(true);
        } catch (Exception ex) {
            Theme.showError(parent, "Gagal membuka JasperViewer: " + ex.getMessage());
        }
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
