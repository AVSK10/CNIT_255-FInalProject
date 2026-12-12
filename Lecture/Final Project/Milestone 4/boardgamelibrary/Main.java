package boardgamelibrary;

import boardgamelibrary.controller.ItemController;
import boardgamelibrary.model.InMemoryItemRepository;
import boardgamelibrary.model.ItemRepository;
import boardgamelibrary.model.PersistentItemRepository;
import boardgamelibrary.view.ItemView;

import java.awt.GraphicsEnvironment;
import java.time.LocalDateTime;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Launches the Board Game Library Swing GUI and persistent repository.
 * Change only the repository initialization line to use in-memory storage.
 *
 * @author Aryan Kondapalli
 * @author Lakulish Saini
 */
public class Main {
    public static void main(String[] args) {
        System.out.println(System.getProperty("user.name"));
        System.out.println(LocalDateTime.now());

        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("GUI not launched because there is no desktop display.");
            return;
        }

        SwingUtilities.invokeLater(() -> {
            try {
                ItemRepository repository = new PersistentItemRepository();
                // For a temporary, in-memory demo, change ONLY the line above to:
                // ItemRepository repository = new InMemoryItemRepository();
                ItemView view = new ItemView();
                new ItemController(repository, view);
                view.setVisible(true);
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(null,
                        "The Board Game Library could not start.\n" + ex.getMessage(),
                        "Storage error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
