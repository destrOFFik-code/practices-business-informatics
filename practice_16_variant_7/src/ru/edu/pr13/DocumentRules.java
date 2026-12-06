package ru.edu.pr13;

public final class DocumentRules {
    private static final int MAX_POOL_SIZE = 8;
    private static final int VARIANT_POOL_PERCENT = 40;

    private DocumentRules() {
    }

    public static int defaultPoolSize() {
        return (int) Math.ceil(MAX_POOL_SIZE * VARIANT_POOL_PERCENT / 100.0);
    }

    public static int normalizePoolSize(int poolSize) {
        if (poolSize < 1 || poolSize > MAX_POOL_SIZE) {
            throw new IllegalArgumentException("Размер пула должен быть от 1 до " + MAX_POOL_SIZE);
        }
        return poolSize;
    }

    public static void validate(Document document) {
        if (document == null) {
            throw new IllegalArgumentException("Документ не задан");
        }
        if (document.id() == null || document.id().isBlank()) {
            throw new IllegalArgumentException("Пустой идентификатор документа");
        }
        if (document.sizeKb() < 0) {
            throw new IllegalArgumentException("Размер документа не может быть отрицательным");
        }
        if (document.type() == null || document.type().isBlank()) {
            throw new IllegalArgumentException("Пустой тип документа");
        }
    }
}
