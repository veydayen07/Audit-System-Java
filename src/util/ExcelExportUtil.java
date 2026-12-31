package util;

import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import model.MasterItem;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.*;

/**
 * Utilitas ekspor laporan ke format Excel (.xlsx) menggunakan Apache POI.
 */
public final class ExcelExportUtil {

    private ExcelExportUtil() {}

    public static File exportMasterItems(List<MasterItem> rows, String search, File outFile) throws Exception {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            XSSFSheet sheet = wb.createSheet("Master Item");

            // Styles
            XSSFFont titleFont = wb.createFont();
            titleFont.setFontName("Calibri");
            titleFont.setFontHeightInPoints((short) 14);
            titleFont.setBold(true);
            titleFont.setColor(new XSSFColor(new java.awt.Color(0x00, 0x33, 0xCC), null));

            XSSFCellStyle titleStyle = wb.createCellStyle();
            titleStyle.setFont(titleFont);

            XSSFFont metaFont = wb.createFont();
            metaFont.setFontName("Calibri");
            metaFont.setFontHeightInPoints((short) 10);
            metaFont.setColor(new XSSFColor(new java.awt.Color(0x64, 0x74, 0x8B), null));

            XSSFCellStyle metaStyle = wb.createCellStyle();
            metaStyle.setFont(metaFont);

            XSSFFont headerFont = wb.createFont();
            headerFont.setFontName("Calibri");
            headerFont.setFontHeightInPoints((short) 10);
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());

            XSSFCellStyle headerStyle = wb.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(new XSSFColor(new java.awt.Color(0x00, 0x33, 0xCC), null));
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.LEFT);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            setThinBorders(headerStyle);

            XSSFCellStyle headerCenterStyle = wb.createCellStyle();
            headerCenterStyle.cloneStyleFrom(headerStyle);
            headerCenterStyle.setAlignment(HorizontalAlignment.CENTER);

            XSSFCellStyle headerRightStyle = wb.createCellStyle();
            headerRightStyle.cloneStyleFrom(headerStyle);
            headerRightStyle.setAlignment(HorizontalAlignment.RIGHT);

            DataFormat fmt = wb.createDataFormat();
            short decFormat = fmt.getFormat("#,##0.00");
            short intFormat = fmt.getFormat("#,##0");

            XSSFCellStyle[] textStyles = { createBodyStyle(wb, false, HorizontalAlignment.LEFT, null),
                                           createBodyStyle(wb, true,  HorizontalAlignment.LEFT, null) };
            XSSFCellStyle[] centerStyles = { createBodyStyle(wb, false, HorizontalAlignment.CENTER, intFormat),
                                             createBodyStyle(wb, true,  HorizontalAlignment.CENTER, intFormat) };
            XSSFCellStyle[] numStyles = { createBodyStyle(wb, false, HorizontalAlignment.RIGHT, decFormat),
                                          createBodyStyle(wb, true,  HorizontalAlignment.RIGHT, decFormat) };

            // Banner rows
            Row r0 = sheet.createRow(0);
            r0.setHeightInPoints(24);
            Cell c0 = r0.createCell(0);
            c0.setCellValue("Laporan Master Item — Audit System");
            c0.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 11));

            Row r1 = sheet.createRow(1);
            Cell c1 = r1.createCell(0);
            String filterText = (search != null && !search.trim().isEmpty()) ? " | Filter: " + search.trim() : "";
            String generatedAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm"));
            c1.setCellValue("Total: " + rows.size() + " item" + filterText + " | Diekspor: " + generatedAt);
            c1.setCellStyle(metaStyle);
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 11));

            // Header row
            String[] headers = {
                "#", "Nomor Item", "Deskripsi", "Kelas Item", "UOM Dasar",
                "UOM Beli", "Qty UOM", "Biaya Standar", "Biaya Saat Ini", "Daftar Harga", "Kategori", "Outlet"
            };
            Row headerRow = sheet.createRow(3);
            headerRow.setHeightInPoints(22);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                if (i == 0 || i == 6) {
                    cell.setCellStyle(headerCenterStyle);
                } else if (i >= 7 && i <= 9) {
                    cell.setCellStyle(headerRightStyle);
                } else {
                    cell.setCellStyle(headerStyle);
                }
            }

            // Data rows
            int rowIdx = 4;
            int no = 1;
            for (MasterItem m : rows) {
                int alt = (no % 2 == 0) ? 1 : 0;
                Row row = sheet.createRow(rowIdx++);

                createIntCell(row, 0, no++, centerStyles[alt]);
                createStrCell(row, 1, nvl(m.getItemNumber()), textStyles[alt]);
                createStrCell(row, 2, nvl(m.getItemDesc()), textStyles[alt]);
                createStrCell(row, 3, nvl(m.getItemClassName()), textStyles[alt]);
                createStrCell(row, 4, nvl(m.getBaseUomName()), textStyles[alt]);
                createStrCell(row, 5, nvl(m.getPurchUomName()), textStyles[alt]);
                createIntCell(row, 6, m.getQtyPurchUom(), centerStyles[alt]);
                createDecCell(row, 7, m.getStandartCost(), numStyles[alt]);
                createDecCell(row, 8, m.getCurrentCost(), numStyles[alt]);
                createDecCell(row, 9, m.getPriceList(), numStyles[alt]);
                createStrCell(row, 10, nvl(m.getItemCategoryName()), textStyles[alt]);
                createStrCell(row, 11, nvl(m.getOutletName()), textStyles[alt]);
            }

            int[] widths = {6, 16, 30, 18, 12, 12, 10, 15, 15, 15, 18, 36};
            for (int i = 0; i < widths.length; i++) {
                sheet.setColumnWidth(i, widths[i] * 256);
            }

            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                wb.write(fos);
            }
        }

        openInViewer(outFile);
        return outFile;
    }

    private static XSSFCellStyle createBodyStyle(XSSFWorkbook wb, boolean altRow, HorizontalAlignment align, Short dataFmt) {
        XSSFFont font = wb.createFont();
        font.setFontName("Calibri");
        font.setFontHeightInPoints((short) 10);
        font.setColor(new XSSFColor(new java.awt.Color(0x1E, 0x29, 0x3B), null));

        XSSFCellStyle style = wb.createCellStyle();
        style.setFont(font);
        style.setAlignment(align);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setWrapText(true);
        if (altRow) {
            style.setFillForegroundColor(new XSSFColor(new java.awt.Color(0xF8, 0xFA, 0xFC), null));
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        }
        if (dataFmt != null) {
            style.setDataFormat(dataFmt);
        }
        setThinBorders(style);
        return style;
    }

    private static void setThinBorders(XSSFCellStyle style) {
        XSSFColor borderColor = new XSSFColor(new java.awt.Color(0xCB, 0xD5, 0xE1), null);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setTopBorderColor(borderColor);
        style.setBottomBorderColor(borderColor);
        style.setLeftBorderColor(borderColor);
        style.setRightBorderColor(borderColor);
    }

    private static void createStrCell(Row row, int col, String val, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(val);
        cell.setCellStyle(style);
    }

    private static void createIntCell(Row row, int col, int val, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(val);
        cell.setCellStyle(style);
    }

    private static void createDecCell(Row row, int col, BigDecimal val, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(val != null ? val.doubleValue() : 0.0);
        cell.setCellStyle(style);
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
