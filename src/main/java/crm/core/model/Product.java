package crm.core.model;

public class Product {
    private long id;
    private String name;
    private String brand;
    private String category;
    private double price;
    private double purchasePrice;
    private int stockQuantity;
    private int reservedQuantity;


    private String abcCategory;
    private int centralStockQuantity;


    public Product(long id, String name, String brand, String category, double price, double purchasePrice, int stockQuantity, int reservedQuantity) {
        this.id = id;
        this.name = name;
        this.brand = brand;
        this.category = category;
        this.price = price;
        this.purchasePrice = purchasePrice;
        this.stockQuantity = stockQuantity;
        this.reservedQuantity = reservedQuantity;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public double getPurchasePrice() {
        return purchasePrice;
    }

    public void setPurchasePrice(double purchasePrice) {
        this.purchasePrice = purchasePrice;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public int getReservedQuantity() {
        return reservedQuantity;
    }

    public void setReservedQuantity(int reservedQuantity) {
        this.reservedQuantity = reservedQuantity;
    }

    public String getAbcCategory() {
        return abcCategory;
    }

    public void setAbcCategory(String abcCategory) {
        this.abcCategory = abcCategory;
    }

    public int getCentralStockQuantity() {
        return centralStockQuantity;
    }

    public void setCentralStockQuantity(int centralStockQuantity) {
        this.centralStockQuantity = centralStockQuantity;
    }
}