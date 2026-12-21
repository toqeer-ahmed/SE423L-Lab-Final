package local.inventory;

public class InventoryService {
    private final MovementValidator validator;
    private final StockRepository repository;
    private final StockAdvisor advisor;
    private final AuditSink audit;

    public InventoryService(MovementValidator validator, StockRepository repository,
                            StockAdvisor advisor, AuditSink audit) {
        this.validator = validator;
        this.repository = repository;
        this.advisor = advisor;
        this.audit = audit;
    }

    public MovementReceipt process(StockMovement movement) {
        try {
            validator.validate(movement);
            String advice = generateAdvice(movement);
            int remaining = repository.apply(movement);
            audit.record("COMPLETED sku=" + movement.sku() + " type=" + movement.type()
                    + " quantity=" + movement.quantity());
            return new MovementReceipt(remaining, advice);
        } catch (RuntimeException e) {
            audit.record("FAILED reason=" + e.getClass().getSimpleName());
            throw e;
        }
    }

    private String generateAdvice(StockMovement movement) {
        try {
            return advisor.advise(movement);
        } catch (RuntimeException e) {
            throw new AdviceException(e);
        }
    }
}
