package boardgamelibrary.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Stores board games in memory using an ArrayList.
 * Records are lost when the program closes.
 *
 * @author Aryan Kondapalli
 * @author Lakulish Saini
 */
public class InMemoryItemRepository implements ItemRepository {
    private final List<Item> games = new ArrayList<>();
    private int nextId = 1;

    /** Returns a defensive copy of the collection and each Item object. */
    @Override
    public List<Item> findAll() {
        List<Item> result = new ArrayList<>();
        for (Item game : games) {
            result.add(new Item(game));
        }
        return result;
    }

    @Override
    public Item findById(int id) {
        for (Item game : games) {
            if (game.getId() == id) {
                return new Item(game);
            }
        }
        return null;
    }

    @Override
    public Item save(Item game) {
        if (game == null) {
            throw new IllegalArgumentException("Cannot save a null game.");
        }

        if (game.getId() == 0) {
            Item storedGame = new Item(game);
            storedGame.setId(nextId++);
            games.add(storedGame);
            return new Item(storedGame);
        }

        for (int i = 0; i < games.size(); i++) {
            if (games.get(i).getId() == game.getId()) {
                Item storedGame = new Item(game);
                games.set(i, storedGame);
                return new Item(storedGame);
            }
        }

        throw new IllegalArgumentException("Cannot update: game ID "
                + game.getId() + " does not exist.");
    }

    @Override
    public void deleteById(int id) {
        for (int i = 0; i < games.size(); i++) {
            if (games.get(i).getId() == id) {
                games.remove(i);
                return;
            }
        }

        throw new IllegalArgumentException("Cannot delete: game ID "
                + id + " does not exist.");
    }
}
