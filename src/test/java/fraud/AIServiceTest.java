package fraud;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Boundary-value tests for the simulated AI model's risk bands. */
class AIServiceTest {
    private static final double DELTA = 0.0001;
    private final SimulatedAIService ai = new SimulatedAIService();

    @Test
    void normalPaymentIsLowRisk() {
        assertEquals(0.20, ai.evaluateRisk(TestData.payment(5_000)), DELTA);
    }

    @Test
    void amountAt100000IsStillLowRisk() {
        assertEquals(0.20, ai.evaluateRisk(TestData.payment(100_000)), DELTA);
    }

    @Test
    void amountJustAbove100000IsHighRisk() {
        assertEquals(0.85, ai.evaluateRisk(TestData.payment(100_000.01)), DELTA);
    }

    @Test
    void amountAt150000IsHighRisk() {
        assertEquals(0.85, ai.evaluateRisk(TestData.payment(150_000)), DELTA);
    }

    @Test
    void amountJustAbove150000IsVeryHighRisk() {
        assertEquals(0.95, ai.evaluateRisk(TestData.payment(150_000.01)), DELTA);
    }

    @Test
    void transferJustAbove50000IsLargeTransferRisk() {
        assertEquals(0.80, ai.evaluateRisk(TestData.transfer(50_000.01)), DELTA);
    }

    @Test
    void transferAt50000IsLowRisk() {
        assertEquals(0.20, ai.evaluateRisk(TestData.transfer(50_000)), DELTA);
    }

    @Test
    void paymentAbove50000IsLowRisk() {
        assertEquals(0.20, ai.evaluateRisk(TestData.payment(60_000)), DELTA);
    }

    @Test
    void unknownLocationIsHighRiskIgnoringCase() {
        assertEquals(0.90, ai.evaluateRisk(TestData.atLocation("unknown")), DELTA);
    }
}
