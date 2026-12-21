package local.inventory;

import java.util.HashMap;
import java.util.Map;

public class InMemoryStockRepository implements StockRepository {
    private final Map<String, Integer> stock = new HashMap<>();

    @Override
    public synchronized int apply(StockMovement movement) {
        int current = stock.getOrDefault(movement.sku(), 0);
        int next;
        if (movement.type() == MovementType.RECEIVE) {
            next = Math.addExact(current, movement.quantity());
        } else if (movement.type() == MovementType.SELL) {
            if (current < movement.quantity()) {
                throw new InsufficientStockException(movement.sku());
            }
            next = current - movement.quantity();
        } else {
            throw new IllegalArgumentException("Movement type is required");
        }
        stock.put(movement.sku(), next);
        return next;
    }
}
