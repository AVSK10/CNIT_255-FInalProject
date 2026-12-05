package boardgamelibrary;

import boardgamelibrary.controller.ItemController;
import boardgamelibrary.model.InMemoryItemRepository;
import boardgamelibrary.model.ItemRepository;
import boardgamelibrary.view.ItemView;

import java.awt.GraphicsEnvironment;
import java.time.LocalDateTime;
import javax.swing.SwingUtilities;

/**
 * Milestone 3: starts the Board Game Library Swing application.
 * Unit 12 - every Swing object is built on the event dispatch thread,
 * inside SwingUtilities.invokeLater (brief 2.5).
 * The M2 console demo still runs as ConsoleMain.
 *
 * @author Aryan Kondapalli
 * @author Lakulish Saini
 */
public class Main {

    public static void main(String[] args) {
        System.out.println(System.getProperty("user.name"));
        System.out.println(LocalDateTime.now());

        if (GraphicsEnvironment.isHeadless()) {
            // No screen (for example, an autograder): a JFrame cannot be shown.
            System.out.println("No display available. Run Main on a desktop to open the window.");
            return;
        }

        SwingUtilities.invokeLater(() -> {
            ItemRepository repository = new InMemoryItemRepository();
            // In M4 the line above becomes:
            // ItemRepository repository = new PersistentItemRepository();
            ItemView view = new ItemView();
            new ItemController(repository, view);
            view.setVisible(true);
        });
    }
}
