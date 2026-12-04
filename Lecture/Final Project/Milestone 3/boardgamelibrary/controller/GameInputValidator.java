package boardgamelibrary.controller;

/**
 * Converts and validates data entered into the game form.
 * Entity-level constraints are still enforced by Game itself.
 *
 * @author Aryan Kondapalli
 */
public final class GameInputValidator {
    private GameInputValidator() {
        // Utility class; no instances.
    }

    public static String validateText(String raw, String label) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " cannot be blank.");
        }
        return raw.trim();
    }

    public static double parsePrice(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("Price is required.");
        }
        try {
            double price = Double.parseDouble(raw.trim());
            if (!Double.isFinite(price)) {
                throw new IllegalArgumentException("Price must be a valid number.");
            }
            return price;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Price must be a number.", ex);
        }
    }
}
