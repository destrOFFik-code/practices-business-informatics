package ru.edu.pr13;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;

public class BatchResult {
    public record DocumentError(String documentId, String message) {
    }

    private final AtomicInteger success = new AtomicInteger();
    private final ConcurrentMap<Integer, DocumentError> errors = new ConcurrentHashMap<>();

    void registerSuccess() {
        success.incrementAndGet();
    }

    void registerError(int position, String documentId, String message) {
        errors.put(position, new DocumentError(documentId, message));
    }

    public int successCount() {
        return success.get();
    }

    public Map<Integer, DocumentError> errors() {
        return Map.copyOf(errors);
    }
}
