package util;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellReference;

/**
 * Utilitas pembacaan Excel (.xlsx, .xls) dan CSV yang menyamakan perilaku helper di function.php:
 * readWorksheetRows, buildColumnMap, parseExcelFloat, parseExcelDate.
 */
public final class ExcelImportUtil {

    private static final Pattern EXCEL_DATE_FUNC =
            Pattern.compile("^=*DATE\\(\\s*(\\d{4})\\s*,\\s*(\\d{1,2})\\s*,\\s*(\\d{1,2})\\s*\\)$", Pattern.CASE_INSENSITIVE);
    private static final Pattern GROUPED_COMMAS = Pattern.compile("^-?\\d{1,3}(,\\d{3})+$");

    private ExcelImportUtil() {}

    /**
     * Membaca seluruh baris worksheet menjadi Map 1-based [rowIndex -> [colLetter -> rawObject]].
     */
    public static Map<Integer, Map<String, Object>> readFile(File file) throws Exception {
        String name = file.getName().toLowerCase(Locale.ROOT);
        if (name.endsWith(".csv")) {
            return readCsv(file);
        }
        if (name.endsWith(".xlsx") || name.endsWith(".xls")) {
            return readExcel(file);
        }
        throw new IllegalArgumentException("Format file tidak valid! Gunakan .xlsx, .xls, atau .csv");
    }

    private static Map<Integer, Map<String, Object>> readExcel(File file) throws Exception {
        Map<Integer, Map<String, Object>> rows = new LinkedHashMap<>();
        try (FileInputStream fis = new FileInputStream(file);
             Workbook wb = WorkbookFactory.create(fis)) {
            Sheet sheet = wb.getSheetAt(0);
            FormulaEvaluator evaluator = wb.getCreationHelper().createFormulaEvaluator();
            DataFormatter formatter = new DataFormatter(Locale.US);

            for (Row row : sheet) {
                int rowIndex = row.getRowNum() + 1;
                Map<String, Object> rowData = new LinkedHashMap<>();
                for (Cell cell : row) {
                    String colLetter = CellReference.convertNumToColString(cell.getColumnIndex());
                    Object val = extractCellValue(cell, evaluator, formatter);
                    if (val != null) {
                        rowData.put(colLetter, val);
                    }
                }
                if (!rowData.isEmpty()) {
                    rows.put(rowIndex, rowData);
                }
            }
        }
        return rows;
    }

