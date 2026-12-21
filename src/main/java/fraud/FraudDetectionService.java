package fraud;

import java.util.ArrayList;
import java.util.List;

/**
 * Coordinates validation, rule checks, AI evaluation and auditing.
 * The old 85-line detectFraud() is now a short method that calls small, focused methods.
 *
 * Error-handling policy:
 *  - FAIL FAST: invalid or incomplete details throw InvalidTransactionException before any evaluation.
 *  - FAIL SAFE: if the AI fails, the transaction is NOT approved; it is marked REVIEW_REQUIRED.
 */
public class FraudDetectionService {
    private final TransactionValidator validator;
    private final FraudRules rules;
    private final AIService aiService;
    private final AuditLogger audit;

    public FraudDetectionService(TransactionValidator validator, FraudRules rules,
                                 AIService aiService, AuditLogger audit) {
        if (validator == null || rules == null || aiService == null || audit == null) {
            throw new IllegalArgumentException("All dependencies are required.");
        }
        this.validator = validator;
        this.rules = rules;
        this.aiService = aiService;
        this.audit = audit;
    }

    public FraudResult analyze(Transaction transaction) throws InvalidTransactionException {
        audit.record(AuditLogger.Event.RECEIVED, transaction, "fraud check started");
        validateOrReject(transaction);

        List<String> reasons = new ArrayList<>(rules.check(transaction));
        double riskScore;
        try {
            riskScore = evaluateRisk(transaction);
        } catch (AIServiceException e) {
            audit.record(AuditLogger.Event.AI_FAILURE, transaction, e.getMessage());
            reasons.add("AI evaluation failed: " + e.getMessage());
            return finish(transaction, Decision.REVIEW_REQUIRED, null, reasons);
        }
        if (rules.isHighAiRisk(riskScore)) {
            reasons.add("AI risk score " + riskScore + " above " + FraudRules.AI_RISK_THRESHOLD);
        }
        Decision decision = reasons.isEmpty() ? Decision.SAFE : Decision.SUSPICIOUS;
        return finish(transaction, decision, riskScore, reasons);
    }

    private void validateOrReject(Transaction transaction) throws InvalidTransactionException {
        try {
            validator.validate(transaction);
        } catch (InvalidTransactionException e) {
            audit.record(AuditLogger.Event.REJECTED, transaction, e.getField() + ": " + e.getMessage());
            throw e;
        }
    }

    /** Wraps unexpected AI errors and rejects scores outside 0..1. */
    private double evaluateRisk(Transaction transaction) throws AIServiceException {
        double score;
        try {
            score = aiService.evaluateRisk(transaction);
        } catch (RuntimeException e) {
            throw new AIServiceException("Unexpected AI error: " + e.getMessage(), e);
        }
        if (Double.isNaN(score) || score < 0 || score > 1) {
            throw new AIServiceException("AI returned an invalid risk score: " + score);
        }
        return score;
    }

    private FraudResult finish(Transaction transaction, Decision decision, Double riskScore, List<String> reasons) {
        assert decision == Decision.SAFE || !reasons.isEmpty() : "A flagged transaction must have a reason";
        FraudResult result = new FraudResult(transaction.getAccountNumber(), transaction.getAmount(),
                decision, riskScore, reasons);
        audit.record(eventFor(decision), transaction, "risk=" + (riskScore == null ? "n/a" : riskScore)
                + " reasons=" + reasons);
        return result;
    }

    private static AuditLogger.Event eventFor(Decision decision) {
        switch (decision) {
            case SUSPICIOUS:
                return AuditLogger.Event.SUSPICIOUS;
            case REVIEW_REQUIRED:
                return AuditLogger.Event.REVIEW_REQUIRED;
            default:
                return AuditLogger.Event.SAFE;
        }
    }
}
