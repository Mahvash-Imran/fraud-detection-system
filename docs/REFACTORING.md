# Refactoring Documentation: AI Fraud Detection System

The original program is kept unchanged in `legacy/FraudDetectionSystem.java`, outside `src/`, so Maven
does not compile it. The refactored code is in `src/main/java/fraud/`.

## 1. Code smells identified and refactoring applied

| # | Code smell | Where (legacy code) | Problem | Refactoring technique | Result (refactored code) |
|---|---|---|---|---|---|
| 1 | Long method | `detectFraud()` (86 lines) | Validation, rules, AI call, decision and printing in one method | Extract Method, Extract Class | `FraudDetectionService.analyze()` is 19 lines and calls `validateOrReject()`, `rules.check()`, `evaluateRisk()`, `finish()` |
| 2 | Duplicated code | five `if (x == null \|\| x.isEmpty())` blocks | Same check repeated; whitespace-only input slipped through | Extract Method | One reusable `TransactionValidator.requireText()` using `isBlank()` |
| 3 | Tight coupling | `detectFraud()` calls the private `evaluateUsingAI()` | AI cannot be replaced or tested in isolation | Introduce Interface + Dependency Injection | `AIService` interface; `SimulatedAIService` implementation injected through the constructor |
| 4 | Poor exception handling | `catch (Exception e)` printing a message and returning `false` | Hides the real error; an AI failure looks like "not fraud" | Introduce Custom Exceptions | `FraudException` with subclasses `InvalidTransactionException` (field name + message) and `AIServiceException`; AI failure gives `REVIEW_REQUIRED` |
| 5 | Magic numbers | `100000`, `50000`, `0.75`, `150000`, `0.95` and others | Business rules hidden in literals and repeated in two methods | Replace Magic Number with Constant | `FraudRules.UNUSUAL_AMOUNT_THRESHOLD`, `LARGE_TRANSFER_THRESHOLD`, `AI_RISK_THRESHOLD`; risk bands in `SimulatedAIService` |
| 6 | Primitive obsession / long parameter list | `detectFraud(String, String, double, String, String)` | Five loose values, easy to pass in the wrong order | Introduce Parameter Object | Immutable `Transaction` class (private final fields, getters only) |
| 7 | Poor separation of concerns / low cohesion | whole class | One class validates, detects, evaluates and reports | Extract Class | `TransactionValidator`, `FraudRules`, `AIService`, `FraudDetectionService`, `AuditLogger`, `FraudResult` |
| 8 | Inadequate input validation | account and amount checks | Account format never checked; NaN, very large or blank values accepted | Defensive programming | Account must match `ACC` + 4–10 digits; amount must be > 0 and <= 10,000,000; all text fields required |
| 9 | Console output instead of logging | 10 `System.out.println` calls | No log levels, timestamps or audit history; full account number printed | Replace with Logger + audit trail | `AuditLogger` (`java.util.logging`): timestamp, event, masked account (`ACC**01`), amount, detail |
| 10 | Boolean result hides information | `return true/false` | Caller cannot tell "safe", "fraud" or "error" apart | Replace primitive with object | Immutable `FraudResult`: `Decision` (SAFE / SUSPICIOUS / REVIEW_REQUIRED), risk score, list of reasons |

## 2. Problems in the original application and how they were fixed

| Problem | Fix |
|---|---|
| Incomplete transaction details handled inconsistently (missing location only made it "suspicious") | All missing details (name, location, type) are validation errors, reported the same way (fail fast) |
| Invalid account information (only emptiness checked) | Format check with a regular expression; null, empty and whitespace-only rejected |
| Unusual amounts detected with hardcoded thresholds | Named constants in `FraudRules`; zero, negative, NaN and above-maximum amounts rejected |
| AI evaluation errors swallowed without logging | `AIServiceException`; unexpected runtime errors and scores outside 0..1 are wrapped; failure is logged at SEVERE and audited |
| Difficult maintenance (one large method) | 13 small classes with one responsibility each |
| Limited testability (private AI method) | AI behind an interface, so mocks, stubs and spies can replace it |

