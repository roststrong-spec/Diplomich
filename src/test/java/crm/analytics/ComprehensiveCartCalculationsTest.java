package crm.analytics;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import crm.core.model.CartItem;
import crm.core.model.Product;

class ComprehensiveCartCalculationsTest {

    @Test
    void testTotalCartItemCostWithMultipleServicesAndQuantity() {
        // 1. Створюємо продукт (Ціна: 15000.0)
        Product product = new Product(
                5L, "Монітор 27", "DIG", "LG", 15000.0, 12000.0, 5, 1
        );

        // Кладемо в кошик 2 таких монітори
        CartItem cartItem = new CartItem(product, 2, 15000.0);

        // 2. Додаємо комплекс супутніх послуг
        cartItem.getServicesStringList().add("Додаткова гарантія 2 роки (+1200 ₴)");
        cartItem.getServicesStringList().add("Калібрування кольору матриці (+800 ₴)");

        // 3. Розрахунок вартості
        double baseProductTotal = cartItem.getTotalPrice(); // 15000 * 2 = 30000
        double servicesTotal = cartItem.calculateSelectedServicesPrice(); // 1200 + 800 = 2000

        // Фінальний наскрізний чек для клієнта
        double finalPriceForCustomer = baseProductTotal + servicesTotal;

        // 4. Перевірка інтеграційної математики кошика
        assertEquals(30000.0, baseProductTotal, 0.001, "Базова вартість товарів порахована некоректно");
        assertEquals(2000.0, servicesTotal, 0.001, "Вартість додаткових послуг розпарсена некоректно");
        assertEquals(32000.0, finalPriceForCustomer, 0.001, "Підсумкова сума позиції кошика порахована некоректно");
    }
}