package ru.edu.pr09;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Main {
    private static final String HEADER = "id;manager;region;amount";
    private static final int TOP_LIMIT = 5;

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

        try {
            printAnalytics(readSales(Path.of(filename)));
        } catch (IOException | IllegalArgumentException ex) {
            System.err.println("Ошибка чтения CSV: " + ex.getMessage());
        }
    }

    private static List<Sale> readSales(Path file) throws IOException {
        List<Sale> sales = new ArrayList<>();
        try (BufferedReader input = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String header = input.readLine();
            if (header != null && header.startsWith("\uFEFF")) {
                header = header.substring(1);
            }
            if (!HEADER.equals(header)) {
                throw new IOException("Ожидался заголовок " + HEADER);
            }

            int row = 1;
            for (String line; (line = input.readLine()) != null;) {
                row++;
                try {
                    sales.add(Sale.parse(line));
                } catch (IllegalArgumentException ex) {
                    System.out.printf("Строка %d: %s%n", row, ex.getMessage());
                }
            }
        }
        return sales;
    }

    private static void printAnalytics(List<Sale> sales) {
        SalesAnalyticsService analytics = new SalesAnalyticsService();
        System.out.println("Крупные продажи, до " + TOP_LIMIT + " записей");
        for (Sale sale : analytics.topSales(sales, TOP_LIMIT)) {
            System.out.printf(Locale.ROOT, "%s -> %.2f%n", sale.id(), sale.amount());
        }
        String maximum = analytics.maxSale(sales)
                .map(sale -> String.format(Locale.ROOT, "%s -> %.2f", sale.id(), sale.amount()))
                .orElse("продаж нет");
        System.out.println("Максимальная продажа: " + maximum);
        System.out.println("Итоги по менеджерам");
        analytics.totalsByManager(sales).forEach((manager, total) ->
                System.out.printf(Locale.ROOT, "%s -> %.2f%n", manager, total));
        System.out.println("Средние суммы по регионам");
        for (String region : sales.stream().map(Sale::region).distinct().sorted().toList()) {
            System.out.printf(Locale.ROOT, "%s -> %.2f%n", region, analytics.averageByRegion(sales, region));
        }
    }
}
