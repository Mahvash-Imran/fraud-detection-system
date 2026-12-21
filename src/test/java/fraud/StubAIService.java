package fraud;

/** Hand-written STUB: always returns the same predefined risk score. */
class StubAIService implements AIService {
    private final double fixedScore;

    StubAIService(double fixedScore) {
        this.fixedScore = fixedScore;
    }

    @Override
    public double evaluateRisk(Transaction transaction) {
        return fixedScore;
    }
}
