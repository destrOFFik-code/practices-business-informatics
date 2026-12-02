package ru.edu.pr06;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Locale;

public class Main {
    public static void main(String[] args) throws IOException {
        if (args.length != 0 && (args.length != 2 || !args[0].equals("--file"))) {
            System.err.println("Использование: Main [--file путь-к-csv]");
            return;
        }

        Warehouse warehouse = new Warehouse();
        if (args.length == 2) {
            loadCards(warehouse, args[1]);
        }
        System.out.println("Команды: add код;название;категория;остаток, receive код;количество,");
        System.out.println("issue код;количество, find категория, totals, codes, movements, exit");

        try (BufferedReader input = new BufferedReader(
                new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
            for (String line; (line = input.readLine()) != null;) {
                line = line.strip();
                if (line.equals("exit")) {
                    break;
                }
                if (!line.isEmpty()) {
                    try {
                        execute(warehouse, line);
                    } catch (IllegalArgumentException ex) {
                        System.out.println("Ошибка: " + ex.getMessage());
                    }
                }
            }
        }
    }

    private static void loadCards(Warehouse warehouse, String path) {
        try (BufferedReader input = Files.newBufferedReader(Path.of(path), StandardCharsets.UTF_8)) {
            String header = input.readLine();
            if (!"code;name;category;quantity".equals(header)) {
                throw new IllegalArgumentException("Ожидается заголовок code;name;category;quantity");
            }
            int row = 1;
            for (String line; (line = input.readLine()) != null;) {
                row++;
                if (!line.isBlank()) {
                    try {
                        warehouse.addItem(parseCard(line));
                    } catch (IllegalArgumentException ex) {
                        System.err.println(path + ":" + row + ": " + ex.getMessage());
                    }
                }
            }
        } catch (IOException | IllegalArgumentException ex) {
            System.err.println("Ошибка загрузки CSV: " + ex.getMessage());
        }
    }

    private static void execute(Warehouse warehouse, String line) {
        String[] parts = line.split("\\s+", 2);
        String data = parts.length == 2 ? parts[1] : "";
        switch (parts[0]) {
            case "add" -> {
                warehouse.addItem(parseCard(data));
                System.out.println("Карточка добавлена");
            }
            case "receive", "issue" -> {
                String[] fields = fields(data, 2);
                int amount = quantity(fields[1]);
                if (parts[0].equals("receive")) {
                    warehouse.receive(fields[0], amount);
                } else {
                    warehouse.issue(fields[0], amount);
                }
                System.out.println("Операция записана");
            }
            case "find" -> warehouse.findByCategory(category(data)).stream()
                    .sorted(Comparator.comparing(StockItem::getCode))
                    .forEach(item -> System.out.printf("%s; %s; %s; %d%n",
                            item.getCode(), item.getName(), item.getCategory(), item.getQuantity()));
            case "totals" -> System.out.println(warehouse.totalsByCategory());
            case "codes" -> warehouse.codes().stream().sorted().forEach(System.out::println);
            case "movements" -> warehouse.getMovements().forEach(System.out::println);
            default -> throw new IllegalArgumentException("Неизвестная команда: " + parts[0]);
        }
    }

    private static StockItem parseCard(String data) {
        String[] fields = fields(data, 4);
        return new StockItem(fields[0], fields[1], category(fields[2]), quantity(fields[3]));
    }

    private static String[] fields(String data, int count) {
        String[] fields = data.split(";", -1);
        if (fields.length != count) {
            throw new IllegalArgumentException("Ожидается " + count + " поля с разделителем ';'");
        }
        return fields;
    }

    private static Category category(String value) {
        try {
            return Category.valueOf(value.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Неизвестная категория: " + value);
        }
    }

    static int quantity(String value) {
        try {
            return Integer.parseInt(value.strip());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Количество должно быть целым числом", ex);
        }
    }
}
