package ru.edu.pr07;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public class Main {
    private static final String HEADER = "type;distanceKm;weightKg;orderAmount";

    public static void main(String[] args) {
        String filename;
        if (args.length == 0) {
            filename = "data/sample.csv";
        } else if (args.length == 1 && !args[0].equals("--file")) {
            filename = args[0];
        } else if (args.length == 2 && args[0].equals("--file")) {
            filename = args[1];
        } else {
            System.err.println("Укажите путь: Main [--file] [путь к CSV]");
            return;
        }

        DeliveryService service = new DeliveryService(new DeliveryPolicyFactory());
        try {
            processFile(Path.of(filename), service);
        } catch (IOException | IllegalArgumentException ex) {
            System.err.println("Ошибка чтения CSV: " + ex.getMessage());
        }
    }

    private static void processFile(Path file, DeliveryService service) throws IOException {
        try (BufferedReader input = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            if (!HEADER.equals(input.readLine())) {
                throw new IllegalArgumentException("Ожидается заголовок " + HEADER);
            }
            int row = 1;
            for (String line; (line = input.readLine()) != null;) {
                row++;
                if (line.isBlank()) {
                    continue;
                }
                try {
                    DeliveryRequest request = parse(line);
                    double cost = service.calculate(request);
                    System.out.printf(Locale.ROOT, "%s -> %.2f%n", request.type(), cost);
                } catch (IllegalArgumentException ex) {
                    System.out.println("Строка " + row + ": " + ex.getMessage());
                }
            }
        }
    }

    static DeliveryRequest parse(String line) {
        String[] parts = line.split(";", -1);
        if (parts.length != 4) {
            throw new IllegalArgumentException("Ожидалось 4 поля");
        }
        for (String part : parts) {
            if (part.isBlank()) {
                throw new IllegalArgumentException("Пустое поле");
            }
        }
        DeliveryType type;
        try {
            type = DeliveryType.valueOf(parts[0].strip());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Неизвестный способ доставки: " + parts[0].strip());
        }
        return new DeliveryRequest(type,
                readNumber(parts[1], "расстояние"),
                readNumber(parts[2], "вес"),
                readNumber(parts[3], "сумма заказа"));
    }

    private static double readNumber(String raw, String name) {
        try {
            return Double.parseDouble(raw.strip().replace(',', '.'));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Неверный формат поля: " + name, ex);
        }
    }
}
