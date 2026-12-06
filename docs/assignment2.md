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
- Method: `calculateTransferFee(amount, fromAccountBalance, toAccountBalance, student)`, lines 75 to 145.
- CFG nodes: the 15 decisions (lines 79, 80, 81, 82, 88, 95, 96, 102, 110, 111, 112, 118, 125, 126, 132), the 16 `feePercentage` assignments (lines 83, 85, 89, 91, 97, 99, 103, 105, 113, 115, 119, 121, 127, 129, 133, 135) and one exit node for `fee = amount * feePercentage; return fee` (lines 142, 144). The declaration on line 77 is folded into the first decision node, and each assignment goes straight to the exit node (the empty `else`/`}` join points add no decisions).
- Cyclomatic complexity: N = 32 nodes, E = 15 x 2 + 16 = 46 edges, so V(G) = E - N + 2 = 46 - 32 + 2 = 16. Check: V(G) = P + 1 = 15 + 1 = 16. JaCoCo reports the same complexity (16) for this method.
- So a basis set has 16 linearly independent paths. We built it with McCabe's baseline method: start from the all-true path (BP1), then flip one decision at a time. Each new path adds at least one edge no earlier path used, so the 16 paths are independent. Because the method is a full binary tree of nested ifs, the basis set ends up reaching every one of the 16 assignments exactly once.
- One test per basis path (16 tests). Inputs are chosen only to force the path's decision outcomes; the expected fee comes from the Transfer section of the A2 spec (fee = spec % x amount), not from the code.
- Assumptions:
  - Thresholds read as written in the spec: "less than $100" is `amount < 100`, "less than $1,000" is `balance < 1000`, so $100 and $1,000 belong to the "or more" side (the code uses the same comparisons, so the paths are reachable as specified).
  - Percent to rate: 0.1% = 0.001, as the withdrawal tests already confirm (withdrawal line 15 uses 0.001 for the spec's 0.1% and passes).
  - Input values sit well clear of each cutoff: amount 50 or 200; balances 500 or 5000.
  - Tolerance 1e-9, same as the withdrawal bucket. No rounding (the method does not round).

```mermaid
flowchart TD
    D79{79: student?}
    D79 -- T --> D80{80: amount < 100?}
    D79 -- F --> D110{110: amount < 100?}
    D80 -- T --> D81{81: from < 1000?}
    D80 -- F --> D95{95: from < 1000?}
    D81 -- T --> D82{82: to < 1000?}
    D81 -- F --> D88{88: to < 1000?}
    D95 -- T --> D96{96: to < 1000?}
    D95 -- F --> D102{102: to < 1000?}
    D110 -- T --> D111{111: from < 1000?}
    D110 -- F --> D125{125: from < 1000?}
    D111 -- T --> D112{112: to < 1000?}
    D111 -- F --> D118{118: to < 1000?}
    D125 -- T --> D126{126: to < 1000?}
    D125 -- F --> D132{132: to < 1000?}
    D82 -- T --> N83[83: 0.01] --> X
    D82 -- F --> N85[85: 0.005] --> X
    D88 -- T --> N89[89: 0.05] --> X
    D88 -- F --> N91[91: 0.025] --> X
    D96 -- T --> N97[97: 0.005] --> X
    D96 -- F --> N99[99: 0.0025] --> X
    D102 -- T --> N103[103: 0.025] --> X
    D102 -- F --> N105[105: 0.0125] --> X
    D112 -- T --> N113[113: 0.02] --> X
    D112 -- F --> N115[115: 0.01] --> X
    D118 -- T --> N119[119: 0.1] --> X
    D118 -- F --> N121[121: 0.05] --> X
    D126 -- T --> N127[127: 0.01] --> X
    D126 -- F --> N129[129: 0.005] --> X
    D132 -- T --> N133[133: 0.05] --> X
    D132 -- F --> N135[135: 0.055] --> X
    X[142, 144: fee = amount * feePercentage; return fee]
```

| Path | Derived from | Decisions (line: outcome) | Assignment line | Spec rate |
|---|---|---|---|---|
| BP1 | baseline | 79: T, 80: T, 81: T, 82: T | 83 | 0.1% |
| BP2 | BP1, flip 82 | 79: T, 80: T, 81: T, 82: F | 85 | 0.05% |
| BP3 | BP1, flip 81 | 79: T, 80: T, 81: F, 88: T | 89 | 0.5% |
| BP4 | BP3, flip 88 | 79: T, 80: T, 81: F, 88: F | 91 | 0.25% |
| BP5 | BP1, flip 80 | 79: T, 80: F, 95: T, 96: T | 97 | 0.05% |
| BP6 | BP5, flip 96 | 79: T, 80: F, 95: T, 96: F | 99 | 0.025% |
| BP7 | BP5, flip 95 | 79: T, 80: F, 95: F, 102: T | 103 | 0.25% |
| BP8 | BP7, flip 102 | 79: T, 80: F, 95: F, 102: F | 105 | 0.125% |
| BP9 | BP1, flip 79 | 79: F, 110: T, 111: T, 112: T | 113 | 0.2% |
| BP10 | BP9, flip 112 | 79: F, 110: T, 111: T, 112: F | 115 | 0.1% |
| BP11 | BP9, flip 111 | 79: F, 110: T, 111: F, 118: T | 119 | 1% |
| BP12 | BP11, flip 118 | 79: F, 110: T, 111: F, 118: F | 121 | 0.5% |
| BP13 | BP9, flip 110 | 79: F, 110: F, 125: T, 126: T | 127 | 0.1% |
| BP14 | BP13, flip 126 | 79: F, 110: F, 125: T, 126: F | 129 | 0.05% |
| BP15 | BP13, flip 125 | 79: F, 110: F, 125: F, 132: T | 133 | 0.5% |
| BP16 | BP15, flip 132 | 79: F, 110: F, 125: F, 132: F | 135 | 0.25% |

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

### Transfer (`TransferFeeBasisPathTest`)
| ID | Basis path | Test method | Student | Amount | From bal. | To bal. | Spec rate | Expected | Result |
|---|---|---|---|---|---|---|---|---|---|
| T1 | BP1 | `t1StudentSmallAmountLowFromLowTo` | yes | 50 | 500 | 500 | 0.1% | 0.05 | Fail (got 0.50) |
| T2 | BP2 | `t2StudentSmallAmountLowFromHighTo` | yes | 50 | 500 | 5000 | 0.05% | 0.025 | Fail (got 0.25) |
| T3 | BP3 | `t3StudentSmallAmountHighFromLowTo` | yes | 50 | 5000 | 500 | 0.5% | 0.25 | Fail (got 2.50) |
| T4 | BP4 | `t4StudentSmallAmountHighFromHighTo` | yes | 50 | 5000 | 5000 | 0.25% | 0.125 | Fail (got 1.25) |
| T5 | BP5 | `t5StudentLargeAmountLowFromLowTo` | yes | 200 | 500 | 500 | 0.05% | 0.10 | Fail (got 1.00) |
| T6 | BP6 | `t6StudentLargeAmountLowFromHighTo` | yes | 200 | 500 | 5000 | 0.025% | 0.05 | Fail (got 0.50) |
| T7 | BP7 | `t7StudentLargeAmountHighFromLowTo` | yes | 200 | 5000 | 500 | 0.25% | 0.50 | Fail (got 5.00) |
| T8 | BP8 | `t8StudentLargeAmountHighFromHighTo` | yes | 200 | 5000 | 5000 | 0.125% | 0.25 | Fail (got 2.50) |
| T9 | BP9 | `t9NonStudentSmallAmountLowFromLowTo` | no | 50 | 500 | 500 | 0.2% | 0.10 | Fail (got 1.00) |
| T10 | BP10 | `t10NonStudentSmallAmountLowFromHighTo` | no | 50 | 500 | 5000 | 0.1% | 0.05 | Fail (got 0.50) |
| T11 | BP11 | `t11NonStudentSmallAmountHighFromLowTo` | no | 50 | 5000 | 500 | 1% | 0.50 | Fail (got 5.00) |
| T12 | BP12 | `t12NonStudentSmallAmountHighFromHighTo` | no | 50 | 5000 | 5000 | 0.5% | 0.25 | Fail (got 2.50) |
| T13 | BP13 | `t13NonStudentLargeAmountLowFromLowTo` | no | 200 | 500 | 500 | 0.1% | 0.20 | Fail (got 2.00) |
| T14 | BP14 | `t14NonStudentLargeAmountLowFromHighTo` | no | 200 | 500 | 5000 | 0.05% | 0.10 | Fail (got 1.00) |
| T15 | BP15 | `t15NonStudentLargeAmountHighFromLowTo` | no | 200 | 5000 | 500 | 0.5% | 1.00 | Fail (got 10.00) |
| T16 | BP16 | `t16NonStudentLargeAmountHighFromHighTo` | no | 200 | 5000 | 5000 | 0.25% | 0.50 | Fail (got 11.00) |

## Fault Localization
| Failing test(s) | Suspected fault (class, method, line) | Justification |
|---|---|---|
| — (withdrawal) | None | All withdrawal tests pass; no fault in `calculateWithdrawalFee`. |
| D4 (`du4StudentSmallAmountLowBalance`) | `FeesCalculator.calculateDepositInterest`, line 50: `interestPercentage = 0.002` | For a student depositing ≤ $100 with balance ≤ $5,000 the spec says no fee, but line 50 sets 0.2%, so the test got 0.10 instead of 0.00. |
| T1 to T15 (`t1StudentSmallAmountLowFromLowTo` ... `t15NonStudentLargeAmountHighFromLowTo`) | `FeesCalculator.calculateTransferFee`, `feePercentage` assignments on lines 83, 85, 89, 91, 97, 99, 103, 105, 113, 115, 119, 121, 127, 129, 133 | Each of these paths returned exactly 10x the spec fee (e.g. T1 got 0.50 instead of 0.05), because every rate literal is ten times the spec rate (line 83 sets 0.01 where the spec's 0.1% is 0.001). |
| T16 (`t16NonStudentLargeAmountHighFromHighTo`) | `FeesCalculator.calculateTransferFee`, line 135: `feePercentage = 0.055` | For a non-student transferring >= $100 with both balances >= $1,000 the spec says 0.25% (0.0025), but line 135 sets 0.055 (22x), so the test got 11.00 instead of 0.50; this is a separate fault from the 10x pattern, because dividing 0.055 by 10 still gives 0.0055, not 0.0025. |

## Coverage (JaCoCo)
Whole project (CI comment on PR #1): INSTRUCTION 4.88% (198/4058), BRANCH 8.79% (16/182), LINE 5.88% (62/1054). Low because the ATM/UI code is out of scope.
With all three buckets (local `mvn -B test` + `jacoco:report`): INSTRUCTION 9.04% (364/4028), BRANCH 32.97% (60/182), LINE 10.63% (112/1054).

| Method | Line | Instruction | Branch |
|---|---|---|---|
| `calculateWithdrawalFee` | 100% (11/11) | 100% (36/36) | 90% (9/10)* |
| `calculateDepositInterest` | 100% (17/17) | 100% (55/55) | 100% (14/14) |
| `calculateTransferFee` | 100% (33/33) | 100% (111/111) | 100% (30/30) |

*The `dayOfWeek == SUNDAY` side of the weekend check is not needed for statement coverage of the slice.
