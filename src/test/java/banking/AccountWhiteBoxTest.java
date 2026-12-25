package banking;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AccountWhiteBoxTest {

    private Account acc(double balance, String status) {
        return new Account("ACC1", balance, status);
    }

    // ---------- deposit() ----------

    @Test
    void D1_validDeposit() {                      // P1: N1=F, N2=F
        Account a = acc(1000, "Verified");
        assertTrue(a.deposit(200));
        assertEquals(1200, a.getBalance(), 0.001);
    }

    @Test
    void D2_closedDeposit() {                     // P2: N1=T
        Account a = acc(1000, "Closed");
        assertFalse(a.deposit(200));
        assertEquals(1000, a.getBalance(), 0.001);
    }

    @Test
    void D3_negativeDeposit() {                   // P3: N1=F, N2=T
        Account a = acc(1000, "Verified");
        assertFalse(a.deposit(-50));
        assertEquals(1000, a.getBalance(), 0.001);
    }

    // ---------- withdraw() ----------

    @Test
    void W1_validWithdraw() {                     // P1: all F
        Account a = acc(1000, "Verified");
        assertTrue(a.withdraw(300));
        assertEquals(700, a.getBalance(), 0.001);
    }

    @Test
    void W2_closedWithdraw() {                    // P2: N1=T
        Account a = acc(1000, "Closed");
        assertFalse(a.withdraw(100));
        assertEquals(1000, a.getBalance(), 0.001);
    }

    @Test
    void W3_suspendedWithdraw() {                 // P3: N1=F, N2=T
        Account a = acc(1000, "Suspended");
        assertFalse(a.withdraw(100));
        assertEquals(1000, a.getBalance(), 0.001);
    }

    @Test
    void W4_negativeWithdraw() {                  // P4: N3=T
        Account a = acc(1000, "Verified");
        assertFalse(a.withdraw(-10));
        assertEquals(1000, a.getBalance(), 0.001);
    }

    @Test
    void W5_overdraft() {                         // P5: N4=T
        Account a = acc(1000, "Verified");
        assertFalse(a.withdraw(1000.01));
        assertEquals(1000, a.getBalance(), 0.001);
    }
}