# Local quality report

Ran `mvn -B -o verify` using Java 17 and Maven 3.9.9 with the project dependency cache.

| Check | Result |
| --- | --- |
| MovementValidatorTest | 3 passed |
| InventoryServiceTest | 4 passed |
| InventoryIntegrationTest | 1 passed |
| Total | 8 passed, 0 failures, 0 errors |
| Checkstyle | 0 violations |
| Maven | BUILD SUCCESS |

The configured Checkstyle rules check star imports, unused imports, empty statements, braces, and equals/hashCode consistency. The report covers these rules on the refactored source and tests. The legacy example is outside the Maven source tree.

## Demo output

```text
MovementReceipt[remainingStock=150, advice=Bulk movement]
MovementReceipt[remainingStock=125, advice=Routine movement]
Insufficient stock for PEN
```

The application also emitted audit log entries for both completed movements and the rejected sale.
