package boardgamelibrary.view;

import boardgamelibrary.model.Item;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.table.AbstractTableModel;

/**
 * Tells the JTable what to show: one row per game, one column per field.
 * Unit 8 - inheritance for a real reason: AbstractTableModel already does
 * the bookkeeping; we supply only the methods that are about games.
 *
 * @author Aryan Kondapalli
 * @author Lakulish Saini
 */
public class ItemTableModel extends AbstractTableModel {

    private static final String[] COLUMNS = {"ID", "Title", "Publisher", "Price", "Expansion"};

    private List<Item> items = new ArrayList<>();

    /** Replaces every row, then tells the JTable to redraw itself. */
    public void setItems(List<Item> newItems) {
        items = new ArrayList<>(newItems);   // our own copy - Unit 7
        fireTableDataChanged();
    }

    /** The game shown in a row, or null if the row number is out of range. */
    public Item getItemAt(int row) {
        if (row < 0 || row >= items.size()) {
            return null;
        }
        return items.get(row);
    }

    @Override
    public int getRowCount() {
        return items.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    /** Tells the JTable what kind of value each column holds. */
    @Override
    public Class<?> getColumnClass(int column) {
        switch (column) {
            case 0:
                return Integer.class;     // numbers line up right
            case 4:
                return Boolean.class;     // draws a check box
            default:
                return String.class;
        }
    }

    /** The table is read-only; changes go through the form and Controller. */
    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }

    @Override
    public Object getValueAt(int row, int column) {
        Item item = items.get(row);
        switch (column) {
            case 0:
                return item.getId();
            case 1:
                return item.getTitle();
            case 2:
                return item.getPublisher();
            case 3:
                return String.format(Locale.US, "$%.2f", item.getPrice());
            case 4:
                return item.isExpansion();
            default:
                return "";
        }
    }
}
