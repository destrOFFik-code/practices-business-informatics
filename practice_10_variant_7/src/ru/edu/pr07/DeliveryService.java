package ru.edu.pr07;

import java.util.Objects;

public class DeliveryService {
    private final DeliveryPolicyFactory factory;

    public DeliveryService(DeliveryPolicyFactory factory) {
        this.factory = Objects.requireNonNull(factory, "Требуется фабрика способов доставки");
    }

    public double calculate(DeliveryRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Заявка на доставку не указана");
        }
        DeliveryPolicy policy = factory.get(request.type());
        validateParameters(request);
        if (!policy.supports(request)) {
            throw new IllegalArgumentException(
                    "Доставка " + request.type() + " невозможна при указанных расстоянии, весе и сумме заказа");
        }
        return policy.calculateCost(request);
    }

    private static void validateParameters(DeliveryRequest request) {
        if (!Double.isFinite(request.distanceKm()) || request.distanceKm() < 0) {
            throw new IllegalArgumentException("Расстояние должно быть конечным неотрицательным числом");
        }
        if (!Double.isFinite(request.weightKg()) || request.weightKg() <= 0) {
            throw new IllegalArgumentException("Вес должен быть конечным числом больше нуля");
        }
        if (!Double.isFinite(request.orderAmount()) || request.orderAmount() <= 0) {
            throw new IllegalArgumentException("Сумма заказа должна быть конечным числом больше нуля");
        }
    }
}
