package fraud;

public enum Decision {
    /** No rule and no AI warning. */
    SAFE,
    /** At least one rule or the AI flagged the transaction. */
    SUSPICIOUS,
    /** The AI could not evaluate it: held for manual review (fail-safe, never auto-approved). */
    REVIEW_REQUIRED
}
