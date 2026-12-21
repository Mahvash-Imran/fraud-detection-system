package fraud;

/** Base class for all fraud-detection errors (Introduce Custom Exceptions). */
public class FraudException extends Exception {
    public FraudException(String message) {
        super(message);
    }

    public FraudException(String message, Throwable cause) {
        super(message, cause);
    }
}
