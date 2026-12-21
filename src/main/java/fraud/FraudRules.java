package fraud;

import java.util.ArrayList;
import java.util.List;

/**
 * Rule-based checks, separated from validation and AI evaluation (Extract Class).
 * Thresholds are named constants (Replace Magic Number with Constant).
 */
public class FraudRules {
    public static final double UNUSUAL_AMOUNT_THRESHOLD = 100_000;
    public static final double LARGE_TRANSFER_THRESHOLD = 50_000;
    public static final double AI_RISK_THRESHOLD = 0.75;
    public static final String TRANSFER = "TRANSFER";
    public static final String UNKNOWN_LOCATION = "UNKNOWN";

    /** @return the reasons this transaction looks suspicious (empty list = no rule triggered) */
    public List<String> check(Transaction transaction) {
        List<String> reasons = new ArrayList<>();
        if (isUnusualAmount(transaction)) {
            reasons.add("Amount above " + UNUSUAL_AMOUNT_THRESHOLD);
        }
        if (isLargeTransfer(transaction)) {
            reasons.add("Transfer above " + LARGE_TRANSFER_THRESHOLD);
        }
        if (transaction.hasLocation(UNKNOWN_LOCATION)) {
            reasons.add("Unknown transaction location");
        }
        return reasons;
    }

    public boolean isHighAiRisk(double riskScore) {
        return riskScore > AI_RISK_THRESHOLD;
    }

    private static boolean isUnusualAmount(Transaction transaction) {
        return transaction.getAmount() > UNUSUAL_AMOUNT_THRESHOLD;
    }

    private static boolean isLargeTransfer(Transaction transaction) {
        return transaction.getAmount() > LARGE_TRANSFER_THRESHOLD && transaction.hasType(TRANSFER);
    }
}
