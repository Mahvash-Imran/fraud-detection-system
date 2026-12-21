package fraud;

/** Incomplete or invalid transaction/account details. Processing stops immediately (fail fast). */
public class InvalidTransactionException extends FraudException {
    private final String field;

    public InvalidTransactionException(String field, String message) {
        super(message);
        this.field = field;
    }

    /** Name of the field that failed validation, e.g. "accountNumber". */
    public String getField() {
        return field;
    }
}
