# Verification notes

## Local build

Ran `mvn verify` with Java 17 and Maven 3.9.9.

- ScoreCalculatorTest: 1 test, 0 failures, 0 errors.
- SubmissionServiceTest: 5 tests, 0 failures, 0 errors.
- Checkstyle: 0 violations for the configured rules.
- Build status: SUCCESS.

The tests cover scoring, valid submissions, deadline rejection, unknown IDs, concurrent duplicate attempts, and evaluation failures.

## Red, green, refactor

The first scoring test expected one correct answer. With the initial calculator returning zero, the test failed with `expected: <1> but was: <0>`. The calculator was then implemented to count matching answers. The test passed in the final build. Scoring was kept in its own class so the submission service does not need to know the scoring rules.

## Local demonstration

The following output came from running the application. Thread assignment and result order may vary.

```text
Rejected: Duplicate submission
S3 | EX1 | 2/3 | pool-1-thread-1
S4 | EX1 | 2/3 | pool-1-thread-2
S5 | EX1 | 2/3 | pool-1-thread-3
S6 | EX1 | 2/3 | pool-1-thread-1
S1 | EX1 | 2/3 | pool-1-thread-2
S2 | EX1 | 2/3 | pool-1-thread-1
```

## Code quality

Checkstyle checks star imports, unused imports, empty statements, braces, and equals/hashCode consistency. The local run reported no violations. This check covers the configured rules only.
