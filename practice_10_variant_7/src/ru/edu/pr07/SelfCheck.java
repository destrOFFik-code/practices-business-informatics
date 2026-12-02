package ru.edu.pr07;

public class SelfCheck {
    private static final DeliveryService SERVICE = new DeliveryService(new DeliveryPolicyFactory());

    public static void main(String[] args) {
        expectCost("STANDARD;12;4.5;12000", 230);
        expectCost("STANDARD;30;20;0.01", 500);
        expectError("STANDARD;30.01;20;1000", "Доставка STANDARD невозможна");
        expectError("STANDARD;30;20.01;1000", "Доставка STANDARD невозможна");
        expectCost("EXPRESS;5;1.2;4000", 250);
        expectCost("EXPRESS;15;5;1000", 550);
        expectError("EXPRESS;15.01;5;1000", "Доставка EXPRESS невозможна");
        expectError("EXPRESS;15;5.01;1000", "Доставка EXPRESS невозможна");
        expectError("EXPRESS;1;1;999.99", "Доставка EXPRESS невозможна");
        expectCost("PICKUP;0;10;8000", 0);
        expectError("PICKUP;0.01;10;8000", "Доставка PICKUP невозможна");
        expectError("PICKUP;0;0;8000", "Вес должен быть");
        expectCost("ECONOMY;0.5;3;2000", 20);
        expectCost("ECONOMY;2,5;3;2000", 100);
        expectCost("ECONOMY;100;15;2000", 4000);
        expectError("ECONOMY;0;3;2000", "Доставка ECONOMY невозможна");
        expectError("ECONOMY;100.01;15;2000", "Доставка ECONOMY невозможна");
        expectError("ECONOMY;100;15.01;2000", "Доставка ECONOMY невозможна");
        expectError("ECONOMY;-1;3;2000", "Расстояние должно быть");
        expectError("ECONOMY;;3;2000", "Пустое поле");
        expectError("EXPRESS;abc;1;2000", "Неверный формат поля: расстояние");
        expectError("DRONE;1;1;2000", "Неизвестный способ доставки");
        expectError("STANDARD;1;1", "Ожидалось 4 поля");
        expectError("STANDARD;NaN;4;1000", "Расстояние должно быть");
        expectError("EXPRESS;5;1;Infinity", "Сумма заказа должна быть");
        expectError("STANDARD;5;1;0", "Сумма заказа должна быть");
        expectError("отсутствующая заявка", () -> SERVICE.calculate(null), "Заявка на доставку не указана");
        expectError("отсутствующий способ доставки",
                () -> SERVICE.calculate(new DeliveryRequest(null, 5, 1, 2000)), "Способ доставки не указан");
        System.out.println("PASS");
    }

    private static void expectCost(String line, double expected) {
        double actual = SERVICE.calculate(Main.parse(line));
        if (Double.compare(actual, expected) != 0) {
            throw new AssertionError(line + ": ожидалось " + expected + ", получено " + actual);
        }
        System.out.println("OK — " + line);
    }

    private static void expectError(String line, String expected) {
        expectError(line, () -> SERVICE.calculate(Main.parse(line)), expected);
    }

    private static void expectError(String test, Runnable operation, String expected) {
        try {
            operation.run();
        } catch (IllegalArgumentException ex) {
            if (!ex.getMessage().contains(expected)) {
                throw new AssertionError(test + ": " + ex.getMessage(), ex);
            }
            System.out.println("OK — " + test);
            return;
        }
        throw new AssertionError("Ожидался отказ: " + test);
    }
}
