package local.inventory;

public class BasicStockAdvisor implements StockAdvisor {
    @Override
    public String advise(StockMovement movement) {
        return movement.quantity() >= 100 ? "Bulk movement" : "Routine movement";
    }
}
