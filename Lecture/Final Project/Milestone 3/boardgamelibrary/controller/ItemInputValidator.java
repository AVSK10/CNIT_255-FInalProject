package boardgamelibrary.controller;

/**
 * Turns the form's price text into a number for ItemController.
 * Validation (is the text a number?) lives here; encapsulation (is the
 * number allowed?) stays in Item's setters (brief 2.6).
 *
 * @author Aryan Kondapalli
 * @author Lakulish Saini
 */
public final class ItemInputValidator {

    private ItemInputValidator() {
        // Utility class; no instances.
    }

    /**
     * Parses the price typed into the form.
     *
     * @throws IllegalArgumentException with a message ready to show the user
     *         when the price is empty or is not a number
     */
    public static double parsePrice(String priceText) {
        String text = priceText == null ? "" : priceText.trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException("Price is required.");
        }
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Price must be a number, for example 39.99.");
        }
    }
}
