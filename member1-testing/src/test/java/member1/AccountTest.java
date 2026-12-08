package member1;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


    class AccountTest {
//---------------------Testing deposit()---------------------------------
        @Test
        void testD01_ValidDeposit() {

            Account account = new Account(1000.0, "Verified");
            boolean result = account.deposit(1);
            assertTrue(result);
            assertEquals(1001.0, account.getBalance(), 0.001);
        }


        @Test
        void testD02_ZeroDeposit() {

            Account account = new Account(1000.0, "Verified");
            boolean result = account.deposit(0);
            assertFalse(result);
            assertEquals(1000.0, account.getBalance(), 0.001);
        }


        @Test
        void testD03_NegativeDeposit() {

            Account account = new Account(1000.0, "Verified");
            boolean result = account.deposit(-1);
            assertFalse(result);
            assertEquals(1000.0, account.getBalance(), 0.001);
        }


        @Test
        void testD04_DepositIntoClosedAccount() {

            Account account = new Account(1000.0, "Closed");
            boolean result = account.deposit(1);
            assertFalse(result);
            assertEquals(1000.0, account.getBalance(), 0.001);
        }

        //Because those values exercise the same amount <= 0 condition regardless of whether the status is Verified or Suspended.
        //D05 confirms that Suspended is treated as an allowed status. Repeating the invalid amounts would add little coverage.
        @Test
        void testD05_DepositIntoSuspendedAccount() {

            Account account = new Account(1000.0, "Suspended");
            boolean result = account.deposit(1);
            assertTrue(result);
            assertEquals(1001.0, account.getBalance(), 0.001);
        }
//---------------------Testing withdraw()---------------------------------
//to push
        @Test
        void testW01_ValidWithdrawal() {
            Account account = new Account(1000.0, "Verified");

            boolean result = account.withdraw(999);

            assertTrue(result);
            assertEquals(1.0, account.getBalance(), 0.001);
        }

        @Test
        void testW02_WithdrawExactBalance() {
            Account account = new Account(1000.0, "Verified");

            boolean result = account.withdraw(1000);

            assertTrue(result);
            assertEquals(0.0, account.getBalance(), 0.001);
        }

        @Test
        void testW03_WithdrawMoreThanBalance() {
            Account account = new Account(1000.0, "Verified");

            boolean result = account.withdraw(1001);

            assertFalse(result);
            assertEquals(1000.0, account.getBalance(), 0.001);
        }

        @Test
        void testW04_WithdrawFromSuspendedAccount() {
            Account account = new Account(1000.0, "Suspended");

            boolean result = account.withdraw(300);

            assertFalse(result);
            assertEquals(1000.0, account.getBalance(), 0.001);
        }

        @Test
        void testW05_WithdrawFromClosedAccount() {
            Account account = new Account(1000.0, "Closed");

            boolean result = account.withdraw(300);

            assertFalse(result);
            assertEquals(1000.0, account.getBalance(), 0.001);
        }
//The transaction is accepted even though no money is being withdrawn--->potentional defect
        @Test
        void testW06_ZeroWithdrawal() {
            Account account = new Account(1000.0, "Verified");

            boolean result = account.withdraw(0);

            assertTrue(result);
            assertEquals(1000.0, account.getBalance(), 0.001);
        }
//A negative withdrawal increases the account balance instead of being rejected-->defect
        @Test
        void testW07_NegativeWithdrawal() {
            Account account = new Account(1000.0, "Verified");

            boolean result = account.withdraw(-1);

            assertTrue(result);
            assertEquals(1001.0, account.getBalance(), 0.001);
        }


    }


