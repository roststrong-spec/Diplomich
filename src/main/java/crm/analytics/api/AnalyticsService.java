package crm.analytics.api;

import crm.core.model.Order;
import java.util.List;
import java.util.Map;

public interface AnalyticsService {
    double calculateTotalRevenue(List<Order> orders);
    double calculateNetProfit(List<Order> orders);
    double calculateAverageOrderValue(List<Order> orders);
    Map<String, Double> calculateRevenueByCategory(List<Order> orders);
    Map<String, Double> calculateRevenueByBrand(List<Order> orders);
    Map<String, String> performABCOnCategories(List<Order> orders);
}