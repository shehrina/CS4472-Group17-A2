package bank.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Calendar;

import org.junit.jupiter.api.Test;

// Withdrawal: slice on FinalUse(fee) at "return fee" (line 30).
// Each test covers one feePercentage assignment; expected values from the A2 spec.
class WithdrawalFeeSliceTest {
	private final FeesCalculator calc = new FeesCalculator();

	@Test // W1: slice stmts 10,12,13,28,30
	void w1StudentWeekend() {
		assertEquals(0.0, calc.calculateWithdrawalFee(1000, 500, true, Calendar.SATURDAY), 1e-9);
	}

	@Test // W2: slice stmts 10,12,15,28,30
	void w2StudentWeekday() {
		assertEquals(1.0, calc.calculateWithdrawalFee(1000, 500, true, Calendar.WEDNESDAY), 1e-9);
	}

	@Test // W3: slice stmts 10,18,19,28,30
	void w3NonStudentUnder1000() {
		assertEquals(2.0, calc.calculateWithdrawalFee(1000, 500, false, Calendar.WEDNESDAY), 1e-9);
	}

	@Test // W4: slice stmts 10,18,20,21,28,30
	void w4NonStudent1000To10000() {
		assertEquals(1.0, calc.calculateWithdrawalFee(1000, 5000, false, Calendar.WEDNESDAY), 1e-9);
	}

	@Test // W5: slice stmts 10,18,20,23,28,30
	void w5NonStudentOver10000() {
		assertEquals(0.0, calc.calculateWithdrawalFee(1000, 20000, false, Calendar.WEDNESDAY), 1e-9);
	}
}
