package local.bank;

import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class TransactionProcessor implements AutoCloseable {
    private final TransactionValidator validator;
    private final BankLedger ledger;
    private final ExecutorService workers;

    public TransactionProcessor(TransactionValidator validator, BankLedger ledger, int threadCount) {
        this.validator = validator;
        this.ledger = ledger;
        this.workers = Executors.newFixedThreadPool(threadCount);
    }

    public CompletableFuture<TransactionReceipt> submit(BankTransaction transaction) {
        return CompletableFuture.supplyAsync(() -> {
            validator.validate(transaction);
            BigDecimal balance = transaction.apply(ledger);
            return new TransactionReceipt(transaction.id(), transaction.type(), balance,
                    Thread.currentThread().getName());
        }, workers);
    }

    @Override
    public void close() {
        workers.shutdown();
        boolean interrupted = false;
        while (!workers.isTerminated()) {
            try {
                workers.awaitTermination(1, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                interrupted = true;
            }
        }
        if (interrupted) {
            Thread.currentThread().interrupt();
        }
    }
}
