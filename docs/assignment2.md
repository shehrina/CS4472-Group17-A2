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
TODO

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

### Deposit
TODO

### Transfer
TODO

## Fault Localization
| Failing test(s) | Suspected fault (class, method, line) | Justification |
|---|---|---|
| — (withdrawal) | None | All withdrawal tests pass; no fault in `calculateWithdrawalFee`. |

## Coverage (JaCoCo)
Whole project (CI comment on PR #1): INSTRUCTION 4.88% (198/4058), BRANCH 8.79% (16/182), LINE 5.88% (62/1054). Low because the ATM/UI code is out of scope.

| Method | Line | Instruction | Branch |
|---|---|---|---|
| `calculateWithdrawalFee` | 100% (11/11) | 100% (36/36) | 90% (9/10)* |
| `calculateDepositInterest` | TODO | TODO | TODO |
| `calculateTransferFee` | TODO | TODO | TODO |

*The `dayOfWeek == SUNDAY` side of the weekend check is not needed for statement coverage of the slice.
