package boardgamelibrary;

import boardgamelibrary.model.Item;
import boardgamelibrary.model.ItemRepository;
import boardgamelibrary.model.InMemoryItemRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Milestone 2 console demo, kept as ConsoleMain (M2 Main renamed).
 * Console-only demonstration of Board Game Library CRUD operations.
 * Milestone 2 uses an in-memory repository; the GUI and persistent
 * repository will be completed in later milestones.
 *
 * @author Aryan Kondapalli
 * @author Lakulish Saini
 */
public class ConsoleMain {

    public static void main(String[] args) {
        System.out.println(System.getProperty("user.name"));
        System.out.println(LocalDateTime.now());

        System.out.println("\n=== BOARD GAME LIBRARY: MILESTONE 2 ===");
        ItemRepository repository = new InMemoryItemRepository();

        System.out.println("\n[1] CREATE: Add three games");
        Item wingspan = repository.save(new Item("Wingspan", "Stonemaier Games", 59.99, false));
        Item cascadia = repository.save(new Item("Cascadia", "Flatout Games", 39.99, false));
        Item oceania = repository.save(new Item("Wingspan: Oceania", "Stonemaier Games", 34.99, true));
        System.out.println("Created: " + wingspan);
        System.out.println("Created: " + cascadia);
        System.out.println("Created: " + oceania);
        check(wingspan.getId() == 1 && cascadia.getId() == 2 && oceania.getId() == 3,
                "Automatic IDs assigned");

        System.out.println("\n[2] READ: List records and find by ID");
        printAll(repository);
        Item found = repository.findById(wingspan.getId());
        System.out.println("Found: " + found);
        check(found != null && found.getTitle().equals("Wingspan"), "Lookup by ID");

        System.out.println("\n[3] UPDATE: Change Wingspan price");
        found.setPrice(49.99);
        Item updated = repository.save(found);
        System.out.println("Updated: " + updated);
        check(repository.findById(wingspan.getId()).getPrice() == 49.99,
                "Updated value saved");
        printAll(repository);

        System.out.println("\n[4] DELETE: Remove Cascadia");
        repository.deleteById(cascadia.getId());
        check(repository.findById(cascadia.getId()) == null, "Deleted record no longer exists");
        printAll(repository);

        System.out.println("\n[5] VALIDATION: Reject invalid inputs");
        expectFailure("Negative price",
                () -> new Item("Invalid", "Publisher", -1, false));
        expectFailure("Blank title",
                () -> new Item("   ", "Publisher", 10, false));
        expectFailure("Non-finite price",
                () -> new Item("Invalid", "Publisher", Double.NaN, false));
        expectFailure("Update missing record",
                () -> repository.save(new Item(999, "Unknown", "Publisher", 10, false)));
        expectFailure("Delete missing record",
                () -> repository.deleteById(999));
        check(repository.findById(999) == null, "Missing ID returns null");

        System.out.println("\n[6] DEFENSIVE COPIES");
        List<Item> externalList = repository.findAll();
        externalList.clear();
        check(repository.findAll().size() == 2, "Returned list does not expose internal list");
        Item externalGame = repository.findById(wingspan.getId());
        externalGame.setPrice(1);
        check(repository.findById(wingspan.getId()).getPrice() == 49.99,
                "Returned game does not expose stored object");

        System.out.println("\nFINAL RECORDS:");
        printAll(repository);
        check(repository.findAll().size() == 2, "Two games remain");
        System.out.println("\nALL MILESTONE 2 CHECKS PASSED.");
    }

    private static void printAll(ItemRepository repository) {
        List<Item> games = repository.findAll();
        if (games.isEmpty()) {
            System.out.println("No games stored.");
        } else {
            for (Item game : games) {
                System.out.println("  " + game);
            }
        }
    }

    private static void check(boolean condition, String description) {
        if (!condition) {
            throw new AssertionError("FAILED: " + description);
        }
        System.out.println("PASS: " + description);
    }

    private static void expectFailure(String description, Runnable operation) {
        try {
            operation.run();
        } catch (IllegalArgumentException ex) {
            System.out.println("PASS: " + description + " rejected: " + ex.getMessage());
            return;
        }
        throw new AssertionError("FAILED: " + description + " should be rejected");
    }
}
