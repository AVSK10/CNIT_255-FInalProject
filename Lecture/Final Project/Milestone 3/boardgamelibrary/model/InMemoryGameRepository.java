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
public class InMemoryGameRepository implements GameRepository {
    private final List<Game> games = new ArrayList<>();
    private int nextId = 1;

    /** Returns a defensive copy of the collection and each Game object. */
    @Override
    public List<Game> findAll() {
        List<Game> result = new ArrayList<>();
        for (Game game : games) {
            result.add(new Game(game));
        }
        return result;
    }

    @Override
    public Game findById(int id) {
        for (Game game : games) {
            if (game.getId() == id) {
                return new Game(game);
            }
        }
        return null;
    }

    @Override
    public Game save(Game game) {
        if (game == null) {
            throw new IllegalArgumentException("Cannot save a null game.");
        }

        if (game.getId() == 0) {
            Game storedGame = new Game(game);
            storedGame.setId(nextId++);
            games.add(storedGame);
            return new Game(storedGame);
        }

        for (int i = 0; i < games.size(); i++) {
            if (games.get(i).getId() == game.getId()) {
                Game storedGame = new Game(game);
                games.set(i, storedGame);
                return new Game(storedGame);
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
