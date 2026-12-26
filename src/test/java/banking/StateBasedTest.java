package banking;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Section D - State-based testing of the Account lifecycle (Member 3).
 *
 * Reference model (testing doc, section 3). Event names as used in the code:
 *   Unverified --Verify-->      Verified    (AdminVerify in the spec)
 *   Unverified --AdminAction--> Closed      (AdminReject in the spec)
 *   Verified   --Violation-->   Suspended
 *   Verified   --AdminAction--> Closed      (AdminClose in the spec)
 *   Suspended  --Appeal-->      Verified
 *   Suspended  --AdminAction--> Closed      (AdminClose in the spec)
 *   Closed is the final state: nothing can change it.
 *
 * Expected results come from the specification, not from the code,
 * so a failing test means a defect (see State-Based-Testing-Report.md).
 */
class StateBasedTest {

    private static final double START_BALANCE = 500.0;
    private static final double AMOUNT = 100.0;
    private static final double LIMIT = 1000.0;
    private static final double DELTA = 0.001;

    private Account account(String status) {
        return new Account("ACC-1001", START_BALANCE, status);
    }

    // ---------------- 1. Valid transitions ----------------

    @ParameterizedTest(name = "{0}: {1} --{2}--> {3}")
    @CsvSource({
            "ST-01, Unverified, Verify,      Verified",
            "ST-02, Unverified, AdminAction, Closed",
            "ST-03, Verified,   Violation,   Suspended",
            "ST-04, Verified,   AdminAction, Closed",
            "ST-05, Suspended,  Appeal,      Verified",
            "ST-06, Suspended,  AdminAction, Closed"
    })
    @DisplayName("Valid transitions go to the correct state")
    void validTransitions(String id, String from, String event, String expectedState) {
        Account acc = account(from);

        acc.updateStatus(event);

        assertEquals(expectedState, acc.getStatus());
        assertEquals(START_BALANCE, acc.getBalance(), DELTA); // a state change must not touch the balance
    }

    // ---------------- 2. Illegal transitions ----------------

    @ParameterizedTest(name = "{0}: {1} --{2}--> stays {1}")
    @CsvSource({
            "ST-07, Unverified, Violation",
            "ST-08, Unverified, Appeal",
            "ST-09, Verified,   Verify",
            "ST-10, Verified,   Appeal",
            "ST-11, Suspended,  Verify",
            "ST-12, Suspended,  Violation",
            "ST-13, Closed,     Verify",
            "ST-14, Closed,     Violation",
            "ST-15, Closed,     AdminAction",
            "ST-16, Closed,     Appeal"
    })
    @DisplayName("Illegal transitions are ignored")
    void illegalTransitions(String id, String from, String event) {
        Account acc = account(from);

        acc.updateStatus(event);

        assertEquals(from, acc.getStatus());
        assertEquals(START_BALANCE, acc.getBalance(), DELTA);
    }

    @ParameterizedTest(name = "ST-17: unknown event \"{0}\" is ignored")
    @ValueSource(strings = {"Foo", "verify", ""})
    @DisplayName("Unknown events are ignored")
    void unknownEventsAreIgnored(String event) {
        Account acc = account("Unverified"); // "verify" would change this state if case were ignored

        acc.updateStatus(event);

        assertEquals("Unverified", acc.getStatus());
        assertEquals(START_BALANCE, acc.getBalance(), DELTA);
    }

    // ---------------- 3. Actions started by the account in each state ----------------

    @ParameterizedTest(name = "{0}: {2} in {1} -> allowed = {3}")
    @CsvSource({
            "ST-18, Unverified, deposit,  false",
            "ST-19, Unverified, withdraw, false",
            "ST-20, Unverified, transfer, false",
            "ST-21, Verified,   deposit,  true",
            "ST-22, Verified,   withdraw, true",
            "ST-23, Verified,   transfer, true",
            "ST-24, Suspended,  deposit,  true",
            "ST-25, Suspended,  withdraw, false",
            "ST-26, Suspended,  transfer, false",
            "ST-27, Closed,     deposit,  false",
            "ST-28, Closed,     withdraw, false",
            "ST-29, Closed,     transfer, false"
    })
    @DisplayName("Each state allows only its permitted actions")
    void actionsInEachState(String id, String state, String action, boolean allowed) {
        Account acc = account(state);
        Account target = new Account("ACC-2002", 0.0, "Verified");

        boolean result = switch (action) {
            case "deposit" -> acc.deposit(AMOUNT);
            case "withdraw" -> acc.withdraw(AMOUNT);
            case "transfer" -> acc.transfer(target, AMOUNT, LIMIT);
            default -> throw new IllegalArgumentException("Unknown action: " + action);
        };

        double change = action.equals("deposit") ? AMOUNT : -AMOUNT;
        double expectedBalance = allowed ? START_BALANCE + change : START_BALANCE;
        double expectedTarget = allowed && action.equals("transfer") ? AMOUNT : 0.0;
        assertAll(
                () -> assertEquals(allowed, result, "returned result"),
                () -> assertEquals(expectedBalance, acc.getBalance(), DELTA, "account balance"),
                () -> assertEquals(expectedTarget, target.getBalance(), DELTA, "target balance"),
                () -> assertEquals(state, acc.getStatus(), "an action must not change the state"));
    }

