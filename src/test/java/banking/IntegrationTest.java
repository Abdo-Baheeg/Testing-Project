package banking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration testing (Member 3): GUI -> ClientController -> AccountService -> Account.
 *
 * Each test plays the role of the GUI: it calls the controller method that a button
 * should call and checks the message the GUI should show. The web pages in UI/ are
 * checked separately in the browser (see the report, GUI checks).
 *
 * Part A: ClientController with MOCK collaborators (tests the controller alone).
 * Part B: the real classes working together (full flow).
 *
 * Expected results come from the specification, not from the code,
 * so a failing test means a defect (see Integration-Testing-Report.md).
 */
class IntegrationTest {

    static final String DEPOSIT_OK = "Deposit successful";
    static final String DEPOSIT_FAILED = "Deposit failed: Invalid amount or account closed";
    static final String WITHDRAW_OK = "Withdrawal successful";
    static final String WITHDRAW_FAILED =
            "Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount";
    static final String TRANSFER_OK = "Transfer successful";
    static final String TRANSFER_FAILED_SPEC =
            "Transfer failed: Check status, balance, or transfer limit ($1,000.00)";
    static final String ACCOUNT_NOT_FOUND = "Transfer failed: Account not found";

    private static final double DELTA = 0.001;

    // =====================================================================
    // Part A - ClientController + mocks
    // =====================================================================

    /** Hand-written mock: remembers what the controller sent and returns a fixed answer. */
    static class MockAccountService extends AccountService {
        final boolean answer;
        int depositCalls;
        int withdrawalCalls;
        String lastAccount;
        double lastAmount;

        MockAccountService(boolean answer) {
            this.answer = answer;
        }

        @Override
        public boolean processDeposit(String accountNumber, double amount) {
            depositCalls++;
            lastAccount = accountNumber;
            lastAmount = amount;
            return answer;
        }

        @Override
        public boolean processWithdrawal(String accountNumber, double amount) {
            withdrawalCalls++;
            lastAccount = accountNumber;
            lastAmount = amount;
            return answer;
        }
    }

    /** Transfers go straight from the controller to Account, so the source account is mocked. */
    static class MockAccount extends Account {
        final boolean answer;
        int transferCalls;
        Account lastTarget;
        double lastAmount;
        double lastLimit;

        MockAccount(String accountNumber, boolean answer) {
            super(accountNumber, 0.0, "Verified");
            this.answer = answer;
        }

        @Override
        public boolean transfer(Account targetAccount, double amount, double transferLimit) {
            transferCalls++;
            lastTarget = targetAccount;
            lastAmount = amount;
            lastLimit = transferLimit;
            return answer;
        }
    }

    @ParameterizedTest(name = "{0}: service returns {1} -> \"{2}\"")
    @CsvSource({
            "IT-01, true,  " + DEPOSIT_OK,
            "IT-02, false, " + DEPOSIT_FAILED
    })
    @DisplayName("Deposit is forwarded to the service and its answer becomes the message")
    void depositIsForwarded(String id, boolean answer, String expectedMessage) {
        MockAccountService mock = new MockAccountService(answer);

        String message = new ClientController(mock).handleDeposit("ACC-1001", 250.0);

        assertAll(
                () -> assertEquals(1, mock.depositCalls, "deposit calls"),
                () -> assertEquals(0, mock.withdrawalCalls, "withdrawal calls"),
                () -> assertEquals("ACC-1001", mock.lastAccount),
                () -> assertEquals(250.0, mock.lastAmount, DELTA),
                () -> assertEquals(expectedMessage, message));
    }

    @ParameterizedTest(name = "{0}: service returns {1} -> \"{2}\"")
    @CsvSource({
            "IT-03, true,  '" + WITHDRAW_OK + "'",
            "IT-04, false, '" + WITHDRAW_FAILED + "'"
    })
    @DisplayName("Withdrawal is forwarded to the service and its answer becomes the message")
    void withdrawalIsForwarded(String id, boolean answer, String expectedMessage) {
        MockAccountService mock = new MockAccountService(answer);

        String message = new ClientController(mock).handleWithdrawal("ACC-1001", 100.0);

        assertAll(
                () -> assertEquals(1, mock.withdrawalCalls, "withdrawal calls"),
                () -> assertEquals(0, mock.depositCalls, "deposit calls"),
                () -> assertEquals("ACC-1001", mock.lastAccount),
                () -> assertEquals(100.0, mock.lastAmount, DELTA),
                () -> assertEquals(expectedMessage, message));
    }

