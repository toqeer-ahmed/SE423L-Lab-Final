import java.util.HashMap;

// Self-authored example of code before refactoring.
public class LegacyInventory {
    private final HashMap<String, Integer> stock = new HashMap<>();

    public void receive(String sku, int quantity) {
        try {
            if (sku == null || sku.trim().isEmpty()) {
                System.out.println("Missing SKU");
                return;
            }
            if (quantity < 1 || quantity > 1000) {
                System.out.println("Invalid quantity");
                return;
            }
            int current = stock.getOrDefault(sku, 0);
            stock.put(sku, current + quantity);
            System.out.println("Received " + quantity + " of " + sku);
        } catch (Exception e) {
            System.out.println("Something went wrong");
        }
    }

    public void sell(String sku, int quantity) {
        try {
            if (sku == null || sku.trim().isEmpty()) {
                System.out.println("Missing SKU");
                return;
            }
            if (quantity < 1 || quantity > 1000) {
                System.out.println("Invalid quantity");
                return;
            }
            int current = stock.getOrDefault(sku, 0);
            if (current < quantity) {
                System.out.println("Not enough stock");
                return;
            }
            stock.put(sku, current - quantity);
            System.out.println("Sold " + quantity + " of " + sku);
        } catch (Exception e) {
            System.out.println("Something went wrong");
        }
    }
}
