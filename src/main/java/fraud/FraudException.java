package fraud;

/** Base class for all fraud-detection errors (Introduce Custom Exceptions). */
public class FraudException extends Exception {
    private static final long serialVersionUID = 1L;

    public FraudException(String message) {
        super(message);
    }

    public FraudException(String message, Throwable cause) {
        super(message, cause);
    }
}
