package bank.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DepositInterestTest {

    private static final double DELTA = 0.0001;
    private final FeesCalculator calculator = new FeesCalculator();

    // DU1: def n5 (interestPercentage = 0.01) -> use n17
    @Test
    void du1StudentLargeAmountHighBalance() {
        assertEquals(2.0, calculator.calculateDepositInterest(200, 2000, true), DELTA);
    }

    // DU2: def n6 (interestPercentage = 0.005) -> use n17
    @Test
    void du2StudentLargeAmountLowBalance() {
        assertEquals(1.0, calculator.calculateDepositInterest(200, 500, true), DELTA);
    }

    // DU3: def n8 (interestPercentage = 0.005) -> use n17
    @Test
    void du3StudentSmallAmountHighBalance() {
        assertEquals(0.25, calculator.calculateDepositInterest(50, 6000, true), DELTA);
    }

    // DU4: def n9 (interestPercentage = 0.002) -> use n17
    @Test
    void du4StudentSmallAmountLowBalance() {
        assertEquals(0.0, calculator.calculateDepositInterest(50, 500, true), DELTA);
    }

    // DU5: def n12 (interestPercentage = 0.01) -> use n17
    @Test
    void du5NonStudentLargeAmountHighBalance() {
        assertEquals(10.0, calculator.calculateDepositInterest(1000, 6000, false), DELTA);
    }

    // DU6: def n13 (interestPercentage = 0.005) -> use n17
    @Test
    void du6NonStudentLargeAmountLowBalance() {
        assertEquals(5.0, calculator.calculateDepositInterest(1000, 2000, false), DELTA);
    }

    // DU7: def n15 (interestPercentage = 0.005) -> use n17
    @Test
    void du7NonStudentSmallAmountHighBalance() {
        assertEquals(1.0, calculator.calculateDepositInterest(200, 20000, false), DELTA);
    }

    // DU8: def n16 (interestPercentage = 0.0) -> use n17
    @Test
    void du8NonStudentSmallAmountLowBalance() {
        assertEquals(0.0, calculator.calculateDepositInterest(200, 500, false), DELTA);
    }
}
