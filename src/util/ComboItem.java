package util;

import java.util.Objects;

/**
 * Item dropdown yang menyimpan ID integer beserta label dan metadata opsional.
 */
public class ComboItem {
    private final int value;
    private final String label;
    private final String extra1;
    private final String extra2;

    public ComboItem(int value, String label) {
        this(value, label, "", "");
    }

    public ComboItem(int value, String label, String extra1) {
        this(value, label, extra1, "");
    }

    public ComboItem(int value, String label, String extra1, String extra2) {
        this.value = value;
        this.label = label == null ? "" : label;
        this.extra1 = extra1 == null ? "" : extra1;
        this.extra2 = extra2 == null ? "" : extra2;
    }

    public int getValue() { return value; }
    public String getLabel() { return label; }
    public String getExtra1() { return extra1; }
    public String getExtra2() { return extra2; }

    @Override
    public String toString() {
        return label;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ComboItem)) return false;
        ComboItem that = (ComboItem) o;
        return value == that.value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
