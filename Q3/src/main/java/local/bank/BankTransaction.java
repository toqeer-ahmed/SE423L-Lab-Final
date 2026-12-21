package local.bank;

import java.math.BigDecimal;

public abstract class BankTransaction {
    private final String id;
    private final String account;
    private final BigDecimal amount;

    protected BankTransaction(String id, String account, BigDecimal amount) {
        this.id = id;
        this.account = account;
        this.amount = amount;
    }

    public String id() {
        return id;
    }

    public String account() {
        return account;
    }

    public BigDecimal amount() {
        return amount;
    }

    public abstract String type();

    abstract BigDecimal apply(BankLedger ledger);
}
