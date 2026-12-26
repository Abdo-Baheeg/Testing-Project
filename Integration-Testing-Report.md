# Integration Testing Report

**Banking System – GUI → Controller → Account**

| | |
|---|---|
| **Course** | Software Testing, Validation and Verification (CSE341 / CSE338 / CSE225), Fall 2026 |
| **Section** | Integration Testing (Member 3) |
| **Components under test** | `UI/` web pages, `ClientController`, `AccountService`, `Account` |
| **Test suite** | `src/test/java/banking/IntegrationTest.java` (JUnit 5), plus browser checks of the web pages |
| **Execution date** | 25 December 2026 |

---

## 1. Executive summary

| Measure | Java flow (JUnit) | GUI checks (browser) |
|---|---|---|
| Test cases | 40 (IT-01 to IT-40) | 16 (GC-01 to GC-16) |
| Executions | 44 | 16 |
| Passed | 35 | 14 |
| Failed | 9 | 2 |

**Defects found:** 6 (3 High, 2 Medium, 1 Low)

The Java classes work together correctly: each request reaches the right `Account` method with the right data, and the result is returned as a message. The main problems are:

- **DI-1 (High):** the web pages are not connected to the Java controller. They apply their own copy of the banking rules in JavaScript.
- **DI-2 (High):** the Java controller does not enforce the $1,000 daily transfer limit.
- **DI-3 (High):** Unverified accounts can perform transactions.

Because of DI-1, the web pages and the Java code give different results for the same action in four situations (section 6).

---

## 2. Scope and test basis

**In scope:** the interfaces between the components, the data passed between them, the messages returned to the user, and the effect of state changes on later actions.

**Out of scope:** page layout, login and field validation (UI testing), the full state transition matrix (state-based testing), and the internal logic of the credit score check (TDD).

| Ref. | Document | Used for |
|---|---|---|
| TB1 | Term project description – *Integration Testing* | Required flow, use of mocks, response messages |
| TB2 | Testing document, section 2 – *GUI Specifications* | Button states, admin actions, real-time refresh |
| TB3 | Testing document, section 3 – *Account Lifecycle* | Operations permitted in each state |
| TB4 | Testing document, sections 4 and 7 – *Business Rules*, *Credit Score Check* | Transfer limit, error message, credit score rule |

Expected results are derived from these documents, not from the code, so a failed test indicates a defect. Where they give no message text (deposit and withdrawal failures), the text defined in `ClientController` is used.

---

## 3. Integration architecture

**Required flow (TB1):**

```mermaid
flowchart LR
    GUI["GUI (web page)"] --> C[ClientController]
    C -->|deposit, withdraw| S[AccountService]
    S --> A[Account]
    C -->|transfer| A
```

**Current state of each interface:**

| Interface | Operation | Status |
|---|---|---|
| GUI → `ClientController` | All | **Not implemented** (DI-1) |
| `ClientController` → `AccountService` | `processDeposit`, `processWithdrawal`, `findAccount` | Working |
| `AccountService` → `Account` | `deposit`, `withdraw` | Working |
| `ClientController` → `Account` | `transfer` | Working |
| `ClientController` → `CreditScoreService` | `evaluate` | **Not implemented** (DI-5) |

---

## 4. Test design

| Part | Approach | Test cases |
|---|---|---|
| A – Controller with mocks | The service (for transfers, the source account) is replaced by a hand-written mock, to check what the controller sends and how it reports the answer | IT-01 to IT-06 |
| B – Full Java flow | The real controller, service and account work together. The test takes the place of the GUI by calling the method each button should call | IT-07 to IT-40 |
| C – GUI checks | The real pages are operated in Google Chrome 158, starting from the login page, and compared with the Java results | GC-01 to GC-16 |

**Test accounts.** The data is reset before each test.

| State | Part B (Java) | Part C (GUI demo data) |
|---|---|---|
| Verified | ACC-1001: $2,000; ACC-2002: $100 | ACC-1001: $1,000 |
| Suspended | ACC-3003: $500 | ACC-1003: $2,000 |
| Closed | ACC-4004: $300 | ACC-1004: $300 |
| Unverified | ACC-5005: $400 | ACC-1002: $500 |

