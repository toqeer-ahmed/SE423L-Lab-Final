package local.bank;

import java.math.BigDecimal;

public final class CashWithdrawal extends BankTransaction {
    public CashWithdrawal(String id, String account, BigDecimal amount) {
        super(id, account, amount);
    }

    @Override
    public String type() {
        return "CASH_WITHDRAWAL";
    }

    @Override
    BigDecimal apply(BankLedger ledger) {
        return ledger.debit(account(), amount());
    }
}
