package ru.edu.pr11;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BonusCalculatorTest {
    private static final double DELTA = 0.0001;
    private final BonusCalculator calculator = new BonusCalculator();

    @Test
    void belowKpiThresholdUsesLowRate() {
        EmployeePerformance performance = new EmployeePerformance(100_000, 39.99, 4, 2);

        double bonus = calculator.calculate(performance);

        assertEquals(5_000.0, bonus, DELTA);
    }

    @Test
    void exactKpiThresholdUsesHighRate() {
        EmployeePerformance performance = new EmployeePerformance(100_000, 40.00, 4, 2);

        double bonus = calculator.calculate(performance);

        assertEquals(15_000.0, bonus, DELTA);
    }

    @Test
    void justAboveKpiThresholdUsesHighRate() {
        EmployeePerformance performance = new EmployeePerformance(100_000, 40.01, 4, 2);

        assertEquals(15_000.0, calculator.calculate(performance), DELTA);
    }

    @Test
    void excellentRatingAddsFivePercentagePoints() {
        EmployeePerformance performance = new EmployeePerformance(100_000, 100, 5, 2);

        assertEquals(20_000.0, calculator.calculate(performance), DELTA);
    }

    @Test
    void fiveYearsDoNotAddSeniorityBonus() {
        EmployeePerformance performance = new EmployeePerformance(100_000, 100, 4, 5);

        assertEquals(15_000.0, calculator.calculate(performance), DELTA);
    }

    @Test
    void sixYearsAddTwoPercentagePoints() {
        EmployeePerformance performance = new EmployeePerformance(100_000, 100, 4, 6);

        assertEquals(17_000.0, calculator.calculate(performance), DELTA);
    }

    @Test
    void zeroSalaryGivesZeroBonus() {
        EmployeePerformance performance = new EmployeePerformance(0, 100, 5, 6);

        assertEquals(0.0, calculator.calculate(performance), DELTA);
    }

    @Test
    void zeroKpiAndYearsAndLowestRatingAreValid() {
        EmployeePerformance performance = new EmployeePerformance(100_000, 0, 1, 0);

        assertEquals(5_000.0, calculator.calculate(performance), DELTA);
    }

    @Test
    void nullPerformanceIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(null));
    }

    @Test
    void negativeSalaryIsRejected() {
        EmployeePerformance performance = new EmployeePerformance(-0.01, 100, 4, 2);

        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(performance));
    }

    @Test
    void negativeKpiIsRejected() {
        EmployeePerformance performance = new EmployeePerformance(100_000, -0.01, 4, 2);

        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(performance));
    }

    @Test
    void negativeYearsAreRejected() {
        EmployeePerformance performance = new EmployeePerformance(100_000, 100, 4, -1);

        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(performance));
    }

    @Test
    void ratingBelowOneIsRejected() {
        EmployeePerformance performance = new EmployeePerformance(100_000, 100, 0, 2);

        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(performance));
    }

    @Test
    void ratingAboveFiveIsRejected() {
        EmployeePerformance performance = new EmployeePerformance(100_000, 100, 6, 2);

        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(performance));
    }

    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void nonFiniteSalaryIsRejected(double salary) {
        EmployeePerformance performance = new EmployeePerformance(salary, 100, 4, 2);

        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(performance));
    }

    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void nonFiniteKpiIsRejected(double kpi) {
        EmployeePerformance performance = new EmployeePerformance(100_000, kpi, 4, 2);

        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(performance));
    }

    @ParameterizedTest
    @CsvSource({
            "100000, 35, 3, 1, 5000",
            "100000, 40, 4, 2, 15000",
            "100000, 79.99, 4, 2, 15000",
            "100000, 80.00, 4, 2, 15000",
            "200000, 110, 5, 10, 44000",
            "200000, 35, 5, 10, 24000"
    })
    void typicalCases(double salary, double kpi, int rating, int years, double expected) {
        EmployeePerformance performance = new EmployeePerformance(salary, kpi, rating, years);

        double bonus = calculator.calculate(performance);

        assertEquals(expected, bonus, DELTA);
    }
}
