package ru.edu.pr09;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SalesAnalyticsService {
    public static final double LARGE_SALE_THRESHOLD = 40;

    private static final Comparator<Sale> BY_AMOUNT_THEN_ID = Comparator
            .comparingDouble(Sale::amount).reversed()
            .thenComparing(Sale::id);

    public List<Sale> topSales(List<Sale> sales, int limit) {
        return topSales(sales, LARGE_SALE_THRESHOLD, limit);
    }

    public List<Sale> topSales(List<Sale> sales, double min, int limit) {
        if (!Double.isFinite(min) || min < 0) {
            throw new IllegalArgumentException("Порог должен быть конечным неотрицательным числом");
        }
        if (limit <= 0) {
            return List.of();
        }

        double minimum = Math.max(LARGE_SALE_THRESHOLD, min);
        return streamOf(sales)
                .filter(sale -> sale.amount() >= minimum)
                .sorted(BY_AMOUNT_THEN_ID)
                .limit(limit)
                .toList();
    }

    public Optional<Sale> maxSale(List<Sale> sales) {
        return streamOf(sales).min(BY_AMOUNT_THEN_ID);
    }

    public Map<String, Double> totalsByManager(List<Sale> sales) {
        return streamOf(sales).collect(Collectors.groupingBy(
                Sale::manager, TreeMap::new, Collectors.summingDouble(Sale::amount)));
    }

    public double averageByRegion(List<Sale> sales, String region) {
        if (region == null || region.isBlank()) {
            return 0.0;
        }
        return streamOf(sales)
                .filter(sale -> region.equals(sale.region()))
                .mapToDouble(Sale::amount)
                .average()
                .orElse(0.0);
    }

    private static Stream<Sale> streamOf(List<Sale> sales) {
        return sales == null ? Stream.empty() : sales.stream();
    }
}
