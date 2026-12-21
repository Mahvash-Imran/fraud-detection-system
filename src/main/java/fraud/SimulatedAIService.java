package fraud;

/** Simulated AI model: same risk logic as the original code, with named constants. */
public class SimulatedAIService implements AIService {
    static final double VERY_HIGH_AMOUNT = 150_000;
    static final double HIGH_AMOUNT = 100_000;
    static final double LARGE_TRANSFER_AMOUNT = 50_000;

    static final double VERY_HIGH_RISK = 0.95;
    static final double UNKNOWN_LOCATION_RISK = 0.90;
    static final double HIGH_RISK = 0.85;
    static final double LARGE_TRANSFER_RISK = 0.80;
    static final double LOW_RISK = 0.20;

    @Override
    public double evaluateRisk(Transaction transaction) {
        double amount = transaction.getAmount();
        if (amount > VERY_HIGH_AMOUNT) {
            return VERY_HIGH_RISK;
        }
        if (amount > HIGH_AMOUNT) {
            return HIGH_RISK;
        }
        if (amount > LARGE_TRANSFER_AMOUNT && transaction.hasType(FraudRules.TRANSFER)) {
            return LARGE_TRANSFER_RISK;
        }
        if (transaction.hasLocation(FraudRules.UNKNOWN_LOCATION)) {
            return UNKNOWN_LOCATION_RISK;
        }
        return LOW_RISK;
    }
}
