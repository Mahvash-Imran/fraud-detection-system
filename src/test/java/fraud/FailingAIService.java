package fraud;

/** Hand-written STUB that simulates an AI outage. */
class FailingAIService implements AIService {
    @Override
    public double evaluateRisk(Transaction transaction) throws AIServiceException {
        throw new AIServiceException("AI model unavailable");
    }
}
