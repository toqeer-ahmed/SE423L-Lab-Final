package local.inventory;

public class Main {
    public static void main(String[] args) {
        var service = new InventoryService(new MovementValidator(), new InMemoryStockRepository(),
                new BasicStockAdvisor(), new LoggingAuditSink());
        System.out.println(service.process(new StockMovement("PEN", 150, MovementType.RECEIVE)));
        System.out.println(service.process(new StockMovement("PEN", 25, MovementType.SELL)));
        try {
            service.process(new StockMovement("PEN", 500, MovementType.SELL));
        } catch (InsufficientStockException e) {
            System.out.println(e.getMessage());
        }
    }
}
