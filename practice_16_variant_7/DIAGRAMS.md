# Диаграммы

## Activity-диаграмма

Сценарий `BatchProcessor.processAll`.

```mermaid
flowchart TD
    Start([Получить документы и размер пула]) --> PoolSize{"Размер пула от 1 до 8?"}
    PoolSize -->|нет| BadSize([Сообщить IllegalArgumentException])
    PoolSize -->|да| Empty{"Список отсутствует или пуст?"}
    Empty -->|да| EmptyResult([Вернуть пустой BatchResult])
    Empty -->|нет| Copy["Скопировать список и создать фиксированный ExecutorService"]
    Copy --> Submit["Создать и отправить по одному Callable на документ"]
    Submit --> More{"Есть следующий Future?"}
    More -->|да| Wait["Дождаться результата через Future.get"]
    Wait -->|успех| More
    Wait -->|ExecutionException| Record["Сохранить причину и ID по позиции документа"]
    Record --> More
    Wait -->|InterruptedException| Cancel["Вызвать shutdownNow и восстановить флаг прерывания"]
    Cancel --> ErrorShutdown["Выполнить shutdown в finally"]
    ErrorShutdown --> Interrupted([Сообщить о прерывании ожидания])
    More -->|нет| Shutdown["Выполнить shutdown в finally"]
    Shutdown --> Result([Вернуть BatchResult])

    subgraph Task [Одна задача Callable]
        Validate["Проверить документ, его ID, размер и тип"]
        Validate -->|корректный документ| Process["Имитировать обработку и вычислить контрольную сумму"]
        Validate -->|ошибка| Failure["Завершить задачу исключением"]
        Process -->|успех| Increment["Атомарно увеличить счётчик успехов"]
        Process -->|ошибка| Failure
        Increment --> TaskResult["Вернуть ProcessingResult"]
    end

    Submit -.-> Validate
```

## Диаграмма классов

```mermaid
classDiagram
    class Document {
        <<record>>
        -String id
        -int sizeKb
        -String type
    }
    class ProcessingResult {
        <<record>>
        -String documentId
        -long checksum
    }
    class DocumentRules {
        -int MAX_POOL_SIZE$
        -int VARIANT_POOL_PERCENT$
        +defaultPoolSize() int$
        +normalizePoolSize(int poolSize) int$
        +validate(Document document) void$
    }
    class DocumentProcessor {
        +process(Document document) ProcessingResult
    }
    class DocumentError {
        <<record>>
        -String documentId
        -String message
    }
    class BatchResult {
        -AtomicInteger success
        -ConcurrentMap errors
        ~registerSuccess() void
        ~registerError(int position, String documentId, String message) void
        +successCount() int
        +errors() Map
    }
    class BatchProcessor {
        -DocumentProcessor processor
        +BatchProcessor(DocumentProcessor processor)
        +processAll(List~Document~ documents, int poolSize) BatchResult
    }
    class Main {
        +main(String[] args) void$
    }
    class SelfCheck {
        +main(String[] args) void$
    }

    BatchProcessor --> DocumentProcessor : делегирует
    BatchProcessor ..> DocumentRules : проверяет размер пула
    BatchProcessor ..> Document : передаёт в задачи
    BatchProcessor ..> ProcessingResult : ожидает через Future
    BatchProcessor ..> BatchResult : собирает статистику
    BatchResult *-- DocumentError : хранит по позиции
    DocumentProcessor ..> DocumentRules : проверяет документ
    DocumentProcessor ..> Document : принимает
    DocumentProcessor ..> ProcessingResult : создаёт
    Main ..> Document : читает из CSV
    Main ..> DocumentRules : выбирает размер пула
    Main ..> BatchProcessor : запускает
    Main ..> BatchResult : читает
    SelfCheck ..> BatchProcessor : проверяет
    SelfCheck ..> DocumentProcessor : подставляет
    SelfCheck ..> BatchResult : проверяет
```
