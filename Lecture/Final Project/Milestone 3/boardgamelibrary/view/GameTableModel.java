package boardgamelibrary.view;

import boardgamelibrary.model.Game;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Read-only table presentation of the current board-game collection.
 * All changes are initiated through the controller and repository.
 *
 * @author Aryan Kondapalli
 */
public class GameTableModel extends AbstractTableModel {
    private static final String[] COLUMNS = {"ID", "Title", "Publisher", "Price", "Expansion"};
    private List<Game> games = new ArrayList<>();

    public void setGames(List<Game> updatedGames) {
        games = new ArrayList<>();
        for (Game game : updatedGames) {
            games.add(new Game(game));
        }
        fireTableDataChanged();
    }

    public Game getGameAt(int modelRow) {
        if (modelRow < 0 || modelRow >= games.size()) {
            return null;
        }
        return new Game(games.get(modelRow));
    }

    @Override
    public int getRowCount() {
        return games.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }

    @Override
    public Object getValueAt(int row, int column) {
        Game game = games.get(row);
        switch (column) {
            case 0:
                return game.getId();
            case 1:
                return game.getTitle();
            case 2:
                return game.getPublisher();
            case 3:
                return String.format(Locale.US, "$%.2f", game.getPrice());
            case 4:
                return game.isExpansion() ? "Yes" : "No";
            default:
                return "";
        }
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return column == 0 ? Integer.class : String.class;
    }
}