**Assumptions**

| ID | Assumption | Reason |
|---|---|---|
| A1 | A Suspended account may receive deposits and transfers. | The documents lock only withdrawals and outgoing transfers. |
| A2 | An Unverified account may neither send nor receive transfers. | TB3 permits no deposits or withdrawals, and a transfer consists of both. |

**Messages**

| Short form | Full text |
|---|---|
| Deposit failed | `Deposit failed: Invalid amount or account closed` |
| Withdrawal failed | `Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount` |
| Transfer failed | `Transfer failed: Check status, balance, or transfer limit ($1,000.00)` |

For refused transfers, the tests check only that the message starts with "Transfer failed". The exact text is checked once, in IT-22.

---

## 5. Java flow: test cases and results

### 5.1 Part A – Controller with mocks

Each test checks that exactly one call is made, with the correct account and amount.

| ID | Request | Mock answer | Expected message | Actual | Result |
|---|---|---|---|---|---|
| IT-01 | Deposit $250 | true | Deposit successful | As expected | Pass |
| IT-02 | Deposit $250 | false | Deposit failed | As expected | Pass |
| IT-03 | Withdraw $100 | true | Withdrawal successful | As expected | Pass |
| IT-04 | Withdraw $100 | false | Withdrawal failed | As expected | Pass |
| IT-05 | Transfer $300 (limit $1,000 also checked) | true | Transfer successful | As expected | Pass |
| IT-06 | Transfer $300 (limit $1,000 also checked) | false | Transfer failed | As expected | Pass |

### 5.2 Part B – Deposit

| ID | Request | Expected message | Expected balance | Actual | Result |
|---|---|---|---|---|---|
| IT-07 | $250 to ACC-1001 (Verified) | Deposit successful | $2,250 | As expected | Pass |
| IT-08 | $0 and −$50 to ACC-1001 | Deposit failed | $2,000 | As expected (2 of 2) | Pass |
| IT-09 | $50 to ACC-3003 (Suspended) | Deposit successful | $550 | As expected | Pass |
| IT-10 | $50 to ACC-4004 (Closed) | Deposit failed | $300 | As expected | Pass |
| IT-11 | $50 to ACC-5005 (Unverified) | Deposit failed | $400 | **Deposit successful, $450** | **Fail (DI-3)** |
| IT-12 | $50 to ACC-9999 (does not exist) | Deposit failed | – | As expected | Pass |

### 5.3 Part B – Withdrawal

| ID | Request | Expected message | Expected balance | Actual | Result |
|---|---|---|---|---|---|
| IT-13 | $500 from ACC-1001 (Verified) | Withdrawal successful | $1,500 | As expected | Pass |
| IT-14 | $0 and −$50 from ACC-1001 | Withdrawal failed | $2,000 | As expected (2 of 2) | Pass |
| IT-15 | $150 from ACC-2002 (balance $100) | Withdrawal failed | $100 | As expected | Pass |
| IT-16 | $50 from ACC-3003 (Suspended) | Withdrawal failed | $500 | As expected | Pass |
| IT-17 | $50 from ACC-4004 (Closed) | Withdrawal failed | $300 | As expected | Pass |
| IT-18 | $50 from ACC-5005 (Unverified) | Withdrawal failed | $400 | **Withdrawal successful, $350** | **Fail (DI-3)** |
| IT-19 | $50 from ACC-9999 (does not exist) | Withdrawal failed | – | As expected | Pass |

### 5.4 Part B – Transfer

