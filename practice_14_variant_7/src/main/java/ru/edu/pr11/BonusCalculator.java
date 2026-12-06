package ru.edu.pr11;

public class BonusCalculator {
    public static final double KPI_THRESHOLD = 40.0;
    public static final double RATE_HIGH = 0.15;
    public static final double RATE_LOW = 0.05;
    public static final double RATING_BONUS = 0.05;
    public static final int EXCELLENT_RATING = 5;
    public static final int SENIORITY_YEARS = 5;
    public static final double SENIORITY_BONUS = 0.02;

    public double calculate(EmployeePerformance p) {
        if (p == null) {
            throw new IllegalArgumentException("Данные сотрудника обязательны");
        }
        if (!Double.isFinite(p.salary()) || p.salary() < 0) {
            throw new IllegalArgumentException("Зарплата должна быть конечным неотрицательным числом");
        }
        if (!Double.isFinite(p.kpiPercent()) || p.kpiPercent() < 0) {
            throw new IllegalArgumentException("KPI должен быть конечным неотрицательным числом");
        }
        if (p.years() < 0) {
            throw new IllegalArgumentException("Стаж не может быть отрицательным");
        }
        if (p.rating() < 1 || p.rating() > EXCELLENT_RATING) {
            throw new IllegalArgumentException("Рейтинг должен быть от 1 до 5");
        }

        double rate = p.kpiPercent() >= KPI_THRESHOLD ? RATE_HIGH : RATE_LOW;
        if (p.rating() == EXCELLENT_RATING) {
            rate += RATING_BONUS;
        }
        if (p.years() > SENIORITY_YEARS) {
            rate += SENIORITY_BONUS;
        }
        return p.salary() * rate;
    }
}