    @ParameterizedTest(name = "{0}: account returns {1} -> \"{2}\"")
    @CsvSource({
            "IT-05, true,  Transfer successful",
            "IT-06, false, Transfer failed"
    })
    @DisplayName("Transfer is forwarded to the source account with the $1,000 limit")
    void transferIsForwarded(String id, boolean answer, String expectedStart) {
        AccountService accounts = new AccountService();
        MockAccount source = new MockAccount("ACC-1001", answer);
        Account target = new Account("ACC-2002", 0.0, "Verified");
        accounts.addAccount(source);
        accounts.addAccount(target);

        String message = new ClientController(accounts).handleTransfer("ACC-1001", "ACC-2002", 300.0);

        assertAll(
                () -> assertEquals(1, source.transferCalls, "transfer calls"),
                () -> assertSame(target, source.lastTarget),
                () -> assertEquals(300.0, source.lastAmount, DELTA),
                () -> assertEquals(1000.0, source.lastLimit, DELTA),
                () -> assertTrue(message.startsWith(expectedStart), message));
    }

    // =====================================================================
    // Part B - full flow with the real classes
    // =====================================================================

    private AccountService service;
    private ClientController controller;

    @BeforeEach
    void setUp() {
        service = new AccountService();
        service.addAccount(new Account("ACC-1001", 2000.0, "Verified"));
        service.addAccount(new Account("ACC-2002", 100.0, "Verified"));
        service.addAccount(new Account("ACC-3003", 500.0, "Suspended"));
        service.addAccount(new Account("ACC-4004", 300.0, "Closed"));
        service.addAccount(new Account("ACC-5005", 400.0, "Unverified"));
        controller = new ClientController(service);
    }

    private double balance(String accountNumber) {
        return service.findAccount(accountNumber).getBalance();
    }

    private void checkDeposit(String account, double amount, String expectedMessage, double expectedBalance) {
        String message = controller.handleDeposit(account, amount);
        assertAll(
                () -> assertEquals(expectedMessage, message),
                () -> assertEquals(expectedBalance, balance(account), DELTA, "balance"));
    }

    private void checkWithdrawal(String account, double amount, String expectedMessage, double expectedBalance) {
        String message = controller.handleWithdrawal(account, amount);
        assertAll(
                () -> assertEquals(expectedMessage, message),
                () -> assertEquals(expectedBalance, balance(account), DELTA, "balance"));
    }

    private void checkTransferOk(String from, String to, double amount) {
        double fromBefore = balance(from);
        double toBefore = balance(to);
        String message = controller.handleTransfer(from, to, amount);
        assertAll(
                () -> assertEquals(TRANSFER_OK, message),
                () -> assertEquals(fromBefore - amount, balance(from), DELTA, "sender balance"),
                () -> assertEquals(toBefore + amount, balance(to), DELTA, "receiver balance"));
    }

    /** Checks only the start of the message, so the wrong limit text (IT-22) is reported once. */
    private void checkTransferRefused(String from, String to, double amount) {
        double fromBefore = balance(from);
        double toBefore = balance(to);
        String message = controller.handleTransfer(from, to, amount);
        assertAll(
                () -> assertTrue(message.startsWith("Transfer failed"), "message was: " + message),
                () -> assertEquals(fromBefore, balance(from), DELTA, "sender balance"),
                () -> assertEquals(toBefore, balance(to), DELTA, "receiver balance"));
    }

    // ---------- Deposit ----------

    @Test
    @DisplayName("IT-07: Valid deposit")
    void validDeposit() {
        checkDeposit("ACC-1001", 250.0, DEPOSIT_OK, 2250.0);
    }

    @ParameterizedTest(name = "IT-08: deposit of {0} is refused")
    @ValueSource(doubles = {0.0, -50.0})
    @DisplayName("IT-08: Zero or negative deposit is refused")
    void zeroOrNegativeDeposit(double amount) {
        checkDeposit("ACC-1001", amount, DEPOSIT_FAILED, 2000.0);
    }

