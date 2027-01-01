package util;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class Fmt {

    private static final DecimalFormatSymbols ID_SYMBOLS;
    private static final DecimalFormatSymbols US_SYMBOLS = new DecimalFormatSymbols(Locale.US);

    static {
        ID_SYMBOLS = new DecimalFormatSymbols(Locale.forLanguageTag("id-ID"));
        ID_SYMBOLS.setGroupingSeparator('.');
        ID_SYMBOLS.setDecimalSeparator(',');
    }

    private static final ThreadLocal<DecimalFormat> MONEY_ID =
            ThreadLocal.withInitial(() -> new DecimalFormat("#,##0", ID_SYMBOLS));
    private static final ThreadLocal<DecimalFormat> MONEY_ID_DEC =
            ThreadLocal.withInitial(() -> new DecimalFormat("#,##0.##", ID_SYMBOLS));
    private static final ThreadLocal<DecimalFormat> DEC2 =
            ThreadLocal.withInitial(() -> new DecimalFormat("#,##0.##", US_SYMBOLS));
    private static final ThreadLocal<DecimalFormat> DEC4 =
            ThreadLocal.withInitial(() -> new DecimalFormat("#,##0.####", US_SYMBOLS));
    private static final ThreadLocal<DecimalFormat> INT_FMT =
            ThreadLocal.withInitial(() -> new DecimalFormat("#,##0", US_SYMBOLS));

    private static final DateTimeFormatter ISO = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private Fmt() {}

    public static String nvl(String s) {
        return s == null ? "" : s;
    }

    public static BigDecimal nonNull(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    public static String rupiah(BigDecimal v) {
        return "Rp " + MONEY_ID.get().format(nonNull(v));
    }

    public static String rupiah2(BigDecimal v) {
        return "Rp " + MONEY_ID_DEC.get().format(nonNull(v));
    }

    public static String intNum(long v) {
        return INT_FMT.get().format(v);
    }

    public static String dec2(BigDecimal v) {
        return DEC2.get().format(nonNull(v));
    }

    public static String dec4(BigDecimal v) {
        return DEC4.get().format(nonNull(v));
    }

    public static String plainDec(BigDecimal v) {
        if (v == null) return "0";
        BigDecimal stripped = v.stripTrailingZeros();
        return stripped.scale() < 0 ? stripped.setScale(0).toPlainString() : stripped.toPlainString();
    }

    public static String cleanTableText(Object v) {
        if (v == null) return "";
        if (v instanceof BigDecimal) {
            return dec4((BigDecimal) v);
        }
        if (v instanceof Double || v instanceof Float) {
            return dec4(BigDecimal.valueOf(((Number) v).doubleValue()));
        }
        String s = v.toString();
        String trimmed = s.trim();
        if (trimmed.matches("^-?\\d+(,\\d{3})*\\.0+$")) {
            return trimmed.replaceFirst("\\.0+$", "");
        }
        if (trimmed.matches("^-?\\d+(,\\d{3})*\\.0+%$")) {
            return trimmed.replaceFirst("\\.0+%$", "%");
        }
        return s;
    }

    public static String date(Date d) {
        return d == null ? "" : d.toLocalDate().format(ISO);
    }

    public static String date(LocalDate d) {
        return d == null ? "" : d.format(ISO);
    }

    public static String timestamp(Timestamp ts) {
        return ts == null ? "—" : ts.toLocalDateTime().format(TS_FMT);
    }

    public static BigDecimal parseDecimal(String text, BigDecimal fallback) {
        if (text == null) return fallback;
        String cleaned = text.replace(",", "").replace("Rp", "").trim();
        if (cleaned.isEmpty()) return fallback;
        try {
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    // Menolak huruf, isian kosong, dan angka minus
    public static BigDecimal wajibAngka(String teks, String nama) {
        if (teks != null) {
            try {
                BigDecimal angka = new BigDecimal(teks.replace(",", "").trim());
                if (angka.signum() >= 0) return angka;
            } catch (NumberFormatException ignore) {
                // lanjut ke pesan error di bawah
            }
        }
        throw new IllegalArgumentException(nama + " harus diisi angka 0 atau lebih.");
    }

    // Untuk jumlah yang tidak boleh desimal
    public static int wajibBulat(String teks, String nama) {
        try {
            return wajibAngka(teks, nama).intValueExact();
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException(nama + " harus bilangan bulat.");
        }
    }

    // "12.500" dibaca 12500
    public static String rapikanHarga(String teks) {
        if (teks == null) return "";
        return teks.trim().matches("\\d{1,3}(\\.\\d{3})+") ? teks.replace(".", "") : teks;
    }

    public static BigDecimal wajibHarga(String teks, String nama) {
        return wajibAngka(rapikanHarga(teks), nama);
    }

    public static int parseInt(String text, int fallback) {
        if (text == null || text.trim().isEmpty()) return fallback;
        try {
            return Integer.parseInt(text.replace(",", "").trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
