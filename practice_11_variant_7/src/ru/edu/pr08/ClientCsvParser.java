package ru.edu.pr08;

public class ClientCsvParser {
    public ClientDraft parse(String line, int lineNumber) {
        if (line == null || line.isBlank()) {
            throw new IllegalArgumentException("Пустая строка");
        }
        String[] parts = line.split(";", -1);
        if (parts.length != 3) {
            throw new IllegalArgumentException("Ожидалось 3 поля через ';', получено " + parts.length);
        }
        return new ClientDraft(parts[0].strip(), parts[1].strip(), parts[2].strip());
    }
}