    private static Object extractCellValue(Cell cell, FormulaEvaluator evaluator, DataFormatter formatter) {
        if (cell == null) return null;
        CellType type = cell.getCellType();
        if (type == CellType.FORMULA) {
            try {
                CellValue cv = evaluator.evaluate(cell);
                if (cv != null) {
                    switch (cv.getCellType()) {
                        case NUMERIC:
                            if (DateUtil.isCellDateFormatted(cell)) {
                                return DateUtil.getJavaDate(cv.getNumberValue());
                            }
                            return cv.getNumberValue();
                        case STRING:
                            return cv.getStringValue();
                        case BOOLEAN:
                            return cv.getBooleanValue();
                        default:
                            break;
                    }
                }
            } catch (Throwable ignored) {
            }
            return readCachedFormulaValue(cell);
        }
        switch (type) {
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue();
                }
                return cell.getNumericCellValue();
            case STRING:
                return cell.getRichStringCellValue().getString();
            case BOOLEAN:
                return cell.getBooleanCellValue();
            case BLANK:
                return null;
            default:
                String txt = formatter.formatCellValue(cell);
                return txt.isEmpty() ? null : txt;
        }
    }

    private static Object readCachedFormulaValue(Cell cell) {
        try {
            CellType cached = cell.getCachedFormulaResultType();
            switch (cached) {
                case NUMERIC:
                    if (DateUtil.isCellDateFormatted(cell)) {
                        return cell.getDateCellValue();
                    }
                    return cell.getNumericCellValue();
                case STRING:
                    return cell.getStringCellValue();
                case BOOLEAN:
                    return cell.getBooleanCellValue();
                default:
                    break;
            }
        } catch (Throwable ignored) {
        }
        try {
            return cell.getCellFormula();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Map<Integer, Map<String, Object>> readCsv(File file) throws Exception {
        Map<Integer, Map<String, Object>> rows = new LinkedHashMap<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            int rowIndex = 0;
            while ((line = br.readLine()) != null) {
                rowIndex++;
                if (rowIndex == 1 && line.startsWith("\uFEFF")) {
                    line = line.substring(1);
                }
                if (line.trim().isEmpty()) continue;
                List<String> fields = parseCsvLine(line);
                Map<String, Object> rowData = new LinkedHashMap<>();
                for (int i = 0; i < fields.size(); i++) {
                    String colLetter = CellReference.convertNumToColString(i);
                    String val = fields.get(i);
                    if (val != null && !val.isEmpty()) {
                        rowData.put(colLetter, val);
                    }
                }
                if (!rowData.isEmpty()) {
                    rows.put(rowIndex, rowData);
                }
            }
        }
        return rows;
    }

    private static List<String> parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        sb.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    sb.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                } else if (c == ',') {
                    result.add(sb.toString());
                    sb.setLength(0);
                } else {
                    sb.append(c);
                }
            }
        }
        result.add(sb.toString());
        return result;
    }

    public static Map<String, String> buildColumnMap(
            Map<String, Object> headerRow,
            Map<String, List<String>> fieldAliases,
            Map<String, String> defaultCols) {

        Map<String, String> normalizedHeaders = new LinkedHashMap<>();
        if (headerRow != null) {
            for (Map.Entry<String, Object> e : headerRow.entrySet()) {
                String raw = e.getValue() == null ? "" : e.getValue().toString().trim();
                String norm = raw.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
                if (!norm.isEmpty()) {
                    normalizedHeaders.put(norm, e.getKey());
                }
            }
        }

        Map<String, String> map = new LinkedHashMap<>(defaultCols);
        for (Map.Entry<String, List<String>> e : fieldAliases.entrySet()) {
            for (String alias : e.getValue()) {
                if (normalizedHeaders.containsKey(alias)) {
                    map.put(e.getKey(), normalizedHeaders.get(alias));
                    break;
                }
            }
        }
        return map;
    }

    public static void validateExactColumns(
            Map<String, Object> headerRow,
            Map<String, List<String>> aliases,
            String... expectedKeys) {
        if (headerRow == null || headerRow.isEmpty()) {
            throw new IllegalArgumentException("Header pada baris 1 tidak ditemukan.");
        }
        Map<String, String> normalizedHeaders = new LinkedHashMap<>();
        for (Map.Entry<String, Object> e : headerRow.entrySet()) {
            String raw = e.getValue() == null ? "" : e.getValue().toString().trim();
            if (raw.isEmpty()) continue;
            String norm = raw.toLowerCase(Locale.ROOT)
                    .replaceAll("[^a-z0-9]+", "_")
                    .replaceAll("^_+|_+$", "");
            if (!norm.isEmpty()) {
                normalizedHeaders.put(e.getKey(), norm);
            }
        }
        if (normalizedHeaders.size() != expectedKeys.length) {
            throw new IllegalArgumentException(
                    "Jumlah kolom tidak sesuai: ditemukan " + normalizedHeaders.size()
                    + " kolom, seharusnya " + expectedKeys.length + " kolom.");
        }
        List<String> headerNames = new ArrayList<>(normalizedHeaders.values());
        for (String key : expectedKeys) {
            if (Collections.disjoint(headerNames, aliases.get(key))) {
                throw new IllegalArgumentException(
                        "Kolom '" + key + "' tidak ditemukan atau namanya tidak sesuai format template.");
            }
        }
    }

    public static void cekJudulKolom(Map<String, Object> judul, Map<String, List<String>> aliases, String... wajib) {
        List<String> ada = new ArrayList<>();
        if (judul != null) {
            for (Object v : judul.values()) {
                ada.add(v.toString().trim().toLowerCase(Locale.ROOT)
                        .replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", ""));
            }
        }
        for (String kolom : wajib) {
            if (Collections.disjoint(ada, aliases.get(kolom))) {
                throw new IllegalArgumentException("Kolom " + kolom + " tidak ada. Cek lagi file yang dipilih.");
            }
        }
    }

    public static String getStr(Map<String, Object> row, String col) {
        Object val = row.get(col);
        if (val == null) return "";
        if (val instanceof Double) {
            double d = (Double) val;
            if (d == Math.rint(d)) {
                return String.valueOf((long) d);
            }
        }
        return val.toString().trim();
    }

    public static BigDecimal parseStrictDecimal(Object value, BigDecimal defaultIfBlank, String label, int rowNum) {
        if (value == null) return defaultIfBlank;
        if (value instanceof Boolean || value instanceof java.util.Date) {
            throw new IllegalArgumentException("Baris " + rowNum + ": kolom '" + label + "' harus bertipe angka.");
        }
        if (value instanceof Number) {
            return BigDecimal.valueOf(((Number) value).doubleValue());
        }
        String str = value.toString().trim();
        if (str.isEmpty()) return defaultIfBlank;

        String sansCurrency = str.replaceFirst("^(?i)rp\\s*", "").trim();
        if (!sansCurrency.matches("^-?[0-9.,]+$")) {
            throw new IllegalArgumentException(
                    "Baris " + rowNum + ": kolom '" + label + "' harus bertipe angka (nilai: '" + str + "').");
        }
        String normalized = normalizeNumberString(sansCurrency);
        try {
            return new BigDecimal(normalized);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Baris " + rowNum + ": kolom '" + label + "' tidak valid sebagai angka (nilai: '" + str + "').");
        }
    }

    public static int parseStrictInt(Object value, int defaultIfBlank, String label, int rowNum) {
        BigDecimal bd = parseStrictDecimal(value, BigDecimal.valueOf(defaultIfBlank), label, rowNum);
        BigDecimal stripped = bd.stripTrailingZeros();
        if (stripped.scale() > 0) {
            throw new IllegalArgumentException(
                    "Baris " + rowNum + ": kolom '" + label + "' harus berupa bilangan bulat (nilai: '" + bd.toPlainString() + "').");
        }
        try {
            return stripped.intValueExact();
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException(
                    "Baris " + rowNum + ": nilai kolom '" + label + "' di luar batas integer.");
        }
    }

    private static String normalizeNumberString(String cleaned) {
        if (cleaned.contains(",") && cleaned.contains(".")) {
            if (cleaned.lastIndexOf(',') > cleaned.lastIndexOf('.')) {
                return cleaned.replace(".", "").replace(",", ".");
            }
            return cleaned.replace(",", "");
        }
        if (cleaned.contains(",")) {
            if (GROUPED_COMMAS.matcher(cleaned).matches()) {
                return cleaned.replace(",", "");
            }
            return cleaned.replace(",", ".");
        }
        return cleaned;
    }

    public static BigDecimal parseExcelFloat(Object value, BigDecimal defaultVal) {
        if (value == null) return defaultVal;
        if (value instanceof Number) {
            return BigDecimal.valueOf(((Number) value).doubleValue());
        }
        String str = value.toString().trim();
        if (str.isEmpty()) return defaultVal;

        String cleaned = str.replaceAll("[^0-9,.\\-]", "");
        if (cleaned.isEmpty() || "-".equals(cleaned)) return defaultVal;

        if (cleaned.contains(",") && cleaned.contains(".")) {
            if (cleaned.lastIndexOf(',') > cleaned.lastIndexOf('.')) {
                cleaned = cleaned.replace(".", "").replace(",", ".");
            } else {
                cleaned = cleaned.replace(",", "");
            }
        } else if (cleaned.contains(",")) {
            if (GROUPED_COMMAS.matcher(cleaned).matches()) {
                cleaned = cleaned.replace(",", "");
            } else {
                cleaned = cleaned.replace(",", ".");
            }
        }
        try {
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }

    public static Date parseExcelDate(Object rawDate) {
        if (rawDate == null) return null;
        if (rawDate instanceof java.util.Date) {
            LocalDate ld = ((java.util.Date) rawDate).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            return safeSqlDate(ld);
        }
        if (rawDate instanceof Number) {
            double serial = ((Number) rawDate).doubleValue();
            if (serial <= 0) return null;
            java.util.Date d = DateUtil.getJavaDate(serial);
            LocalDate ld = d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            return safeSqlDate(ld);
        }
        String rawStr = rawDate.toString().trim();
        if (rawStr.isEmpty()) return null;

        Matcher m = EXCEL_DATE_FUNC.matcher(rawStr);
        if (m.matches()) {
            try {
                int y = Integer.parseInt(m.group(1));
                int mo = Integer.parseInt(m.group(2));
                int d = Integer.parseInt(m.group(3));
                return safeSqlDate(LocalDate.of(y, mo, d));
            } catch (Exception ignored) {
            }
        }

        try {
            double serial = Double.parseDouble(rawStr);
            if (serial > 0) {
                java.util.Date d = DateUtil.getJavaDate(serial);
                LocalDate ld = d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                return safeSqlDate(ld);
            }
        } catch (NumberFormatException ignored) {
        }

        String[] patterns = {
            "yyyy-MM-dd", "dd-MM-yyyy", "dd/MM/yyyy", "yyyy/MM/dd", "MM/dd/yyyy", "d-M-yyyy", "d/M/yyyy"
        };
        for (String p : patterns) {
            try {
                return safeSqlDate(LocalDate.parse(rawStr, DateTimeFormatter.ofPattern(p)));
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private static Date safeSqlDate(LocalDate ld) {
        if (ld == null || ld.getYear() < 1900) {
            return null;
        }
        return Date.valueOf(ld);
    }
}
