package local.inventory;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InventoryServiceTest {
    private static class RepositoryMock implements StockRepository {
        int calls;

        @Override
        public int apply(StockMovement movement) {
            calls++;
            return 42;
        }
    }

    private static class AdvisorSpy implements StockAdvisor {
        private final StockAdvisor real = new BasicStockAdvisor();
        int calls;

        @Override
        public String advise(StockMovement movement) {
            calls++;
            return real.advise(movement);
        }
    }

    @Test
    void processesWithStubAndMock() {
        var repository = new RepositoryMock();
        StockAdvisor stub = movement -> "Fixed advice";
        List<String> events = new ArrayList<>();
        var service = new InventoryService(new MovementValidator(), repository, stub, events::add);
        var receipt = service.process(new StockMovement("PEN", 2, MovementType.RECEIVE));
        assertEquals(42, receipt.remainingStock());
        assertEquals("Fixed advice", receipt.advice());
        assertEquals(1, repository.calls);
        assertTrue(events.get(0).startsWith("COMPLETED"));
    }

    @Test
    void observesAdvisorWithSpy() {
        var spy = new AdvisorSpy();
        var service = new InventoryService(new MovementValidator(), new RepositoryMock(), spy, event -> {});
        var receipt = service.process(new StockMovement("PEN", 100, MovementType.RECEIVE));
        assertEquals("Bulk movement", receipt.advice());
        assertEquals(1, spy.calls);
    }

    @Test
    void rejectsInvalidInputBeforeCallingRepository() {
        var repository = new RepositoryMock();
        List<String> events = new ArrayList<>();
        var service = new InventoryService(new MovementValidator(), repository,
                new BasicStockAdvisor(), events::add);
        assertThrows(IllegalArgumentException.class,
                () -> service.process(new StockMovement("PEN", 0, MovementType.SELL)));
        assertEquals(0, repository.calls);
        assertEquals("FAILED reason=IllegalArgumentException", events.get(0));
    }

    @Test
    void propagatesAdviceFailureWithoutChangingStock() {
        var repository = new RepositoryMock();
        StockAdvisor failing = movement -> { throw new IllegalStateException("Unavailable"); };
        var service = new InventoryService(new MovementValidator(), repository, failing, event -> {});
        var error = assertThrows(AdviceException.class,
                () -> service.process(new StockMovement("PEN", 1, MovementType.RECEIVE)));
        assertTrue(error.getCause() instanceof IllegalStateException);
        assertEquals(0, repository.calls);
    }
}
