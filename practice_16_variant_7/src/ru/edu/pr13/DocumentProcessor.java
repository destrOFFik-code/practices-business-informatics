package ru.edu.pr13;

public class DocumentProcessor {
    public ProcessingResult process(Document document) {
        DocumentRules.validate(document);
        try {
            Thread.sleep(30);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Обработка документа прервана", e);
        }

        long checksum = (long) document.id().hashCode() * 31 + document.sizeKb();
        return new ProcessingResult(document.id(), checksum);
    }
}
