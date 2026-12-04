package boardgamelibrary.view;

import boardgamelibrary.model.Game;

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
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

/**
 * The Swing View displays a table, input form, action buttons and messages.
 * It contains no storage access or CRUD business logic.
 *
 * @author Aryan Kondapalli
 */
public class GameView extends JFrame {
    private final JTextField titleField = new JTextField(21);
    private final JTextField publisherField = new JTextField(21);
    private final JTextField priceField = new JTextField(12);
    private final JCheckBox expansionCheck = new JCheckBox("This is an expansion");
    private final JButton createButton = new JButton("Create");
    private final JButton updateButton = new JButton("Update");
    private final JButton deleteButton = new JButton("Delete");
    private final JButton clearButton = new JButton("Clear");
    private final GameTableModel tableModel = new GameTableModel();
    private final JTable gameTable = new JTable(tableModel);
    private final JLabel statusLabel = new JLabel("Ready.", SwingConstants.LEFT);

    public GameView() {
        super("Board Game Library");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(720, 500));
        setSize(940, 640);
        setLocationRelativeTo(null);
        buildLayout();
    }

    private void buildLayout() {
        JPanel content = new JPanel(new BorderLayout(12, 12));
        content.setBorder(new EmptyBorder(16, 16, 16, 16));
        setContentPane(content);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Game details"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 8, 6, 8);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridy = 0;
        addRow(form, c, "Game title:", titleField);
        addRow(form, c, "Publisher:", publisherField);
        addRow(form, c, "Price ($):", priceField);
        c.gridx = 1;
        c.gridy++;
        form.add(expansionCheck, c);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.add(createButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        JPanel north = new JPanel(new BorderLayout(0, 12));
        north.add(form, BorderLayout.CENTER);
        north.add(buttons, BorderLayout.SOUTH);
        content.add(north, BorderLayout.NORTH);

        gameTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        gameTable.setRowHeight(27);
        gameTable.setFillsViewportHeight(true);
        gameTable.getTableHeader().setReorderingAllowed(false);
        gameTable.setAutoCreateRowSorter(true);
        JScrollPane tableScroll = new JScrollPane(gameTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Game collection (select a row to edit or delete)"));
        content.add(tableScroll, BorderLayout.CENTER);

        statusLabel.setBorder(BorderFactory.createEmptyBorder(7, 9, 7, 9));
        content.add(statusLabel, BorderLayout.SOUTH);
    }

    private void addRow(JPanel panel, GridBagConstraints c, String label, JTextField field) {
        c.gridx = 0;
        c.weightx = 0;
        panel.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1;
        panel.add(field, c);
        c.gridy++;
    }

    public void onCreate(Runnable action) {
        createButton.addActionListener(e -> action.run());
    }

    public void onUpdate(Runnable action) {
        updateButton.addActionListener(e -> action.run());
    }

    public void onDelete(Runnable action) {
        deleteButton.addActionListener(e -> action.run());
    }

    public void onClear(Runnable action) {
        clearButton.addActionListener(e -> action.run());
    }

    public void onSelectionChanged(Runnable action) {
        gameTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                action.run();
            }
        });
    }

    public String getTitleInput() {
        return titleField.getText();
    }

    public String getPublisherInput() {
        return publisherField.getText();
    }

    public String getPriceInput() {
        return priceField.getText();
    }

    public boolean getExpansionInput() {
        return expansionCheck.isSelected();
    }

    public int getSelectedGameId() {
        int row = gameTable.getSelectedRow();
        if (row < 0) {
            return -1;
        }
        Game game = tableModel.getGameAt(gameTable.convertRowIndexToModel(row));
        return game == null ? -1 : game.getId();
    }

    public void setForm(Game game) {
        titleField.setText(game.getTitle());
        publisherField.setText(game.getPublisher());
        priceField.setText(String.format(java.util.Locale.US, "%.2f", game.getPrice()));
        expansionCheck.setSelected(game.isExpansion());
    }

    /** Clears input fields and selection, but does not modify stored records. */
    public void clearForm() {
        gameTable.clearSelection();
        titleField.setText("");
        publisherField.setText("");
        priceField.setText("");
        expansionCheck.setSelected(false);
        titleField.requestFocusInWindow();
    }

    public void refreshTable(List<Game> games) {
        tableModel.setGames(games);
    }

    public boolean confirmDelete() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete the selected game? This cannot be undone.",
                "Confirm deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        return choice == JOptionPane.YES_OPTION;
    }

    public void showStatus(String message) {
        statusLabel.setText(message);
    }
}
