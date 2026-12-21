package fraud;

import java.util.regex.Pattern;

/**
 * All input validation in one place (Extract Class + Extract Method).
 * The repeated null/empty checks of the old code are now one reusable method: requireText().
 */
public class TransactionValidator {
    /** "ACC" followed by 4 to 10 digits, e.g. ACC1001. */
    static final Pattern ACCOUNT_FORMAT = Pattern.compile("ACC\\d{4,10}");
    static final double MAX_TRANSACTION_AMOUNT = 10_000_000;

    public void validate(Transaction transaction) throws InvalidTransactionException {
        if (transaction == null) {
            throw new InvalidTransactionException("transaction", "Transaction details are missing.");
        }
        validateAccount(transaction.getAccountNumber());
        requireText(transaction.getCustomerName(), "customerName", "Customer name");
        validateAmount(transaction.getAmount());
        requireText(transaction.getLocation(), "location", "Transaction location");
        requireText(transaction.getType(), "type", "Transaction type");
    }

    private void validateAccount(String accountNumber) throws InvalidTransactionException {
        requireText(accountNumber, "accountNumber", "Account number");
        if (!ACCOUNT_FORMAT.matcher(accountNumber).matches()) {
            throw new InvalidTransactionException("accountNumber",
                    "Account number '" + accountNumber + "' must be ACC followed by 4 to 10 digits.");
        }
    }

    private void validateAmount(double amount) throws InvalidTransactionException {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            throw new InvalidTransactionException("amount", "Transaction amount must be greater than zero.");
        }
        if (amount > MAX_TRANSACTION_AMOUNT) {
            throw new InvalidTransactionException("amount",
                    "Transaction amount exceeds the maximum of " + MAX_TRANSACTION_AMOUNT + ".");
        }
    }

    private static void requireText(String value, String field, String label) throws InvalidTransactionException {
        if (value == null || value.isBlank()) {
            throw new InvalidTransactionException(field, label + " is missing.");
        }
    }
}