| ID | Request | Expected message | Expected sender / receiver | Actual | Result |
|---|---|---|---|---|---|
| IT-20 | $300, ACC-1001 → ACC-2002 | Transfer successful | $1,700 / $400 | As expected | Pass |
| IT-21 | $1,000.00, ACC-1001 → ACC-2002 | Transfer successful | $1,000 / $1,100 | As expected | Pass |
| IT-22 | $1,000.01, ACC-1001 → ACC-2002 | Transfer failed (exact text) | $2,000 / $100 | Balances correct; message ends **`($1000.0)`** | **Fail (DI-6)** |
| IT-23 | $0 and −$50, ACC-1001 → ACC-2002 | Transfer failed | $2,000 / $100 | As expected (2 of 2) | Pass |
| IT-24 | $150, ACC-2002 → ACC-1001 (balance $100) | Transfer failed | $100 / $2,000 | As expected | Pass |
| IT-25 | $50 from ACC-3003 (Suspended) → ACC-1001 | Transfer failed | $500 / $2,000 | As expected | Pass |
| IT-26 | $50 from ACC-4004 (Closed) → ACC-1001 | Transfer failed | $300 / $2,000 | As expected | Pass |
| IT-27 | $50 from ACC-5005 (Unverified) → ACC-1001 | Transfer failed | $400 / $2,000 | **Transfer successful, $350 / $2,050** | **Fail (DI-3)** |
| IT-28 | $50, ACC-1001 → ACC-3003 (Suspended) | Transfer successful | $1,950 / $550 | As expected | Pass |
| IT-29 | $50, ACC-1001 → ACC-4004 (Closed) | Transfer failed | $2,000 / $300 | As expected | Pass |
| IT-30 | $50, ACC-1001 → ACC-5005 (Unverified) | Transfer failed | $2,000 / $400 | **Transfer successful, $1,950 / $450** | **Fail (DI-3)** |
| IT-31 | $50 to, and from, ACC-9999 (does not exist) | Transfer failed: Account not found | ACC-1001 stays $2,000 | As expected (2 of 2) | Pass |
| IT-32 | $600, then $400, on the same day | Both successful | $1,000 / $1,100 | As expected | Pass |
| IT-33 | $600, then $600, on the same day | Second: Transfer failed | $1,400 / $700 | **Both successful, $800 / $1,300** | **Fail (DI-2)** |

### 5.5 Part B – Amount that is not a number (NaN)

| ID | Request | Expected | Actual | Result |
|---|---|---|---|---|
| IT-34 | Deposit NaN to ACC-1001 | Deposit failed; $2,000 | **Deposit successful; balance NaN** | **Fail (DI-4)** |
| IT-35 | Withdraw NaN from ACC-1001 | Withdrawal failed; $2,000 | **Withdrawal successful; balance NaN** | **Fail (DI-4)** |
| IT-36 | Transfer NaN, ACC-1001 → ACC-2002 | Transfer failed; $2,000 / $100 | **Transfer successful; both balances NaN** | **Fail (DI-4)** |

### 5.6 Part B – State changes during use

The Java code has no admin controller, so these tests call `Account.updateStatus()` directly.

| ID | Steps | Expected | Actual | Result |
|---|---|---|---|---|
| IT-37 | Verify ACC-5005, then deposit, withdraw and transfer | All accepted | As expected | Pass |
| IT-38 | Suspend ACC-1001, try all actions, approve the appeal, then withdraw and transfer | While Suspended, only the deposit is accepted; after the appeal, withdrawal and transfer work | As expected | Pass |
| IT-39 | Close ACC-1001, then try all actions | All refused; balance unchanged | As expected | Pass |
| IT-40 | Reject ACC-5005 (Unverified → Closed), then try all actions | All refused; balance unchanged | As expected | Pass |

---

## 6. GUI checks and comparison with the Java flow

"Java flow" shows how the Java code handles the same situation. **Differs** means the page and the Java code disagree.

