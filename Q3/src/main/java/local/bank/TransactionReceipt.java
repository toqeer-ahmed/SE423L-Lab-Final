package local.bank;

import java.math.BigDecimal;

public record TransactionReceipt(String id, String type, BigDecimal sourceBalance, String worker) {}
