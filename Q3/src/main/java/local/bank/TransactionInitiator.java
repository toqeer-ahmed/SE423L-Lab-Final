package local.bank;

import java.math.BigDecimal;
import java.util.UUID;

public class TransactionInitiator {
    public BankTransaction transfer(String account, String destination, BigDecimal amount) {
        return new FundTransfer(UUID.randomUUID().toString(), account, destination, amount);
    }

    public BankTransaction payBill(String account, String biller, BigDecimal amount) {
        return new BillPayment(UUID.randomUUID().toString(), account, biller, amount);
    }

    public BankTransaction withdraw(String account, BigDecimal amount) {
        return new CashWithdrawal(UUID.randomUUID().toString(), account, amount);
    }
}
