package ru.edu.pr07;

public class PickupPolicy implements DeliveryPolicy {
    @Override
    public boolean supports(DeliveryRequest request) {
        return request.distanceKm() == 0
                && Double.isFinite(request.weightKg()) && request.weightKg() > 0
                && Double.isFinite(request.orderAmount()) && request.orderAmount() > 0;
    }

    @Override
    public double calculateCost(DeliveryRequest request) {
        return 0;
    }
}
