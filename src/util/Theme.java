package util;

import java.awt.*;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/**
 * Desain sistem dan palet warna yang diselaraskan dengan UI web PHP Audit-System.
 */
public final class Theme {

    // Warna utama (sesuai assets/css/style.css)
    public static final Color PRIMARY            = new Color(0x00, 0x28, 0x8E); // #00288E
    public static final Color PRIMARY_HOVER      = new Color(0x00, 0x1F, 0x70); // #001F70
    public static final Color PRIMARY_SOFT       = new Color(0xE6, 0xEC, 0xFA); // primary/10
    public static final Color SECONDARY          = new Color(0x50, 0x5F, 0x76); // #505F76
    public static final Color BG_SURFACE         = new Color(0xF7, 0xF9, 0xFB); // #F7F9FB
    public static final Color BG_CARD            = Color.WHITE;                 // #FFFFFF
    public static final Color BG_SIDEBAR         = new Color(0xF2, 0xF4, 0xF6); // #F2F4F6
    public static final Color BG_CARD_HEADER     = new Color(0xF8, 0xFA, 0xFC); // #F8FAFC
    public static final Color BG_READONLY        = new Color(0xF2, 0xF4, 0xF6); // #F2F4F6
    public static final Color TEXT_PRIMARY       = new Color(0x19, 0x1C, 0x1E); // #191C1E
    public static final Color TEXT_MUTED         = new Color(0x44, 0x46, 0x53); // #444653
    public static final Color BORDER_CARD        = new Color(0xE0, 0xE3, 0xE5); // #E0E3E5
    public static final Color BORDER_INPUT       = new Color(0xCB, 0xD5, 0xE1); // #CBD5E1
    public static final Color DANGER             = new Color(0xDC, 0x26, 0x26); // #DC2626
    public static final Color DANGER_DARK        = new Color(0xBA, 0x1A, 0x1A); // #BA1A1A
    public static final Color DANGER_SOFT        = new Color(0xFE, 0xE2, 0xE2); // red-100
    public static final Color SUCCESS            = new Color(0x05, 0x96, 0x69); // #059669
    public static final Color SUCCESS_SOFT       = new Color(0xEC, 0xFD, 0xF5); // green-50
    public static final Color SUCCESS_TEXT       = new Color(0x16, 0x65, 0x34); // green-800
    public static final Color WARNING_BG         = new Color(0xFF, 0xFB, 0xEB); // amber-50
    public static final Color WARNING_BORDER     = new Color(0xFD, 0xE6, 0x8A); // amber-200
    public static final Color WARNING_TEXT       = new Color(0x92, 0x40, 0x0E); // amber-800

    public static final Color TABLE_GRID         = new Color(0xE2, 0xE8, 0xF0);
    public static final Color TABLE_ALT          = new Color(0xF8, 0xFA, 0xFC);
    public static final Color TABLE_HEADER_BG    = new Color(0xF2, 0xF4, 0xF6);
    public static final Color TABLE_SELECT       = new Color(0xDB, 0xEA, 0xFE);

    public static final String FONT_FAMILY = "Segoe UI";

    private static final Pattern NUMERIC =
            Pattern.compile("^-?\\s*(Rp\\s*)?[\\d.,]+\\s*%?$");

    private Theme() {}

