package crm.analytics;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


import crm.analytics.api.AnalyticsService;
import crm.analytics.impl.AnalyticsServiceImpl;
import crm.core.model.Order;

class AnalyticsServiceTest {

    // Створюємо екземпляр реалізації сервісу
    private final AnalyticsService analyticsService = new AnalyticsServiceImpl();

    @Test
    void testAnalyticsCalculations_Success() {
        // 1. Підготовка тестових даних (2 замовлення: одне на 5000 грн, друге на 10000 грн)
        Order o1 = new Order(
                1L, 101L, "Смартфон", "DIG", "Samsung",
                1, 5000.0, 4000.0, LocalDate.now(),
                true, false, "", 0.0
        );

        Order o2 = new Order(
                2L, 102L, "Навушники", "ACC", "Apple",
                1, 10000.0, 8000.0, LocalDate.now(),
                true, false, "", 0.0
        );

        List<Order> mockOrders = List.of(o1, o2);

        // 2. Виклик  методів з інтерфейсу
        double totalRevenue = analyticsService.calculateTotalRevenue(mockOrders);
        double averageOrder = analyticsService.calculateAverageOrderValue(mockOrders);

        // 3. Перевірка математичної коректності результатів
        // Очікуємо загальний виторг: 5000 + 10000 = 15000
        assertEquals(15000.0, totalRevenue, 0.001, "Загальний виторг пораховано некоректно");

        // Очікуємо середній чек: 15000 / 2 замовлення = 7500
        assertEquals(7500.0, averageOrder, 0.001, "Середній чек пораховано некоректно");
    }

    @Test
    void testAnalyticsCalculations_EmptyData() {
        // Перевірка стійкості методів до порожніх списків замовлень (захист від Crash системи)
        double totalRevenue = analyticsService.calculateTotalRevenue(new ArrayList<>());
        double averageOrder = analyticsService.calculateAverageOrderValue(new ArrayList<>());

        assertEquals(0.0, totalRevenue, "При порожньому списку виторг має бути 0.0");
        assertEquals(0.0, averageOrder, "При порожньому списку середній чек має бути 0.0");
    }
}