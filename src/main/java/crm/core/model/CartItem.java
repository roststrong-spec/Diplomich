package crm.core.model;

import javafx.scene.control.ToggleGroup;
import java.util.ArrayList;
import java.util.List;

public class CartItem {
    private Product product;
    private int quantity;
    private double price;

    // Зв'язка радіо-кнопок (Магазин/Склад) у поточному рядку таблиці
    private transient ToggleGroup toggleGroup;

    // Додаткові послуги, обрані для цієї одиниці товару
    private final List<String> servicesStringList = new ArrayList<>();

    public CartItem(Product product, int quantity, double price) {
        this.product = product;
        this.quantity = quantity;
        this.price = price;
    }

    public Product getProduct() {
        return product;
    }

    public String getProductName() {
        return product.getName();
    }

    public long getProductId() {
        return product.getId();
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public double getTotalPrice() {
        return price * quantity;
    }

    // Робота з ToggleGroup (UI)
    public ToggleGroup getToggleGroup() {
        return toggleGroup;
    }

    public void setToggleGroup(ToggleGroup toggleGroup) {
        this.toggleGroup = toggleGroup;
    }

    // Робота з супутніми послугами
    public List<String> getServicesStringList() {
        return servicesStringList;
    }

    public void updateServiceSelection(String serviceText, boolean isSelected) {
        if (isSelected) {
            if (!servicesStringList.contains(serviceText)) {
                servicesStringList.add(serviceText);
            }
        } else {
            servicesStringList.remove(serviceText);
        }
    }

    // Підрахунок загальної вартості обраних послуг
    public double calculateSelectedServicesPrice() {
        double total = 0.0;
        for (String s : servicesStringList) {
            try {
                // Парсинг вартості з формату "(+1400 ₴)"
                if (s.contains("(+")) {
                    String priceStr = s.split("\\(\\+")[1].replaceAll("[^0-9]", "").trim();
                    total += Double.parseDouble(priceStr);
                }
            } catch (Exception ignored) {
                // Захист від невірного форматування рядка
            }
        }
        return total;
    }
}