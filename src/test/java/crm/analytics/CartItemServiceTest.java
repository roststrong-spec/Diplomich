package crm.analytics;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


import crm.core.model.CartItem;
import crm.core.model.Product;

class CartItemServiceTest {

    @Test
    void testCalculateSelectedServicesPrice_Success() {
        // 1. Підготовка даних під конструктор Product:
        // (long id, String name, String category, String brand, double price, double purchasePrice, int stock, int minStock)
        Product product = new Product(
                1L, "Ноутбук", "DIG", "Asus", 30000.0, 25000.0, 10, 2
        );

        // Створюємо позицію в кошику (1 ноутбук за ціною 30000.0)
        CartItem cartItem = new CartItem(product, 1, 30000.0);

        // 2. Додаємо супутні послуги у текстовому форматі програми
        cartItem.getServicesStringList().add("Встановлення ОС (+1500 ₴)");
        cartItem.getServicesStringList().add("Розширена гарантія (+2500 ₴)");

        // 3. Виклик методу парсингу ціни послуг
        double servicesPrice = cartItem.calculateSelectedServicesPrice();

        // 4. Перевірка результату: 1500 + 2500 = 4000.0
        assertEquals(4000.0, servicesPrice, 0.001, "Алгоритм парсингу та підрахунку вартості послуг помилився!");
    }

    @Test
    void testCalculateSelectedServicesPrice_WithInvalidFormatting() {
        // Тест на стійкість до некоректного формату рядків
        Product product = new Product(
                2L, "Мишка", "ACC", "Logitech", 1000.0, 800.0, 20, 5
        );
        CartItem cartItem = new CartItem(product, 1, 1000.0);

        // Додаємо рядки з битим форматом, які метод має безпечно проігнорувати (через твій try-catch)
        cartItem.getServicesStringList().add("Просто якась послуга без ціни");
        cartItem.getServicesStringList().add("Помилковий формат (+триста ₴)");

        double servicesPrice = cartItem.calculateSelectedServicesPrice();

        // Очікуємо 0.0, бо метод завдяки блоку try-catch не повинен впасти
        assertEquals(0.0, servicesPrice, 0.001, "Метод впав або некоректно обробив невалідний рядок");
    }
}