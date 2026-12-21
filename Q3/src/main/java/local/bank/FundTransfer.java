package local.bank;

import java.math.BigDecimal;

public final class FundTransfer extends BankTransaction {
    private final String destination;

    public FundTransfer(String id, String account, String destination, BigDecimal amount) {
        super(id, account, amount);
        this.destination = destination;
    }

    public String destination() {
        return destination;
    }

    @Override
    public String type() {
        return "FUND_TRANSFER";
    }

    @Override
    BigDecimal apply(BankLedger ledger) {
        return ledger.transfer(account(), destination, amount());
    }
}
