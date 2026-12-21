package local.bank;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class BankLedger {
    private final Map<String, BigDecimal> balances;

    public BankLedger(Map<String, BigDecimal> openingBalances) {
        balances = new HashMap<>(openingBalances);
        balances.forEach((account, balance) -> {
            if (account == null || account.isBlank() || balance == null || balance.signum() < 0
                    || balance.stripTrailingZeros().scale() > 2) {
                throw new IllegalArgumentException("Invalid opening balance");
            }
        });
    }

    public synchronized BigDecimal balance(String account) {
        BigDecimal balance = balances.get(account);
        if (balance == null) {
            throw new IllegalArgumentException("Unknown account: " + account);
        }
        return balance;
    }

    private BigDecimal afterDebit(String account, BigDecimal amount) {
        BigDecimal current = balance(account);
        if (amount == null || amount.signum() <= 0 || amount.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Invalid amount");
        }
        if (current.compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient funds");
        }
        return current.subtract(amount);
    }

    synchronized BigDecimal debit(String account, BigDecimal amount) {
        BigDecimal next = afterDebit(account, amount);
        balances.put(account, next);
        return next;
    }

    synchronized BigDecimal transfer(String account, String destination, BigDecimal amount) {
        if (account.equals(destination)) {
            throw new IllegalArgumentException("Source and destination must differ");
        }
        BigDecimal next = afterDebit(account, amount);
        BigDecimal destinationBalance = balance(destination);
        balances.put(account, next);
        balances.put(destination, destinationBalance.add(amount));
        return next;
    }
}
