package ru.edu.pr11;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public class Main {
    public static void main(String[] args) {
        if (args.length > 1) {
            System.err.println("Запуск: Main [CSV-файл]");
            System.exit(1);
        }

        try {
            Path file = Path.of(args.length == 0 ? "data/sample.csv" : args[0]);
            processFile(file, new BonusCalculator());
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Ошибка запуска — " + e.getMessage());
            System.exit(1);
        }
    }

    private static void processFile(Path file, BonusCalculator calculator) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String header = reader.readLine();
            if (header == null || !header.replaceFirst("^\uFEFF", "").strip().equals("salary;kpi;rating;years")) {
                throw new IllegalArgumentException("Ожидается заголовок salary;kpi;rating;years");
            }

            int lineNumber = 1;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (!line.isBlank()) {
                    processRow(line, lineNumber, calculator);
                }
            }
        }
    }

    private static void processRow(String line, int lineNumber, BonusCalculator calculator) {
        try {
            EmployeePerformance performance = parseRow(line);
            double bonus = calculator.calculate(performance);
            System.out.printf(Locale.ROOT, "Строка %d — премия %.2f%n", lineNumber, bonus);
        } catch (NumberFormatException e) {
            System.out.printf("Строка %d — неверный формат числа%n", lineNumber);
        } catch (IllegalArgumentException e) {
            System.out.printf("Строка %d — %s%n", lineNumber, e.getMessage());
        }
    }

    private static EmployeePerformance parseRow(String line) {
        String[] fields = line.split(";", -1);
        if (fields.length != 4) {
            throw new IllegalArgumentException("Ожидаются четыре поля — salary, kpi, rating, years");
        }
        for (String field : fields) {
            if (field.isBlank()) {
                throw new IllegalArgumentException("Все четыре поля должны быть заполнены");
            }
        }
        return new EmployeePerformance(
                Double.parseDouble(fields[0].strip()),
                Double.parseDouble(fields[1].strip()),
                Integer.parseInt(fields[2].strip()),
                Integer.parseInt(fields[3].strip()));
    }
}
