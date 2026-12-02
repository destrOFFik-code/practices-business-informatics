package ru.edu.pr08;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ClientImporter {
    private static final String HEADER = "inn;name;email";

    private final ClientCsvParser parser = new ClientCsvParser();
    private final ClientValidator validator = new ClientValidator();
    private final ClientRepository repository;

    public ClientImporter(ClientRepository repository) {
        this.repository = repository;
    }

    public ImportResult importFile(Path path) throws IOException {
        ImportResult result = new ImportResult();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header != null && header.startsWith("\uFEFF")) {
                header = header.substring(1);
            }
            if (!HEADER.equals(header)) {
                throw new IOException("Ожидался заголовок " + HEADER + " в первой строке");
            }
            int lineNumber = 1;
            for (String line; (line = reader.readLine()) != null;) {
                importLine(line, ++lineNumber, result);
            }
        }
        return result;
    }

    private void importLine(String line, int lineNumber, ImportResult result) {
        try {
            ClientDraft draft = parser.parse(line, lineNumber);
            List<String> problems = validator.validate(draft);
            if (!problems.isEmpty()) {
                result.addError(new ImportError(lineNumber, String.join(". ", problems)));
                return;
            }
            repository.save(new Client(draft.inn(), draft.name(), draft.email()));
            result.addAccepted();
        } catch (IllegalArgumentException ex) {
            result.addError(new ImportError(lineNumber, ex.getMessage()));
        }
    }
}
