package ru.edu.pr09;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SelfCheck {
    public static void main(String[] args) {
        SalesAnalyticsService service = new SalesAnalyticsService();
        List<Sale> sales = new ArrayList<>(List.of(
                Sale.parse("S2;Иванов;Центр;40"),
                Sale.parse("S0;Иванов;Центр;39.99"),
                Sale.parse("S1;Петрова;Север;40"),
                Sale.parse("S9;Иванов;Центр;50"),
                Sale.parse("S8;Смирнова;Север;50"),
                Sale.parse("S3;Петрова;Север;40.01"),
                Sale.parse("S4;Петрова;Север;0")
        ));
        List<Sale> original = List.copyOf(sales);

        verify(ids(service.topSales(sales, 10)).equals(List.of("S8", "S9", "S3", "S1", "S2")),
                "порог включает 40 и исключает 39.99, равные суммы сортируются по id");
        verify(ids(service.topSales(sales, 0, 10)).equals(ids(service.topSales(sales, 10))),
                "запрошенный минимум ниже 40 сохраняет порог варианта");
        verify(ids(service.topSales(sales, 40.01, 10)).equals(List.of("S8", "S9", "S3")),
                "дополнительный минимум 40.01 включён");
        verify(ids(service.topSales(sales, 2)).equals(List.of("S8", "S9")),
                "положительный лимит применяется после сортировки");
        verify(service.topSales(sales, 0).isEmpty() && service.topSales(sales, -1).isEmpty(),
                "нулевой и отрицательный лимиты дают пустой список");
        verify(service.topSales(sales, 51, 10).isEmpty(), "нет продаж выше заданного минимума");
        verify(service.maxSale(sales).orElseThrow().id().equals("S8"),
                "максимум при равной сумме выбирает меньший id");
        verify(service.maxSale(List.of()).isEmpty() && service.maxSale(null).isEmpty(),
                "максимум пустого списка возвращает Optional.empty");
        verify(service.maxSale(List.of(sales.get(1))).orElseThrow().amount() == 39.99,
                "поиск максимума учитывает продажи ниже порога");

        Map<String, Double> totals = service.totalsByManager(sales);
        verify(totals.size() == 3 && Math.abs(totals.get("Иванов") - 129.99) < 1e-9
                        && Math.abs(totals.get("Петрова") - 80.01) < 1e-9
                        && totals.get("Смирнова") == 50.0,
                "группировка суммирует все продажи менеджеров");
        totals.clear();
        Map<String, Double> emptyTotals = service.totalsByManager(List.of());
        emptyTotals.put("Проверка", 1.0);
        verify(service.totalsByManager(sales).size() == 3 && service.totalsByManager(List.of()).isEmpty(),
                "каждый вызов группировки возвращает независимую карту");
        verify(Math.abs(service.averageByRegion(sales, "Север") - 32.5025) < 1e-9
                        && service.averageByRegion(sales, "Неизвестный") == 0.0,
                "среднее по региону и результат для отсутствующего региона");
        verify(sales.equals(original), "исходный изменяемый список сохранил состав и порядок");
        verify(Sale.parse("S4;Петрова;Север;0").amount() == 0.0, "нулевая сумма допустима");

        reject("отрицательная сумма", () -> Sale.parse("S5;Иванов;Центр;-0.01"));
        reject("нечисловая сумма", () -> Sale.parse("S6;Иванов;Центр;abc"));
        reject("пустой менеджер", () -> Sale.parse("S7;;Север;41"));
        reject("недостающее поле", () -> Sale.parse("S7;Петрова;Север"));
        reject("бесконечная сумма", () -> Sale.parse("S10;Смирнова;Север;Infinity"));
        reject("некорректный порог", () -> service.topSales(sales, Double.NaN, 5));
        System.out.println("PASS");
    }

    private static List<String> ids(List<Sale> sales) {
        return sales.stream().map(Sale::id).toList();
    }

    private static void reject(String title, Runnable operation) {
        try {
            operation.run();
        } catch (IllegalArgumentException ex) {
            System.out.println("OK — " + title);
            return;
        }
        throw new AssertionError("Ожидался отказ: " + title);
    }

    private static void verify(boolean condition, String title) {
        if (!condition) {
            throw new AssertionError(title);
        }
        System.out.println("OK — " + title);
    }
}
