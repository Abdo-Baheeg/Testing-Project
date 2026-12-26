import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// Written BEFORE the implementation (TDD), from the updated project guidelines.
// Rule 1: Closed or Suspended account -> false, regardless of credit score
// Rule 2: score < 300 or > 850        -> IllegalArgumentException
//         message: "Invalid credit score. Score must be between 300 and 850."
// Rule 3: amount <= 500               -> true for any valid score (Verified)
//         amount > 500 and score >= 600 -> true
//         amount > 500 and score <  600 -> false
//         message: "Transaction denied: Credit score below 600 threshold for high-value requests."
class CreditScoreServiceTest {

    private final CreditScoreService service = new CreditScoreService();

    private static final String RANGE_MESSAGE =
            "Invalid credit score. Score must be between 300 and 850.";
    private static final String DENIED_MESSAGE =
            "Transaction denied: Credit score below 600 threshold for high-value requests.";

    // ---------- Iteration 1: account state check (Rule 1) ----------

    @Test
    void T01_closedAccount_lowAmount_rejected() {
        assertFalse(service.evaluate(700, 100.0, "Closed"));
    }

    @Test
    void T02_suspendedAccount_lowAmount_rejected() {
        assertFalse(service.evaluate(700, 100.0, "Suspended"));
    }

    @Test
    void T03_closedAccount_bestScore_highAmount_rejected() {
        assertFalse(service.evaluate(850, 1000.0, "Closed"));
    }

    @Test
    void T04_suspendedAccount_bestScore_highAmount_rejected() {
        assertFalse(service.evaluate(850, 1000.0, "Suspended"));
    }

    @Test
    void T05_closedAccount_invalidScore_returnsFalseNotException() {
        // Rule 1 says "rejected immediately, regardless of credit score"
        assertFalse(service.evaluate(900, 100.0, "Closed"));
    }

    // ---------- Iteration 2: score range validation (Rule 2) ----------

    @Test
    void T06_score299_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> service.evaluate(299, 100.0, "Verified"));
    }

    @Test
    void T07_score851_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> service.evaluate(851, 100.0, "Verified"));
    }

    @Test
    void T08_negativeScore_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> service.evaluate(-1, 100.0, "Verified"));
    }

    @Test
    void T09_invalidScore_hasExactMessage() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.evaluate(299, 100.0, "Verified"));
        assertEquals(RANGE_MESSAGE, ex.getMessage());
    }

    @Test
    void T10_score300_lowAmount_approved() {
        assertTrue(service.evaluate(300, 100.0, "Verified"));
    }

    @Test
    void T11_score850_lowAmount_approved() {
        assertTrue(service.evaluate(850, 100.0, "Verified"));
    }

    // ---------- Iteration 3: amount and score thresholds (Rule 3) ----------

    @Test
    void T12_lowestScore_amount500_approved() {
        assertTrue(service.evaluate(300, 500.0, "Verified"));
    }

    @Test
    void T13_score599_amount499_99_approved() {
        assertTrue(service.evaluate(599, 499.99, "Verified"));
    }

    @Test
    void T14_score599_amount500_approved() {
        assertTrue(service.evaluate(599, 500.0, "Verified"));
    }

    @Test
    void T15_score599_amount500_01_rejected() {
        assertFalse(service.evaluate(599, 500.01, "Verified"));
    }

    @Test
    void T16_score600_amount500_01_approved() {
        assertTrue(service.evaluate(600, 500.01, "Verified"));
    }

    @Test
    void T17_score601_amount500_01_approved() {
        assertTrue(service.evaluate(601, 500.01, "Verified"));
    }

    @Test
    void T18_lowestScore_amount500_01_rejected() {
        assertFalse(service.evaluate(300, 500.01, "Verified"));
    }

    @Test
    void T19_score599_amount1000_rejected() {
        assertFalse(service.evaluate(599, 1000.0, "Verified"));
    }

    @Test
    void T20_score600_amount1000_approved() {
        assertTrue(service.evaluate(600, 1000.0, "Verified"));
    }

    @Test
    void T21_highValueDenied_hasExactMessage() {
        assertFalse(service.evaluate(599, 600.0, "Verified"));
        assertEquals(DENIED_MESSAGE, service.getLastMessage());
    }
}
