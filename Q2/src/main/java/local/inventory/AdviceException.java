package local.inventory;

public class AdviceException extends RuntimeException {
    public AdviceException(Throwable cause) {
        super("Stock advice could not be generated", cause);
    }
}
