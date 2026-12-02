// Colors each row of the plant table by its status: red for Overdue, yellow for Due Today, green for OK.
// It only reads the Status column's text; Garden and Plant still decide what the status is.
// BEYOND CSC110: a "renderer" is how a JTable draws each cell. Extending the default one is inheritance.
import java.awt.Color;
import java.awt.Component;
import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class StatusCellRenderer extends DefaultTableCellRenderer {
    private int statusColumn;

    public StatusCellRenderer(int statusColumn) {
        this.statusColumn = statusColumn;
    }

    // BEYOND CSC110: Swing calls this for every cell it draws. We start from the normal cell, then recolor it.
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        Component cell = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        if (column == statusColumn) {
            cell.setFont(SproutTheme.BOLD);
        } else {
            cell.setFont(SproutTheme.BODY);
        }
        if (isSelected) {
            cell.setBackground(SproutTheme.GREEN); // the green "selected" look
            cell.setForeground(SproutTheme.WHITE);
            return cell;
        }
        String status = (String) table.getValueAt(row, statusColumn);
        cell.setBackground(backgroundFor(status));
        cell.setForeground(textFor(status, column));
        return cell;
    }

    private Color backgroundFor(String status) {
        if (status.equals(Plant.OVERDUE)) {
            return SproutTheme.OVERDUE_BACKGROUND;
        }
        if (status.equals(Plant.DUE_TODAY)) {
            return SproutTheme.DUE_BACKGROUND;
        }
        return SproutTheme.CARD;
    }

    // Only the Status word itself gets the strong color; the rest of the row stays dark and easy to read.
    private Color textFor(String status, int column) {
        if (column != statusColumn) {
            return SproutTheme.INK;
        }
        if (status.equals(Plant.OVERDUE)) {
            return SproutTheme.OVERDUE_TEXT;
        }
        if (status.equals(Plant.DUE_TODAY)) {
            return SproutTheme.DUE_TEXT;
        }
        return SproutTheme.GREEN;
    }
}
