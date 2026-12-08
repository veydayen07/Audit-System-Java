package util;

import java.awt.*;
import java.util.function.IntConsumer;
import javax.swing.*;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;

/**
 * Kolom aksi (Edit / Delete atau Delete-only) pada JTable.
 */
public final class TableActionColumn {

    private TableActionColumn() {}

    public static void attach(JTable table, int colIndex, IntConsumer onEdit, IntConsumer onDelete) {
        TableColumn col = table.getColumnModel().getColumn(colIndex);
        boolean hasEdit = onEdit != null;
        int width = hasEdit ? 136 : 78;
        col.setMinWidth(width);
        col.setMaxWidth(width);
        col.setPreferredWidth(width);
        col.setCellRenderer(new ActionRenderer(hasEdit));
        col.setCellEditor(new ActionEditor(table, onEdit, onDelete));
    }

    private static JPanel buildPanel(boolean hasEdit, boolean selected) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        panel.setOpaque(true);
        panel.setBackground(selected ? Theme.TABLE_SELECT : Color.WHITE);

        if (hasEdit) {
            JButton edit = makeBtn("Edit", Theme.PRIMARY, Color.WHITE);
            panel.add(edit);
        }
        JButton del = makeBtn("Delete", Theme.DANGER, Color.WHITE);
        panel.add(del);
        return panel;
    }

    private static JButton makeBtn(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setFont(Theme.font(Font.BOLD, 11));
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setMargin(new Insets(3, 8, 3, 8));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private static class ActionRenderer implements TableCellRenderer {
        private final boolean hasEdit;
        ActionRenderer(boolean hasEdit) { this.hasEdit = hasEdit; }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            JPanel p = buildPanel(hasEdit, isSelected);
            if (!isSelected) {
                p.setBackground(row % 2 == 0 ? Color.WHITE : Theme.TABLE_ALT);
            }
            return p;
        }
    }

    private static class ActionEditor extends AbstractCellEditor implements TableCellEditor {
        private final JPanel panel;
        private int editingRow = -1;

        ActionEditor(JTable table, IntConsumer onEdit, IntConsumer onDelete) {
            boolean hasEdit = onEdit != null;
            panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
            panel.setOpaque(true);

            if (hasEdit) {
                JButton editBtn = makeBtn("Edit", Theme.PRIMARY, Color.WHITE);
                editBtn.addActionListener(e -> {
                    int row = editingRow;
                    fireEditingStopped();
                    if (row >= 0 && row < table.getRowCount()) {
                        onEdit.accept(row);
                    }
                });
                panel.add(editBtn);
            }
            JButton delBtn = makeBtn("Delete", Theme.DANGER, Color.WHITE);
            delBtn.addActionListener(e -> {
                int row = editingRow;
                fireEditingStopped();
                if (row >= 0 && row < table.getRowCount() && onDelete != null) {
                    onDelete.accept(row);
                }
            });
            panel.add(delBtn);
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            editingRow = row;
            panel.setBackground(Theme.TABLE_SELECT);
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return "";
        }
    }
}
