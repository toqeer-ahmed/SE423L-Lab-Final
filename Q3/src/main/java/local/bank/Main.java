package local.bank;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class Main {
    public static void main(String[] args) {
        var ledger = new BankLedger(Map.of("A100", new BigDecimal("1000.00"),
                "A200", new BigDecimal("500.00")));
        var initiator = new TransactionInitiator();
        try (var processor = new TransactionProcessor(new TransactionValidator(), ledger, 3)) {
            var transactions = new ArrayList<BankTransaction>();
            transactions.add(initiator.transfer("A100", "A200", new BigDecimal("100.00")));
            transactions.add(initiator.payBill("A100", "Electricity", new BigDecimal("40.00")));
            transactions.add(initiator.withdraw("A100", new BigDecimal("60.00")));
            transactions.add(initiator.transfer("A200", "A100", new BigDecimal("20.00")));
            transactions.add(initiator.withdraw("A200", new BigDecimal("30.00")));
            transactions.add(initiator.payBill("A200", "Water", new BigDecimal("15.00")));
            var futures = new ArrayList<CompletableFuture<TransactionReceipt>>();
            for (var transaction : transactions) {
                futures.add(processor.submit(transaction));
            }
            for (var future : futures) {
                var receipt = future.join();
                System.out.printf("%s | source balance %s | %s%n",
                        receipt.type(), receipt.sourceBalance(), receipt.worker());
            }
        }
        System.out.printf("Final balances: A100=%s, A200=%s%n",
                ledger.balance("A100"), ledger.balance("A200"));
    }
}
