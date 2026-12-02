package ru.edu.pr06;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class SelfCheck {
    public static void main(String[] args) {
        Warehouse warehouse = new Warehouse();
        StockItem notebook = new StockItem("NB-01", "Notebook", Category.COMPUTER, 12);
        warehouse.addItem(notebook);
        warehouse.addItem(new StockItem("PC-01", "Desktop", Category.COMPUTER, 60));
        warehouse.addItem(new StockItem("MN-01", "Monitor", Category.DISPLAY, 0));

        verify("нулевой начальный остаток допустим",
                warehouse.totalsByCategory().get(Category.DISPLAY) == 0L);
        warehouse.receive(" NB-01 ", 39);
        verify("приход пополняет запас ниже резерва", quantity(warehouse) == 51);
        warehouse.issue("NB-01", 10);
        verify("выдача с остатком 41", quantity(warehouse) == 41);
        warehouse.issue("NB-01", 1);
        verify("выдача с остатком ровно 40", quantity(warehouse) == 40);

        List<StockMovement> expected = List.of(
                new StockMovement("NB-01", MovementType.RECEIVE, 39),
                new StockMovement("NB-01", MovementType.ISSUE, 10),
                new StockMovement("NB-01", MovementType.ISSUE, 1));
        verify("журнал хранит успешные операции по порядку", warehouse.getMovements().equals(expected));

        reject("выдача с остатком 39", () -> warehouse.issue("NB-01", 1));
        reject("выдача сверх запаса", () -> warehouse.issue("NB-01", 41));
        reject("выдача нуля", () -> warehouse.issue("NB-01", 0));
        reject("отрицательный приход", () -> warehouse.receive("NB-01", -1));
        reject("пустой код", () -> warehouse.receive(" ", 1));
        reject("неизвестный код", () -> warehouse.receive("X", 1));
        reject("повтор кода с пробелами",
                () -> warehouse.addItem(new StockItem(" NB-01 ", "Дубликат", Category.NETWORK, 45)));
        reject("отрицательный начальный остаток",
                () -> new StockItem("X", "Item", Category.COMPUTER, -1));
        reject("отсутствующая категория", () -> new StockItem("X", "Item", null, 0));
        reject("дробное количество", () -> Main.quantity("2.5"));
        reject("число вне диапазона int", () -> Main.quantity("2147483648"));
        verify("отказы сохраняют остаток и журнал",
                quantity(warehouse) == 40 && warehouse.getMovements().equals(expected));

        List<StockItem> found = warehouse.findByCategory(Category.COMPUTER);
        verify("поиск возвращает две позиции нужной категории", found.size() == 2);
        found.forEach(item -> item.increase(1));
        found.clear();
        notebook.increase(1);
        warehouse.getMovements().clear();
        Set<String> codes = warehouse.codes();
        verify("Set содержит уникальные коды", codes.equals(Set.of("NB-01", "PC-01", "MN-01")));
        codes.clear();
        Map<Category, Long> totals = warehouse.totalsByCategory();
        verify("сводка суммирует позиции одной категории",
                totals.equals(Map.of(Category.COMPUTER, 100L, Category.DISPLAY, 0L)));
        totals.clear();
        verify("выданные коллекции и карточки изолированы от склада",
                quantity(warehouse) == 40 && warehouse.findByCategory(Category.COMPUTER).size() == 2
                        && warehouse.codes().size() == 3 && warehouse.getMovements().equals(expected)
                        && warehouse.totalsByCategory().get(Category.COMPUTER) == 100L);

        StockItem sameCode = new StockItem("NB-01", "Другое название", Category.NETWORK, 2);
        verify("равенство и хеш зависят от кода",
                notebook.equals(sameCode) && notebook.hashCode() == sameCode.hashCode());

        warehouse.addItem(new StockItem("LARGE", "Large", Category.COMPUTER, Integer.MAX_VALUE - 1));
        warehouse.receive("LARGE", 1);
        verify("остаток Integer.MAX_VALUE допустим, сводка использует long",
                warehouse.totalsByCategory().get(Category.COMPUTER) == (long) Integer.MAX_VALUE + 100);
        int movementCount = warehouse.getMovements().size();
        reject("переполнение остатка", () -> warehouse.receive("LARGE", 1));
        verify("переполнение не меняет остаток и журнал",
                warehouse.totalsByCategory().get(Category.COMPUTER) == (long) Integer.MAX_VALUE + 100
                        && warehouse.getMovements().size() == movementCount);

        System.out.println("PASS");
    }

    private static int quantity(Warehouse warehouse) {
        return warehouse.findByCategory(Category.COMPUTER).stream()
                .filter(item -> item.getCode().equals("NB-01"))
                .findFirst().orElseThrow().getQuantity();
    }

    private static void reject(String name, Runnable operation) {
        try {
            operation.run();
        } catch (IllegalArgumentException ex) {
            System.out.println("OK — " + name);
            return;
        }
        throw new AssertionError("Ожидался отказ: " + name);
    }

    private static void verify(String name, boolean correct) {
        if (!correct) {
            throw new AssertionError(name);
        }
        System.out.println("OK — " + name);
    }
}
