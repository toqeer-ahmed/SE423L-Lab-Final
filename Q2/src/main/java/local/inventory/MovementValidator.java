package local.inventory;

public class MovementValidator {
    public static final int MAX_QUANTITY = 1000;

    public void validate(StockMovement movement) {
        if (movement == null) {
            throw new IllegalArgumentException("Movement is required");
        }
        if (movement.sku() == null || movement.sku().isBlank()) {
            throw new IllegalArgumentException("SKU is required");
        }
        if (movement.quantity() < 1 || movement.quantity() > MAX_QUANTITY) {
            throw new IllegalArgumentException("Quantity must be between 1 and " + MAX_QUANTITY);
        }
        if (movement.type() == null) {
            throw new IllegalArgumentException("Movement type is required");
        }
    }
}
