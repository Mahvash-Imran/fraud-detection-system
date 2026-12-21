package fraud;

/**
 * AI fraud model abstraction (Introduce Interface + Dependency Injection).
 * FraudDetectionService depends on this interface, so a real model, the simulator,
 * or a test double (mock, stub, spy) can be plugged in.
 */
public interface AIService {

    /** @return fraud risk between 0.0 (safe) and 1.0 (certain fraud) */
    double evaluateRisk(Transaction transaction) throws AIServiceException;
}
