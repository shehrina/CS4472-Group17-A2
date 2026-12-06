package bank.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

// Transfer: basis path testing of calculateTransferFee.
// 15 decisions -> V(G) = 16 -> 16 basis paths (BP1-BP16), one test each.
// Inputs: amount 50 (< $100) or 200 (>= $100); balances 500 (< $1,000) or 5000 (>= $1,000).
// Expected fee = amount x spec percentage (A2 spec, not the code).
class TransferFeeBasisPathTest {
	private static final double DELTA = 1e-9;
	private final FeesCalculator calc = new FeesCalculator();

	@Test // T1: BP1, decisions 79T,80T,81T,82T, assignment 83; spec 0.1% x 50 = 0.05
	void t1StudentSmallAmountLowFromLowTo() {
		assertEquals(0.05, calc.calculateTransferFee(50, 500, 500, true), DELTA);
	}

	@Test // T2: BP2, decisions 79T,80T,81T,82F, assignment 85; spec 0.05% x 50 = 0.025
	void t2StudentSmallAmountLowFromHighTo() {
		assertEquals(0.025, calc.calculateTransferFee(50, 500, 5000, true), DELTA);
	}

	@Test // T3: BP3, decisions 79T,80T,81F,88T, assignment 89; spec 0.5% x 50 = 0.25
	void t3StudentSmallAmountHighFromLowTo() {
		assertEquals(0.25, calc.calculateTransferFee(50, 5000, 500, true), DELTA);
	}

	@Test // T4: BP4, decisions 79T,80T,81F,88F, assignment 91; spec 0.25% x 50 = 0.125
	void t4StudentSmallAmountHighFromHighTo() {
		assertEquals(0.125, calc.calculateTransferFee(50, 5000, 5000, true), DELTA);
	}

	@Test // T5: BP5, decisions 79T,80F,95T,96T, assignment 97; spec 0.05% x 200 = 0.1
	void t5StudentLargeAmountLowFromLowTo() {
		assertEquals(0.1, calc.calculateTransferFee(200, 500, 500, true), DELTA);
	}

	@Test // T6: BP6, decisions 79T,80F,95T,96F, assignment 99; spec 0.025% x 200 = 0.05
	void t6StudentLargeAmountLowFromHighTo() {
		assertEquals(0.05, calc.calculateTransferFee(200, 500, 5000, true), DELTA);
	}

	@Test // T7: BP7, decisions 79T,80F,95F,102T, assignment 103; spec 0.25% x 200 = 0.5
	void t7StudentLargeAmountHighFromLowTo() {
		assertEquals(0.5, calc.calculateTransferFee(200, 5000, 500, true), DELTA);
	}

	@Test // T8: BP8, decisions 79T,80F,95F,102F, assignment 105; spec 0.125% x 200 = 0.25
	void t8StudentLargeAmountHighFromHighTo() {
		assertEquals(0.25, calc.calculateTransferFee(200, 5000, 5000, true), DELTA);
	}

	@Test // T9: BP9, decisions 79F,110T,111T,112T, assignment 113; spec 0.2% x 50 = 0.1
	void t9NonStudentSmallAmountLowFromLowTo() {
		assertEquals(0.1, calc.calculateTransferFee(50, 500, 500, false), DELTA);
	}

	@Test // T10: BP10, decisions 79F,110T,111T,112F, assignment 115; spec 0.1% x 50 = 0.05
	void t10NonStudentSmallAmountLowFromHighTo() {
		assertEquals(0.05, calc.calculateTransferFee(50, 500, 5000, false), DELTA);
	}

	@Test // T11: BP11, decisions 79F,110T,111F,118T, assignment 119; spec 1% x 50 = 0.5
	void t11NonStudentSmallAmountHighFromLowTo() {
		assertEquals(0.5, calc.calculateTransferFee(50, 5000, 500, false), DELTA);
	}

	@Test // T12: BP12, decisions 79F,110T,111F,118F, assignment 121; spec 0.5% x 50 = 0.25
	void t12NonStudentSmallAmountHighFromHighTo() {
		assertEquals(0.25, calc.calculateTransferFee(50, 5000, 5000, false), DELTA);
	}

	@Test // T13: BP13, decisions 79F,110F,125T,126T, assignment 127; spec 0.1% x 200 = 0.2
	void t13NonStudentLargeAmountLowFromLowTo() {
		assertEquals(0.2, calc.calculateTransferFee(200, 500, 500, false), DELTA);
	}

	@Test // T14: BP14, decisions 79F,110F,125T,126F, assignment 129; spec 0.05% x 200 = 0.1
	void t14NonStudentLargeAmountLowFromHighTo() {
		assertEquals(0.1, calc.calculateTransferFee(200, 500, 5000, false), DELTA);
	}

	@Test // T15: BP15, decisions 79F,110F,125F,132T, assignment 133; spec 0.5% x 200 = 1.0
	void t15NonStudentLargeAmountHighFromLowTo() {
		assertEquals(1.0, calc.calculateTransferFee(200, 5000, 500, false), DELTA);
	}

	@Test // T16: BP16, decisions 79F,110F,125F,132F, assignment 135; spec 0.25% x 200 = 0.5
	void t16NonStudentLargeAmountHighFromHighTo() {
		assertEquals(0.5, calc.calculateTransferFee(200, 5000, 5000, false), DELTA);
	}
}
