# Диаграммы

## Activity-диаграмма

Сценарий `NotificationService.notify`.

```mermaid
flowchart TD
    Start([Получить NotificationRequest]) --> Request{"Запрос и тип канала заданы?"}
    Request -->|нет| BadRequest["Вернуть ошибку запроса"]
    Request -->|да| Text{"Сообщение содержит символы кроме пробельных?"}
    Text -->|нет| BadText["Вернуть ошибку пустого сообщения"]
    Text -->|да| Lookup["Вызвать factory.get(type)"]
    Lookup --> Registered{"Тип зарегистрирован в фабрике?"}
    Registered -->|нет| BadType["Вернуть ошибку незарегистрированного канала"]
    Registered -->|да| Create["Получить NotificationChannel от зарегистрированного конструктора"]
    Create --> Check{"channel.supports(request) принимает адресата?"}
    Check -->|нет| BadRecipient["Вернуть ошибку адресата"]
    Check -->|да| Send["Вызвать channel.send(request)"]
    Send --> Return["Вернуть NotificationResult канала"]
    BadRequest --> Finish([Завершение])
    BadText --> Finish
    BadType --> Finish
    BadRecipient --> Finish
    Return --> Finish
```

Сервис выполняет общий сценарий. Конкретный канал определяет, подходит ли адресат. Для `PUSH` метод `PushChannel.supports` проверяет, что после удаления внешних пробельных символов токен содержит ровно 40 шестнадцатеричных символов.

## Диаграмма классов

```mermaid
classDiagram
    class NotificationRequest {
        <<record>>
        -ChannelType type
        -String recipient
        -String message
    }
    class NotificationResult {
        <<record>>
        -boolean success
        -String details
    }
    class ChannelType {
        <<enumeration>>
        EMAIL
        SMS
        INTERNAL
        PUSH
    }
    class NotificationChannel {
        <<interface>>
        +supports(NotificationRequest request) boolean
        +send(NotificationRequest request) NotificationResult
    }
    class EmailChannel {
        +supports(NotificationRequest request) boolean
        +send(NotificationRequest request) NotificationResult
    }
    class SmsChannel {
        +supports(NotificationRequest request) boolean
        +send(NotificationRequest request) NotificationResult
    }
    class InternalChannel {
        +supports(NotificationRequest request) boolean
        +send(NotificationRequest request) NotificationResult
    }
    class PushChannel {
        -int TOKEN_LENGTH$
        +supports(NotificationRequest request) boolean
        +send(NotificationRequest request) NotificationResult
    }
    class ChannelFactory {
        +ChannelFactory(Map creators)
        +get(ChannelType type) NotificationChannel
    }
    class NotificationService {
        -ChannelFactory factory
        +NotificationService(ChannelFactory factory)
        +notify(NotificationRequest request) NotificationResult
    }
    class Main {
        +main(String[] args) void$
        ~createService() NotificationService$
    }
    class SelfCheck {
        +main(String[] args) void$
    }

    NotificationRequest --> ChannelType : тип
    NotificationService --> ChannelFactory : получает через конструктор
    NotificationService ..> NotificationChannel : проверяет и делегирует
    NotificationService ..> NotificationRequest : принимает
    NotificationService ..> NotificationResult : возвращает
    ChannelFactory ..> ChannelType : ищет по типу
    ChannelFactory ..> NotificationChannel : получает от конструктора
    NotificationChannel ..> NotificationRequest : принимает
    NotificationChannel ..> NotificationResult : возвращает
    EmailChannel ..|> NotificationChannel
    SmsChannel ..|> NotificationChannel
    InternalChannel ..|> NotificationChannel
    PushChannel ..|> NotificationChannel
    Main ..> ChannelFactory : передаёт конструкторы
    Main ..> NotificationService : создаёт
    Main ..> EmailChannel : регистрирует
    Main ..> SmsChannel : регистрирует
    Main ..> InternalChannel : регистрирует
    Main ..> PushChannel : регистрирует
    SelfCheck ..> Main : получает настроенный сервис
    SelfCheck ..> NotificationService : проверяет
    SelfCheck ..> NotificationChannel : подставляет тестовую стратегию
    SelfCheck ..> ChannelFactory : настраивает
```
