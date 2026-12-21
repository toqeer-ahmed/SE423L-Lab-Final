# Banking Transaction Processing System

This Java 17 Maven example processes simulated transfers, bill payments, and cash withdrawals using an in-memory ledger.

## Run

From Q3, with Java and Maven available in PowerShell, run

```powershell
mvn.cmd verify
java -cp target/classes local.bank.Main
```

To regenerate the image of the actual demonstration output, run

```powershell
java -cp target/classes local.bank.DemoCapture docs/demo-output.png
```

## Structure

- TransactionInitiator creates transaction objects.
- TransactionValidator checks amounts and required details.
- TransactionProcessor submits work to a fixed thread pool.
- BankLedger updates balances atomically within synchronized methods.
- FundTransfer, BillPayment, and CashWithdrawal extend BankTransaction.

The [class diagram](docs/class-diagram.md) shows the relationships. The [output image](docs/demo-output.png) is a rendered capture of the program's console output. Thread assignments and intermediate balances can vary between runs.

The [latest terminal output](docs/demo-run.txt) records an actual run. The [build screenshot](docs/terminal-demo.png) shows the Maven test results.
The [VS Code screenshot](docs/vscode-demo.jpg) shows the recorded transaction output in the editor.

This is a teaching simulation. Bill payments and withdrawals debit the source balance without an external payment or cash system. The ledger is not persistent.
