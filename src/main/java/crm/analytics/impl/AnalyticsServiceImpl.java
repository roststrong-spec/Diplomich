package crm.analytics.impl;

import crm.core.model.Order;
import crm.analytics.api.AnalyticsService;

import java.util.*;
import java.util.stream.Collectors;

public class AnalyticsServiceImpl implements AnalyticsService {

    @Override
    public double calculateTotalRevenue(List<Order> orders) {
        return orders.stream().mapToDouble(o -> o.getPrice() * o.getQuantity()).sum();
    }

    @Override
    public double calculateNetProfit(List<Order> orders) {
        return orders.stream().mapToDouble(o -> (o.getPrice() - o.getPurchasePrice()) * o.getQuantity()).sum();
    }

    @Override
    public double calculateAverageOrderValue(List<Order> orders) {
        if (orders.isEmpty()) return 0;
        return calculateTotalRevenue(orders) / orders.size();
    }

    @Override
    public Map<String, Double> calculateRevenueByCategory(List<Order> orders) {
        return orders.stream().collect(Collectors.groupingBy(
                Order::getCategory,
                Collectors.summingDouble(o -> o.getPrice() * o.getQuantity())
        ));
    }

    @Override
    public Map<String, Double> calculateRevenueByBrand(List<Order> orders) {
        return orders.stream().collect(Collectors.groupingBy(
                Order::getBrand,
                Collectors.summingDouble(o -> o.getPrice() * o.getQuantity())
        ));
    }

    @Override
    public Map<String, String> performABCOnCategories(List<Order> orders) {
        Map<String, Double> revenueMap = calculateRevenueByCategory(orders);
        double totalRevenue = revenueMap.values().stream().mapToDouble(Double::doubleValue).sum();

        if (totalRevenue == 0) return new HashMap<>();

        // Сортуємо категорії за спаданням виручки
        List<Map.Entry<String, Double>> sorted = revenueMap.entrySet().stream()
                .sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()))
                .collect(Collectors.toList());

        Map<String, String> abcResult = new HashMap<>();
        double cumulativeShare = 0.0;

        for (Map.Entry<String, Double> entry : sorted) {
            cumulativeShare += (entry.getValue() / totalRevenue) * 100;
            if (cumulativeShare <= 80.0) {
                abcResult.put(entry.getKey(), "A (Топовий дохід)");
            } else if (cumulativeShare <= 95.0) {
                abcResult.put(entry.getKey(), "B (Середній попит)");
            } else {
                abcResult.put(entry.getKey(), "C (Низький пріоритет)");
            }
        }
        return abcResult;
    }
}