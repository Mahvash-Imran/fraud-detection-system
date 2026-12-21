package fraud;

/**
 * Immutable transaction details (Introduce Parameter Object).
 * Replaces the five loose parameters of the old detectFraud() method.
 * Text values are trimmed; validation is done by TransactionValidator.
 */
public final class Transaction {
    private final String accountNumber;
    private final String customerName;
    private final double amount;
    private final String location;
    private final String type;

    public Transaction(String accountNumber, String customerName, double amount,
                       String location, String type) {
        this.accountNumber = trim(accountNumber);
        this.customerName = trim(customerName);
        this.amount = amount;
        this.location = trim(location);
        this.type = trim(type);
    }

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }

    public boolean hasType(String expectedType) {
        return type != null && type.equalsIgnoreCase(expectedType);
    }

    public boolean hasLocation(String expectedLocation) {
        return location != null && location.equalsIgnoreCase(expectedLocation);
    }

    public String getAccountNumber() { return accountNumber; }
    public String getCustomerName() { return customerName; }
    public double getAmount() { return amount; }
    public String getLocation() { return location; }
    public String getType() { return type; }

    @Override
    public String toString() {
        return "Transaction[account=" + AuditLogger.mask(accountNumber) + ", amount=" + amount
                + ", location=" + location + ", type=" + type + "]";
    }
}
