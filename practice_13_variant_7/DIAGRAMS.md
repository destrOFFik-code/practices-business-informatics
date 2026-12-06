# Диаграммы

## Activity-диаграмма

Сценарий `BookingService.book`. Проверки входа выполняются в `validate`, поиск конфликта выполняется в `findConflict`.

```mermaid
flowchart TD
    Start([Начало book]) --> Identifiers{"id и room заполнены?"}
    Identifiers -->|да| Present{"start, end и clockNow заданы?"}
    Present -->|да| Order{"end строго позже start?"}
    Order -->|да| Past{"start раньше clockNow?"}
    Past -->|нет| Duration["Вычислить Duration.between(start, end)"]
    Duration --> Min{"Длительность не менее 15 минут?"}
    Min -->|да| Max{"Длительность не более 40 минут?"}
    Identifiers -->|нет| Invalid["Сообщить причину через IllegalArgumentException"]
    Present -->|нет| Invalid
    Order -->|нет| Invalid
    Past -->|да| Invalid
    Min -->|нет| Invalid
    Max -->|нет| Invalid

    Max -->|да| Find["Получить брони выбранной комнаты"]
    Find --> Next{"Есть следующая бронь?"}
    Next -->|да| Overlap{"start раньше existing.end и existing.start раньше end?"}
    Overlap -->|да| Conflict["Сообщить ID конфликтующей брони через IllegalStateException"]
    Overlap -->|нет| Gap["Вычислить паузу от конца более раннего интервала до начала более позднего"]
    Gap --> Buffer{"Пауза меньше буфера?"}
    Buffer -->|да| Conflict
    Buffer -->|нет| Next
    Next -->|нет| Create["Создать Booking"]
    Create --> Save["Сохранить Booking в репозитории"]
    Save --> Success([Вернуть Booking])
    Invalid --> Error([Завершить с ошибкой])
    Conflict --> Error
```

## Диаграмма классов

```mermaid
classDiagram
    class Booking {
        <<record>>
        -String id
        -String roomId
        -LocalDateTime start
        -LocalDateTime end
        +duration() Duration
    }

    class BookingRepository {
        -List~Booking~ data
        +save(Booking booking) void
        +findByRoom(String roomId) List~Booking~
    }

    class BookingService {
        -BookingRepository repository
        -Duration buffer
        -Duration MIN_DURATION$
        -Duration MAX_DURATION$
        +BookingService(BookingRepository repository)
        +BookingService(BookingRepository repository, Duration buffer)
        +book(String id, String room, LocalDateTime start, LocalDateTime end, LocalDateTime clockNow) Booking
        +isAvailable(String room, LocalDateTime start, LocalDateTime end) boolean
        ~overlaps(Booking existing, LocalDateTime start, LocalDateTime end) boolean
        -findConflict(String room, LocalDateTime start, LocalDateTime end) Optional~Booking~
        -overlapsWithBuffer(Booking existing, LocalDateTime start, LocalDateTime end) boolean
        -validate(String id, String room, LocalDateTime start, LocalDateTime end, LocalDateTime clockNow) void
    }

    class Main {
        +main(String[] args) void$
    }

    class SelfCheck {
        +main(String[] args) void$
    }

    BookingService --> "1" BookingRepository : использует
    BookingRepository --> "0..*" Booking : хранит
    BookingService ..> Booking : создаёт
    Main ..> BookingService : импортирует заявки
    Main ..> BookingRepository : создаёт
    Main ..> Booking : выводит
    SelfCheck ..> BookingService : проверяет
    SelfCheck ..> BookingRepository : проверяет
    SelfCheck ..> Booking : проверяет
```
