# Assignment 2: White-Box Testing and Fault Localization

## Section 1: Process and Assumptions

### Withdrawal (program slicing)
- Criterion: FinalUse(`fee`) = `return fee` (line 30). Rounding ignored.
- `fee` (28) uses `amount` and `feePercentage`; `feePercentage` is defined at 13, 15, 19, 21, 23 under predicates 10, 12, 18, 20. So the slice is the whole method.
- Statement coverage of the slice = one test per `feePercentage` definition (5 tests).
- Assumptions: weekend = `Calendar.SATURDAY`/`SUNDAY`; balance of exactly $10,000 avoided (spec undefined there).

| Slice | Lines |
|---|---|
| Predicates | 10, 12, 18, 20 |
| Definitions of `feePercentage` | 13, 15, 19, 21, 23 |
| `fee = amount * feePercentage`; `return fee` | 28, 30 |

### Deposit (DU-paths)
- Variable: `interestPercentage`; use statement: `double interest = amount * interestPercentage` (line 70, no rounding call in the code).
- Definitions: lines 42, 44, 48, 50, 56, 58, 62, 64 (8 total). The declaration on line 35 gives no value, so it is not a definition. The only use is line 70.
- Each definition is on its own branch and is never overwritten before line 70, so each one reaches the use along a def-clear path. That gives 8 DU-paths.
- Statement coverage per DU-path = one test that runs that definition, the use and the predicates leading to it. The 8 tests together cover every statement.
- Assumptions: expected fees come from the Assignment 2 spec, not the code. Fee = percentage x amount, tolerance 0.0001. Values sit clearly on one side of each cutoff.

| DU-path | Def line | Use line | Predicates (lines) | Needs |
|---|---|---|---|---|
| DU1 | 42 | 70 | 37, 39, 41 | student, amount > 100, balance > 1000 |
| DU2 | 44 | 70 | 37, 39, 41 | student, amount > 100, balance <= 1000 |
| DU3 | 48 | 70 | 37, 39, 47 | student, amount <= 100, balance > 5000 |
| DU4 | 50 | 70 | 37, 39, 47 | student, amount <= 100, balance <= 5000 |
| DU5 | 56 | 70 | 37, 54, 55 | not student, amount > 500, balance > 5000 |
| DU6 | 58 | 70 | 37, 54, 55 | not student, amount > 500, balance <= 5000 |
| DU7 | 62 | 70 | 37, 54, 61 | not student, amount <= 500, balance > 10000 |
| DU8 | 64 | 70 | 37, 54, 61 | not student, amount <= 500, balance <= 10000 |

### Transfer (basis paths)
TODO

## Section 2: Test Cases and Results

### Withdrawal (`WithdrawalFeeSliceTest`)
| ID | Student | Day | Balance | Amount | Slice stmts | Expected | Result |
|---|---|---|---|---|---|---|---|
| W1 | yes | Sat | 500 | 1000 | 10, 12, 13, 28, 30 | 0.00 | Pass |
| W2 | yes | Wed | 500 | 1000 | 10, 12, 15, 28, 30 | 1.00 | Pass |
| W3 | no | Wed | 500 | 1000 | 10, 18, 19, 28, 30 | 2.00 | Pass |
| W4 | no | Wed | 5000 | 1000 | 10, 18, 20, 21, 28, 30 | 1.00 | Pass |
| W5 | no | Wed | 20000 | 1000 | 10, 18, 20, 23, 28, 30 | 0.00 | Pass |

### Deposit (`DepositInterestTest`)
| ID | DU-path | Student | Amount | Balance | Def to use | Expected | Result |
|---|---|---|---|---|---|---|---|
| D1 | DU1 | yes | 200 | 2000 | 42 to 70 | 2.00 | Pass |
| D2 | DU2 | yes | 200 | 500 | 44 to 70 | 1.00 | Pass |
| D3 | DU3 | yes | 50 | 6000 | 48 to 70 | 0.25 | Pass |
| D4 | DU4 | yes | 50 | 500 | 50 to 70 | 0.00 | Fail (got 0.10) |
| D5 | DU5 | no | 1000 | 6000 | 56 to 70 | 10.00 | Pass |
| D6 | DU6 | no | 1000 | 2000 | 58 to 70 | 5.00 | Pass |
| D7 | DU7 | no | 200 | 20000 | 62 to 70 | 1.00 | Pass |
| D8 | DU8 | no | 200 | 500 | 64 to 70 | 0.00 | Pass |

### Transfer
TODO

## Fault Localization
| Failing test(s) | Suspected fault (class, method, line) | Justification |
|---|---|---|
| — (withdrawal) | None | All withdrawal tests pass; no fault in `calculateWithdrawalFee`. |
| D4 (`du4StudentSmallAmountLowBalance`) | `FeesCalculator.calculateDepositInterest`, line 50: `interestPercentage = 0.002` | For a student depositing ≤ $100 with balance ≤ $5,000 the spec says no fee, but line 50 sets 0.2%, so the test got 0.10 instead of 0.00. |

## Coverage (JaCoCo)
Whole project (CI comment on PR #1): INSTRUCTION 4.88% (198/4058), BRANCH 8.79% (16/182), LINE 5.88% (62/1054). Low because the ATM/UI code is out of scope.

| Method | Line | Instruction | Branch |
|---|---|---|---|
| `calculateWithdrawalFee` | 100% (11/11) | 100% (36/36) | 90% (9/10)* |
| `calculateDepositInterest` | 100% (17/17) | 100% (55/55) | 100% (14/14) |
| `calculateTransferFee` | TODO | TODO | TODO |

*The `dayOfWeek == SUNDAY` side of the weekend check is not needed for statement coverage of the slice.
