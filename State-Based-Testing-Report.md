# State-Based Testing Report

**Banking System – Account Lifecycle**

| | |
|---|---|
| **Course** | Software Testing, Validation and Verification (CSE341 / CSE338 / CSE225), Fall 2026 |
| **Section** | D – State-Based Testing (Member 3) |
| **Class under test** | `banking.Account` |
| **Test suite** | `src/test/java/banking/StateBasedTest.java` (JUnit 5) |
| **Execution date** | 25 December 2026 |

---

## 1. Executive summary

| Measure | Result |
|---|---|
| Test cases | 41 (ST-01 to ST-41) |
| Test executions | 43 (ST-17 runs with three inputs) |
| Passed | 38 |
| Failed | 5 |
| Defects found | 2 (1 High, 1 Medium) |

Every transition requested through `updateStatus()` behaves as specified: all 6 valid transitions reach the correct state, and all 10 illegal ones leave the account unchanged. The 5 failures come from two defects:

- **D1 (High):** an Unverified account can deposit, withdraw, and send and receive transfers.
- **D2 (Medium):** a Closed account can be reopened through `setStatus()`.

---

## 2. Scope and test basis

**In scope:** the states of an account, the transitions between them, and the operations each state permits (deposit, withdraw, transfer).

**Out of scope:** amount boundaries and transfer limits (black-box testing), the web pages (UI testing), and the GUI → Controller → Account flow (integration testing).

**Test basis:**

| Ref. | Document | Used for |
|---|---|---|
| TB1 | Testing document, section 3 – *Account State Diagram & Lifecycle* | States, transitions, guard conditions, permitted operations |
| TB2 | Testing document, section 2 – *Client Dashboard* and *Admin Approval* pages | Behaviour of Suspended accounts; blocking of illegal transitions |
| TB3 | Term project description – *State Diagram* and *State-Based Testing* | Event names; allowed and illegal actions |

TB1 is the primary reference because the testing document requires the state-based suite to be built around it. Expected results are derived from these documents, not from the code, so a failed test indicates a defect.

---

## 3. Account lifecycle model

### 3.1 State diagram

```mermaid
stateDiagram-v2
    direction LR
    [*] --> Unverified: Register
    Unverified --> Verified: AdminVerify
    Unverified --> Closed: AdminReject
    Verified --> Suspended: Violation
    Verified --> Closed: AdminClose
    Suspended --> Verified: Appeal
    Suspended --> Closed: AdminClose
    Closed --> [*]
```

### 3.2 States

| State | Description | Permitted operations | Prohibited operations |
|---|---|---|---|
| Unverified | Initial state after registration | None | Deposit, withdraw, transfer |
| Verified | Active operating state | Deposit, withdraw, transfer | None |
| Suspended | Restricted after a policy violation | Deposit (see A1) | Withdraw, transfer |
| Closed | Terminal state | None | Deposit, withdraw, transfer |

### 3.3 Transitions

| Current state | Event (specification) | Event (code) | Guard condition | Next state |
|---|---|---|---|---|
| [Initial] | Register | Constructor | Valid onboarding data | Unverified |
| Unverified | AdminVerify | `"Verify"` | KYC documents verified | Verified |
| Unverified | AdminReject | `"AdminAction"` | Documents invalid or timeout | Closed |
| Verified | Violation | `"Violation"` | Suspicious activity or fraud detected | Suspended |
| Verified | AdminClose | `"AdminAction"` | Client request or compliance closure | Closed |
| Suspended | Appeal | `"Appeal"` | Appeal submitted and fee paid | Verified |
| Suspended | AdminClose | `"AdminAction"` | Unresolved violation or permanent ban | Closed |

### 3.4 Assumptions

