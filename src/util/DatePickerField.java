package util;

import com.toedter.calendar.JDateChooser;
import com.toedter.calendar.JTextFieldDateEditor;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Date;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import javax.swing.*;

/**
 * Komponen input tanggal berbasis JDateChooser tanpa input teks manual.
 */
public class DatePickerField extends JPanel {

    private final JDateChooser chooser;

    public DatePickerField(LocalDate initialDate, boolean clearable) {
        setLayout(new BorderLayout(4, 0));
        setOpaque(false);
        setPreferredSize(new Dimension(180, 36));

        chooser = new JDateChooser();
        chooser.setDateFormatString("yyyy-MM-dd");
        chooser.setFont(Theme.font(Font.PLAIN, 13));
        chooser.setPreferredSize(new Dimension(180, 36));

        if (chooser.getDateEditor() instanceof JTextFieldDateEditor) {
            JTextFieldDateEditor editor = (JTextFieldDateEditor) chooser.getDateEditor();
            editor.setEditable(false);
            editor.setBackground(Color.WHITE);
            editor.setForeground(Theme.TEXT_PRIMARY);
            editor.setFont(Theme.font(Font.PLAIN, 13));
            editor.putClientProperty("JTextField.placeholderText", "Pilih tanggal...");
            editor.setBorder(Theme.inputBorder());
            editor.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            editor.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (chooser.isEnabled()) {
                        chooser.getCalendarButton().doClick();
                    }
                }
            });
            chooser.addPropertyChangeListener("date", evt -> {
                editor.setBackground(Color.WHITE);
                editor.setForeground(Theme.TEXT_PRIMARY);
            });
        }

        JButton calBtn = chooser.getCalendarButton();
        if (calBtn != null) {
            calBtn.setFocusPainted(false);
            calBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            calBtn.setPreferredSize(new Dimension(34, 36));
        }

        add(chooser, BorderLayout.CENTER);

        if (clearable) {
            JButton btnClear = Theme.outlineButton("×");
            btnClear.setToolTipText("Kosongkan tanggal");
            btnClear.setPreferredSize(new Dimension(32, 36));
            btnClear.setBorder(BorderFactory.createLineBorder(Theme.BORDER_INPUT, 1));
            btnClear.addActionListener(e -> chooser.setDate(null));
            add(btnClear, BorderLayout.EAST);
        }

        setLocalDate(initialDate);
    }

    public Date getSqlDate() {
        java.util.Date d = chooser.getDate();
        if (d == null) {
            return null;
        }
        LocalDate ld = Instant.ofEpochMilli(d.getTime())
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
        return Date.valueOf(ld);
    }

    public String getDateString() {
        Date d = getSqlDate();
        return d == null ? "" : d.toString();
    }

    public void setLocalDate(LocalDate ld) {
        chooser.setDate(ld == null ? null : Date.valueOf(ld));
    }

    public void setSqlDate(Date d) {
        chooser.setDate(d == null ? null : new java.util.Date(d.getTime()));
    }

    public void addDateChangeListener(Runnable onChange) {
        chooser.addPropertyChangeListener("date", evt -> onChange.run());
    }
}
