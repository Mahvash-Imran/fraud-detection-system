package fraud;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Integration tests: real validator + real rules + real SimulatedAIService + real AuditLogger. */
class FraudIntegrationTest {
    private static final Instant NOW = Instant.parse("2026-12-21T10:00:00Z");
    private AuditLogger audit;
    private FraudDetectionService service;

    @BeforeEach
    void setUp() {
        audit = new AuditLogger(Clock.fixed(NOW, ZoneOffset.UTC));
        service = new FraudDetectionService(new TransactionValidator(), new FraudRules(),
                new SimulatedAIService(), audit);
    }

    @Test
    void normalTransactionFlowsThroughAllModulesAsSafe() throws Exception {
        FraudResult result = service.analyze(new Transaction("ACC1001", "Ali", 5_000, "Lahore", "PAYMENT"));
        assertEquals(Decision.SAFE, result.getDecision());
        assertEquals(0.20, result.getRiskScore().getAsDouble(), 0.0001);
        assertEquals(2, audit.getTrail().size());
    }

    @Test
    void largeTransferIsFlaggedByRulesAndAi() throws Exception {
        FraudResult result = service.analyze(new Transaction("ACC1002", "Ahmed", 150_000, "Karachi", "TRANSFER"));
        assertTrue(result.isSuspicious());
        assertEquals(3, result.getReasons().size());
        assertTrue(audit.getTrail().get(1).contains("SUSPICIOUS"));
    }

    @Test
    void incompleteTransactionIsRejectedAndAudited() {
        Transaction incomplete = new Transaction("ACC1003", "", 2_000, "", "PAYMENT");
        assertThrows(InvalidTransactionException.class, () -> service.analyze(incomplete));
        List<String> trail = audit.getTrail();
        assertEquals(2, trail.size());
        assertTrue(trail.get(1).contains("REJECTED"));
        assertTrue(trail.get(1).contains("customerName"));
    }

    @Test
    void auditTrailHasTimestampMaskedAccountAndStatus() throws Exception {
        service.analyze(new Transaction("ACC1001", "Ali", 5_000, "Lahore", "PAYMENT"));
        String entry = audit.getTrail().get(1);
        assertTrue(entry.startsWith("2026-12-21T10:00:00Z"));
        assertTrue(entry.contains("account=ACC**01"));
        assertTrue(entry.contains("| SAFE |"));
        assertFalse(entry.contains("ACC1001"));
    }

    @Test
    void aiOutageDoesNotStopLaterTransactions() throws Exception {
        FraudDetectionService broken = new FraudDetectionService(new TransactionValidator(), new FraudRules(),
                transaction -> {
                    throw new AIServiceException("AI model timed out");
                }, audit);
        assertTrue(broken.analyze(TestData.payment(5_000)).requiresReview());
        assertEquals(Decision.SAFE, service.analyze(TestData.payment(5_000)).getDecision());
    }

    @Test
    void batchOfMixedTransactionsGivesExpectedDecisions() throws Exception {
        assertEquals(Decision.SAFE, service.analyze(TestData.payment(1_000)).getDecision());
        assertEquals(Decision.SUSPICIOUS, service.analyze(TestData.transfer(75_000)).getDecision());
        assertEquals(Decision.SUSPICIOUS, service.analyze(TestData.atLocation("UNKNOWN")).getDecision());
        assertThrows(InvalidTransactionException.class, () -> service.analyze(TestData.payment(-500)));
        assertEquals(8, audit.getTrail().size());
    }
}
