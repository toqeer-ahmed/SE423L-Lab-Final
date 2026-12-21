# Q2 — Inventory refactoring demonstration

This is a self-authored inventory example. The Q2 image contained no source code. The example demonstrates the requested Java engineering techniques using stock movements. It does not implement fraud detection or a trained AI model. Confirm with the instructor whether this substitute is acceptable for grading.

## Run

With Java 17 and Maven available, open PowerShell in this folder.

```powershell
mvn.cmd verify
java -cp target/classes local.inventory.Main
```

The build runs JUnit and Checkstyle. Test reports appear in `target/surefire-reports` and the Checkstyle report in `target/checkstyle-result.xml`.

## Files

- `legacy/LegacyInventory.java` contains the deliberately rough starting example. It is excluded from the Maven build.
- `src/main/java` contains the refactored application.
- `src/test/java` contains unit and integration tests.
- [Refactoring and testing notes](docs/refactoring-and-testing.md) describe the changes and test design.
- [Quality report](docs/quality-report.md) records the local verification results.
