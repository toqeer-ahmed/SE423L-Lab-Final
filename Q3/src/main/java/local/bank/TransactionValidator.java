package local.bank;

public class TransactionValidator {
    public void validate(BankTransaction transaction) {
        if (transaction == null) {
            throw new IllegalArgumentException("Transaction is required");
        }
        requireText(transaction.id(), "Transaction ID");
        requireText(transaction.account(), "Account");
        if (transaction.amount() == null || transaction.amount().signum() <= 0
                || transaction.amount().stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Amount must be positive with at most two decimal places");
        }
        if (transaction instanceof FundTransfer transfer) {
            requireText(transfer.destination(), "Destination");
            if (transfer.account().equals(transfer.destination())) {
                throw new IllegalArgumentException("Source and destination must differ");
            }
        }
        if (transaction instanceof BillPayment payment) {
            requireText(payment.biller(), "Biller");
        }
    }

    private void requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " is required");
        }
    }
}
