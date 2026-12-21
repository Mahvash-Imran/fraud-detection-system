package fraud;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Logging + audit trail for transaction monitoring.
 * Every entry has a timestamp, event, masked account, amount and detail.
 * Account numbers are masked so full numbers never appear in logs.
 */
public class AuditLogger {
    private static final Logger LOG = Logger.getLogger(AuditLogger.class.getName());
    private static final int VISIBLE_DIGITS = 2;

    public enum Event { RECEIVED, REJECTED, SAFE, SUSPICIOUS, REVIEW_REQUIRED, AI_FAILURE }

    private final Clock clock;
    private final List<String> trail = new ArrayList<>();

    public AuditLogger(Clock clock) {
        this.clock = clock;
    }

    public AuditLogger() {
        this(Clock.systemUTC());
    }

    public synchronized void record(Event event, Transaction transaction, String detail) {
        Instant now = clock.instant();
        String account = transaction == null ? "N/A" : mask(transaction.getAccountNumber());
        String amount = transaction == null ? "N/A" : String.valueOf(transaction.getAmount());
        String entry = now + " | " + event + " | account=" + account + " | amount=" + amount + " | " + detail;
        trail.add(entry);
        LOG.log(levelFor(event), entry);
    }

    public synchronized List<String> getTrail() {
        return List.copyOf(trail);
    }

    /** ACC1001 becomes ACC**01. */
    public static String mask(String accountNumber) {
        if (accountNumber == null || accountNumber.length() <= VISIBLE_DIGITS + 3) {
            return "****";
        }
        int visibleFrom = accountNumber.length() - VISIBLE_DIGITS;
        return accountNumber.substring(0, 3) + "*".repeat(visibleFrom - 3) + accountNumber.substring(visibleFrom);
    }

    private static Level levelFor(Event event) {
        switch (event) {
            case REJECTED:
            case AI_FAILURE:
                return Level.SEVERE;
            case SUSPICIOUS:
            case REVIEW_REQUIRED:
                return Level.WARNING;
            default:
                return Level.INFO;
        }
    }
}
