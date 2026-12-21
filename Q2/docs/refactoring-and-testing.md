# Refactoring and testing

## Starting code

The legacy file was written for this demonstration. It was not supplied by the course.

| Problem in LegacyInventory | Change |
| --- | --- |
| SKU and quantity checks are repeated in receive and sell. | Extracted MovementValidator. |
| Each method validates, changes stock, and prints messages. | Split validation, storage, advice, and auditing into separate components. |
| The class directly constructs a HashMap. | Introduced StockRepository and injected an in-memory implementation. |
| Broad catches hide the cause of errors. | Added specific exceptions and let callers handle failures. |

StockMovement and MovementReceipt carry immutable values. InventoryService coordinates the work through interfaces for storage, advice, and auditing. BasicStockAdvisor uses a quantity threshold for this example.

## Validation and error handling

Invalid input is rejected before storage is called. An advice failure is wrapped in AdviceException and leaves stock unchanged. Selling more than the available quantity raises InsufficientStockException. The logging sink records completed and failed operations.

## Test design

| Input | Partition or boundary | Expected result |
| --- | --- | --- |
| Quantity 0 | Below minimum | Reject |
| Quantity 1 | Minimum | Accept validation |
| Quantity 1000 | Maximum | Accept validation |
| Quantity 1001 | Above maximum | Reject |
| Missing SKU or movement type | Invalid partition | Reject |

MovementValidatorTest covers these cases. InventoryServiceTest checks collaboration and failure handling. InventoryIntegrationTest uses the real in-memory repository and advisor to receive, sell, and reject an oversale.

## Test doubles

- RepositoryMock records calls and returns a fixed stock count.
- The advisor stub returns a fixed advice string.
- AdvisorSpy counts calls while delegating to BasicStockAdvisor.
- An event list collects audit messages for assertions.
