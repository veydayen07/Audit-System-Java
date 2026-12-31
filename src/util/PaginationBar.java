package util;

import java.awt.*;
import java.util.function.IntConsumer;
import javax.swing.*;

/**
 * Footer paginasi tabel yang meniru tampilan paginasi PHP Audit-System.
 */
public class PaginationBar extends JPanel {

    private final JLabel infoLabel = new JLabel();
    private final JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
    private final IntConsumer onPageSelected;

    public PaginationBar(IntConsumer onPageSelected) {
        this.onPageSelected = onPageSelected;
        setLayout(new BorderLayout(12, 0));
        setBackground(Theme.BG_SIDEBAR);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER_CARD),
                BorderFactory.createEmptyBorder(10, 18, 10, 18)));

        infoLabel.setFont(Theme.font(Font.PLAIN, 12));
        infoLabel.setForeground(Theme.TEXT_MUTED);
        buttonsPanel.setOpaque(false);

        add(infoLabel, BorderLayout.WEST);
        add(buttonsPanel, BorderLayout.EAST);
    }

    public void update(int pageNo, int perPage, int totalRows, boolean filtered) {
        int totalPages = Math.max(1, (int) Math.ceil((double) totalRows / perPage));
        int cur = Math.max(1, Math.min(pageNo, totalPages));
        int offset = (cur - 1) * perPage;
        int firstRow = totalRows > 0 ? offset + 1 : 0;
        int lastRow = Math.min(offset + perPage, totalRows);

        String filteredTag = filtered ? " <span style='color:#00288E;'>(difilter)</span>" : "";
        infoLabel.setText(String.format(
                "<html>Menampilkan <b>%s</b> &ndash; <b>%s</b> dari <b>%s</b> data%s</html>",
                Fmt.intNum(firstRow), Fmt.intNum(lastRow), Fmt.intNum(totalRows), filteredTag));

        buttonsPanel.removeAll();

        JButton prev = pageNavButton("<", cur > 1);
        prev.addActionListener(e -> onPageSelected.accept(cur - 1));
        buttonsPanel.add(prev);

        int windowSize = 5;
        int half = windowSize / 2;
        int startWin = Math.max(1, Math.min(cur - half, totalPages - windowSize + 1));
        int endWin = Math.min(totalPages, startWin + windowSize - 1);

        if (startWin > 1) {
            buttonsPanel.add(numberButton(1, cur == 1));
            if (startWin > 2) buttonsPanel.add(ellipsis());
        }

        for (int pg = startWin; pg <= endWin; pg++) {
            buttonsPanel.add(numberButton(pg, pg == cur));
        }

        if (endWin < totalPages) {
            if (endWin < totalPages - 1) buttonsPanel.add(ellipsis());
            buttonsPanel.add(numberButton(totalPages, cur == totalPages));
        }

        JButton next = pageNavButton(">", cur < totalPages);
        next.addActionListener(e -> onPageSelected.accept(cur + 1));
        buttonsPanel.add(next);

        buttonsPanel.revalidate();
        buttonsPanel.repaint();
    }

    private JButton numberButton(int page, boolean active) {
        JButton b = new JButton(String.valueOf(page));
        b.setFont(Theme.font(Font.BOLD, 11));
        b.setMargin(new Insets(4, 9, 4, 9));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (active) {
            b.setBackground(Theme.PRIMARY);
            b.setForeground(Color.WHITE);
            b.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        } else {
            b.setBackground(Color.WHITE);
            b.setForeground(Theme.TEXT_MUTED);
            b.setBorder(BorderFactory.createLineBorder(Theme.BORDER_INPUT, 1));
            b.addActionListener(e -> onPageSelected.accept(page));
        }
        return b;
    }

    private JButton pageNavButton(String text, boolean enabled) {
        JButton b = new JButton(text);
        b.setFont(Theme.font(Font.BOLD, 12));
        b.setMargin(new Insets(4, 9, 4, 9));
        b.setFocusPainted(false);
        b.setEnabled(enabled);
        b.setBackground(Color.WHITE);
        b.setForeground(Theme.TEXT_MUTED);
        b.setCursor(enabled ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
        b.setBorder(BorderFactory.createLineBorder(Theme.BORDER_INPUT, 1));
        return b;
    }

    private JLabel ellipsis() {
        JLabel l = new JLabel("...");
        l.setFont(Theme.font(Font.PLAIN, 12));
        l.setForeground(Theme.TEXT_MUTED);
        l.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
        return l;
    }
}
