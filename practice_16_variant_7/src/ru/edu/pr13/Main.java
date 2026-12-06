package ru.edu.pr13;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        if (args.length > 2) {
            System.err.println("Запуск: Main [CSV-файл] [размер пула или --compare]");
            System.exit(1);
        }

        try {
            Path file = Path.of(args.length == 0 ? "data/sample.csv" : args[0]);
            boolean compare = args.length == 2 && args[1].equals("--compare");
            int poolSize = args.length == 2 && !compare
                    ? DocumentRules.normalizePoolSize(Integer.parseInt(args[1]))
                    : DocumentRules.defaultPoolSize();

            List<Document> documents = readDocuments(file);
            BatchProcessor processor = new BatchProcessor(new DocumentProcessor());
            if (compare) {
                runBatch(processor, documents, 1);
            }
            runBatch(processor, documents, poolSize);
        } catch (IOException | IllegalArgumentException | IllegalStateException e) {
            System.err.println("Ошибка запуска — " + e.getMessage());
            System.exit(1);
        }
    }

    private static List<Document> readDocuments(Path file) throws IOException {
        List<Document> documents = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String header = reader.readLine();
            if (header == null || !header.replaceFirst("^\uFEFF", "").strip().equals("id;sizeKb;type")) {
                throw new IllegalArgumentException("Ожидается заголовок id;sizeKb;type");
            }

            int lineNumber = 1;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }

                String[] fields = line.split(";", -1);
                if (fields.length != 3) {
                    System.out.printf("Строка CSV %d — ожидаются поля id, sizeKb и type%n", lineNumber);
                    continue;
                }
                try {
                    documents.add(new Document(fields[0].strip(), Integer.parseInt(fields[1].strip()),
                            fields[2].strip()));
                } catch (NumberFormatException e) {
                    System.out.printf("Строка CSV %d — размер должен быть целым числом%n", lineNumber);
                }
            }
        }
        return documents;
    }

    private static void runBatch(BatchProcessor processor, List<Document> documents, int poolSize) {
        long start = System.nanoTime();
        BatchResult result = processor.processAll(documents, poolSize);
        double elapsedMillis = (System.nanoTime() - start) / 1_000_000.0;
        Map<Integer, BatchResult.DocumentError> errors = result.errors();

        System.out.printf(Locale.ROOT, "Пул %d | успешно %d | ошибок %d | %.1f мс%n",
                poolSize, result.successCount(), errors.size(), elapsedMillis);
        errors.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(entry -> {
            BatchResult.DocumentError error = entry.getValue();
            String id = error.documentId() == null || error.documentId().isBlank() ? "без ID" : error.documentId();
            System.out.printf("Документ №%d (%s) — %s%n", entry.getKey(), id, error.message());
        });
    }
}
