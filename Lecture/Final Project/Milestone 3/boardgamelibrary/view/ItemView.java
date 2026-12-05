package boardgamelibrary.view;

import boardgamelibrary.model.Item;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;

/**
 * The window. It shows data and reports clicks, and decides nothing.
 * Unit 8 - inheritance: an ItemView IS a JFrame, with our parts added.
 * Layer rule (brief 2.4): no java.sql here, and no repository is named.
 * Its widgets stay private; the Controller talks to it through methods.
 *
 * @author Lakulish Saini
 * @author Aryan Kondapalli
 */
public class ItemView extends JFrame {

    private final JTextField titleField = new JTextField(21);
    private final JTextField publisherField = new JTextField(21);
    private final JTextField priceField = new JTextField(12);
    private final JCheckBox expansionBox = new JCheckBox("This is an expansion");

    private final JButton createButton = new JButton("Create");
    private final JButton updateButton = new JButton("Update");
    private final JButton deleteButton = new JButton("Delete");
    private final JButton clearButton = new JButton("Clear");

    private final ItemTableModel tableModel = new ItemTableModel();
    private final JTable table = new JTable(tableModel);
    private final JLabel statusLabel = new JLabel(" ", SwingConstants.LEFT);

    public ItemView() {
        super("Board Game Library");                      // window title
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);    // brief 2.7
        setLayout(new BorderLayout(12, 12));               // set before adding

        // --- the form and buttons, along the top ---
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Game details"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 8, 6, 8);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridy = 0;
        addRow(form, c, "Game title:", titleField);
        addRow(form, c, "Publisher:", publisherField);
        addRow(form, c, "Price, e.g. 39.99:", priceField);
        c.gridx = 1;
        form.add(expansionBox, c);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.add(createButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        JPanel north = new JPanel(new BorderLayout(0, 12));
        north.add(form, BorderLayout.CENTER);
        north.add(buttons, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        // --- the table, in the middle: it takes all the spare room ---
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(27);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.setAutoCreateRowSorter(true);                // click a header to sort
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(3).setMaxWidth(100);
        table.getColumnModel().getColumn(4).setMaxWidth(90);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder(
                "Game collection (select a row to edit or delete)"));
        add(scroll, BorderLayout.CENTER);

        // --- the status line, along the bottom ---
        statusLabel.setBorder(BorderFactory.createEmptyBorder(7, 9, 7, 9));
        add(statusLabel, BorderLayout.SOUTH);

        getRootPane().setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        setMinimumSize(new Dimension(720, 500));
        setSize(940, 640);                                 // sensible start size
        setLocationRelativeTo(null);                       // centre on screen
    }

    /** Puts a label beside a field on one row of the form. */
    private void addRow(JPanel panel, GridBagConstraints c, String label, JTextField field) {
        c.gridx = 0;
        c.weightx = 0;
        panel.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1;
        panel.add(field, c);
        c.gridy++;
    }

    // ===== Listeners: the Controller tells the View what to call =====

    public void addCreateListener(ActionListener listener) {
        createButton.addActionListener(listener);
    }

    public void addUpdateListener(ActionListener listener) {
        updateButton.addActionListener(listener);
    }

    public void addDeleteListener(ActionListener listener) {
        deleteButton.addActionListener(listener);
    }

    public void addClearListener(ActionListener listener) {
        clearButton.addActionListener(listener);
    }

    /** Runs the given code each time the user picks a different row. */
    public void addSelectionListener(Runnable listener) {
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {    // ignore the mouse-drag events
                listener.run();
            }
        });
    }

    // ===== Reading the form: always plain text, never parsed here =====

    public String getTitleInput() {
        return titleField.getText();
    }

    public String getPublisherInput() {
        return publisherField.getText();
    }

    /** The price as TEXT: turning it into a number is the Controller's job. */
    public String getPriceInput() {
        return priceField.getText();
    }

    public boolean isExpansionInput() {
        return expansionBox.isSelected();
    }

    // ===== Showing things =====

    public void showItems(List<Item> items) {
        tableModel.setItems(items);
    }

    /** The game in the selected row, or null when no row is selected. */
    public Item getSelectedItem() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        // The rows may be sorted, so map the on-screen row to the model row.
        return tableModel.getItemAt(table.convertRowIndexToModel(viewRow));
    }

    public void fillForm(Item item) {
        titleField.setText(item.getTitle());
        publisherField.setText(item.getPublisher());
        priceField.setText(String.format(Locale.US, "%.2f", item.getPrice()));
        expansionBox.setSelected(item.isExpansion());
    }

    /** Empties the form and deselects the table. Stored data is untouched. */
    public void clearForm() {
        table.clearSelection();
        titleField.setText("");
        publisherField.setText("");
        priceField.setText("");
        expansionBox.setSelected(false);
        titleField.requestFocusInWindow();
    }

    /** A success message, in green. */
    public void showMessage(String message) {
        statusLabel.setForeground(new Color(0, 110, 0));
        statusLabel.setText(message);
    }

    /** An error message, in red. */
    public void showError(String message) {
        statusLabel.setForeground(Color.RED.darker());
        statusLabel.setText(message);
    }

    /** Asks a yes/no question; true only if the user clicks Yes. */
    public boolean confirm(String question) {
        int answer = JOptionPane.showConfirmDialog(this, question,
                "Please confirm", JOptionPane.YES_NO_OPTION);
        return answer == JOptionPane.YES_OPTION;
    }
}