| ID | Assumption | Reason |
|---|---|---|
| A1 | A Suspended account may receive deposits. | TB1 and TB3 call the state "view-only", but both list only withdrawals and transfers as locked, and TB2 disables only those two buttons. |
| A2 | An Unverified account may neither send nor receive transfers. | TB1 prohibits deposits and withdrawals. A transfer withdraws from the sender and deposits to the receiver. |
| A3 | Guard conditions are satisfied before an event is sent. | `Account` receives only the event name and does not evaluate guards. |
| A4 | An illegal event leaves the state and balance unchanged. | TB2 requires illegal transitions to be blocked. |

---

## 4. Test design

| Technique | Coverage goal | Test cases | Coverage |
|---|---|---|---|
| Valid transitions (0-switch) | Every transition between states | ST-01 to ST-06 | 6 / 6 |
| Illegal transitions | Every state/event pair not in the model | ST-07 to ST-16 | 10 / 10 |
| Unknown events | Events outside the model | ST-17 | 3 inputs |
| Operations per state | Every operation in every state | ST-18 to ST-29 | 12 / 12 |
| Incoming transfer per state | Every state of the receiving account | ST-30 to ST-33 | 4 / 4 |
| Transition pairs (1-switch) | Every pair of consecutive valid transitions | ST-34 to ST-39 | 6 / 6 |
| Scenarios | Full lifecycle; finality of Closed | ST-40, ST-41 | 2 scenarios |

The [Initial] → Unverified transition is not counted because the code has no Register event (see section 7).

**Test data:** unless stated otherwise, the account starts with **$500** and each operation uses **$100**, which is within the balance and the $1,000 transfer limit. The account state is therefore the only reason an operation can be refused.

---

## 5. State transition matrix

Each cell shows the expected next state and its test case. **Bold** marks a valid transition; the other cells are illegal, so the state must not change.

| Current state | Verify | Violation | AdminAction | Appeal |
|---|---|---|---|---|
| **Unverified** | **Verified** (ST-01) | Unverified (ST-07) | **Closed** (ST-02) | Unverified (ST-08) |
| **Verified** | Verified (ST-09) | **Suspended** (ST-03) | **Closed** (ST-04) | Verified (ST-10) |
| **Suspended** | Suspended (ST-11) | Suspended (ST-12) | **Closed** (ST-06) | **Verified** (ST-05) |
| **Closed** | Closed (ST-13) | Closed (ST-14) | Closed (ST-15) | Closed (ST-16) |

**Result:** all 16 cells match the expected state.

---

## 6. Test cases and results

### 6.1 Valid transitions

Each test also checks that the balance is unchanged.

| ID | Initial state | Event | Expected state | Actual state | Result |
|---|---|---|---|---|---|
| ST-01 | Unverified | Verify | Verified | Verified | Pass |
| ST-02 | Unverified | AdminAction | Closed | Closed | Pass |
| ST-03 | Verified | Violation | Suspended | Suspended | Pass |
| ST-04 | Verified | AdminAction | Closed | Closed | Pass |
| ST-05 | Suspended | Appeal | Verified | Verified | Pass |
| ST-06 | Suspended | AdminAction | Closed | Closed | Pass |

### 6.2 Illegal transitions and unknown events

Each test also checks that the balance is unchanged.

| ID | Initial state | Event | Expected state | Actual state | Result |
|---|---|---|---|---|---|
| ST-07 | Unverified | Violation | Unverified | Unverified | Pass |
| ST-08 | Unverified | Appeal | Unverified | Unverified | Pass |
| ST-09 | Verified | Verify | Verified | Verified | Pass |
| ST-10 | Verified | Appeal | Verified | Verified | Pass |
| ST-11 | Suspended | Verify | Suspended | Suspended | Pass |
| ST-12 | Suspended | Violation | Suspended | Suspended | Pass |
| ST-13 | Closed | Verify | Closed | Closed | Pass |
| ST-14 | Closed | Violation | Closed | Closed | Pass |
| ST-15 | Closed | AdminAction | Closed | Closed | Pass |
| ST-16 | Closed | Appeal | Closed | Closed | Pass |
| ST-17 | Unverified | `"Foo"`, `"verify"`, `""` | Unverified | Unverified (3 of 3) | Pass |

