package fraud;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Mockito test doubles (Lab 10): mocks verify interactions, stubs give canned answers, spies wrap real objects. */
class FraudDetectionMockitoTest {
    private AIService aiMock;
    private AuditLogger auditMock;
    private FraudDetectionService service;

    @BeforeEach
    void setUp() {
        aiMock = mock(AIService.class);
        auditMock = mock(AuditLogger.class);
        service = new FraudDetectionService(new TransactionValidator(), new FraudRules(), aiMock, auditMock);
    }

    // ---------- MOCK + STUB: canned answer, then verify the interaction ----------
    @Test
    void mockAiIsCalledExactlyOnceWithTheTransaction() throws Exception {
        Transaction transaction = TestData.payment(5_000);
        when(aiMock.evaluateRisk(transaction)).thenReturn(0.10);

        FraudResult result = service.analyze(transaction);

        assertEquals(Decision.SAFE, result.getDecision());
        verify(aiMock, times(1)).evaluateRisk(transaction);
    }

    @Test
    void stubbedHighRiskScoreMakesTransactionSuspicious() throws Exception {
        when(aiMock.evaluateRisk(any(Transaction.class))).thenReturn(0.99);

        FraudResult result = service.analyze(TestData.payment(5_000));

        assertTrue(result.isSuspicious());
        assertEquals(0.99, result.getRiskScore().getAsDouble(), 0.0001);
    }

    @Test
    void aiIsNeverCalledWhenValidationFails() throws Exception {
        assertThrows(InvalidTransactionException.class, () -> service.analyze(TestData.withAccount("BAD")));

        verify(aiMock, never()).evaluateRisk(any(Transaction.class));
        verify(auditMock).record(eq(AuditLogger.Event.REJECTED), any(Transaction.class), contains("accountNumber"));
    }

    @Test
    void stubbedAiExceptionGivesReviewRequiredAndIsAudited() throws Exception {
        when(aiMock.evaluateRisk(any(Transaction.class))).thenThrow(new AIServiceException("AI timeout"));

        FraudResult result = service.analyze(TestData.payment(5_000));

        assertTrue(result.requiresReview());
        verify(auditMock).record(eq(AuditLogger.Event.AI_FAILURE), any(Transaction.class), eq("AI timeout"));
        verify(auditMock).record(eq(AuditLogger.Event.REVIEW_REQUIRED), any(Transaction.class), anyString());
    }

    @Test
    void suspiciousResultIsAudited() throws Exception {
        when(aiMock.evaluateRisk(any(Transaction.class))).thenReturn(0.20);

        service.analyze(TestData.atLocation("Unknown"));

        verify(auditMock).record(eq(AuditLogger.Event.RECEIVED), any(Transaction.class), anyString());
        verify(auditMock).record(eq(AuditLogger.Event.SUSPICIOUS), any(Transaction.class), anyString());
        verify(auditMock, never()).record(eq(AuditLogger.Event.SAFE), any(Transaction.class), anyString());
    }

    // ---------- SPY: real SimulatedAIService runs, calls are verified ----------
    @Test
    void spyRunsRealAiLogicAndRecordsTheCall() throws Exception {
        SimulatedAIService aiSpy = spy(new SimulatedAIService());
        FraudDetectionService spied =
                new FraudDetectionService(new TransactionValidator(), new FraudRules(), aiSpy, new AuditLogger());
        Transaction transaction = TestData.payment(160_000);

        FraudResult result = spied.analyze(transaction);

        assertEquals(0.95, result.getRiskScore().getAsDouble(), 0.0001);
        verify(aiSpy, times(1)).evaluateRisk(transaction);
    }

    @Test
    void spyCanOverrideOneCallWhileKeepingRealObject() throws Exception {
        SimulatedAIService aiSpy = spy(new SimulatedAIService());
        Transaction transaction = TestData.payment(5_000);
        doReturn(0.88).when(aiSpy).evaluateRisk(transaction);
        FraudDetectionService spied =
                new FraudDetectionService(new TransactionValidator(), new FraudRules(), aiSpy, new AuditLogger());

        assertTrue(spied.analyze(transaction).isSuspicious());
        assertEquals(0.20, aiSpy.evaluateRisk(TestData.payment(6_000)), 0.0001);
    }
}
