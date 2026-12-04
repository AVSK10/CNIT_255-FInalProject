package boardgamelibrary;

import boardgamelibrary.controller.GameController;
import boardgamelibrary.model.GameRepository;
import boardgamelibrary.model.InMemoryGameRepository;
import boardgamelibrary.view.GameView;

import java.time.LocalDateTime;
import javax.swing.SwingUtilities;

/**
 * Starts the Board Game Library GUI using the in-memory repository.
 * The repository implementation can be changed here for Milestone 4.
 *
 * @author Aryan Kondapalli
 * @author Lakulish Saini
 */
public class Main {
    public static void main(String[] args) {
        System.out.println(System.getProperty("user.name"));
        System.out.println(LocalDateTime.now());

        SwingUtilities.invokeLater(() -> {
            GameRepository repository = new InMemoryGameRepository();
            GameView view = new GameView();
            new GameController(repository, view);
            view.setVisible(true);
        });
    }
}
