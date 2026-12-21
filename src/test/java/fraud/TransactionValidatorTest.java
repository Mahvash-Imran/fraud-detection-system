package fraud;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/**
 * Equivalence partitions: valid / missing / blank / wrong-format account; valid / missing name;
 * amount (<=0 invalid, 0 < amount <= 10,000,000 valid, > 10,000,000 invalid); missing location / type.
 * Boundary values: 0, 0.01, -0.01, 10,000,000, 10,000,000.01; ACC + 3, 4, 10, 11 digits.
 */
class TransactionValidatorTest {
    private final TransactionValidator validator = new TransactionValidator();

    private InvalidTransactionException invalid(Transaction transaction) {
        return assertThrows(InvalidTransactionException.class, () -> validator.validate(transaction));
    }

    // ---- valid partition ----
    @Test
    void validTransactionPasses() {
        assertDoesNotThrow(() -> validator.validate(TestData.payment(5_000)));
    }

    @Test
    void surroundingSpacesAreTrimmedAndAccepted() {
        assertDoesNotThrow(() -> validator.validate(
                new Transaction("  ACC1001 ", " Ali ", 100, " Lahore ", " PAYMENT ")));
    }

    @Test
    void nullTransactionIsRejected() {
        assertEquals("transaction", invalid(null).getField());
    }

    // ---- account number ----
    @Test
    void emptyAccountNumberIsRejected() {
        assertEquals("accountNumber", invalid(TestData.withAccount("")).getField());
    }

    @Test
    void nullAccountNumberIsRejected() {
        assertEquals("accountNumber", invalid(TestData.withAccount(null)).getField());
    }

    @Test
    void whitespaceOnlyAccountNumberIsRejected() {
        assertEquals("accountNumber", invalid(TestData.withAccount("   ")).getField());
    }

    @Test
    void accountWithoutPrefixIsRejected() {
        assertEquals("accountNumber", invalid(TestData.withAccount("12345")).getField());
    }

    @Test
    void accountWithLettersAfterPrefixIsRejected() {
        assertEquals("accountNumber", invalid(TestData.withAccount("ACC10A1")).getField());
    }

    @Test
    void accountWithThreeDigitsIsRejected() {
        assertEquals("accountNumber", invalid(TestData.withAccount("ACC123")).getField());
    }

    @Test
    void accountWithFourDigitsIsAccepted() {
        assertDoesNotThrow(() -> validator.validate(TestData.withAccount("ACC1234")));
    }

    @Test
    void accountWithTenDigitsIsAccepted() {
        assertDoesNotThrow(() -> validator.validate(TestData.withAccount("ACC1234567890")));
    }

    @Test
    void accountWithElevenDigitsIsRejected() {
        assertEquals("accountNumber", invalid(TestData.withAccount("ACC12345678901")).getField());
    }

    // ---- customer name, location, type ----
    @Test
    void missingCustomerNameIsRejected() {
        assertEquals("customerName",
                invalid(new Transaction("ACC1001", "", 5_000, "Lahore", "PAYMENT")).getField());
    }

    @Test
    void missingLocationIsRejected() {
        assertEquals("location", invalid(TestData.atLocation(" ")).getField());
    }

    @Test
    void missingTransactionTypeIsRejected() {
        assertEquals("type", invalid(new Transaction("ACC1001", "Ali", 5_000, "Lahore", null)).getField());
    }

    // ---- amount boundaries ----
    @Test
    void zeroAmountIsRejected() {
        assertEquals("amount", invalid(TestData.payment(0)).getField());
    }

    @Test
    void negativeAmountJustBelowZeroIsRejected() {
        assertEquals("amount", invalid(TestData.payment(-0.01)).getField());
    }

    @Test
    void smallestPositiveAmountIsAccepted() {
        assertDoesNotThrow(() -> validator.validate(TestData.payment(0.01)));
    }

    @Test
    void maximumAmountIsAccepted() {
        assertDoesNotThrow(() -> validator.validate(TestData.payment(10_000_000)));
    }

    @Test
    void amountJustAboveMaximumIsRejected() {
        assertEquals("amount", invalid(TestData.payment(10_000_000.01)).getField());
    }

    @Test
    void notANumberAmountIsRejected() {
        assertEquals("amount", invalid(TestData.payment(Double.NaN)).getField());
    }
}