## 3. Object-oriented principles applied
- **Encapsulation:** `Transaction` and `FraudResult` are immutable (private final fields, no setters, `List.copyOf`).
- **Abstraction:** `AIService` hides how the risk score is computed.
- **High cohesion:** each class does one job (validate, apply rules, evaluate, coordinate, audit).
- **Low coupling:** `FraudDetectionService` receives its four dependencies through the constructor and depends on the `AIService` interface, not on a concrete model.

## 4. Defensive programming and error handling
- **Fail fast:** invalid or incomplete details throw `InvalidTransactionException` before any evaluation; the AI is never called (verified with a mock: `verify(aiMock, never())`).
- **Fail safe:** if the AI fails (exception, crash, or a score outside 0..1), the transaction is **not approved**. It becomes `REVIEW_REQUIRED` for a human, and the system keeps processing the next transactions.
- **Exceptions** handle conditions that can really happen at runtime (bad input, AI outage).
- **Assertions** check internal assumptions only: `assert decision == SAFE || !reasons.isEmpty()` (a flagged transaction always has a reason). Surefire runs tests with `-ea` so assertions are active.
- **Logging and audit trail:** every transaction produces a RECEIVED entry plus SAFE / SUSPICIOUS / REVIEW_REQUIRED / REJECTED (and AI_FAILURE when relevant), each with timestamp, masked account, amount and detail.

## 5. Before and after

| Measure | Before | After |
|---|---|---|
| Classes | 1 | 13 (including 3 custom exceptions and the Decision enum) |
| Longest method | `detectFraud()`, 86 lines | `analyze()`, 19 lines |
| `System.out` calls | 10 | 0 |
| `catch (Exception e)` | 1 | 0 |
| Magic numbers in logic | 9 | 0 (named constants) |
| Account format validation | no | yes |
| AI replaceable for testing | no | yes (interface + DI) |
| Automated tests | 0 | 65 JUnit tests |

## 6. Test design (JUnit 5)

| Test class | Type | What it covers |
|---|---|---|
| `TransactionValidatorTest` (21) | Unit, EP + BVA | Valid input; null/empty/blank/wrong-format account; ACC + 3/4/10/11 digits; missing name, location, type; amount 0, -0.01, 0.01, 10,000,000, 10,000,000.01, NaN |
| `AIServiceTest` (9) | Unit, BVA | Risk bands at 100,000 / 100,000.01 / 150,000 / 150,000.01; transfer at 50,000 / 50,000.01; unknown location |
| `FraudDetectionServiceTest` (22) | Unit with hand-written stubs and a spy | TC01–TC10, rule boundaries, AI score 0.75 / 0.76, invalid AI scores, AI runtime crash, spy call counts |
| `FraudDetectionMockitoTest` (7) | Mockito mocks, stubs, spies | `verify(times(1))`, `verify(never())`, `when().thenReturn()`, `when().thenThrow()`, `spy()` + `doReturn()`, audit interactions |
| `FraudIntegrationTest` (6) | Integration | Real validator + rules + AI + audit logger together; audit trail content; AI outage does not stop later transactions |

### TC01–TC10 (from the task)

| Test case | Input | Expected | JUnit test |
|---|---|---|---|
| TC01 | Valid normal transaction | Not suspicious (SAFE) | `tc01ValidNormalTransactionIsNotSuspicious` |
| TC02 | Amount 100,000.01 | Suspicious | `tc02TransactionAboveThresholdIsSuspicious` |
| TC03 | Missing customer name | Validation error (customerName) | `tc03MissingCustomerNameIsValidationError` |
| TC04 | Empty account number | Validation error (accountNumber) | `tc04EmptyAccountNumberIsValidationError` |
| TC05 | Account "AC-1001" | Validation error (accountNumber) | `tc05InvalidAccountFormatIsValidationError` |
| TC06 | Amount -500 | Validation error (amount) | `tc06NegativeAmountIsValidationError` |
| TC07 | Amount 0 | Validation error (amount) | `tc07ZeroAmountIsValidationError` |
| TC08 | Location "Unknown" | Suspicious | `tc08UnknownLocationIsSuspicious` |
| TC09 | AI service throws | REVIEW_REQUIRED, no crash | `tc09AiServiceFailureIsHandledFailSafe` |
| TC10 | Missing transaction type | Validation error (type) | `tc10MissingTransactionTypeIsValidationError` |
