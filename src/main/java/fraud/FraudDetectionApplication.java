package fraud;

import java.util.List;
import java.util.logging.Logger;

/** Runs the same examples as the original program, plus an unknown location and an AI failure. */
public final class FraudDetectionApplication {

    private FraudDetectionApplication() {
    }

    public static void main(String[] args) {
        System.setProperty("java.util.logging.SimpleFormatter.format", "%4$-7s %5$s%n");
        Logger log = Logger.getLogger(FraudDetectionApplication.class.getName());
        AuditLogger audit = new AuditLogger();
        FraudDetectionService service = new FraudDetectionService(
                new TransactionValidator(), new FraudRules(), new SimulatedAIService(), audit);

        List<Transaction> transactions = List.of(
                new Transaction("ACC1001", "Ali", 5_000, "Lahore", "PAYMENT"),
                new Transaction("ACC1002", "Ahmed", 150_000, "Karachi", "TRANSFER"),
                new Transaction("ACC1003", "", 2_000, "", "PAYMENT"),
                new Transaction("ACC1004", "Sara", -500, "Islamabad", "PAYMENT"),
                new Transaction("ACC1005", "Bilal", 3_000, "Unknown", "PAYMENT"),
                new Transaction("12345", "Hina", 1_000, "Multan", "PAYMENT"));
        for (Transaction transaction : transactions) {
            check(log, service, transaction);
        }

        log.info("--- AI service failure (fail-safe) ---");
        AIService brokenModel = transaction -> {
            throw new AIServiceException("AI model timed out");
        };
        FraudDetectionService withBrokenAi = new FraudDetectionService(
                new TransactionValidator(), new FraudRules(), brokenModel, audit);
        check(log, withBrokenAi, new Transaction("ACC1006", "Usman", 8_000, "Peshawar", "PAYMENT"));

        log.info(() -> "Audit trail entries: " + audit.getTrail().size());
    }

    private static void check(Logger log, FraudDetectionService service, Transaction transaction) {
        try {
            FraudResult result = service.analyze(transaction);
            log.info(() -> "RESULT  " + result);
        } catch (InvalidTransactionException e) {
            log.info(() -> "INVALID " + e.getField() + " - " + e.getMessage());
        }
    }
}
