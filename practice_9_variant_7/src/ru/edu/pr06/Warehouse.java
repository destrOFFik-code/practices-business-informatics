package ru.edu.pr06;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Warehouse {
    private static final int MIN_RESERVE = 40;

    private final Map<String, StockItem> items = new HashMap<>();
    private final List<StockMovement> movements = new ArrayList<>();

    public void addItem(StockItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Карточка обязательна");
        }
        if (items.putIfAbsent(item.getCode(), item.copy()) != null) {
            throw new IllegalArgumentException("Код уже зарегистрирован: " + item.getCode());
        }
    }

    public void receive(String code, int amount) {
        StockItem item = require(code);
        item.increase(amount);
        movements.add(new StockMovement(item.getCode(), MovementType.RECEIVE, amount));
    }

    public void issue(String code, int amount) {
        StockItem item = require(code);
        StockItem.validateAmount(amount);
        int remaining = item.getQuantity() - amount;
        if (remaining < 0) {
            throw new IllegalArgumentException("Недостаточно единиц для выдачи");
        }
        if (remaining < MIN_RESERVE) {
            throw new IllegalArgumentException("После выдачи должно остаться не меньше " + MIN_RESERVE);
        }
        item.decrease(amount);
        movements.add(new StockMovement(item.getCode(), MovementType.ISSUE, amount));
    }

    public List<StockItem> findByCategory(Category category) {
        List<StockItem> result = new ArrayList<>();
        for (StockItem item : items.values()) {
            if (item.getCategory() == category) {
                result.add(item.copy());
            }
        }
        return result;
    }

    public Map<Category, Long> totalsByCategory() {
        Map<Category, Long> totals = new EnumMap<>(Category.class);
        for (StockItem item : items.values()) {
            totals.merge(item.getCategory(), (long) item.getQuantity(), Long::sum);
        }
        return totals;
    }

    public Set<String> codes() {
        return new HashSet<>(items.keySet());
    }

    public List<StockMovement> getMovements() {
        return new ArrayList<>(movements);
    }

    private StockItem require(String code) {
        String key = StockItem.requiredText(code, "Инвентарный код");
        StockItem item = items.get(key);
        if (item == null) {
            throw new IllegalArgumentException("Позиция не найдена: " + key);
        }
        return item;
    }
}
