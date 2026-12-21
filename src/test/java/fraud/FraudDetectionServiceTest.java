package fraud;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** TC01-TC10 from the task, plus rule boundaries. The AI is replaced by hand-written test doubles. */
class FraudDetectionServiceTest {
    private static final double LOW_RISK = 0.20;

    private FraudDetectionService serviceWith(AIService ai) {
        return new FraudDetectionService(new TransactionValidator(), new FraudRules(), ai, new AuditLogger());
    }

    private final FraudDetectionService service = serviceWith(new StubAIService(LOW_RISK));

    private void assertValidationError(Transaction transaction, String field) {
        InvalidTransactionException e =
                assertThrows(InvalidTransactionException.class, () -> service.analyze(transaction));
        assertEquals(field, e.getField());
    }

    // ---------------- TC01 - TC10 ----------------
    @Test
    void tc01ValidNormalTransactionIsNotSuspicious() throws Exception {
        FraudResult result = service.analyze(TestData.payment(5_000));
        assertEquals(Decision.SAFE, result.getDecision());
        assertTrue(result.getReasons().isEmpty());
    }

    @Test
    void tc02TransactionAboveThresholdIsSuspicious() throws Exception {
        assertTrue(service.analyze(TestData.payment(100_000.01)).isSuspicious());
    }

    @Test
    void tc03MissingCustomerNameIsValidationError() {
        assertValidationError(new Transaction("ACC1001", "", 5_000, "Lahore", "PAYMENT"), "customerName");
    }

    @Test
    void tc04EmptyAccountNumberIsValidationError() {
        assertValidationError(TestData.withAccount(""), "accountNumber");
    }

    @Test
    void tc05InvalidAccountFormatIsValidationError() {
        assertValidationError(TestData.withAccount("AC-1001"), "accountNumber");
    }

    @Test
    void tc06NegativeAmountIsValidationError() {
        assertValidationError(TestData.payment(-500), "amount");
    }

    @Test
    void tc07ZeroAmountIsValidationError() {
        assertValidationError(TestData.payment(0), "amount");
    }

    @Test
    void tc08UnknownLocationIsSuspicious() throws Exception {
        FraudResult result = service.analyze(TestData.atLocation("Unknown"));
        assertTrue(result.isSuspicious());
        assertTrue(result.getReasons().contains("Unknown transaction location"));
    }

    @Test
    void tc09AiServiceFailureIsHandledFailSafe() throws Exception {
        FraudResult result = serviceWith(new FailingAIService()).analyze(TestData.payment(5_000));
        assertEquals(Decision.REVIEW_REQUIRED, result.getDecision());
        assertFalse(result.getRiskScore().isPresent());
        assertTrue(result.getReasons().get(0).contains("AI model unavailable"));
    }

    @Test
    void tc10MissingTransactionTypeIsValidationError() {
        assertValidationError(new Transaction("ACC1001", "Ali", 5_000, "Lahore", ""), "type");
    }

    // ---------------- rule boundaries (BVA) ----------------
    @Test
    void amountExactlyAtThresholdIsNotSuspicious() throws Exception {
        assertEquals(Decision.SAFE, service.analyze(TestData.payment(100_000)).getDecision());
    }

    @Test
    void transferAt50000IsNotSuspicious() throws Exception {
        assertEquals(Decision.SAFE, service.analyze(TestData.transfer(50_000)).getDecision());
    }

    @Test
    void transferJustAbove50000IsSuspicious() throws Exception {
        assertTrue(service.analyze(TestData.transfer(50_000.01)).isSuspicious());
    }

    @Test
    void largePaymentThatIsNotTransferIsNotSuspicious() throws Exception {
        assertEquals(Decision.SAFE, service.analyze(TestData.payment(60_000)).getDecision());
    }

    @Test
    void aiScoreExactlyAtThresholdIsNotSuspicious() throws Exception {
        assertEquals(Decision.SAFE, serviceWith(new StubAIService(0.75)).analyze(TestData.payment(5_000)).getDecision());
    }

    @Test
    void aiScoreJustAboveThresholdIsSuspicious() throws Exception {
        assertTrue(serviceWith(new StubAIService(0.76)).analyze(TestData.payment(5_000)).isSuspicious());
    }

    // ---------------- AI errors ----------------
    @Test
    void aiScoreAboveOneIsTreatedAsAiFailure() throws Exception {
        assertTrue(serviceWith(new StubAIService(1.5)).analyze(TestData.payment(5_000)).requiresReview());
    }

    @Test
    void negativeAiScoreIsTreatedAsAiFailure() throws Exception {
        assertTrue(serviceWith(new StubAIService(-0.1)).analyze(TestData.payment(5_000)).requiresReview());
    }

    @Test
    void unexpectedRuntimeErrorFromAiIsHandled() throws Exception {
        AIService crashingAi = transaction -> {
            throw new IllegalStateException("model file corrupted");
        };
        FraudResult result = serviceWith(crashingAi).analyze(TestData.payment(5_000));
        assertTrue(result.requiresReview());
        assertTrue(result.getReasons().get(0).contains("model file corrupted"));
    }

    // ---------------- hand-written spy ----------------
    @Test
    void spyShowsAiIsCalledOnceForValidTransaction() throws Exception {
        SpyAIService spy = new SpyAIService();
        Transaction transaction = TestData.transfer(60_000);
        FraudResult result = serviceWith(spy).analyze(transaction);
        assertEquals(1, spy.callCount());
        assertEquals(transaction, spy.lastCall());
        assertEquals(0.80, result.getRiskScore().getAsDouble(), 0.0001);
    }

    @Test
    void spyShowsAiIsNeverCalledForInvalidTransaction() {
        SpyAIService spy = new SpyAIService();
        FraudDetectionService spied = serviceWith(spy);
        assertThrows(InvalidTransactionException.class, () -> spied.analyze(TestData.payment(-1)));
        assertEquals(0, spy.callCount());
    }

    @Test
    void missingDependencyIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new FraudDetectionService(new TransactionValidator(), new FraudRules(), null, new AuditLogger()));
    }
}
