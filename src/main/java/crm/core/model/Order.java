package crm.core.model;

import java.time.LocalDate;

public class Order {
    private Long id;
    private Long productId;
    private String productName;
    private String category;
    private String brand;
    private int quantity;
    private double price;
    private double purchasePrice;
    private LocalDate orderDate;

    // Нові поля для диплому
    private boolean isPaid;
    private boolean needsDelivery;
    private String deliveryAddress;
    private double discountApplied;
    private String paymentMethod;
    public Order() {}

    public Order(Long id, Long productId, String productName, String category, String brand, int quantity, double price, double purchasePrice, LocalDate orderDate, boolean isPaid, boolean needsDelivery, String deliveryAddress, double discountApplied) {
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.brand = brand;
        this.quantity = quantity;
        this.price = price;
        this.purchasePrice = purchasePrice;
        this.orderDate = orderDate;
        this.isPaid = isPaid;
        this.needsDelivery = needsDelivery;
        this.deliveryAddress = deliveryAddress;
        this.discountApplied = discountApplied;
    }

    public Long getId() { return id; }
    public Long getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getCategory() { return category; }
    public String getBrand() { return brand; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public double getPurchasePrice() { return purchasePrice; }
    public LocalDate getOrderDate() { return orderDate; }
    public boolean isPaid() { return isPaid; }
    public boolean isNeedsDelivery() { return needsDelivery; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public double getDiscountApplied() { return discountApplied; }
    public String getPaymentMethod() { return paymentMethod; }

    public void setId(Long id) { this.id = id; }
    public void setProductId(Long productId) { this.productId = productId; }
    public void setProductName(String productName) { this.productName = productName; }
    public void setCategory(String category) { this.category = category; }
    public void setBrand(String brand) { this.brand = brand; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setPrice(double price) { this.price = price; }
    public void setPurchasePrice(double purchasePrice) { this.purchasePrice = purchasePrice; }
    public void setOrderDate(LocalDate orderDate) { this.orderDate = orderDate; }
    public void setPaid(boolean paid) { isPaid = paid; }
    public void setNeedsDelivery(boolean needsDelivery) { this.needsDelivery = needsDelivery; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
    public void setDiscountApplied(double discountApplied) { this.discountApplied = discountApplied; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
}