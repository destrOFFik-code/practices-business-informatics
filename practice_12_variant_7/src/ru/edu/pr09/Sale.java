package ru.edu.pr09;

public record Sale(String id, String manager, String region, double amount) {
    public Sale {
        id = required(id, "id");
        manager = required(manager, "менеджер");
        region = required(region, "регион");
        if (!Double.isFinite(amount) || amount < 0) {
            throw new IllegalArgumentException("Сумма должна быть конечным неотрицательным числом");
        }
        // Нулевые суммы должны одинаково сравниваться независимо от знака в CSV.
        if (amount == 0) {
            amount = 0.0;
        }
    }

    public static Sale parse(String line) {
        if (line == null || line.isBlank()) {
            throw new IllegalArgumentException("Пустая строка продажи");
        }
        String[] parts = line.split(";", -1);
        if (parts.length != 4) {
            throw new IllegalArgumentException("Ожидалось четыре поля через точку с запятой");
        }

        double amount;
        try {
            amount = Double.parseDouble(parts[3].strip());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Сумма должна быть числом", ex);
        }
        return new Sale(parts[0], parts[1], parts[2], amount);
    }

    private static String required(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Обязательное поле: " + field);
        }
        return value.strip();
    }
}
