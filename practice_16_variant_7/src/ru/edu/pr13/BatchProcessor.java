package ru.edu.pr13;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class BatchProcessor {
    private final DocumentProcessor processor;

    public BatchProcessor(DocumentProcessor processor) {
        this.processor = Objects.requireNonNull(processor, "Обработчик документов не задан");
    }

    public BatchResult processAll(List<Document> documents, int poolSize) {
        int threads = DocumentRules.normalizePoolSize(poolSize);
        BatchResult result = new BatchResult();
        if (documents == null || documents.isEmpty()) {
            return result;
        }

        List<Document> batch = new ArrayList<>(documents);
        List<Future<ProcessingResult>> futures = new ArrayList<>(batch.size());
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            for (Document document : batch) {
                Callable<ProcessingResult> task = () -> {
                    ProcessingResult processed = processor.process(document);
                    result.registerSuccess();
                    return processed;
                };
                futures.add(pool.submit(task));
            }

            for (int index = 0; index < futures.size(); index++) {
                try {
                    futures.get(index).get();
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    String message = cause.getMessage() == null ? cause.getClass().getSimpleName() : cause.getMessage();
                    Document document = batch.get(index);
                    String id = document == null ? null : document.id();
                    result.registerError(index + 1, id, message);
                }
            }
            return result;
        } catch (InterruptedException e) {
            pool.shutdownNow();
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Ожидание результатов прервано", e);
        } finally {
            pool.shutdown();
        }
    }
}
