package local.bank;

import java.math.BigDecimal;

public final class BillPayment extends BankTransaction {
    private final String biller;

    public BillPayment(String id, String account, String biller, BigDecimal amount) {
        super(id, account, amount);
        this.biller = biller;
    }

    public String biller() {
        return biller;
    }

    @Override
    public String type() {
        return "BILL_PAYMENT";
    }

    @Override
    BigDecimal apply(BankLedger ledger) {
        return ledger.debit(account(), amount());
    }
}
