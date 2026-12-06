package ru.edu.pr10;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

public class BookingService {
    private static final Duration MIN_DURATION = Duration.ofMinutes(15);
    private static final Duration MAX_DURATION = Duration.ofMinutes(40);

    private final BookingRepository repository;
    private final Duration buffer;

    public BookingService(BookingRepository repository) {
        this(repository, Duration.ZERO);
    }

    public BookingService(BookingRepository repository, Duration buffer) {
        this.repository = Objects.requireNonNull(repository, "Репозиторий не задан");
        if (buffer == null || buffer.isNegative()) {
            throw new IllegalArgumentException("Буфер должен быть задан и не может быть отрицательным");
        }
        this.buffer = buffer;
    }

    public Booking book(String id, String room, LocalDateTime start, LocalDateTime end,
                        LocalDateTime clockNow) {
        validate(id, room, start, end, clockNow);

        Optional<Booking> conflict = findConflict(room, start, end);
        if (conflict.isPresent()) {
            throw new IllegalStateException("Конфликт с бронированием " + conflict.get().id());
        }

        Booking booking = new Booking(id, room, start, end);
        repository.save(booking);
        return booking;
    }

    public boolean isAvailable(String room, LocalDateTime start, LocalDateTime end) {
        return room != null && !room.isBlank()
                && start != null && end != null && end.isAfter(start)
                && findConflict(room, start, end).isEmpty();
    }

    boolean overlaps(Booking existing, LocalDateTime start, LocalDateTime end) {
        return start.isBefore(existing.end()) && existing.start().isBefore(end);
    }

    private Optional<Booking> findConflict(String room, LocalDateTime start, LocalDateTime end) {
        for (Booking existing : repository.findByRoom(room)) {
            if (overlapsWithBuffer(existing, start, end)) {
                return Optional.of(existing);
            }
        }
        return Optional.empty();
    }

    private boolean overlapsWithBuffer(Booking existing, LocalDateTime start, LocalDateTime end) {
        if (overlaps(existing, start, end)) {
            return true;
        }

        Duration gap = existing.end().isAfter(start)
                ? Duration.between(end, existing.start())
                : Duration.between(existing.end(), start);
        return gap.compareTo(buffer) < 0;
    }

    private void validate(String id, String room, LocalDateTime start, LocalDateTime end,
                          LocalDateTime clockNow) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Пустой идентификатор бронирования");
        }
        if (room == null || room.isBlank()) {
            throw new IllegalArgumentException("Пустой идентификатор комнаты");
        }
        if (start == null || end == null || clockNow == null) {
            throw new IllegalArgumentException("Время не задано");
        }
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("Окончание должно быть строго позже начала");
        }
        if (start.isBefore(clockNow)) {
            throw new IllegalArgumentException("Нельзя бронировать время в прошлом");
        }

        Duration duration = Duration.between(start, end);
        if (duration.compareTo(MIN_DURATION) < 0) {
            throw new IllegalArgumentException(
                    "Минимальная длительность — " + MIN_DURATION.toMinutes() + " мин.");
        }
        if (duration.compareTo(MAX_DURATION) > 0) {
            throw new IllegalArgumentException(
                    "Максимальная длительность — " + MAX_DURATION.toMinutes() + " мин.");
        }
    }
}
