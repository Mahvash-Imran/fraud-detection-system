# AI Fraud Detection System (refactored)

Refactoring of a legacy Java fraud detection program into clean, testable, defensive code.

- `legacy/FraudDetectionSystem.java`: original code (before refactoring, not compiled by Maven)
- `src/main/java/fraud/`: refactored code
- `src/test/java/fraud/`: 65 JUnit 5 tests (unit, EP/BVA, Mockito test doubles, integration)
- `docs/REFACTORING.md`: code smells, refactoring techniques, before/after comparison, test design

## Structure
| Class | Responsibility |
|---|---|
| `Transaction` | Immutable transaction data (parameter object) |
| `TransactionValidator` | Validates account format, name, amount, location, type |
| `FraudRules` | Rule checks and thresholds (named constants) |
| `AIService` / `SimulatedAIService` | AI risk evaluation behind an interface |
| `FraudDetectionService` | Coordinates validation, rules, AI and audit (fail fast / fail safe) |
| `FraudResult`, `Decision` | Immutable result: SAFE, SUSPICIOUS, REVIEW_REQUIRED + reasons |
| `AuditLogger` | Logging and audit trail with masked account numbers |
| `FraudException`, `InvalidTransactionException`, `AIServiceException` | Custom exceptions |
| `FraudDetectionApplication` | Demo with the original examples |

## Build
```
mvn clean compile
mvn test
mvn package
java -jar target/fraud-detection-system-1.0-SNAPSHOT.jar
```
