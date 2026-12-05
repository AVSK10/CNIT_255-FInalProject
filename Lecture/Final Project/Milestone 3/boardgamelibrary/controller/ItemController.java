package boardgamelibrary.controller;

import boardgamelibrary.model.Item;
import boardgamelibrary.model.ItemRepository;
import boardgamelibrary.view.ItemView;

import java.util.ArrayList;
import java.util.List;

/**
 * The only class that knows both the model and the view (brief 2.4).
 * The View reports a click; the Controller reads the form, asks the
 * repository to do the work, and tells the View what to show next.
 *
 * @author Lakulish Saini
 * @author Aryan Kondapalli
 */
public class ItemController {

    // Unit 8 - polymorphism: declared as the interface, never the class.
    private final ItemRepository repository;
    private final ItemView view;

    public ItemController(ItemRepository repository, ItemView view) {
        this.repository = repository;
        this.view = view;

        // Lambdas (Unit 11): "when Create is clicked, run createItem()".
        view.addCreateListener(e -> createItem());
        view.addUpdateListener(e -> updateItem());
        view.addDeleteListener(e -> deleteItem());
        view.addClearListener(e -> clearForm());
        view.addSelectionListener(this::showSelectedItem);

        loadSampleItemsIfEmpty();
        refreshTable();
        view.showMessage("Ready. " + repository.findAll().size() + " games loaded.");
    }

    // ===== The four operations, plus Clear =====

    private void createItem() {
        Item item = readForm(0);                // 0 = new, so save() creates
        if (item == null) {
            return;                             // readForm already told the user
        }
        Item saved = repository.save(item);
        refreshTable();
        view.clearForm();
        view.showMessage("Saved " + saved.getTitle() + " as #" + saved.getId() + ".");
    }

    private void updateItem() {
        Item selected = view.getSelectedItem();
        if (selected == null) {
            view.showError("Nothing selected. Click a game in the table first.");
            return;
        }
        Item changed = readForm(selected.getId());  // same id, so save() replaces
        if (changed == null) {
            return;                             // readForm already told the user
        }
        Item saved = repository.save(changed);
        refreshTable();
        view.clearForm();
        view.showMessage("Updated #" + saved.getId() + " " + saved.getTitle() + ".");
    }

    private void deleteItem() {
        Item selected = view.getSelectedItem();
        if (selected == null) {
            view.showError("Nothing selected. Click a game in the table first.");
            return;
        }
        if (!view.confirm("Delete #" + selected.getId() + " " + selected.getTitle() + "?")) {
            view.showMessage("Delete cancelled. Nothing was changed.");
            return;
        }
        repository.deleteById(selected.getId());
        refreshTable();
        view.clearForm();
        view.showMessage("Deleted " + selected.getTitle() + ".");
    }

    private void clearForm() {
        view.clearForm();
        view.showMessage("Form cleared. Nothing stored was changed.");
    }

    /** Runs when the user clicks a row: copy that game into the form. */
    private void showSelectedItem() {
        Item selected = view.getSelectedItem();
        if (selected == null) {
            return;     // clearForm deselects the table, which also runs this
        }
        view.fillForm(selected);
        view.showMessage("Selected #" + selected.getId() + ". Edit, then Update or Delete.");
    }

    // ===== Helpers =====

    /**
     * Turns the form's text into an Item, or returns null after telling
     * the user what is wrong. The form is left as it is, so the user keeps
     * everything they typed (brief 2.6). This is M2's validation, moved here.
     */
    private Item readForm(int id) {
        String priceText = view.getPriceInput().trim();
        if (priceText.isEmpty()) {
            view.showError("Price is required.");
            return null;
        }
        double price;
        try {
            price = Double.parseDouble(priceText);
        } catch (NumberFormatException e) {
            view.showError("Price must be a number, for example 39.99.");
            return null;
        }
        try {
            // The entity's setters check the title, publisher and negative price.
            return new Item(id, view.getTitleInput(), view.getPublisherInput(),
                    price, view.isExpansionInput());
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
            return null;
        }
    }

    private void refreshTable() {
        view.showItems(repository.findAll());
    }

    /** An empty store gets the ten sample games, so the table is never blank. */
    private void loadSampleItemsIfEmpty() {
        if (repository.findAll().isEmpty()) {
            for (Item item : sampleItems()) {
                repository.save(item);
            }
        }
    }

    /** Ten seed games (brief 4.2: seed data); the first three are M2's. */
    private List<Item> sampleItems() {
        List<Item> list = new ArrayList<>();
        list.add(new Item("Wingspan", "Stonemaier Games", 59.99, false));
        list.add(new Item("Cascadia", "Flatout Games", 39.99, false));
        list.add(new Item("Wingspan: Oceania", "Stonemaier Games", 34.99, true));
        list.add(new Item("Catan", "Catan Studio", 49.99, false));
        list.add(new Item("Catan: Seafarers", "Catan Studio", 44.99, true));
        list.add(new Item("Ticket to Ride", "Days of Wonder", 54.99, false));
        list.add(new Item("Azul", "Next Move Games", 39.99, false));
        list.add(new Item("Carcassonne", "Z-Man Games", 34.99, false));
        list.add(new Item("Pandemic", "Z-Man Games", 44.99, false));
        list.add(new Item("Pandemic: On the Brink", "Z-Man Games", 34.99, true));
        return list;
    }
}
