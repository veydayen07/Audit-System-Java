package view;

import dao.UomDAO;
import java.util.ArrayList;
import java.util.List;
import model.Uom;
import util.Fmt;

/**
 * Modul Unit of Measurement (meniru page/uom.php).
 */
public class UomPanel extends AbstractSimpleMasterPanel {

    private UomDAO dao;

    private UomDAO dao() {
        if (dao == null) dao = new UomDAO();
        return dao;
    }

    public UomPanel() {
        super(
            "Unit of Measurement",
            "Manage units of measurement (UOM) used for inventory tracking.",
            "New UOM Registration",
            "UOM Name",
            "e.g. Pcs, Box, Kg, Liter, Meter...",
            "Add UOM",
            "Existing Units of Measurement",
            "Search UOM name or ID...",
            "UOM ID",
            "UOM Name",
            "Edit UOM",
            new String[][]{
                {"Standardization", "Ensure standard units are defined to prevent confusion during stock counts and audit verifications."},
                {"Audit Trail", "Every modification to a UOM is recorded with a timestamp and system logs."},
                {"Downstream Impact", "Units of Measurement defined here are referenced across Item Master records and transaction logs."}
            },
            false
        );
        loadData();
    }

    @Override protected int countRows(String search) { return dao().count(search); }

    @Override protected List<Object[]> fetchPage(String search, int limit, int offset) {
        List<Object[]> out = new ArrayList<>();
        for (Uom u : dao().findPage(search, limit, offset)) {
            out.add(new Object[]{u.getUomId(), u.getUomName(), Fmt.timestamp(u.getCreatedAt())});
        }
        return out;
    }

    @Override protected void insertRow(String name) { dao().insert(name); }
    @Override protected void updateRow(int id, String name) { dao().update(id, name); }
    @Override protected void deleteRow(int id) { dao().delete(id); }
}
