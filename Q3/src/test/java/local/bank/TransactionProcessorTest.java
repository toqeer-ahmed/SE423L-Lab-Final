package local.bank;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.CompletionException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransactionProcessorTest {
    private BigDecimal amount(String value) {
        return new BigDecimal(value);
    }

    @Test
    void processesAllThreeTypes() {
        var ledger = new BankLedger(Map.of("A", amount("100.00"), "B", amount("50.00")));
        var initiator = new TransactionInitiator();
        try (var processor = new TransactionProcessor(new TransactionValidator(), ledger, 3)) {
            var transfer = processor.submit(initiator.transfer("A", "B", amount("20.00")));
            assertEquals("FUND_TRANSFER", transfer.join().type());
            assertEquals("BILL_PAYMENT", processor.submit(initiator.payBill("A", "Water", amount("10.00"))).join().type());
            assertEquals("CASH_WITHDRAWAL", processor.submit(initiator.withdraw("B", amount("5.00"))).join().type());
        }
        assertEquals(amount("70.00"), ledger.balance("A"));
        assertEquals(amount("65.00"), ledger.balance("B"));
    }

    @Test
    void failedTransferLeavesBothBalancesUnchanged() {
        var ledger = new BankLedger(Map.of("A", amount("100.00"), "B", amount("50.00")));
        try (var processor = new TransactionProcessor(new TransactionValidator(), ledger, 2)) {
            var future = processor.submit(new FundTransfer("T1", "A", "B", amount("101.00")));
            var error = assertThrows(CompletionException.class, future::join);
            assertTrue(error.getCause() instanceof IllegalStateException);
            var missing = processor.submit(new FundTransfer("T2", "A", "missing", amount("10.00")));
            assertThrows(CompletionException.class, missing::join);
        }
        assertEquals(amount("100.00"), ledger.balance("A"));
        assertEquals(amount("50.00"), ledger.balance("B"));
    }

    @Test
    void rejectsInvalidAmountsAndDetails() {
        var validator = new TransactionValidator();
        assertThrows(IllegalArgumentException.class, () -> validator.validate(null));
        assertThrows(IllegalArgumentException.class,
                () -> validator.validate(new CashWithdrawal("T", "A", amount("0"))));
        assertThrows(IllegalArgumentException.class,
                () -> validator.validate(new CashWithdrawal("T", "A", amount("1.001"))));
        assertThrows(IllegalArgumentException.class,
                () -> validator.validate(new FundTransfer("T", "A", "A", amount("1"))));
        assertThrows(IllegalArgumentException.class,
                () -> validator.validate(new BillPayment("T", "A", " ", amount("1"))));
    }

    @Test
    void concurrentWithdrawalsCannotOverdraw() {
        var ledger = new BankLedger(Map.of("A", amount("100.00")));
        try (var processor = new TransactionProcessor(new TransactionValidator(), ledger, 4)) {
            var outcomes = new ArrayList<java.util.concurrent.CompletableFuture<Boolean>>();
            for (int i = 0; i < 100; i++) {
                outcomes.add(processor.submit(new CashWithdrawal("T" + i, "A", amount("10.00")))
                        .handle((receipt, error) -> error == null));
            }
            long successes = outcomes.stream().filter(future -> future.join()).count();
            assertEquals(10, successes);
        }
        assertEquals(amount("0.00"), ledger.balance("A"));
    }
}
