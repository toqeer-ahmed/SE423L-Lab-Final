# Class diagram

```mermaid
classDiagram
    class BankTransaction {
        <<abstract>>
        -String id
        -String account
        -BigDecimal amount
        +type() String
        ~apply(BankLedger) BigDecimal
    }
    class FundTransfer {
        -String destination
    }
    class BillPayment {
        -String biller
    }
    class CashWithdrawal
    BankTransaction <|-- FundTransfer
    BankTransaction <|-- BillPayment
    BankTransaction <|-- CashWithdrawal
    TransactionInitiator ..> BankTransaction : creates
    TransactionValidator ..> BankTransaction : validates
    TransactionProcessor --> TransactionValidator
    TransactionProcessor --> BankLedger
    TransactionProcessor ..> BankTransaction : processes
    TransactionProcessor ..> TransactionReceipt : returns
    BankTransaction ..> BankLedger : applies
```
