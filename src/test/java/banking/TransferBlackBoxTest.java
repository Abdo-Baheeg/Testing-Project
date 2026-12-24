package banking;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
public class TransferBlackBoxTest {
    private static final double LIMIT = 1000.0;

    @Test
    void testT01_TransferJustBelowLimit() {
        Account source = new Account("ACC-1001", 2000.0, "Verified");
        Account target = new Account("ACC-1002", 500.0, "Verified");

        boolean result = source.transfer(target, 999.99, LIMIT);

        assertTrue(result);
        assertEquals(1000.01, source.getBalance(), 0.001);
        assertEquals(1499.99, target.getBalance(), 0.001);
    }

    @Test
    void testT02_TransferExactlyAtLimit() {
        Account source = new Account("ACC-1001", 2000.0, "Verified");
        Account target = new Account("ACC-1002", 500.0, "Verified");

        boolean result = source.transfer(target, 1000.0, LIMIT);

        assertTrue(result);
        assertEquals(1000.0, source.getBalance(), 0.001);
        assertEquals(1500.0, target.getBalance(), 0.001);
    }

    @Test
    void testT03_TransferJustAboveLimit() {
        Account source = new Account("ACC-1001", 2000.0, "Verified");
        Account target = new Account("ACC-1002", 500.0, "Verified");

        boolean result = source.transfer(target, 1000.01, LIMIT);

        assertFalse(result);
        assertEquals(2000.0, source.getBalance(), 0.001);
        assertEquals(500.0, target.getBalance(), 0.001);
    }

    @Test
    void testT04_ZeroTransfer() {
        Account source = new Account("ACC-1001", 2000.0, "Verified");
        Account target = new Account("ACC-1002", 500.0, "Verified");

        boolean result = source.transfer(target, 0, LIMIT);

        assertFalse(result);
        assertEquals(2000.0, source.getBalance(), 0.001);
        assertEquals(500.0, target.getBalance(), 0.001);
    }

    @Test
    void testT05_NegativeTransfer() {
        Account source = new Account("ACC-1001", 2000.0, "Verified");
        Account target = new Account("ACC-1002", 500.0, "Verified");

        boolean result = source.transfer(target, -1, LIMIT);

        assertFalse(result);
        assertEquals(2000.0, source.getBalance(), 0.001);
        assertEquals(500.0, target.getBalance(), 0.001);
    }

    @Test
    void testT06_TransferMoreThanBalance() {
        Account source = new Account("ACC-1001", 500.0, "Verified");
        Account target = new Account("ACC-1002", 500.0, "Verified");

        boolean result = source.transfer(target, 500.01, LIMIT);

        assertFalse(result);
        assertEquals(500.0, source.getBalance(), 0.001);
        assertEquals(500.0, target.getBalance(), 0.001);
    }

    @Test
    void testT07_TransferFromSuspendedAccount() {
        Account source = new Account("ACC-1001", 2000.0, "Suspended");
        Account target = new Account("ACC-1002", 500.0, "Verified");

        boolean result = source.transfer(target, 100.0, LIMIT);

        assertFalse(result);
        assertEquals(2000.0, source.getBalance(), 0.001);
        assertEquals(500.0, target.getBalance(), 0.001);
    }

    @Test
    void testT08_TransferFromClosedAccount() {
        Account source = new Account("ACC-1001", 2000.0, "Closed");
        Account target = new Account("ACC-1002", 500.0, "Verified");

        boolean result = source.transfer(target, 100.0, LIMIT);

        assertFalse(result);
        assertEquals(2000.0, source.getBalance(), 0.001);
        assertEquals(500.0, target.getBalance(), 0.001);
    }

    @Test
    void testT09_TransferToClosedAccount() {
        Account source = new Account("ACC-1001", 2000.0, "Verified");
        Account target = new Account("ACC-1002", 500.0, "Closed");

        boolean result = source.transfer(target, 100.0, LIMIT);

        assertFalse(result);
        assertEquals(2000.0, source.getBalance(), 0.001);
        assertEquals(500.0, target.getBalance(), 0.001);
    }

    // Balance boundary, just below: 499.99 from a 500.00 balance.
    @Test
    void testT10_TransferJustBelowBalance() {
        Account source = new Account("ACC-1001", 500.0, "Verified");
        Account target = new Account("ACC-1002", 500.0, "Verified");

        boolean result = source.transfer(target, 499.99, LIMIT);

        assertTrue(result);
        assertEquals(0.01, source.getBalance(), 0.001);
        assertEquals(999.99, target.getBalance(), 0.001);
    }

    // Balance boundary, exactly on it: the full 500.00 balance.
    @Test
    void testT11_TransferExactBalance() {
        Account source = new Account("ACC-1001", 500.0, "Verified");
        Account target = new Account("ACC-1002", 500.0, "Verified");

        boolean result = source.transfer(target, 500.0, LIMIT);

        assertTrue(result);
        assertEquals(0.0, source.getBalance(), 0.001);
        assertEquals(1000.0, target.getBalance(), 0.001);
    }
}