| ID | Action on the page | Expected | Actual | Result | Java flow |
|---|---|---|---|---|---|
| GC-01 | Client clicks Deposit | The page calls the controller | **No request is sent; the balance is changed in browser storage** | **Fail (DI-1)** | – |
| GC-02 | Deposit $250 to ACC-1001 | Deposit successful; $1,250.00 | As expected | Pass | Same (IT-07) |
| GC-03 | Withdraw $100 from ACC-1001 | Withdrawal successful; $900.00 | As expected | Pass | Same (IT-13) |
| GC-04 | Withdraw $1,500 (balance $1,000) | Withdrawal failed; balance unchanged | As expected | Pass | Same (IT-15) |
| GC-05 | Transfer $300 to ACC-1003 (Suspended) | Transfer successful; $700.00 | As expected | Pass | Same (IT-28) |
| GC-06 | Transfer $50 to ACC-1004 (Closed) | Transfer failed; balances unchanged | As expected | Pass | Same (IT-29) |
| GC-07 | Transfer $50 to ACC-9999 | Transfer failed: Account not found | As expected | Pass | Same (IT-31) |
| GC-08 | Transfer $1,000.01 | Transfer failed, with the exact text | As expected | Pass | **Differs** (IT-22) |
| GC-09 | Transfer $600 twice (balance first raised to $2,000) | Second transfer refused; $1,400.00 | As expected | Pass | **Differs** (IT-33) |
| GC-10 | Enter `NaN` and click Deposit | "Amount must be a number."; balance unchanged | As expected | Pass | **Differs** (IT-34) |
| GC-11 | Log in as ACC-1002 (Unverified) | All transaction buttons disabled | As expected | Pass | **Differs** (IT-11, IT-18, IT-27) |
| GC-12 | Transfer $50 to ACC-1002 (Unverified) | Transfer failed; balances unchanged | **Transfer successful; $950.00 / $550.00** | **Fail (DI-3)** | Same defect (IT-30) |
| GC-13 | Admin suspends ACC-1001 while its dashboard is open; a withdrawal is then forced by script | Status updates at once; Withdraw and Transfer disabled; forced withdrawal fails | As expected | Pass | Same (IT-38) |
| GC-14 | Admin approves the appeal | Status Verified; all buttons enabled | As expected | Pass | Same (IT-38) |
| GC-15 | Admin closes ACC-1001 | Status Closed; all buttons disabled | As expected | Pass | Same (IT-39) |
| GC-16 | Admin clicks Appeal on the Closed account | Blocked, with a message | As expected | Pass | State stays Closed, but no message (section 8) |

---

## 7. Defects

| ID | Defect | Severity | Test cases |
|---|---|---|---|
| DI-1 | The web pages are not connected to the Java controller | High | GC-01 |
| DI-2 | The daily transfer limit is not enforced by the controller | High | IT-33 |
| DI-3 | Unverified accounts can perform transactions | High | IT-11, IT-18, IT-27, IT-30, GC-12 |
| DI-4 | An amount of NaN is accepted and corrupts the balance | Medium | IT-34, IT-35, IT-36 |
| DI-5 | The credit score check is not part of the transaction flow | Medium | Code inspection |
| DI-6 | The transfer failure message does not match the specification | Low | IT-22 |

### DI-1 – The web pages are not connected to the Java controller

- **Requirement:** TB1: "Deposit clicked → controller validates → calls Account.deposit()".
- **Actual behaviour:** the pages load only `style.css` and `bank.js`, and make no request to a server. Accounts are kept in the browser's `localStorage`, and the rules are implemented in `bank.js` and `dashboard.html`.
- **Impact:** the required end-to-end flow does not exist. The rules are maintained in two places and already disagree (GC-08 to GC-11).
- **Recommendation:** expose `ClientController` through a small HTTP interface, have the pages call it, and remove the duplicated rules from the JavaScript.

### DI-2 – The daily transfer limit is not enforced by the controller

- **Requirement:** TB4: "a strict maximum transfer limit of $1,000.00 per transaction and per day (enforced by ClientController)".
- **Actual behaviour:** two transfers of $600 on the same day both succeed, a total of $1,200.
- **Cause:** `ClientController` applies $1,000 to each transfer separately and does not record the total for the day.
- **Recommendation:** store each account's daily total with its date, and refuse a transfer that would exceed the limit.

### DI-3 – Unverified accounts can perform transactions

