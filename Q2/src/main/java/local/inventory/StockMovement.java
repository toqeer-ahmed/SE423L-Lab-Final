package local.inventory;

public record StockMovement(String sku, int quantity, MovementType type) {}
