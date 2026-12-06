package ru.edu.pr10;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class SelfCheck {
    private static final LocalDate DATE = LocalDate.of(2026, 10, 1);
    private static final LocalDateTime NOW = DATE.atTime(8, 0);

    public static void main(String[] args) {
        BookingRepository repository = new BookingRepository();
        BookingService service = new BookingService(repository);

        Booking first = service.book("B1", "R1", NOW, NOW.plusMinutes(30), NOW);
        check(first.duration().equals(Duration.ofMinutes(30)), "обычная бронь с началом ровно в clockNow");
        Booking minimum = service.book("B2", "R1", NOW.plusMinutes(30), NOW.plusMinutes(45), NOW);
        check(minimum.duration().equals(Duration.ofMinutes(15)), "ровно 15 минут и смежные границы");

        LocalDateTime late = DATE.atTime(23, 45);
        LocalDateTime nextDay = DATE.plusDays(1).atTime(0, 25);
        Booking maximum = service.book("B3", "R2", late, nextDay, NOW);
        check(maximum.duration().equals(Duration.ofMinutes(40)), "ровно 40 минут с переходом через полночь");
        check(service.isAvailable("R1", NOW.plusDays(1), NOW.plusDays(1).plusMinutes(30)),
                "одинаковое время суток в разные даты");
        check(service.isAvailable("R3", NOW, NOW.plusMinutes(30)), "одинаковый интервал в другой комнате");
        check(service.isAvailable("R1", NOW.plusMinutes(45), NOW.plusHours(1)),
                "свободный интервал после двух броней");
        check(!service.isAvailable("R1", NOW, NOW), "проверка доступности отклоняет пустой интервал");
        check(repository.findByRoom("R1").size() == 2, "запрос доступности не изменяет репозиторий");

        expect(IllegalArgumentException.class, "Минимальная длительность",
                () -> service.book("B4", "R3", NOW, NOW.plusMinutes(15).minusNanos(1), NOW));
        expect(IllegalArgumentException.class, "Максимальная длительность",
                () -> service.book("B4", "R3", NOW, NOW.plusMinutes(40).plusNanos(1), NOW));
        expect(IllegalArgumentException.class, "Окончание",
                () -> service.book("B4", "R3", NOW, NOW, NOW));
        expect(IllegalArgumentException.class, "Окончание",
                () -> service.book("B4", "R3", NOW.plusMinutes(1), NOW, NOW));
        expect(IllegalArgumentException.class, "в прошлом",
                () -> service.book("B4", "R3", NOW.minusNanos(1), NOW.plusMinutes(30), NOW));
        expect(IllegalArgumentException.class, "Время не задано",
                () -> service.book("B4", "R3", NOW, null, NOW));
        expect(IllegalArgumentException.class, "Пустой идентификатор бронирования",
                () -> service.book("", "R3", NOW, NOW.plusMinutes(15), NOW));
        expect(IllegalArgumentException.class, "Пустой идентификатор комнаты",
                () -> service.book("B4", " ", NOW, NOW.plusMinutes(15), NOW));
        expect(IllegalStateException.class, "B1",
                () -> service.book("B4", "R1", NOW, NOW.plusMinutes(30), NOW));
        expect(IllegalStateException.class, "B3",
                () -> service.book("B4", "R2", nextDay.minusMinutes(15), nextDay.plusMinutes(5), NOW));
        check(repository.findByRoom("R1").size() == 2
                        && repository.findByRoom("R2").size() == 1
                        && repository.findByRoom("R3").isEmpty(),
                "отклонённые заявки не сохраняются");

        BookingService buffered = new BookingService(repository, Duration.ofMinutes(5));
        check(buffered.isAvailable("R1", NOW.plusMinutes(50), NOW.plusMinutes(70)),
                "точно 5 минут после брони при буфере 5 минут");
        check(!buffered.isAvailable("R1", NOW.plusMinutes(49), NOW.plusMinutes(70)),
                "4 минуты после брони при буфере 5 минут");
        check(buffered.isAvailable("R2", late.minusMinutes(25), late.minusMinutes(5)),
                "точно 5 минут перед бронью при буфере 5 минут");
        expect(IllegalStateException.class, "B3",
                () -> buffered.book("B4", "R2", late.minusMinutes(24), late.minusMinutes(4), NOW));

        System.out.println("PASS — все проверки пройдены");
    }

    private static void check(boolean condition, String name) {
        if (!condition) {
            throw new AssertionError(name);
        }
        System.out.println("PASS — " + name);
    }

    private static void expect(Class<? extends RuntimeException> type, String message, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            if (type.isInstance(e) && e.getMessage().contains(message)) {
                System.out.println("PASS — получено ожидаемое отклонение: " + e.getMessage());
                return;
            }
            throw new AssertionError("Ожидалось сообщение «" + message + "»", e);
        }
        throw new AssertionError("Ожидалось исключение с сообщением «" + message + "»");
    }
}
