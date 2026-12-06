package ru.edu.pr11;

public class SelfCheck {
    public static void main(String[] args) {
        BonusCalculator calculator = new BonusCalculator();

        checkBonus(5_000, calculator.calculate(new EmployeePerformance(100_000, 39.99, 4, 2)));
        checkBonus(15_000, calculator.calculate(new EmployeePerformance(100_000, 40.00, 4, 2)));
        checkBonus(20_000, calculator.calculate(new EmployeePerformance(100_000, 40.00, 5, 5)));
        checkBonus(22_000, calculator.calculate(new EmployeePerformance(100_000, 40.00, 5, 6)));

        try {
            calculator.calculate(new EmployeePerformance(-1, 40, 4, 2));
            throw new AssertionError("Отрицательная зарплата должна приводить к ошибке");
        } catch (IllegalArgumentException expected) {
            System.out.println("PASS — все проверки пройдены");
        }
    }

    private static void checkBonus(double expected, double actual) {
        if (!Double.isFinite(actual) || Math.abs(expected - actual) > 0.0001) {
            throw new AssertionError("Ожидалось " + expected + ", получено " + actual);
        }
    }
}
