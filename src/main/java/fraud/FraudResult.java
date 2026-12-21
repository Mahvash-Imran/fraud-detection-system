package fraud;

import java.util.List;
import java.util.OptionalDouble;

/** Immutable outcome of a fraud check, replacing the old boolean + console messages. */
public final class FraudResult {
    private final String accountNumber;
    private final double amount;
    private final Decision decision;
    private final Double riskScore;
    private final List<String> reasons;

    public FraudResult(String accountNumber, double amount, Decision decision, Double riskScore,
                       List<String> reasons) {
        this.accountNumber = accountNumber;
        this.amount = amount;
        this.decision = decision;
        this.riskScore = riskScore;
        this.reasons = List.copyOf(reasons);
    }

    public boolean isSuspicious() {
        return decision == Decision.SUSPICIOUS;
    }

    public boolean requiresReview() {
        return decision == Decision.REVIEW_REQUIRED;
    }

    /** Empty when the AI evaluation failed. */
    public OptionalDouble getRiskScore() {
        return riskScore == null ? OptionalDouble.empty() : OptionalDouble.of(riskScore);
    }

    public String getAccountNumber() { return accountNumber; }
    public double getAmount() { return amount; }
    public Decision getDecision() { return decision; }
    public List<String> getReasons() { return reasons; }

    @Override
    public String toString() {
        return decision + " " + AuditLogger.mask(accountNumber) + " amount=" + amount
                + " risk=" + (riskScore == null ? "n/a" : riskScore) + " reasons=" + reasons;
    }
}
