# Диаграммы

## Activity-диаграмма проверки и исправления

```mermaid
flowchart TD
    Start([Начало]) --> Read["Сверить правило варианта 7 с кодом примера"]
    Read --> Boundaries["Выбрать KPI 39,99%, 40,00%, 40,01%, рейтинг 5 и стаж 5 и 6 лет"]
    Boundaries --> Write["Записать ожидаемую премию или исключение в независимом тесте"]
    Write --> Run["Запустить тест на исходной реализации"]
    Run --> Fails{"Тест воспроизводит ожидаемую ошибку?"}
    Fails -->|да| Fix["Исправить порог, коэффициент рейтинга или проверку входа"]
    Fails -->|нет| Keep["Сохранить успешный сценарий как проверку регрессии"]
    Fix --> Suite["Запустить весь набор через mvn test"]
    Keep --> Suite
    Suite --> AllPass{"Все тесты прошли?"}
    AllPass -->|да| Done([Завершение])
    AllPass -->|нет| Reproduce["Выделить следующий сбой"]
    Reproduce --> Write
```

## Activity-диаграмма расчёта премии

```mermaid
flowchart TD
    Start([Начало calculate]) --> Input{"Данные сотрудника заданы?"}
    Input -->|да| Salary{"Зарплата конечная и неотрицательная?"}
    Salary -->|да| KPI{"KPI конечный и неотрицательный?"}
    KPI -->|да| Years{"Стаж неотрицательный?"}
    Years -->|да| Rating{"Рейтинг от 1 до 5?"}
    Input -->|нет| Invalid["Сообщить причину через IllegalArgumentException"]
    Salary -->|нет| Invalid
    KPI -->|нет| Invalid
    Years -->|нет| Invalid
    Rating -->|нет| Invalid
    Invalid --> Error([Завершить с ошибкой])

    Rating -->|да| Limit{"KPI не ниже 40%?"}
    Limit -->|да| High["Базовая ставка 15%"]
    Limit -->|нет| Low["Базовая ставка 5%"]
    High --> Excellent{"Рейтинг равен 5?"}
    Low --> Excellent
    Excellent -->|да| AddRating["Добавить 5 процентных пунктов"]
    Excellent -->|нет| Seniority
    AddRating --> Seniority{"Стаж больше 5 лет?"}
    Seniority -->|да| AddYears["Добавить 2 процентных пункта"]
    Seniority -->|нет| Multiply
    AddYears --> Multiply["Умножить зарплату на итоговую ставку"]
    Multiply --> Result([Вернуть премию])
```

## Диаграмма классов

```mermaid
classDiagram
    class EmployeePerformance {
        <<record>>
        -double salary
        -double kpiPercent
        -int rating
        -int years
        +salary() double
        +kpiPercent() double
        +rating() int
        +years() int
    }
    class BonusCalculator {
        +double KPI_THRESHOLD$
        +double RATE_HIGH$
        +double RATE_LOW$
        +double RATING_BONUS$
        +int EXCELLENT_RATING$
        +int SENIORITY_YEARS$
        +double SENIORITY_BONUS$
        +calculate(EmployeePerformance p) double
    }
    class Main {
        +main(String[] args) void$
        -processFile(Path file, BonusCalculator calculator) void$
        -processRow(String line, int lineNumber, BonusCalculator calculator) void$
        -parseRow(String line) EmployeePerformance$
    }
    class SelfCheck {
        +main(String[] args) void$
        -checkBonus(double expected, double actual) void$
    }
    class BonusCalculatorTest {
        -BonusCalculator calculator
        ~belowKpiThresholdUsesLowRate() void
        ~exactKpiThresholdUsesHighRate() void
        ~negativeSalaryIsRejected() void
        ~typicalCases(double salary, double kpi, int rating, int years, double expected) void
    }
    BonusCalculator ..> EmployeePerformance : читает
    Main ..> BonusCalculator : вызывает
    Main ..> EmployeePerformance : создаёт
    SelfCheck ..> BonusCalculator : проверяет
    SelfCheck ..> EmployeePerformance : создаёт
    BonusCalculatorTest ..> BonusCalculator : проверяет
    BonusCalculatorTest ..> EmployeePerformance : создаёт
```
