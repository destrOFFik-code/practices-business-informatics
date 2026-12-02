package ru.edu.pr06;

public final class StockItem {
    private final String code;
    private final String name;
    private final Category category;
    private int quantity;

    public StockItem(String code, String name, Category category, int quantity) {
        this.code = requiredText(code, "Инвентарный код");
        this.name = requiredText(name, "Название");
        if (category == null) {
            throw new IllegalArgumentException("Категория обязательна");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("Начальный остаток должен быть неотрицательным");
        }
        this.category = category;
        this.quantity = quantity;
    }

    public void increase(int amount) {
        validateAmount(amount);
        if (amount > Integer.MAX_VALUE - quantity) {
            throw new IllegalArgumentException("Превышен максимальный остаток позиции");
        }
        quantity += amount;
    }

    public void decrease(int amount) {
        validateAmount(amount);
        if (amount > quantity) {
            throw new IllegalArgumentException("Недостаточно единиц для выдачи");
        }
        quantity -= amount;
    }

    static void validateAmount(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Количество операции должно быть больше нуля");
        }
    }

    static String requiredText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " — обязательное поле");
        }
        return value.strip();
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public Category getCategory() {
        return category;
    }

    public int getQuantity() {
        return quantity;
    }

    StockItem copy() {
        return new StockItem(code, name, category, quantity);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof StockItem item && code.equals(item.code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }
}
