package banking;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AccountTest {

    //--------------------- Testing deposit() ---------------------

    @Test
    void testD01_ValidDeposit() {
        Account account = new Account("ACC-1001", 1000.0, "Verified");
        boolean result = account.deposit(1);
        assertTrue(result);
        assertEquals(1001.0, account.getBalance(), 0.001);
    }

    @Test
    void testD02_ZeroDeposit() {
        Account account = new Account("ACC-1001", 1000.0, "Verified");
        boolean result = account.deposit(0);
        assertFalse(result);
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    @Test
    void testD03_NegativeDeposit() {
        Account account = new Account("ACC-1001", 1000.0, "Verified");
        boolean result = account.deposit(-1);
        assertFalse(result);
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    @Test
    void testD04_DepositIntoClosedAccount() {
        Account account = new Account("ACC-1001", 1000.0, "Closed");
        boolean result = account.deposit(1);
        assertFalse(result);
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    // Updated dashboard rules disable Withdraw/Transfer for Suspended accounts;
    // Deposit remains enabled, and the updated code agrees.
    @Test
    void testD05_DepositIntoSuspendedAccount() {
        Account account = new Account("ACC-1001", 1000.0, "Suspended");
        boolean result = account.deposit(1);
        assertTrue(result);
        assertEquals(1001.0, account.getBalance(), 0.001);
    }

    //--------------------- Testing withdraw() ---------------------

    @Test
    void testW01_ValidWithdrawal() {
        Account account = new Account("ACC-1001", 1000.0, "Verified");
        boolean result = account.withdraw(999);
        assertTrue(result);
        assertEquals(1.0, account.getBalance(), 0.001);
    }

    @Test
    void testW02_WithdrawExactBalance() {
        Account account = new Account("ACC-1001", 1000.0, "Verified");
        boolean result = account.withdraw(1000);
        assertTrue(result);
        assertEquals(0.0, account.getBalance(), 0.001);
    }

    @Test
    void testW03_WithdrawMoreThanBalance() {
        Account account = new Account("ACC-1001", 1000.0, "Verified");
        boolean result = account.withdraw(1001);
        assertFalse(result);
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    @Test
    void testW04_WithdrawFromSuspendedAccount() {
        Account account = new Account("ACC-1001", 1000.0, "Suspended");
        boolean result = account.withdraw(300);
        assertFalse(result);
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    @Test
    void testW05_WithdrawFromClosedAccount() {
        Account account = new Account("ACC-1001", 1000.0, "Closed");
        boolean result = account.withdraw(300);
        assertFalse(result);
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    // Updated code rejects zero withdrawals.
    @Test
    void testW06_ZeroWithdrawal() {
        Account account = new Account("ACC-1001", 1000.0, "Verified");
        boolean result = account.withdraw(0);
        assertFalse(result);
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    // Updated code rejects negative withdrawals instead of increasing the balance.
    @Test
    void testW07_NegativeWithdrawal() {
        Account account = new Account("ACC-1001", 1000.0, "Verified");
        boolean result = account.withdraw(-1);
        assertFalse(result);
        assertEquals(1000.0, account.getBalance(), 0.001);
    }

    // Just above the new amount <= 0 boundary in withdraw().
    @Test
    void testW08_SmallestPositiveWithdrawal() {
        Account account = new Account("ACC-1001", 1000.0, "Verified");
        boolean result = account.withdraw(1);
        assertTrue(result);
        assertEquals(999.0, account.getBalance(), 0.001);
    }
}
