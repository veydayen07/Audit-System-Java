package util;

import java.awt.*;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Komponen dropdown multi-select dengan checkbox, fitur pencarian outlet, dan Select All.
 */
public class MultiSelectComboBox extends JPanel {

    private final String placeholder;
    private final JButton triggerBtn = new JButton();
    private final JPopupMenu popup = new JPopupMenu();
    private final JTextField txtSearch = new JTextField();
    private final JCheckBox cbSelectAll = new JCheckBox("Select All");
    private final JPanel listPanel = new JPanel();
    private final JScrollPane scrollPane;

    private final List<ComboItem> allItems = new ArrayList<>();
    private final Set<Integer> selectedIds = new LinkedHashSet<>();
    private final List<JCheckBox> visibleBoxes = new ArrayList<>();
    private boolean syncingSelectAll = false;

    public MultiSelectComboBox(String placeholder) {
        this.placeholder = placeholder;
        setLayout(new BorderLayout());
        setOpaque(false);
        setPreferredSize(new Dimension(180, 36));

        triggerBtn.setFont(Theme.font(Font.PLAIN, 13));
        triggerBtn.setBackground(Color.WHITE);
        triggerBtn.setForeground(Theme.TEXT_MUTED);
        triggerBtn.setHorizontalAlignment(SwingConstants.LEFT);
        triggerBtn.setFocusPainted(false);
        triggerBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        triggerBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_INPUT, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        triggerBtn.setLayout(new BorderLayout());

        JLabel arrow = new JLabel(" \u25BC");
        arrow.setFont(Theme.font(Font.PLAIN, 10));
        arrow.setForeground(Theme.TEXT_MUTED);
        triggerBtn.add(arrow, BorderLayout.EAST);

        add(triggerBtn, BorderLayout.CENTER);

        // Popup contents
        popup.setLayout(new BorderLayout());
        popup.setBorder(BorderFactory.createLineBorder(Theme.BORDER_INPUT, 1));
        popup.setBackground(Color.WHITE);

        JPanel topPanel = new JPanel(new BorderLayout(0, 4));
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(BorderFactory.createEmptyBorder(6, 6, 4, 6));

        txtSearch.setFont(Theme.font(Font.PLAIN, 12));
        txtSearch.setPreferredSize(new Dimension(200, 30));
        txtSearch.putClientProperty("JTextField.placeholderText", "Cari outlet...");
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_INPUT, 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));

        cbSelectAll.setFont(Theme.font(Font.BOLD, 12));
        cbSelectAll.setBackground(Theme.BG_CARD_HEADER);
        cbSelectAll.setForeground(Theme.PRIMARY);
        cbSelectAll.setFocusPainted(false);
        cbSelectAll.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        topPanel.add(txtSearch, BorderLayout.NORTH);
        topPanel.add(cbSelectAll, BorderLayout.SOUTH);
        popup.add(topPanel, BorderLayout.NORTH);

        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(Color.WHITE);

        scrollPane = new JScrollPane(listPanel);
        scrollPane.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER_CARD));
        scrollPane.getVerticalScrollBar().setUnitIncrement(14);
        scrollPane.setPreferredSize(new Dimension(260, 190));
        popup.add(scrollPane, BorderLayout.CENTER);

        triggerBtn.addActionListener(e -> {
            if (popup.isVisible()) {
                popup.setVisible(false);
            } else {
                txtSearch.setText("");
                rebuildList("");
                int w = Math.max(getWidth(), 260);
                popup.setPreferredSize(new Dimension(w, 250));
                popup.show(this, 0, getHeight());
                txtSearch.requestFocusInWindow();
            }
        });

        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { rebuildList(txtSearch.getText()); }
            @Override public void removeUpdate(DocumentEvent e) { rebuildList(txtSearch.getText()); }
            @Override public void changedUpdate(DocumentEvent e) { rebuildList(txtSearch.getText()); }
        });

        cbSelectAll.addActionListener(e -> {
            if (syncingSelectAll) return;
            boolean check = cbSelectAll.isSelected();
            for (JCheckBox box : visibleBoxes) {
                Integer id = (Integer) box.getClientProperty("outletId");
                if (id != null) {
                    if (check) {
                        selectedIds.add(id);
                    } else {
                        selectedIds.remove(id);
                    }
                    box.setSelected(check);
                }
            }
            updateDisplayText();
        });

        updateDisplayText();
    }

    public void setItems(List<ComboItem> items) {
        allItems.clear();
        if (items != null) {
            for (ComboItem ci : items) {
                if (ci != null && ci.getValue() > 0) {
                    allItems.add(ci);
                }
            }
        }
        Set<Integer> validIds = new LinkedHashSet<>();
        for (ComboItem ci : allItems) {
            validIds.add(ci.getValue());
        }
        selectedIds.retainAll(validIds);
        rebuildList(txtSearch.getText());
        updateDisplayText();
    }

    public void setSelectedIds(List<Integer> ids) {
        selectedIds.clear();
        if (ids != null) {
            for (Integer id : ids) {
                if (id != null && id > 0) {
                    selectedIds.add(id);
                }
            }
        }
        rebuildList(txtSearch.getText());
        updateDisplayText();
    }

    public List<Integer> getSelectedIds() {
        List<Integer> ordered = new ArrayList<>();
        for (ComboItem ci : allItems) {
            if (selectedIds.contains(ci.getValue())) {
                ordered.add(ci.getValue());
            }
        }
        return ordered;
    }

    public void clearSelection() {
        selectedIds.clear();
        rebuildList(txtSearch.getText());
        updateDisplayText();
    }

    private void rebuildList(String filter) {
        listPanel.removeAll();
        visibleBoxes.clear();
        String q = filter == null ? "" : filter.trim().toLowerCase();

        for (ComboItem item : allItems) {
            if (!q.isEmpty() && !item.getLabel().toLowerCase().contains(q)) {
                continue;
            }
            JCheckBox box = new JCheckBox(item.getLabel(), selectedIds.contains(item.getValue()));
            box.setFont(Theme.font(Font.PLAIN, 12));
            box.setBackground(Color.WHITE);
            box.setForeground(Theme.TEXT_PRIMARY);
            box.setFocusPainted(false);
            box.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
            box.putClientProperty("outletId", item.getValue());
            box.addActionListener(e -> {
                if (box.isSelected()) {
                    selectedIds.add(item.getValue());
                } else {
                    selectedIds.remove(item.getValue());
                }
                syncSelectAllState();
                updateDisplayText();
            });
            visibleBoxes.add(box);
            listPanel.add(box);
        }

        if (visibleBoxes.isEmpty()) {
            JLabel empty = new JLabel("Outlet tidak ditemukan");
            empty.setFont(Theme.font(Font.ITALIC, 12));
            empty.setForeground(Theme.TEXT_MUTED);
            empty.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            listPanel.add(empty);
        }

        syncSelectAllState();
        listPanel.revalidate();
        listPanel.repaint();
    }

    private void syncSelectAllState() {
        syncingSelectAll = true;
        try {
            if (visibleBoxes.isEmpty()) {
                cbSelectAll.setSelected(false);
                cbSelectAll.setEnabled(false);
            } else {
                cbSelectAll.setEnabled(true);
                boolean allSelected = true;
                for (JCheckBox box : visibleBoxes) {
                    if (!box.isSelected()) {
                        allSelected = false;
                        break;
                    }
                }
                cbSelectAll.setSelected(allSelected);
            }
        } finally {
            syncingSelectAll = false;
        }
    }

    private void updateDisplayText() {
        List<String> names = new ArrayList<>();
        for (ComboItem ci : allItems) {
            if (selectedIds.contains(ci.getValue())) {
                names.add(ci.getLabel());
            }
        }
        if (names.isEmpty()) {
            triggerBtn.setText("-- " + placeholder + " --");
            triggerBtn.setForeground(Theme.TEXT_MUTED);
            triggerBtn.setToolTipText(null);
        } else {
            String joined = String.join(", ", names);
            triggerBtn.setText(names.size() <= 2 ? joined : names.size() + " outlets selected");
            triggerBtn.setForeground(Theme.TEXT_PRIMARY);
            triggerBtn.setToolTipText(joined);
        }
    }
}
