package ru.edu.pr10;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

public class Main {
    private static final LocalDateTime DEMO_NOW = LocalDateTime.of(2026, 10, 1, 8, 0);

    public static void main(String[] args) {
        if (args.length > 3) {
            System.err.println("Запуск: Main [CSV-файл] [clockNow] [буфер в минутах]");
            System.exit(1);
        }

        try {
            Path file = Path.of(args.length == 0 ? "data/sample.csv" : args[0]);
            LocalDateTime clockNow = args.length >= 2 ? LocalDateTime.parse(args[1]) : DEMO_NOW;
            Duration buffer = args.length == 3 ? Duration.ofMinutes(Long.parseLong(args[2])) : Duration.ZERO;
            BookingService service = new BookingService(new BookingRepository(), buffer);
            importBookings(file, service, clockNow);
        } catch (IOException | DateTimeParseException | IllegalArgumentException e) {
            System.err.println("Ошибка запуска — " + e.getMessage());
            System.exit(1);
        }
    }

    private static void importBookings(Path file, BookingService service, LocalDateTime clockNow)
            throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line = reader.readLine();
            if (line == null || !line.replaceFirst("^\uFEFF", "").strip().equals("room;start;end")) {
                throw new IllegalArgumentException("Ожидается заголовок room;start;end");
            }

            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (!line.isBlank()) {
                    importRow(line, lineNumber, service, clockNow);
                }
            }
        }
    }

    private static void importRow(String line, int lineNumber, BookingService service,
                                  LocalDateTime clockNow) {
        try {
            String[] fields = line.split(";", -1);
            if (fields.length != 3) {
                throw new IllegalArgumentException("Ожидаются три поля — room, start, end");
            }
            if (fields[1].isBlank() || fields[2].isBlank()) {
                throw new IllegalArgumentException("Время начала и окончания должно быть задано");
            }
            Booking booking = service.book("B" + (lineNumber - 1), fields[0].strip(),
                    LocalDateTime.parse(fields[1].strip()), LocalDateTime.parse(fields[2].strip()),
                    clockNow);
            System.out.printf("Строка %d — создано %s, комната %s, %s — %s%n",
                    lineNumber, booking.id(), booking.roomId(), booking.start(), booking.end());
        } catch (DateTimeParseException e) {
            System.out.printf("Строка %d — неверная дата или время (%s)%n",
                    lineNumber, e.getParsedString());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.printf("Строка %d — %s%n", lineNumber, e.getMessage());
        }
    }
}