    // ---------------- 4. Incoming transfer, by state of the receiving account ----------------

    @ParameterizedTest(name = "{0}: transfer into {1} -> allowed = {2}")
    @CsvSource({
            "ST-30, Unverified, false",
            "ST-31, Verified,   true",
            "ST-32, Suspended,  true",
            "ST-33, Closed,     false"
    })
    @DisplayName("An account receives a transfer only if its state permits deposits")
    void incomingTransferInEachState(String id, String receiverState, boolean allowed) {
        Account sender = new Account("ACC-2002", START_BALANCE, "Verified");
        Account receiver = account(receiverState);

        boolean result = sender.transfer(receiver, AMOUNT, LIMIT);

        double moved = allowed ? AMOUNT : 0.0;
        assertAll(
                () -> assertEquals(allowed, result, "returned result"),
                () -> assertEquals(START_BALANCE - moved, sender.getBalance(), DELTA, "sender balance"),
                () -> assertEquals(START_BALANCE + moved, receiver.getBalance(), DELTA, "receiver balance"));
    }

    // ---------------- 5. Every pair of consecutive valid transitions (1-switch coverage) ----------------

    @ParameterizedTest(name = "{0}: {1} --{2}--> {3} --{4}--> {5}")
    @CsvSource({
            "ST-34, Unverified, Verify,    Verified,  Violation,   Suspended",
            "ST-35, Unverified, Verify,    Verified,  AdminAction, Closed",
            "ST-36, Verified,   Violation, Suspended, Appeal,      Verified",
            "ST-37, Verified,   Violation, Suspended, AdminAction, Closed",
            "ST-38, Suspended,  Appeal,    Verified,  Violation,   Suspended",
            "ST-39, Suspended,  Appeal,    Verified,  AdminAction, Closed"
    })
    @DisplayName("Consecutive valid transitions go to the correct states")
    void transitionPairs(String id, String from, String event1, String middle, String event2, String end) {
        Account acc = account(from);

        acc.updateStatus(event1);
        assertEquals(middle, acc.getStatus());

        acc.updateStatus(event2);
        assertEquals(end, acc.getStatus());
    }

    // ---------------- 6. Scenarios ----------------

    @Test
    @DisplayName("ST-40: Full lifecycle Unverified -> Verified -> Suspended -> Verified -> Closed")
    void fullLifecycle() {
        Account acc = new Account("ACC-1001", 0.0, "Unverified");

        acc.updateStatus("Verify");
        assertEquals("Verified", acc.getStatus());
        assertTrue(acc.deposit(300.0));            // Verified: deposit works

        acc.updateStatus("Violation");
        assertEquals("Suspended", acc.getStatus());
        assertFalse(acc.withdraw(50.0));           // Suspended: withdraw is blocked

        acc.updateStatus("Appeal");
        assertEquals("Verified", acc.getStatus());
        assertTrue(acc.withdraw(50.0));            // back to Verified: withdraw works again

        acc.updateStatus("AdminAction");
        assertEquals("Closed", acc.getStatus());
        assertFalse(acc.deposit(10.0));            // Closed: everything is blocked

        acc.updateStatus("Appeal");
        assertEquals("Closed", acc.getStatus());   // Closed is final
        assertEquals(250.0, acc.getBalance(), DELTA);
    }

    @Test
    @DisplayName("ST-41: A Closed account cannot be reopened")
    void closedAccountCannotBeReopened() {
        Account acc = account("Verified");
        acc.updateStatus("AdminAction");
        assertEquals("Closed", acc.getStatus());

        acc.setStatus("Verified"); // public setter that skips the state rules

        assertEquals("Closed", acc.getStatus());
    }
}
