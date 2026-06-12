package crm.analytics;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import crm.analytics.api.AnalyticsService;
import crm.analytics.impl.AnalyticsServiceImpl;
import crm.core.model.Order;

class ComprehensiveAnalyticsTest {

    private final AnalyticsService analyticsService = new AnalyticsServiceImpl();

    @Test
    void testEndToEndAnalyticsReport() {
        // 1. Створюємо комплексну вибірку замовлень за день
        Order o1 = new Order(1L, 101L, "iPhone 15", "DIG", "Apple", 1, 40000.0, 32000.0, LocalDate.now(), true, false, "", 0.0);
        Order o2 = new Order(2L, 102L, "MacBook Pro", "DIG", "Apple", 1, 70000.0, 58000.0, LocalDate.now(), true, false, "", 0.0);
        Order o3 = new Order(3L, 103L, "Galaxy S24", "DIG", "Samsung", 1, 35000.0, 28000.0, LocalDate.now(), true, false, "", 0.0);

        List<Order> dayOrders = List.of(o1, o2, o3);

        // 2. Викликаємо комплекс розрахунків
        double totalRevenue = analyticsService.calculateTotalRevenue(dayOrders);
        double avgOrder = analyticsService.calculateAverageOrderValue(dayOrders);
        Map<String, Double> revenueByBrand = analyticsService.calculateRevenueByBrand(dayOrders);

        // 3. Комплексна наскрізна перевірка (Assertion)
        // Загальний виторг: 40k + 70k + 35k = 145 000.0
        assertEquals(145000.0, totalRevenue, 0.001);

        // Середній чек: 145k / 3 = 48333.333
        assertEquals(48333.333, avgOrder, 0.001);

        // Перевірка групування по брендах
        assertNotNull(revenueByBrand, "Мапа брендів не повинна бути null");
        assertEquals(110000.0, revenueByBrand.get("Apple"), 0.001, "Виторг по Apple пораховано невірно");
        assertEquals(35000.0, revenueByBrand.get("Samsung"), 0.001, "Виторг по Samsung пораховано невірно");
    }
}