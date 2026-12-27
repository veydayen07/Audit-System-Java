package view;

import dao.OutletDAO;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import model.Outlet;
import util.Fmt;
import util.PdfExportUtil;
import util.Theme;

/**
 * Modul Outlets (meniru page/outlets.php dan reports/export_outlet_pdf.php).
 */
public class OutletsPanel extends AbstractSimpleMasterPanel {

    private OutletDAO dao;

    private OutletDAO dao() {
        if (dao == null) dao = new OutletDAO();
        return dao;
    }

    public OutletsPanel() {
        super(
            "Outlet",
            "Manage your outlets and their associated audit items here.",
            "New Outlet Registration",
            "Outlet Name",
            "e.g. Outlet Jakarta Pusat, Outlet Bandung...",
            "Add Outlet",
            "Existing Outlets",
            "Search outlet name or ID...",
            "Outlet ID",
            "Outlet Name",
            "Edit Outlet",
            new String[][]{
                {"Hierarchy Rules", "Outlets are the top-level location classification for audit items, receiving, sales, and stock on hand."},
                {"Audit Trail", "Every modification to an Outlet is recorded with a timestamp."},
                {"Downstream Impact", "New outlets become immediately available across Master Item, SOH, Receiving, Sales, and Audit."}
            },
            true
        );
        loadData();
    }

    @Override protected int countRows(String search) { return dao().count(search); }

    @Override protected List<Object[]> fetchPage(String search, int limit, int offset) {
        List<Object[]> out = new ArrayList<>();
        for (Outlet o : dao().findPage(search, limit, offset)) {
            out.add(new Object[]{o.getOutletId(), o.getOutletName(), Fmt.timestamp(o.getCreatedAt())});
        }
        return out;
    }

    @Override protected void insertRow(String name) { dao().insert(name); }
    @Override protected void updateRow(int id, String name) { dao().update(id, name); }
    @Override protected void deleteRow(int id) { dao().delete(id); }

    @Override
    protected void onExportPdf(String search) {
        try {
            JFileChooser fc = new JFileChooser();
            String defName = "Outlet_Report_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".pdf";
            fc.setSelectedFile(new File(defName));
            fc.setFileFilter(new FileNameExtensionFilter("PDF Documents (*.pdf)", "pdf"));
            if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
            File out = fc.getSelectedFile();
            if (!out.getName().toLowerCase().endsWith(".pdf")) {
                out = new File(out.getAbsolutePath() + ".pdf");
            }
            List<Outlet> rows = dao().findAllForExport(search);
            PdfExportUtil.exportOutlets(rows, search, out);
            Theme.showSuccess(this, "PDF berhasil diekspor ke:\n" + out.getAbsolutePath());
        } catch (Exception ex) {
            Theme.showError(this, "Gagal ekspor PDF: " + ex.getMessage());
        }
    }
}
