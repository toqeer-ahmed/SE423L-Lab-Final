package local.inventory;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InventoryIntegrationTest {
    @Test
    void receivesSellsAndRejectsOverselling() {
        List<String> events = new ArrayList<>();
        var service = new InventoryService(new MovementValidator(), new InMemoryStockRepository(),
                new BasicStockAdvisor(), events::add);
        assertEquals(10, service.process(new StockMovement("PEN", 10, MovementType.RECEIVE)).remainingStock());
        assertEquals(7, service.process(new StockMovement("PEN", 3, MovementType.SELL)).remainingStock());
        assertThrows(InsufficientStockException.class,
                () -> service.process(new StockMovement("PEN", 8, MovementType.SELL)));
        assertEquals(0, service.process(new StockMovement("PEN", 7, MovementType.SELL)).remainingStock());
        assertEquals(4, events.size());
        assertEquals("FAILED reason=InsufficientStockException", events.get(2));
    }
}
