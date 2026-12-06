package ru.edu.pr12;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        if (args.length > 1) {
            System.err.println("Запуск: Main [CSV-файл]");
            System.exit(1);
        }

        try {
            Path file = Path.of(args.length == 0 ? "data/sample.csv" : args[0]);
            processFile(file, createService());
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Ошибка запуска — " + e.getMessage());
            System.exit(1);
        }
    }

    static NotificationService createService() {
        ChannelFactory factory = new ChannelFactory(Map.of(
                ChannelType.EMAIL, EmailChannel::new,
                ChannelType.SMS, SmsChannel::new,
                ChannelType.INTERNAL, InternalChannel::new,
                ChannelType.PUSH, PushChannel::new));
        return new NotificationService(factory);
    }

    private static void processFile(Path file, NotificationService service) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String header = reader.readLine();
            if (header == null || !header.replaceFirst("^\uFEFF", "").strip().equals("type;recipient;message")) {
                throw new IllegalArgumentException("Ожидается заголовок type;recipient;message");
            }

            int lineNumber = 1;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (!line.isBlank()) {
                    NotificationResult result = processRow(line, service);
                    System.out.printf("Строка %d — %s: %s%n", lineNumber,
                            result.success() ? "OK" : "ошибка", result.details());
                }
            }
        }
    }

    private static NotificationResult processRow(String line, NotificationService service) {
        String[] fields = line.split(";", 3);
        if (fields.length != 3) {
            return new NotificationResult(false, "Ожидаются поля type, recipient и message");
        }
        if (fields[0].isBlank()) {
            return new NotificationResult(false, "Тип канала не задан");
        }

        ChannelType type;
        try {
            type = ChannelType.valueOf(fields[0].strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return new NotificationResult(false, "Неизвестный тип канала " + fields[0].strip());
        }
        return service.notify(new NotificationRequest(type, fields[1], fields[2]));
    }
}