### 6.3 Operations in each state

Each test checks the returned value, the resulting balances, and that the operation does not change the state. Transfers go to a Verified account.

| ID | State | Operation | Expected | Expected balance | Actual | Actual balance | Result |
|---|---|---|---|---|---|---|---|
| ST-18 | Unverified | Deposit | Refused | $500 | **Accepted** | **$600** | **Fail (D1)** |
| ST-19 | Unverified | Withdraw | Refused | $500 | **Accepted** | **$400** | **Fail (D1)** |
| ST-20 | Unverified | Transfer | Refused | $500 | **Accepted** | **$400** | **Fail (D1)** |
| ST-21 | Verified | Deposit | Accepted | $600 | Accepted | $600 | Pass |
| ST-22 | Verified | Withdraw | Accepted | $400 | Accepted | $400 | Pass |
| ST-23 | Verified | Transfer | Accepted | $400 | Accepted | $400 | Pass |
| ST-24 | Suspended | Deposit | Accepted | $600 | Accepted | $600 | Pass |
| ST-25 | Suspended | Withdraw | Refused | $500 | Refused | $500 | Pass |
| ST-26 | Suspended | Transfer | Refused | $500 | Refused | $500 | Pass |
| ST-27 | Closed | Deposit | Refused | $500 | Refused | $500 | Pass |
| ST-28 | Closed | Withdraw | Refused | $500 | Refused | $500 | Pass |
| ST-29 | Closed | Transfer | Refused | $500 | Refused | $500 | Pass |

### 6.4 Incoming transfers

A Verified account with $500 sends $100 to an account in each state.

| ID | Receiver state | Expected | Expected sender / receiver | Actual | Actual sender / receiver | Result |
|---|---|---|---|---|---|---|
| ST-30 | Unverified | Refused | $500 / $500 | **Accepted** | **$400 / $600** | **Fail (D1)** |
| ST-31 | Verified | Accepted | $400 / $600 | Accepted | $400 / $600 | Pass |
| ST-32 | Suspended | Accepted | $400 / $600 | Accepted | $400 / $600 | Pass |
| ST-33 | Closed | Refused | $500 / $500 | Refused | $500 / $500 | Pass |

### 6.5 Consecutive transitions

The state is checked after each event.

| ID | Expected path | Actual | Result |
|---|---|---|---|
| ST-34 | Unverified → *Verify* → Verified → *Violation* → Suspended | As expected | Pass |
| ST-35 | Unverified → *Verify* → Verified → *AdminAction* → Closed | As expected | Pass |
| ST-36 | Verified → *Violation* → Suspended → *Appeal* → Verified | As expected | Pass |
| ST-37 | Verified → *Violation* → Suspended → *AdminAction* → Closed | As expected | Pass |
| ST-38 | Suspended → *Appeal* → Verified → *Violation* → Suspended | As expected | Pass |
| ST-39 | Suspended → *Appeal* → Verified → *AdminAction* → Closed | As expected | Pass |

### 6.6 Scenarios

**ST-40 – Full account lifecycle.** The account starts Unverified with $0.

| Step | Action | Expected state | Expected outcome | Actual |
|---|---|---|---|---|
| 1 | Verify, then deposit $300 | Verified | Deposit accepted | As expected |
| 2 | Violation, then withdraw $50 | Suspended | Withdrawal refused | As expected |
| 3 | Appeal, then withdraw $50 | Verified | Withdrawal accepted | As expected |
| 4 | AdminAction, then deposit $10 | Closed | Deposit refused | As expected |
| 5 | Appeal | Closed | State unchanged; final balance $250 | As expected |

**Result:** Pass

**ST-41 – Finality of the Closed state.**

