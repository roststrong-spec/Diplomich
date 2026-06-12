package crm.database.impl;

import crm.core.model.Product;
import crm.database.api.DatabaseConfig;
import crm.database.api.ProductRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductRepositoryImpl implements ProductRepository {

    @Override
    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();

        String query = "SELECT p.id, p.name, p.brand, p.category, p.price, p.purchase_price, p.abc_category, p.central_stock_quantity, " +
                "COALESCE((SELECT SUM(ri.quantity) FROM receipt_items ri " +
                "          JOIN receipts r ON ri.receipt_id = r.id " +
                "          WHERE ri.product_id = p.id AND r.status = 'SUBMITTED'), 0) AS reserved_stock, " +
                "(p.stock_quantity - COALESCE(" +
                "  (SELECT SUM(ri.quantity) FROM receipt_items ri " +
                "   JOIN receipts r ON ri.receipt_id = r.id " +
                "   WHERE ri.product_id = p.id AND r.status = 'SUBMITTED')" +
                " , 0)) AS available_stock " +
                "FROM products p ORDER BY p.id ASC";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                // Створюємо об'єкт Product зі стандартними параметрами
                Product product = new Product(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getString("brand"),
                        rs.getString("category"),
                        rs.getDouble("price"),
                        rs.getDouble("purchase_price"),
                        rs.getInt("available_stock"),
                        rs.getInt("reserved_stock")
                );

                // ⚡ Встановлюємо категорію маржинальності (ABC)
                product.setAbcCategory(rs.getString("abc_category"));

                product.setCentralStockQuantity(rs.getInt("central_stock_quantity"));

                products.add(product);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }

}