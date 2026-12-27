package util;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Date;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

/**
 * Komponen Month Picker tanpa input teks manual, menampilkan format "Januari - 2026".
 */
public class MonthPickerField extends JPanel {

    private static final String[] MONTHS_ID = {
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    };

    private static final String[] MONTHS_SHORT = {
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    };

    private final JTextField txtDisplay = Theme.textField("Pilih bulan...");
    private final JButton btnDrop = Theme.outlineButton("▾");
    private final List<Runnable> changeListeners = new ArrayList<>();

    private YearMonth selectedMonth;
    private int popupYear;

    public MonthPickerField(YearMonth initialMonth) {
        setLayout(new BorderLayout(4, 0));
        setOpaque(false);
        setPreferredSize(new Dimension(180, 36));

        txtDisplay.setEditable(false);
        txtDisplay.setBackground(Color.WHITE);
        txtDisplay.setForeground(Theme.TEXT_PRIMARY);
        txtDisplay.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        txtDisplay.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showPopup();
            }
        });

        btnDrop.setPreferredSize(new Dimension(34, 36));
        btnDrop.setBorder(BorderFactory.createLineBorder(Theme.BORDER_INPUT, 1));
        btnDrop.addActionListener(e -> showPopup());

        add(txtDisplay, BorderLayout.CENTER);
        add(btnDrop, BorderLayout.EAST);

        setYearMonth(initialMonth != null ? initialMonth : YearMonth.now());
    }

    public YearMonth getYearMonth() {
        return selectedMonth;
    }

    public void setYearMonth(YearMonth ym) {
        if (ym == null) ym = YearMonth.now();
        this.selectedMonth = ym;
        this.popupYear = ym.getYear();
        txtDisplay.setText(formatIndonesian(ym));
        for (Runnable r : changeListeners) {
            r.run();
        }
    }

    public Date getPeriodeBulanSqlDate() {
        return Date.valueOf(selectedMonth.atDay(1));
    }

    public Date getPeriodeStartSqlDate() {
        return Date.valueOf(selectedMonth.atDay(1));
    }

    public Date getPeriodeEndSqlDate() {
        return Date.valueOf(selectedMonth.atEndOfMonth());
    }

    public void addChangeListener(Runnable listener) {
        if (listener != null) {
            changeListeners.add(listener);
        }
    }

    public static String formatIndonesian(Date sqlDate) {
        if (sqlDate == null) return "";
        return formatIndonesian(YearMonth.from(sqlDate.toLocalDate()));
    }

    public static String formatIndonesian(YearMonth ym) {
        if (ym == null) return "";
        return MONTHS_ID[ym.getMonthValue() - 1] + " - " + ym.getYear();
    }

    private void showPopup() {
        popupYear = selectedMonth.getYear();

        JPopupMenu popup = new JPopupMenu();
        popup.setBorder(BorderFactory.createLineBorder(Theme.BORDER_CARD, 1));

        JPanel root = new JPanel(new BorderLayout(0, 8));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        root.setPreferredSize(new Dimension(248, 200));

        // Year navigation bar
        JPanel yearBar = new JPanel(new BorderLayout());
        yearBar.setBackground(Theme.BG_CARD_HEADER);
        yearBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_CARD, 1),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)));

        JButton prevYear = Theme.outlineButton("<");
        prevYear.setPreferredSize(new Dimension(32, 26));
        JButton nextYear = Theme.outlineButton(">");
        nextYear.setPreferredSize(new Dimension(32, 26));
        JLabel lblYear = new JLabel(String.valueOf(popupYear), SwingConstants.CENTER);
        lblYear.setFont(Theme.font(Font.BOLD, 13));
        lblYear.setForeground(Theme.PRIMARY);

        yearBar.add(prevYear, BorderLayout.WEST);
        yearBar.add(lblYear, BorderLayout.CENTER);
        yearBar.add(nextYear, BorderLayout.EAST);
        root.add(yearBar, BorderLayout.NORTH);

        // 12-month grid
        JPanel monthGrid = new JPanel(new GridLayout(3, 4, 6, 6));
        monthGrid.setOpaque(false);
        JButton[] monthButtons = new JButton[12];
        for (int i = 0; i < 12; i++) {
            final int monthNum = i + 1;
            JButton mb = new JButton(MONTHS_SHORT[i]);
            mb.setFont(Theme.font(Font.BOLD, 12));
            mb.setFocusPainted(false);
            mb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            mb.addActionListener(e -> {
                popup.setVisible(false);
                setYearMonth(YearMonth.of(popupYear, monthNum));
            });
            monthButtons[i] = mb;
            monthGrid.add(mb);
        }

        Runnable refreshStyles = () -> {
            lblYear.setText(String.valueOf(popupYear));
            for (int i = 0; i < 12; i++) {
                boolean active = (popupYear == selectedMonth.getYear()) && ((i + 1) == selectedMonth.getMonthValue());
                JButton mb = monthButtons[i];
                if (active) {
                    mb.setBackground(Theme.PRIMARY);
                    mb.setForeground(Color.WHITE);
                    mb.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
                } else {
                    mb.setBackground(Color.WHITE);
                    mb.setForeground(Theme.TEXT_PRIMARY);
                    mb.setBorder(BorderFactory.createLineBorder(Theme.BORDER_INPUT, 1));
                }
            }
        };
        refreshStyles.run();

        prevYear.addActionListener(e -> {
            popupYear--;
            refreshStyles.run();
        });
        nextYear.addActionListener(e -> {
            popupYear++;
            refreshStyles.run();
        });

        root.add(monthGrid, BorderLayout.CENTER);
        popup.add(root);
        popup.show(this, 0, getHeight());
    }
}