    @ParameterizedTest(name = "{0}: deposit into {1}")
    @CsvSource({
            "IT-09, ACC-3003, true,  550.0",
            "IT-10, ACC-4004, false, 300.0",
            "IT-11, ACC-5005, false, 400.0"
    })
    @DisplayName("Deposit into a Suspended, Closed and Unverified account")
    void depositByState(String id, String account, boolean allowed, double expectedBalance) {
        checkDeposit(account, 50.0, allowed ? DEPOSIT_OK : DEPOSIT_FAILED, expectedBalance);
    }

    @Test
    @DisplayName("IT-12: Deposit into an account that does not exist is refused")
    void depositIntoUnknownAccount() {
        assertEquals(DEPOSIT_FAILED, controller.handleDeposit("ACC-9999", 50.0));
    }

    // ---------- Withdraw ----------

    @Test
    @DisplayName("IT-13: Valid withdrawal")
    void validWithdrawal() {
        checkWithdrawal("ACC-1001", 500.0, WITHDRAW_OK, 1500.0);
    }

    @ParameterizedTest(name = "IT-14: withdrawal of {0} is refused")
    @ValueSource(doubles = {0.0, -50.0})
    @DisplayName("IT-14: Zero or negative withdrawal is refused")
    void zeroOrNegativeWithdrawal(double amount) {
        checkWithdrawal("ACC-1001", amount, WITHDRAW_FAILED, 2000.0);
    }

    @Test
    @DisplayName("IT-15: Withdrawal larger than the balance is refused")
    void withdrawMoreThanBalance() {
        checkWithdrawal("ACC-2002", 150.0, WITHDRAW_FAILED, 100.0);
    }

    @ParameterizedTest(name = "{0}: withdrawal from {1} is refused")
    @CsvSource({
            "IT-16, ACC-3003, 500.0",
            "IT-17, ACC-4004, 300.0",
            "IT-18, ACC-5005, 400.0"
    })
    @DisplayName("Withdrawal from a Suspended, Closed and Unverified account is refused")
    void withdrawalByState(String id, String account, double expectedBalance) {
        checkWithdrawal(account, 50.0, WITHDRAW_FAILED, expectedBalance);
    }

    @Test
    @DisplayName("IT-19: Withdrawal from an account that does not exist is refused")
    void withdrawFromUnknownAccount() {
        assertEquals(WITHDRAW_FAILED, controller.handleWithdrawal("ACC-9999", 50.0));
    }

    // ---------- Transfer ----------

    @Test
    @DisplayName("IT-20: Valid transfer updates both balances")
    void validTransfer() {
        checkTransferOk("ACC-1001", "ACC-2002", 300.0);
    }

    @Test
    @DisplayName("IT-21: Transfer of exactly $1,000.00 is allowed")
    void transferExactlyAtLimit() {
        checkTransferOk("ACC-1001", "ACC-2002", 1000.0);
    }

    @Test
    @DisplayName("IT-22: Transfer of $1,000.01 is refused with the exact message from the spec")
    void transferOverLimitMessage() {
        String message = controller.handleTransfer("ACC-1001", "ACC-2002", 1000.01);
        assertAll(
                () -> assertEquals(TRANSFER_FAILED_SPEC, message),
                () -> assertEquals(2000.0, balance("ACC-1001"), DELTA),
                () -> assertEquals(100.0, balance("ACC-2002"), DELTA));
    }

    @ParameterizedTest(name = "IT-23: transfer of {0} is refused")
    @ValueSource(doubles = {0.0, -50.0})
    @DisplayName("IT-23: Zero or negative transfer is refused")
    void zeroOrNegativeTransfer(double amount) {
        checkTransferRefused("ACC-1001", "ACC-2002", amount);
    }

    @Test
    @DisplayName("IT-24: Transfer larger than the balance is refused")
    void transferMoreThanBalance() {
        checkTransferRefused("ACC-2002", "ACC-1001", 150.0);
    }

    @ParameterizedTest(name = "{0}: transfer from {1} is refused")
    @CsvSource({
            "IT-25, ACC-3003",
            "IT-26, ACC-4004",
            "IT-27, ACC-5005"
    })
    @DisplayName("Transfer from a Suspended, Closed and Unverified account is refused")
    void transferBySenderState(String id, String sender) {
        checkTransferRefused(sender, "ACC-1001", 50.0);
    }

    @Test
    @DisplayName("IT-28: Transfer to a Suspended account is allowed")
    void transferToSuspended() {
        checkTransferOk("ACC-1001", "ACC-3003", 50.0);
    }

