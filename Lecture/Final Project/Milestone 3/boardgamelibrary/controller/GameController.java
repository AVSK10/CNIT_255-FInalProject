package boardgamelibrary.controller;

import boardgamelibrary.model.Game;
import boardgamelibrary.model.GameRepository;
import boardgamelibrary.view.GameView;

/**
 * Coordinates user actions between the Swing View and GameRepository.
 * The repository is always stored as its interface type.
 *
 * @author Aryan Kondapalli
 */
public class GameController {
    private final GameRepository repository;
    private final GameView view;

    public GameController(GameRepository repository, GameView view) {
        if (repository == null || view == null) {
            throw new IllegalArgumentException("Repository and view are required.");
        }
        this.repository = repository;
        this.view = view;
        view.onCreate(this::createGame);
        view.onUpdate(this::updateGame);
        view.onDelete(this::deleteGame);
        view.onClear(this::clearForm);
        view.onSelectionChanged(this::selectGame);
        loadGames();
    }

    public void loadGames() {
        try {
            view.refreshTable(repository.findAll());
        } catch (RuntimeException ex) {
            view.showStatus("Could not load games: " + ex.getMessage());
        }
    }

    public void createGame() {
        try {
            Game newGame = readForm(0);
            Game saved = repository.save(newGame);
            view.refreshTable(repository.findAll());
            view.clearForm();
            view.showStatus("Created game #" + saved.getId() + ": " + saved.getTitle());
        } catch (IllegalArgumentException ex) {
            view.showStatus("Cannot create game: " + ex.getMessage());
        } catch (RuntimeException ex) {
            view.showStatus("Could not save the game: " + ex.getMessage());
        }
    }

    public void updateGame() {
        int id = view.getSelectedGameId();
        if (id < 0) {
            view.showStatus("Select a game before clicking Update.");
            return;
        }
        try {
            Game current = repository.findById(id);
            if (current == null) {
                view.showStatus("Selected game is no longer available.");
                loadGames();
                return;
            }
            Game edited = readForm(id);
            Game saved = repository.save(edited);
            view.refreshTable(repository.findAll());
            view.clearForm();
            view.showStatus("Updated game #" + saved.getId() + ": " + saved.getTitle());
        } catch (IllegalArgumentException ex) {
            view.showStatus("Cannot update game: " + ex.getMessage());
        } catch (RuntimeException ex) {
            view.showStatus("Could not update the game: " + ex.getMessage());
        }
    }

    public void deleteGame() {
        int id = view.getSelectedGameId();
        if (id < 0) {
            view.showStatus("Select a game before clicking Delete.");
            return;
        }
        if (!view.confirmDelete()) {
            view.showStatus("Deletion canceled.");
            return;
        }
        try {
            repository.deleteById(id);
            view.refreshTable(repository.findAll());
            view.clearForm();
            view.showStatus("Deleted game #" + id + ".");
        } catch (RuntimeException ex) {
            view.showStatus("Could not delete the game: " + ex.getMessage());
        }
    }

    public void clearForm() {
        view.clearForm();
        view.showStatus("Form cleared. Your collection is unchanged.");
    }

    private void selectGame() {
        int id = view.getSelectedGameId();
        if (id < 0) {
            return;
        }
        try {
            Game game = repository.findById(id);
            if (game == null) {
                view.showStatus("Selected game is no longer available.");
                loadGames();
            } else {
                view.setForm(game);
                view.showStatus("Editing game #" + id + ".");
            }
        } catch (RuntimeException ex) {
            view.showStatus("Could not load selected game: " + ex.getMessage());
        }
    }

    private Game readForm(int id) {
        String title = GameInputValidator.validateText(view.getTitleInput(), "Game title");
        String publisher = GameInputValidator.validateText(view.getPublisherInput(), "Publisher");
        double price = GameInputValidator.parsePrice(view.getPriceInput());
        return new Game(id, title, publisher, price, view.getExpansionInput());
    }
}