| Step | Action | Expected state | Actual state |
|---|---|---|---|
| 1 | Close a Verified account with AdminAction | Closed | Closed |
| 2 | Call `setStatus("Verified")` | Closed | **Verified** |

**Result:** **Fail (D2)**

---

## 7. Defects and observations

### D1 – Unverified accounts can perform transactions

| | |
|---|---|
| **Severity** | High |
| **Test cases** | ST-18, ST-19, ST-20, ST-30 |
| **Requirement** | TB1: "Unverified: Initial state upon registration. No deposits or withdrawals permitted." |
| **Actual behaviour** | Deposits, withdrawals, and outgoing and incoming transfers all succeed. |
| **Impact** | Money can move through an account before its KYC documents are verified. |
| **Cause** | `deposit()`, `withdraw()` and `transfer()` check only for restricted states such as Closed and Suspended; none checks for Unverified. |
| **Recommendation** | Refuse all three operations when the account is Unverified, and refuse a transfer when the receiver is Unverified. Check the receiver **before** debiting the sender: `transfer()` ignores the result of the receiver's `deposit()`, so the amount would otherwise be lost. |

### D2 – A Closed account can be reopened

| | |
|---|---|
| **Severity** | Medium |
| **Test case** | ST-41 |
| **Requirement** | TB1: "Closed: Terminal state. All operations and transitions permanently blocked." |
| **Actual behaviour** | `setStatus("Verified")` returns a Closed account to Verified. |
| **Impact** | Any code in the `banking` package can bypass the lifecycle rules. No production class currently calls `setStatus()`, which limits the severity. |
| **Cause** | `setStatus()` assigns the new status without applying the rules in `updateStatus()`. |
| **Recommendation** | Remove `setStatus()` or make it private, so that `updateStatus()` is the only way to change state. If it must stay, it should reject changes to a Closed account. |

### Observations

These points are not counted as defects because the specification does not define the expected behaviour.

| ID | Observation | Recommendation |
|---|---|---|
| O1 | There is no Register event, and the constructor accepts any status text. An account created as `"Active"` is outside the model: it cannot be verified, yet it can deposit and withdraw. | Always create accounts as Unverified, and use an enum for the status. |
| O2 | `updateStatus(null)` throws a `NullPointerException`, whereas other unknown events are ignored. | Handle `null` as an unknown event. |
| O3 | `updateStatus()` returns no value, so the caller cannot tell whether a transition was refused. | Return a boolean so that the admin page can report blocked transitions. |
| O4 | `"AdminAction"` represents both AdminReject and AdminClose, so the reason for a closure is not recorded. | Use separate events, as in TB1. |

### Inconsistencies in the specification

- The two state diagrams in the term project description differ from each other and from its own transition list. For example, one shows Violation leading from Verified to Closed, and the other shows Appeal leading from Closed to Suspended. TB1 was followed in both cases.
- The operations allowed while Suspended are ambiguous (see A1). If deposits should be blocked, the expected results of ST-24 and ST-32 would change and both would fail.

### Limitations

- Guard conditions (KYC documents, appeal fee, fraud detection) are not implemented in `Account` and could not be tested.
- Time-based behaviour, such as the timeout that rejects an Unverified account, is not implemented and could not be tested.

---

## 8. Conclusion

The transition logic in `updateStatus()` conforms to the specified lifecycle for every state/event combination and every pair of consecutive transitions. The restrictions on Suspended and Closed accounts are also enforced correctly.

The class does not yet fully meet the specification. **D1 should be fixed first**, because it allows transactions on accounts that have not been verified. D2 should follow, to guarantee that Closed is a terminal state. After both fixes, the suite should be run again, with all 43 executions expected to pass.

---

## Appendix – Running the tests

```
mvn clean test -Dtest=StateBasedTest
```

Current result: `Tests run: 43, Failures: 5, Errors: 0, Skipped: 0`. The failures are ST-18, ST-19, ST-20 and ST-30 (D1), and ST-41 (D2).
