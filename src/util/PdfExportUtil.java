package util;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import model.MasterItem;
import model.Outlet;

/**
 * Ekspor laporan PDF menggunakan iTextPDF (meniru reports/export_master_item_pdf.php,
 * reports/export_outlet_pdf.php, dan Print/Export Report pada dashboard.php).
 */
public final class PdfExportUtil {

    private static final BaseColor HEADER_BLUE = new BaseColor(0x00, 0x33, 0xCC);
    private static final BaseColor ALT_ROW     = new BaseColor(0xF8, 0xFA, 0xFC);
    private static final BaseColor BORDER_GRAY = new BaseColor(0xE2, 0xE8, 0xF0);
    private static final BaseColor TEXT_DARK   = new BaseColor(0x1E, 0x29, 0x3B);
    private static final BaseColor TEXT_MUTED  = new BaseColor(0x64, 0x74, 0x8B);

    private PdfExportUtil() {}

    public static File exportMasterItems(List<MasterItem> rows, String search, File outFile) throws Exception {
        Document doc = new Document(PageSize.A4.rotate(), 24, 24, 24, 24);
        PdfWriter.getInstance(doc, new FileOutputStream(outFile));
        doc.open();

        addBanner(doc, "Master Item Report", "Audit System — Master Item Data Export");
        addMetaRow(doc, rows.size() + " items", search, "Master Item Listing");

        float[] widths = {3f, 9f, 15f, 9f, 7f, 7f, 5f, 8f, 8f, 8f, 10f, 11f};
        PdfPTable table = new PdfPTable(widths);
        table.setWidthPercentage(100);

        String[] headers = {"#", "Item Number", "Description", "Item Class", "Base UOM",
                "Purch. UOM", "Qty UOM", "Std. Cost", "Curr. Cost", "Price List", "Category", "Outlet"};
        for (int i = 0; i < headers.length; i++) {
            int align = (i == 0 || i == 6) ? Element.ALIGN_CENTER : ((i >= 7 && i <= 9) ? Element.ALIGN_RIGHT : Element.ALIGN_LEFT);
            table.addCell(headerCell(headers[i], align));
        }

        int no = 1;
        for (MasterItem r : rows) {
            BaseColor bg = (no % 2 == 0) ? ALT_ROW : BaseColor.WHITE;
            table.addCell(bodyCell(String.valueOf(no++), Element.ALIGN_CENTER, bg));
            table.addCell(bodyCell(nvl(r.getItemNumber()), Element.ALIGN_LEFT, bg));
            table.addCell(bodyCell(nvl(r.getItemDesc()), Element.ALIGN_LEFT, bg));
            table.addCell(bodyCell(nvl(r.getItemClassName()), Element.ALIGN_LEFT, bg));
            table.addCell(bodyCell(nvl(r.getBaseUomName()), Element.ALIGN_LEFT, bg));
            table.addCell(bodyCell(nvl(r.getPurchUomName()), Element.ALIGN_LEFT, bg));
            table.addCell(bodyCell(String.valueOf(r.getQtyPurchUom()), Element.ALIGN_CENTER, bg));
            table.addCell(bodyCell(Fmt.dec2(r.getStandartCost()), Element.ALIGN_RIGHT, bg));
            table.addCell(bodyCell(Fmt.dec2(r.getCurrentCost()), Element.ALIGN_RIGHT, bg));
            table.addCell(bodyCell(Fmt.dec2(r.getPriceList()), Element.ALIGN_RIGHT, bg));
            table.addCell(bodyCell(nvl(r.getItemCategoryName()), Element.ALIGN_LEFT, bg));
            table.addCell(bodyCell(nvl(r.getOutletName()), Element.ALIGN_LEFT, bg));
        }
        if (rows.isEmpty()) {
            table.addCell(emptyRow(headers.length));
        }
        doc.add(table);
        addFooter(doc, "Master Item");
        doc.close();
        openInViewer(outFile);
        return outFile;
    }

    public static File exportOutlets(List<Outlet> rows, String search, File outFile) throws Exception {
        Document doc = new Document(PageSize.A4, 36, 36, 28, 28);
        PdfWriter.getInstance(doc, new FileOutputStream(outFile));
        doc.open();

        addBanner(doc, "Outlet Report", "Audit System — Outlet Data Export");
        addMetaRow(doc, rows.size() + " outlets", search, "Outlet Listing");

        float[] widths = {8f, 14f, 53f, 25f};
        PdfPTable table = new PdfPTable(widths);
        table.setWidthPercentage(100);

        table.addCell(headerCell("#", Element.ALIGN_CENTER));
        table.addCell(headerCell("Outlet ID", Element.ALIGN_CENTER));
        table.addCell(headerCell("Outlet Name", Element.ALIGN_LEFT));
        table.addCell(headerCell("Created Date", Element.ALIGN_CENTER));

        int no = 1;
        for (Outlet r : rows) {
            BaseColor bg = (no % 2 == 0) ? ALT_ROW : BaseColor.WHITE;
            table.addCell(bodyCell(String.valueOf(no++), Element.ALIGN_CENTER, bg));
            table.addCell(bodyCell(String.valueOf(r.getOutletId()), Element.ALIGN_CENTER, bg));
            table.addCell(bodyCell(nvl(r.getOutletName()), Element.ALIGN_LEFT, bg));
            table.addCell(bodyCell(Fmt.timestamp(r.getCreatedAt()), Element.ALIGN_CENTER, bg));
        }
        if (rows.isEmpty()) {
            table.addCell(emptyRow(4));
        }
        doc.add(table);
        addFooter(doc, "Outlet");
        doc.close();
        openInViewer(outFile);
        return outFile;
    }