    @ParameterizedTest(name = "{0}: transfer to {1} is refused")
    @CsvSource({
            "IT-29, ACC-4004",
            "IT-30, ACC-5005"
    })
    @DisplayName("Transfer to a Closed and Unverified account is refused")
    void transferByReceiverState(String id, String receiver) {
        checkTransferRefused("ACC-1001", receiver, 50.0);
    }

    @ParameterizedTest(name = "IT-31: transfer {0} -> {1}: account not found")
    @CsvSource({
            "ACC-1001, ACC-9999",
            "ACC-9999, ACC-1001"
    })
    @DisplayName("IT-31: Transfer to or from an account that does not exist")
    void transferWithUnknownAccount(String from, String to) {
        assertEquals(ACCOUNT_NOT_FOUND, controller.handleTransfer(from, to, 50.0));
        assertEquals(2000.0, balance("ACC-1001"), DELTA);
    }

    @Test
    @DisplayName("IT-32: Daily limit - $600 + $400 on the same day is allowed")
    void dailyLimitExactlyReached() {
        checkTransferOk("ACC-1001", "ACC-2002", 600.0);
        checkTransferOk("ACC-1001", "ACC-2002", 400.0);
    }

    @Test
    @DisplayName("IT-33: Daily limit - $600 + $600 on the same day, the second transfer is refused")
    void dailyLimitExceeded() {
        checkTransferOk("ACC-1001", "ACC-2002", 600.0);
        checkTransferRefused("ACC-1001", "ACC-2002", 600.0);
    }

    // ---------- Amount that is not a number ----------

    @Test
    @DisplayName("IT-34: Deposit of NaN is refused")
    void depositNotANumber() {
        checkDeposit("ACC-1001", Double.NaN, DEPOSIT_FAILED, 2000.0);
    }

    @Test
    @DisplayName("IT-35: Withdrawal of NaN is refused")
    void withdrawNotANumber() {
        checkWithdrawal("ACC-1001", Double.NaN, WITHDRAW_FAILED, 2000.0);
    }

    @Test
    @DisplayName("IT-36: Transfer of NaN is refused")
    void transferNotANumber() {
        checkTransferRefused("ACC-1001", "ACC-2002", Double.NaN);
    }

    // ---------- State changes while the client is using the system ----------
    // There is no admin controller, so the test acts as the admin by calling updateStatus().

    @Test
    @DisplayName("IT-37: Admin verifies a new account -> all actions work")
    void verifyUnlocksActions() {
        service.findAccount("ACC-5005").updateStatus("Verify");

        checkDeposit("ACC-5005", 100.0, DEPOSIT_OK, 500.0);
        checkWithdrawal("ACC-5005", 50.0, WITHDRAW_OK, 450.0);
        checkTransferOk("ACC-5005", "ACC-2002", 50.0);
    }

    @Test
    @DisplayName("IT-38: Admin suspends the account -> withdraw/transfer blocked; after Appeal they work again")
    void suspendThenAppeal() {
        Account acc = service.findAccount("ACC-1001");

        acc.updateStatus("Violation");
        checkWithdrawal("ACC-1001", 100.0, WITHDRAW_FAILED, 2000.0);
        checkTransferRefused("ACC-1001", "ACC-2002", 100.0);
        checkDeposit("ACC-1001", 100.0, DEPOSIT_OK, 2100.0); // deposit still allowed

        acc.updateStatus("Appeal");
        checkWithdrawal("ACC-1001", 100.0, WITHDRAW_OK, 2000.0);
        checkTransferOk("ACC-1001", "ACC-2002", 100.0);
    }

    @ParameterizedTest(name = "{0}: admin closes {1} -> every action is refused")
    @CsvSource({
            "IT-39, ACC-1001",
            "IT-40, ACC-5005"
    })
    @DisplayName("Admin closes a Verified account or rejects an Unverified one -> every action is refused")
    void closeBlocksEverything(String id, String account) {
        double before = balance(account);
        service.findAccount(account).updateStatus("AdminAction");

        checkDeposit(account, 100.0, DEPOSIT_FAILED, before);
        checkWithdrawal(account, 100.0, WITHDRAW_FAILED, before);
        checkTransferRefused(account, "ACC-2002", 100.0);
    }
}
