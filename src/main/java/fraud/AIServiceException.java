package fraud;

/** The AI fraud model failed or returned an unusable score. Handled fail-safe. */
public class AIServiceException extends FraudException {
    public AIServiceException(String message) {
        super(message);
    }

    public AIServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