    public static void setup() {
        try {
            Class<?> flat = Class.forName("com.formdev.flatlaf.FlatLightLaf");
            flat.getMethod("setup").invoke(null);
            UIManager.put("defaultFont", new Font(FONT_FAMILY, Font.PLAIN, 13));
            UIManager.put("Button.arc", 8);
            UIManager.put("Component.arc", 8);
            UIManager.put("TextComponent.arc", 8);
            UIManager.put("ScrollBar.thumbArc", 8);
            UIManager.put("ScrollBar.width", 10);
            UIManager.put("Table.rowHeight", 32);
            UIManager.put("TableHeader.height", 36);
            return;
        } catch (Throwable ignore) {
        }
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignore) {
        }
    }

    public static Font font(int style, int size) {
        return new Font(FONT_FAMILY, style, size);
    }

    public static JLabel pageTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(font(Font.BOLD, 24));
        l.setForeground(PRIMARY);
        return l;
    }

    public static JLabel pageSubtitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(font(Font.PLAIN, 13));
        l.setForeground(TEXT_MUTED);
        return l;
    }

    public static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text.toUpperCase());
        l.setFont(font(Font.BOLD, 11));
        l.setForeground(TEXT_MUTED);
        return l;
    }

    public static JTextField textField(String placeholder) {
        JTextField tf = new JTextField();
        tf.setFont(font(Font.PLAIN, 13));
        tf.setPreferredSize(new Dimension(180, 36));
        tf.setBackground(Color.WHITE);
        tf.setForeground(TEXT_PRIMARY);
        tf.putClientProperty("JTextField.placeholderText", placeholder);
        tf.setBorder(inputBorder());
        return tf;
    }

    public static JTextField readOnlyField(String placeholder) {
        JTextField tf = textField(placeholder);
        tf.setEditable(false);
        tf.setBackground(BG_READONLY);
        tf.setForeground(TEXT_MUTED);
        return tf;
    }

    public static JTextField numericField(String placeholder) {
        return numericField(placeholder, true, false);
    }

    public static JTextField integerField(String placeholder) {
        return numericField(placeholder, false, false);
    }

    public static JTextField numericField(String placeholder, boolean allowDecimal, boolean allowNegative) {
        JTextField tf = textField(placeholder);
        installNumericFilter(tf, allowDecimal, allowNegative);
        return tf;
    }

    public static void installNumericFilter(JTextField field, boolean allowDecimal, boolean allowNegative) {
        String pattern = (allowNegative ? "-?" : "") + "\\d*" + (allowDecimal ? "(\\.\\d*)?" : "");
        field.putClientProperty("inputType", "number");
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                    throws BadLocationException {
                String cur = fb.getDocument().getText(0, fb.getDocument().getLength());
                String next = cur.substring(0, offset) + (text == null ? "" : text) + cur.substring(offset + length);
                if (next.isEmpty() || next.matches(pattern)) {
                    super.replace(fb, offset, length, text, attrs);
                }
            }

            @Override
            public void insertString(FilterBypass fb, int offset, String text, AttributeSet attrs)
                    throws BadLocationException {
                replace(fb, offset, 0, text, attrs);
            }
        });
    }

    public static JPasswordField passwordField(String placeholder) {
        JPasswordField pf = new JPasswordField();
        pf.setFont(font(Font.PLAIN, 13));
        pf.setPreferredSize(new Dimension(180, 36));
        pf.setBackground(Color.WHITE);
        pf.setForeground(TEXT_PRIMARY);
        pf.putClientProperty("JTextField.placeholderText", placeholder);
        pf.setBorder(inputBorder());
        return pf;
    }

    public static <T> JComboBox<T> comboBox() {
        JComboBox<T> cb = new JComboBox<>();
        cb.setFont(font(Font.PLAIN, 13));
        cb.setPreferredSize(new Dimension(180, 36));
        cb.setBackground(Color.WHITE);
        cb.setForeground(TEXT_PRIMARY);
        return cb;
    }

    public static Border inputBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_INPUT, 1),
                BorderFactory.createEmptyBorder(4, 10, 4, 10));
    }

    public static JButton primaryButton(String text) {
        JButton b = new JButton(text);
        b.setFont(font(Font.BOLD, 13));
        b.setBackground(PRIMARY);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        b.setPreferredSize(new Dimension(b.getPreferredSize().width + 12, 36));
        return b;
    }

    public static JButton successButton(String text) {
        JButton b = primaryButton(text);
        b.setBackground(SUCCESS);
        return b;
    }

    public static JButton dangerButton(String text) {
        JButton b = primaryButton(text);
        b.setBackground(DANGER);
        return b;
    }

    public static JButton outlineButton(String text) {
        JButton b = new JButton(text);
        b.setFont(font(Font.BOLD, 12));
        b.setBackground(Color.WHITE);
        b.setForeground(TEXT_MUTED);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_INPUT, 1),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
        return b;
    }

    public static JPanel cardPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG_CARD);
        p.setBorder(BorderFactory.createLineBorder(BORDER_CARD, 1));
        return p;
    }

    public static JPanel cardHeader(String title, JComponent rightControls) {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(BG_CARD_HEADER);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_CARD),
                BorderFactory.createEmptyBorder(12, 18, 12, 18)));
        JLabel lbl = new JLabel(title);
        lbl.setFont(font(Font.BOLD, 15));
        lbl.setForeground(PRIMARY);
        header.add(lbl, BorderLayout.WEST);
        if (rightControls != null) {
            header.add(rightControls, BorderLayout.EAST);
        }
        return header;
    }

    public static JPanel warningBanner(String htmlText) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setBackground(WARNING_BG);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(WARNING_BORDER, 1),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        JLabel lbl = new JLabel("<html><body style='width:100%;'>" + htmlText + "</body></html>");
        lbl.setFont(font(Font.PLAIN, 12));
        lbl.setForeground(WARNING_TEXT);
        p.add(lbl, BorderLayout.CENTER);
        return p;
    }

    public static JPanel infoGrid(String[][] items) {
        JPanel grid = new JPanel(new GridLayout(1, items.length, 16, 0));
        grid.setOpaque(false);
        for (int i = 0; i < items.length; i++) {
            JPanel card = new JPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBackground(i == 0 ? PRIMARY_SOFT : (i == 1 ? new Color(0xF1, 0xF5, 0xF9) : new Color(0xEF, 0xF6, 0xFF)));
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_CARD, 1),
                    BorderFactory.createEmptyBorder(14, 16, 14, 16)));
            JLabel title = new JLabel(items[i][0]);
            title.setFont(font(Font.BOLD, 13));
            title.setForeground(i == 1 ? SECONDARY : PRIMARY);
            title.setAlignmentX(Component.LEFT_ALIGNMENT);

            JTextArea body = new JTextArea(items[i][1]);
            body.setFont(font(Font.PLAIN, 12));
            body.setForeground(TEXT_MUTED);
            body.setLineWrap(true);
            body.setWrapStyleWord(true);
            body.setEditable(false);
            body.setFocusable(false);
            body.setOpaque(false);
            body.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
            body.setAlignmentX(Component.LEFT_ALIGNMENT);

            card.add(title);
            card.add(body);
            grid.add(card);
        }
        return grid;
    }

    public static JPanel scrollableContentPanel() {
        JPanel p = new ScrollableContentPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(BG_SURFACE);
        p.setBorder(BorderFactory.createEmptyBorder(18, 22, 22, 22));
        return p;
    }

    public static JScrollPane outerScrollPane(JComponent content) {
        JScrollPane sp = new JScrollPane(content);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    public static void applyColumnWidths(JTable t, int[] widths) {
        t.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        for (int i = 0; i < widths.length && i < t.getColumnModel().getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    private static class ScrollableContentPanel extends JPanel implements Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 64;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    public static void styleTable(JTable t) {
        t.setRowHeight(34);
        t.setShowGrid(true);
        t.setGridColor(TABLE_GRID);
        t.setIntercellSpacing(new Dimension(1, 1));
        t.setSelectionBackground(TABLE_SELECT);
        t.setSelectionForeground(TEXT_PRIMARY);
        t.setFillsViewportHeight(true);
        t.setFont(font(Font.PLAIN, 12));

        JTableHeader h = t.getTableHeader();
        if (h != null) {
            h.setFont(font(Font.BOLD, 11));
            h.setReorderingAllowed(false);
            h.setBackground(TABLE_HEADER_BG);
            h.setForeground(TEXT_MUTED);
            h.setPreferredSize(new Dimension(h.getPreferredSize().width, 36));
        }
        t.setDefaultRenderer(Object.class, new StripeRenderer());
    }

    public static JScrollPane wrapTable(JTable t) {
        styleTable(t);
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    public static void addFormPair(JPanel grid, int row, String label1, JComponent field1,
                                   String label2, JComponent field2) {
        int yLabel = row * 2;
        int yInput = yLabel + 1;
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 0.5;

        g.gridx = 0; g.gridy = yLabel; g.insets = new Insets(6, 8, 2, 12);
        grid.add(fieldLabel(label1), g);
        g.gridy = yInput; g.insets = new Insets(0, 8, 6, 12);
        grid.add(field1, g);

        if (label2 != null && field2 != null) {
            g.gridx = 1; g.gridy = yLabel; g.insets = new Insets(6, 12, 2, 8);
            grid.add(fieldLabel(label2), g);
            g.gridy = yInput; g.insets = new Insets(0, 12, 6, 8);
            grid.add(field2, g);
        }
    }

    public static void addFormTriple(JPanel grid, int row, String label1, JComponent field1,
                                     String label2, JComponent field2, String label3, JComponent field3) {
        int yLabel = row * 2;
        int yInput = yLabel + 1;
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 0.333;

        g.gridx = 0; g.gridy = yLabel; g.insets = new Insets(5, 6, 2, 10);
        grid.add(fieldLabel(label1), g);
        g.gridy = yInput; g.insets = new Insets(0, 6, 5, 10);
        grid.add(field1, g);

        g.gridx = 1; g.gridy = yLabel; g.insets = new Insets(5, 10, 2, 10);
        grid.add(fieldLabel(label2), g);
        g.gridy = yInput; g.insets = new Insets(0, 10, 5, 10);
        grid.add(field2, g);

        g.gridx = 2; g.gridy = yLabel; g.insets = new Insets(5, 10, 2, 6);
        grid.add(fieldLabel(label3), g);
        g.gridy = yInput; g.insets = new Insets(0, 10, 5, 6);
        grid.add(field3, g);
    }

    public static java.io.File chooseSaveFile(Component parent, String defaultFileName,
                                            String filterDescription, String extension) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File(defaultFileName));
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(filterDescription, extension));
        if (fc.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        java.io.File out = fc.getSelectedFile();
        String suffix = "." + extension.toLowerCase();
        if (!out.getName().toLowerCase().endsWith(suffix)) {
            out = new java.io.File(out.getAbsolutePath() + suffix);
        }
        return out;
    }

    public static void openInDesktop(java.io.File file) {
        try {
            if (file != null && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file);
            }
        } catch (Exception ignored) {
        }
    }

    public static void showSuccess(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showError(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Gagal", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirmDelete(Component parent, String label) {
        int res = JOptionPane.showConfirmDialog(
                parent,
                "Apakah Anda yakin ingin menghapus " + label + "?\nTindakan ini tidak dapat dibatalkan.",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        return res == JOptionPane.YES_OPTION;
    }

    public static boolean confirmDeleteAll(Component parent, String label, int totalRows) {
        int res = JOptionPane.showConfirmDialog(
                parent,
                "Apakah Anda yakin ingin menghapus seluruh data " + label
                        + " (" + Fmt.intNum(totalRows) + " baris)?\nTindakan ini tidak dapat dibatalkan.",
                "Konfirmasi Hapus Semua",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        return res == JOptionPane.YES_OPTION;
    }

    private static class StripeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v,
                boolean sel, boolean foc, int row, int col) {
            Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
            if (!sel) {
                c.setBackground(row % 2 == 0 ? Color.WHITE : TABLE_ALT);
                c.setForeground(TEXT_PRIMARY);
            }
            String s = Fmt.cleanTableText(v).trim();
            setText(s);
            setHorizontalAlignment(NUMERIC.matcher(s).matches() ? RIGHT : LEFT);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            return c;
        }
    }
}
