package banking;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
public class KnownIssuesBlackBoxTest {
    // I1: guidelines say Unverified permits no deposits.
    @Disabled("Issue I1: code currently allows Unverified deposit")
    @Test
    void testU01_UnverifiedDepositRejected() {
        Account account = new Account("ACC-1001", 1000.0, "Unverified");
        assertFalse(account.deposit(1));
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    // I1: guidelines say Unverified permits no withdrawals.
    @Disabled("Issue I1: code currently allows Unverified withdrawal")
    @Test
    void testU02_UnverifiedWithdrawalRejected() {
        Account account = new Account("ACC-1001", 1000.0, "Unverified");
        assertFalse(account.withdraw(300));
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    // I1: only Verified accounts have banking features unlocked.
    @Disabled("Issue I1: code currently allows Unverified transfer")
    @Test
    void testU03_UnverifiedTransferRejected() {
        Account source = new Account("ACC-1001", 2000.0, "Unverified");
        Account target = new Account("ACC-1002", 500.0, "Verified");
        assertFalse(source.transfer(target, 100.0, 1000.0));
        assertEquals(2000.0, source.getBalance(), 0.001);
        assertEquals(500.0, target.getBalance(), 0.001);
    }

    // I2: limit is $1,000 per day, not only per transaction.
    @Disabled("Issue I2: daily cumulative limit is not tracked")
    @Test
    void testL01_DailyTransferLimitEnforced() {
        Account source = new Account("ACC-1001", 5000.0, "Verified");
        Account target = new Account("ACC-1002", 500.0, "Verified");
        assertTrue(source.transfer(target, 600.0, 1000.0));
        assertFalse(source.transfer(target, 600.0, 1000.0));
    }

}
