package local.inventory;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MovementValidatorTest {
    private final MovementValidator validator = new MovementValidator();

    @Test
    void acceptsQuantityBoundaries() {
        assertDoesNotThrow(() -> validator.validate(new StockMovement("PEN", 1, MovementType.RECEIVE)));
        assertDoesNotThrow(() -> validator.validate(new StockMovement("PEN", 1000, MovementType.SELL)));
    }

    @Test
    void rejectsQuantitiesOutsideRange() {
        assertThrows(IllegalArgumentException.class,
                () -> validator.validate(new StockMovement("PEN", 0, MovementType.RECEIVE)));
        assertThrows(IllegalArgumentException.class,
                () -> validator.validate(new StockMovement("PEN", 1001, MovementType.RECEIVE)));
    }

    @Test
    void rejectsMissingDetails() {
        assertThrows(IllegalArgumentException.class, () -> validator.validate(null));
        assertThrows(IllegalArgumentException.class,
                () -> validator.validate(new StockMovement(null, 1, MovementType.SELL)));
        assertThrows(IllegalArgumentException.class,
                () -> validator.validate(new StockMovement(" ", 1, MovementType.SELL)));
        assertThrows(IllegalArgumentException.class,
                () -> validator.validate(new StockMovement("PEN", 1, null)));
    }
}
