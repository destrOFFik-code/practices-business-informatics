package ru.edu.pr08;

import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) {
        String filename;
        if (args.length == 0) {
            filename = "data/sample.csv";
        } else if (args.length == 1 && !args[0].equals("--file")) {
            filename = args[0];
        } else if (args.length == 2 && args[0].equals("--file")) {
            filename = args[1];
        } else {
            System.err.println("Укажите путь: Main [--file] [путь к CSV]");
            return;
        }

        ClientImporter importer = new ClientImporter(new ClientRepository());
        try {
            ImportResult result = importer.importFile(Path.of(filename));
            System.out.printf("Принято: %d, отклонено: %d%n", result.accepted(), result.rejected());
            for (ImportError error : result.errors()) {
                System.out.printf("Строка %d: %s%n", error.lineNumber(), error.message());
            }
        } catch (NoSuchFileException ex) {
            System.err.println("Файл не найден: " + filename);
        } catch (IOException | InvalidPathException ex) {
            System.err.println("Ошибка импорта файла " + filename + ": " + ex.getMessage());
        }
    }
}
