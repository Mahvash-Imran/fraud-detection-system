package fraud;

import java.util.ArrayList;
import java.util.List;

/** Hand-written SPY: wraps the real simulator, lets the real logic run, and records every call. */
class SpyAIService implements AIService {
    private final AIService real = new SimulatedAIService();
    private final List<Transaction> calls = new ArrayList<>();

    @Override
    public double evaluateRisk(Transaction transaction) throws AIServiceException {
        calls.add(transaction);
        return real.evaluateRisk(transaction);
    }

    int callCount() {
        return calls.size();
    }

    Transaction lastCall() {
        return calls.get(calls.size() - 1);
    }
}
