package local.inventory;

public interface StockRepository {
    int apply(StockMovement movement);
}