    public static File exportDashboardReport(
            String reportTypeTitle,
            String[] columns,
            List<String[]> rows,
            String[] kpiTitles,
            String[] kpiValues,
            File outFile) throws Exception {

        Document doc = new Document(PageSize.A4.rotate(), 24, 24, 24, 24);
        PdfWriter.getInstance(doc, new FileOutputStream(outFile));
        doc.open();

        addBanner(doc, "System Reports & Analytics", "Audit System — " + reportTypeTitle);

        PdfPTable kpiTable = new PdfPTable(4);
        kpiTable.setWidthPercentage(100);
        kpiTable.setSpacingAfter(12f);
        for (int i = 0; i < 4; i++) {
            PdfPCell c = new PdfPCell();
            c.setBackgroundColor(ALT_ROW);
            c.setBorderColor(BORDER_GRAY);
            c.setPadding(8f);
            Paragraph p = new Paragraph();
            p.add(new Chunk(kpiTitles[i] + "\n", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, TEXT_MUTED)));
            p.add(new Chunk(kpiValues[i], FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, TEXT_DARK)));
            c.addElement(p);
            kpiTable.addCell(c);
        }
        doc.add(kpiTable);

        PdfPTable table = new PdfPTable(columns.length);
        table.setWidthPercentage(100);
        for (String col : columns) {
            table.addCell(headerCell(col, Element.ALIGN_LEFT));
        }
        int idx = 1;
        for (String[] row : rows) {
            BaseColor bg = (idx++ % 2 == 0) ? ALT_ROW : BaseColor.WHITE;
            for (String cell : row) {
                table.addCell(bodyCell(nvl(cell), Element.ALIGN_LEFT, bg));
            }
        }
        if (rows.isEmpty()) {
            table.addCell(emptyRow(columns.length));
        }
        doc.add(table);
        addFooter(doc, "Dashboard Analytics");
        doc.close();
        openInViewer(outFile);
        return outFile;
    }

    private static void addBanner(Document doc, String title, String subtitle) throws DocumentException {
        PdfPTable banner = new PdfPTable(1);
        banner.setWidthPercentage(100);
        banner.setSpacingAfter(10f);
        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(HEADER_BLUE);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(14f);
        Paragraph p = new Paragraph();
        p.add(new Chunk(title + "\n", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, BaseColor.WHITE)));
        p.add(new Chunk(subtitle, FontFactory.getFont(FontFactory.HELVETICA, 9, new BaseColor(0xDC, 0xE7, 0xFF))));
        cell.addElement(p);
        banner.addCell(cell);
        doc.add(banner);
    }

    private static void addMetaRow(Document doc, String totalText, String filter, String reportType) throws DocumentException {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy, HH:mm:ss"));
        String filterVal = (filter == null || filter.trim().isEmpty()) ? "—" : filter.trim();
        PdfPTable meta = new PdfPTable(4);
        meta.setWidthPercentage(100);
        meta.setSpacingAfter(10f);
        meta.addCell(metaCell("GENERATED ON", now));
        meta.addCell(metaCell("TOTAL RECORDS", totalText));
        meta.addCell(metaCell("SEARCH FILTER", filterVal));
        meta.addCell(metaCell("REPORT TYPE", reportType));
        doc.add(meta);
    }

    private static PdfPCell metaCell(String label, String val) {
        PdfPCell c = new PdfPCell();
        c.setBorder(Rectangle.BOTTOM);
        c.setBorderColor(BORDER_GRAY);
        c.setPaddingBottom(6f);
        Paragraph p = new Paragraph();
        p.add(new Chunk(label + "\n", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 7, TEXT_MUTED)));
        p.add(new Chunk(val, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, TEXT_DARK)));
        c.addElement(p);
        return c;
    }

    private static PdfPCell headerCell(String text, int align) {
        PdfPCell c = new PdfPCell(new Phrase(text.toUpperCase(), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 7.5f, BaseColor.WHITE)));
        c.setBackgroundColor(HEADER_BLUE);
        c.setBorderColor(new BaseColor(0x25, 0x63, 0xEB));
        c.setPadding(6f);
        c.setHorizontalAlignment(align);
        return c;
    }

    private static PdfPCell bodyCell(String text, int align, BaseColor bg) {
        PdfPCell c = new PdfPCell(new Phrase(text, FontFactory.getFont(FontFactory.HELVETICA, 8f, TEXT_DARK)));
        c.setBackgroundColor(bg);
        c.setBorderColor(BORDER_GRAY);
        c.setPadding(5f);
        c.setHorizontalAlignment(align);
        return c;
    }

    private static PdfPCell emptyRow(int cols) {
        PdfPCell c = new PdfPCell(new Phrase("No records found.", FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9f, TEXT_MUTED)));
        c.setColspan(cols);
        c.setPadding(14f);
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setBorderColor(BORDER_GRAY);
        return c;
    }

    private static void addFooter(Document doc, String moduleName) throws DocumentException {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy, HH:mm:ss"));
        Paragraph footer = new Paragraph(
                "This document is system-generated from the Audit System — " + moduleName + " module. " + now,
                FontFactory.getFont(FontFactory.HELVETICA, 7.5f, TEXT_MUTED));
        footer.setAlignment(Element.ALIGN_CENTER);
        footer.setSpacingBefore(12f);
        doc.add(footer);
    }

    private static String nvl(String s) {
        return s == null ? "" : s;
    }

    private static void openInViewer(File outFile) {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(outFile);
            }
        } catch (Exception ignored) {
        }
    }
}
