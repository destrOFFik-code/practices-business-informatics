package ru.edu.pr13;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

public class SelfCheck {
    public static void main(String[] args) {
        DocumentProcessor processor = new DocumentProcessor();
        BatchProcessor batch = new BatchProcessor(processor);
        List<Document> documents = Arrays.asList(
                new Document("A", 0, "TXT"),
                new Document("B", Integer.MAX_VALUE, "PDF"),
                new Document("D", -1, "PDF"),
                new Document("D", -2, "TXT"),
                null,
                new Document("", 10, "DOCX"),
                new Document("E", 10, " "),
                new Document("A", 20, "DOCX"));

        int defaultSize = DocumentRules.defaultPoolSize();
        check(defaultSize == 4, "пул варианта 7 по умолчанию содержит 4 потока");
        BatchResult serial = batch.processAll(documents, 1);
        BatchResult parallel = batch.processAll(documents, 8);
        check(serial.successCount() == 3 && parallel.successCount() == 3,
                "пулы из 1 и 8 потоков принимаются и дают по три успеха");
        check(parallel.errors().size() == 5 && serial.errors().equals(parallel.errors()),
                "оба режима дают одинаковые ошибки");
        check(parallel.errors().get(3).documentId().equals("D")
                        && parallel.errors().get(4).documentId().equals("D"),
                "два ошибочных документа с одинаковым ID учитываются отдельно");
        check(parallel.errors().get(5).message().contains("не задан"),
                "отсутствующий документ отмечен как ошибка");
        check(parallel.errors().get(6).message().contains("идентификатор"),
                "пустой ID отмечен как ошибка");
        check(parallel.errors().get(7).message().contains("тип"),
                "пустой тип отмечен как ошибка");
        check(batch.processAll(List.of(), defaultSize).errors().isEmpty()
                        && batch.processAll(null, defaultSize).successCount() == 0,
                "пустой и отсутствующий списки дают пустой результат");
        checkInvalidPool(batch, 0);
        checkInvalidPool(batch, 9);
        check(processor.process(new Document("A", 0, "TXT")).equals(new ProcessingResult("A", 2015)),
                "контрольная сумма воспроизводится");

        checkConcurrency(defaultSize);
        checkInterruption();
        System.out.println("PASS — все проверки пройдены");
    }

    private static void checkConcurrency(int threads) {
        AtomicInteger active = new AtomicInteger();
        AtomicInteger peak = new AtomicInteger();
        CountDownLatch started = new CountDownLatch(threads);
        DocumentProcessor concurrentProcessor = new DocumentProcessor() {
            @Override
            public ProcessingResult process(Document document) {
                int running = active.incrementAndGet();
                peak.accumulateAndGet(running, Math::max);
                started.countDown();
                try {
                    if (!started.await(5, TimeUnit.SECONDS)) {
                        throw new IllegalStateException("Задачи не начали работу параллельно");
                    }
                    return super.process(document);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException("Проверка пула прервана", e);
                } finally {
                    active.decrementAndGet();
                }
            }
        };
        List<Document> documents = IntStream.rangeClosed(1, 24)
                .mapToObj(index -> new Document("P" + index, index, "PDF"))
                .toList();
        BatchResult result = new BatchProcessor(concurrentProcessor).processAll(documents, threads);
        check(peak.get() == threads && active.get() == 0, "фактический максимум одновременных задач равен 4");
        check(result.successCount() == documents.size() && result.errors().isEmpty(),
                "атомарный счётчик учитывает все параллельные задачи");
    }

    private static void checkInterruption() {
        DocumentProcessor waitingProcessor = new DocumentProcessor() {
            @Override
            public ProcessingResult process(Document document) {
                try {
                    new CountDownLatch(1).await();
                    throw new AssertionError("Ожидалось прерывание");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException("Обработка прервана", e);
                }
            }
        };
        Thread.currentThread().interrupt();
        try {
            new BatchProcessor(waitingProcessor).processAll(List.of(new Document("X", 0, "TXT")), 1);
            throw new AssertionError("Прерванное ожидание должно завершиться ошибкой");
        } catch (IllegalStateException e) {
            check(e.getCause() instanceof InterruptedException && Thread.currentThread().isInterrupted(),
                    "прерывание вызывающего потока сохранено, частичный результат не возвращён");
        } finally {
            Thread.interrupted();
        }
    }

    private static void checkInvalidPool(BatchProcessor batch, int poolSize) {
        try {
            batch.processAll(List.of(), poolSize);
            throw new AssertionError("Недопустимый размер пула принят — " + poolSize);
        } catch (IllegalArgumentException e) {
            check(e.getMessage().contains("от 1 до 8"), "пул из " + poolSize + " потоков отклонён");
        }
    }

    private static void check(boolean passed, String name) {
        if (!passed) {
            throw new AssertionError(name);
        }
        System.out.println("PASS — " + name);
    }
}