- **Requirement:** TB3: "Unverified: Initial state upon registration. No deposits or withdrawals permitted."
- **Actual behaviour:** the Java code accepts deposits, withdrawals and transfers. The web page disables the buttons for an Unverified client, but still allows a transfer *to* an Unverified account.
- **Cause:** `Account` never checks for the Unverified state, and the transfer code in `dashboard.html` does not check it for the receiver. The Java part is the same defect as D1 in the State-Based Testing Report.
- **Recommendation:** refuse these operations in `Account`, and check the receiver **before** debiting the sender. `Account.transfer()` ignores the result of the receiver's `deposit()`, so the amount would otherwise be lost.

### DI-4 – An amount of NaN is accepted and corrupts the balance

- **Requirement:** TB2: non-numeric input must be rejected.
- **Actual behaviour:** the operation reports success and the balance becomes NaN. A NaN transfer corrupts both accounts.
- **Cause:** every comparison with NaN is false, so the checks `amount <= 0` and `amount > balance` do not stop it. The controller does not validate the amount itself.
- **Impact:** the web page blocks this input today, but the Java code would be exposed once the two are connected.
- **Recommendation:** reject amounts for which `Double.isFinite(amount)` is false.

### DI-5 – The credit score check is not part of the transaction flow

- **Requirement:** TB4: high-value withdrawals and transfers (above $500) must pass a credit score check before approval.
- **Actual behaviour:** no other class calls `CreditScoreService`, and the web pages do not apply the rule, so it never affects a transaction.
- **Cause:** the class was developed separately. It also has no `package banking;` line, so classes in `banking` cannot use it.
- **Recommendation:** add the package line to the class and its test, store a credit score for each client, and call `evaluate()` from the controller.

### DI-6 – The transfer failure message does not match the specification

- **Expected:** `Transfer failed: Check status, balance, or transfer limit ($1,000.00)`
- **Actual:** `Transfer failed: Check status, balance, or transfer limit ($1000.0)`
- **Cause:** the limit is added to the message without currency formatting.
- **Recommendation:** format it with `String.format(Locale.US, "%,.2f", limit)`.

---

## 8. Observations and limitations

**Observations**

- The Java code has no admin controller, and `updateStatus()` returns no result. A connected admin page could not tell the user that a transition was blocked.
- Transfers bypass `AccountService`: the controller calls `Account.transfer()` directly, unlike deposits and withdrawals.
- A deposit to or withdrawal from an unknown account returns the general failure message. "Account not found", as used for transfers, would be clearer.

**Limitations**

- Because of DI-1, the GUI and the Java flow were tested separately and compared. A true end-to-end test is not yet possible.
- Accounts are held in memory (Java) or browser storage (GUI). There is no database, so database updates could not be tested.
- The reset of the daily limit on the next day was not tested: the Java code has no daily total, and the GUI check was run on a single date.

---

## 9. Conclusion

The controller, service and account classes are correctly connected, and changes of account state take effect immediately in later requests. The web pages also behave correctly on their own, apart from transfers to Unverified accounts.

The system is **not yet integrated end to end**, because the pages do not use the Java code. The recommended order of work is:

1. Fix DI-2, DI-3 and DI-4, so that the Java code enforces the rules by itself.
2. Fix DI-6 and connect the credit score check (DI-5).
3. Connect the web pages to the controller (DI-1), then repeat the GUI checks as end-to-end tests.

After step 2, all 44 JUnit executions are expected to pass.

---

## Appendix – Running the tests

**Java flow**

```
mvn clean test -Dtest=IntegrationTest
```

Current result: `Tests run: 44, Failures: 9, Errors: 0, Skipped: 0`. The failures are IT-11, IT-18, IT-27 and IT-30 (DI-3), IT-22 (DI-6), IT-33 (DI-2), and IT-34 to IT-36 (DI-4).

**GUI checks**

1. Open `UI/login.html` in Google Chrome and log in as a client (for example ACC-1001, PIN 1234).
2. For GC-01, open the developer tools (F12), select the **Network** tab, and click Deposit.
3. For GC-13 to GC-16, open a second tab and log in as the administrator (ACC-0001, PIN 0000). For the forced withdrawal in GC-13, enter an amount and run `act("Withdraw")` in the client tab's console.
4. Use **Reset demo data** on the admin page before each check.
