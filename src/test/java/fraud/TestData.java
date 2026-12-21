package fraud;

/** Shared test inputs. */
final class TestData {
    static final String VALID_ACCOUNT = "ACC1001";

    private TestData() {
    }

    static Transaction payment(double amount) {
        return new Transaction(VALID_ACCOUNT, "Ali", amount, "Lahore", "PAYMENT");
    }

    static Transaction transfer(double amount) {
        return new Transaction(VALID_ACCOUNT, "Ali", amount, "Lahore", "TRANSFER");
    }

    static Transaction atLocation(String location) {
        return new Transaction(VALID_ACCOUNT, "Ali", 5_000, location, "PAYMENT");
    }

    static Transaction withAccount(String account) {
        return new Transaction(account, "Ali", 5_000, "Lahore", "PAYMENT");
    }
}
