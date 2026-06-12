package crm.database.impl;

import crm.core.model.Order;
import crm.core.model.Product;
import crm.core.model.Customer;
import crm.core.model.CartItem;
import crm.database.api.DatabaseConfig;
import crm.database.api.OrderRepository;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OrderRepositoryImpl implements OrderRepository {

    // Отримання базової історії замовлень для аналітики
    @Override
    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();
        String query = "SELECT o.id, o.product_id, p.name AS productName, p.category AS category, p.brand AS brand, o.quantity, o.price, o.purchase_price, o.order_date, o.is_paid, o.needs_delivery, o.delivery_address, o.discount_applied " +
                "FROM orders o JOIN products p ON o.product_id = p.id";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                orders.add(new Order(
                        rs.getLong("id"),
                        rs.getLong("product_id"),
                        rs.getString("productName"),
                        rs.getString("category"),
                        rs.getString("brand"),
                        rs.getInt("quantity"),
                        rs.getDouble("price"),
                        rs.getDouble("purchase_price"),
                        rs.getDate("order_date").toLocalDate(),
                        rs.getBoolean("is_paid"),
                        rs.getBoolean("needs_delivery"),
                        rs.getString("delivery_address"),
                        rs.getDouble("discount_applied")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    // Збереження поодинокого замовлення
    @Override
    public void saveOrder(Order order) {
        String query = "INSERT INTO orders (product_id, quantity, price, purchase_price, order_date, is_paid, needs_delivery, delivery_address, discount_applied) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setLong(1, order.getProductId());
            pstmt.setInt(2, order.getQuantity());
            pstmt.setDouble(3, order.getPrice());
            pstmt.setDouble(4, order.getPurchasePrice());
            pstmt.setDate(5, Date.valueOf(order.getOrderDate()));
            pstmt.setBoolean(6, order.isPaid());
            pstmt.setBoolean(7, order.isNeedsDelivery());
            pstmt.setString(8, order.getDeliveryAddress());
            pstmt.setDouble(9, order.getDiscountApplied());

            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Пошук клієнта за номером телефону
    @Override
    public Customer findCustomerByPhone(String phone) {
        String query = "SELECT phone, first_name, last_name, middle_name, birth_date FROM customers WHERE phone = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, phone);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Customer(
                            rs.getString("phone"),
                            rs.getString("first_name"),
                            rs.getString("last_name"),
                            rs.getString("middle_name"),
                            rs.getDate("birth_date").toLocalDate()
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Реєстрація або оновлення даних клієнта (Upsert)
    @Override
    public void saveCustomer(Customer customer) {
        String query = "INSERT INTO customers (phone, first_name, last_name, middle_name, birth_date) VALUES (?, ?, ?, ?, ?) " +
                "ON CONFLICT (phone) DO UPDATE SET first_name = EXCLUDED.first_name, last_name = EXCLUDED.last_name, middle_name = EXCLUDED.middle_name, birth_date = EXCLUDED.birth_date";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, customer.getPhone());
            pstmt.setString(2, customer.getFirstName());
            pstmt.setString(3, customer.getLastName());
            pstmt.setString(4, customer.getMiddleName());
            pstmt.setDate(5, Date.valueOf(customer.getBirthDate()));

            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Пакетне збереження кошика/рахунку з контролем джерела залишків
    @Override
    public long saveReceipt(String sellerName, String customerPhone, boolean delivery, String address, double discount, double total, String status, List<CartItem> items) {
        boolean isCentralStockSourced = items.stream().anyMatch(item ->
                item.getQuantity() > item.getProduct().getStockQuantity());

        String deliveryType = delivery ? "Доставка (Нова Пошта / Кур'єр)" : "Самовивіз з магазину";

        String insertReceipt = "INSERT INTO receipts (seller_name, customer_phone, needs_delivery, delivery_address, total_discount, total_price, status, is_central_stock, delivery_type, order_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";
        String insertItem = "INSERT INTO receipt_items (receipt_id, product_id, quantity, price_at_sale) VALUES (?, ?, ?, ?)";

        long receiptId = -1;

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pstmt = conn.prepareStatement(insertReceipt, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, sellerName);
                pstmt.setString(2, customerPhone.trim().isEmpty() ? null : customerPhone);
                pstmt.setBoolean(3, delivery);
                pstmt.setString(4, address);
                pstmt.setDouble(5, discount);
                pstmt.setDouble(6, total);
                pstmt.setString(7, status);
                pstmt.setBoolean(8, isCentralStockSourced);
                pstmt.setString(9, deliveryType);

                pstmt.executeUpdate();

                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        receiptId = generatedKeys.getLong(1);
                    }
                }
            }

            try (PreparedStatement itemStmt = conn.prepareStatement(insertItem)) {
                for (CartItem item : items) {
                    itemStmt.setLong(1, receiptId);
                    itemStmt.setLong(2, item.getProductId());
                    itemStmt.setInt(3, item.getQuantity());
                    itemStmt.setDouble(4, item.getPrice());
                    itemStmt.addBatch();
                }
                itemStmt.executeBatch();
            }

            conn.commit();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return receiptId;
    }

    // Отримання списку непроведених рахунків (черга касира)
    @Override
    public List<String> getUnpaidReceiptsStrings() {
        List<String> list = new ArrayList<>();
        String query = "SELECT id, seller_name, total_price, status FROM receipts WHERE UPPER(status) = 'SUBMITTED' ORDER BY id DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                list.add("Кошик №" + rs.getLong("id") + " | Продавець: " + rs.getString("seller_name") + " | Сума: " + rs.getDouble("total_price") + " ₴ | СТАТУС:" + rs.getString("status"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Отримання базової інформації про покупця за ID рахунку
    @Override
    public String getCustomerInfoByReceiptId(long receiptId) {
        String query = "SELECT c.last_name, c.first_name, c.middle_name, c.phone FROM receipts r " +
                "JOIN customers c ON r.customer_phone = c.phone WHERE r.id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setLong(1, receiptId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return "Клієнт: " + rs.getString("last_name") + " " + rs.getString("first_name") + " " + rs.getString("middle_name") + " (Тел: " + rs.getString("phone") + ")";
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return "Клієнт: Анонімний продаж (не зареєстрований)";
    }

    // Отримання списку товарів у рахунку
    @Override
    public List<String> getReceiptItemsDetails(long receiptId) {
        List<String> items = new ArrayList<>();
        String query = "SELECT p.name, ri.quantity, ri.price_at_sale FROM receipt_items ri " +
                "JOIN products p ON ri.product_id = p.id WHERE ri.receipt_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setLong(1, receiptId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    items.add(rs.getString("name") + " x" + rs.getInt("quantity") + " — " + rs.getDouble("price_at_sale") + " ₴/од.");
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return items;
    }

    // Зміна статусу рахунку
    @Override
    public void updateReceiptStatus(long receiptId, String newStatus) {
        String query = "UPDATE receipts SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, newStatus);
            pstmt.setLong(2, receiptId);
            pstmt.executeUpdate();

        } catch (SQLException e) { e.printStackTrace(); }
    }

    // Фіналізація оплати рахунку, списання залишків та делегування послуг майстру
    @Override
    public void finalizeReceiptPayment(long receiptId, String method, String type, String activeUser) {
        String updateReceiptQuery = "UPDATE receipts SET is_paid = true, status = 'REDEEMED', payment_method = ?, receipt_type = ?, processed_by = ?, payment_time = CURRENT_TIMESTAMP WHERE id = ?";

        String updateStockQuery = "UPDATE products SET " +
                "central_stock_quantity = CASE WHEN (SELECT is_central_stock FROM receipts WHERE id = ?) = true THEN central_stock_quantity - ? ELSE central_stock_quantity END, " +
                "stock_quantity = CASE WHEN (SELECT is_central_stock FROM receipts WHERE id = ?) = false THEN stock_quantity - ? ELSE stock_quantity END " +
                "WHERE id = ?";

        String getItemsQuery = "SELECT product_id, quantity FROM receipt_items WHERE receipt_id = ?";
        String getServicesQuery = "SELECT service_name, price FROM receipt_services WHERE receipt_id = ?";
        String insertServiceExecQuery = "INSERT INTO receipt_services_execution (receipt_id, service_name, price_at_sale, status) VALUES (?, ?, ?, 'PENDING')";

        try (Connection conn = crm.database.api.DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);

            // 1. Оновлення статусу оплати рахунку
            try (PreparedStatement pstmt = conn.prepareStatement(updateReceiptQuery)) {
                pstmt.setString(1, method);
                pstmt.setString(2, type);
                pstmt.setString(3, activeUser);
                pstmt.setLong(4, receiptId);
                pstmt.executeUpdate();
            }

            // 2. Списання кількості товарів зі складів
            try (PreparedStatement getItemsStmt = conn.prepareStatement(getItemsQuery);
                 PreparedStatement updateStockStmt = conn.prepareStatement(updateStockQuery)) {

                getItemsStmt.setLong(1, receiptId);
                try (ResultSet rs = getItemsStmt.executeQuery()) {
                    while (rs.next()) {
                        long productId = rs.getLong("product_id");
                        int quantity = rs.getInt("quantity");

                        updateStockStmt.setLong(1, receiptId);
                        updateStockStmt.setInt(2, quantity);
                        updateStockStmt.setLong(3, receiptId);
                        updateStockStmt.setInt(4, quantity);
                        updateStockStmt.setLong(5, productId);
                        updateStockStmt.addBatch();
                    }
                }
                updateStockStmt.executeBatch();
            }

            conn.commit();

        } catch (SQLException e) {
            System.err.println("❌ Помилка фіналізації чека: ");
            e.printStackTrace();
            return;
        }

        // 3. Передача технічних послуг (налаштування/поклейка) на екран майстра
        try (Connection conn2 = crm.database.api.DatabaseConfig.getConnection()) {
            List<String> serviceNames = new ArrayList<>();
            List<Double> servicePrices = new ArrayList<>();

            try (PreparedStatement getServStmt = conn2.prepareStatement(getServicesQuery)) {
                getServStmt.setLong(1, receiptId);
                try (ResultSet rs = getServStmt.executeQuery()) {
                    while (rs.next()) {
                        String name = rs.getString("service_name");
                        String lowerName = name.toLowerCase();

                        if (lowerName.contains("налаштування") || lowerName.contains("поклейка")) {
                            serviceNames.add(name);
                            servicePrices.add(rs.getDouble("price"));
                        }
                    }
                }
            } catch (SQLException ex) {
                // Фолбек-запит на випадок альтернативного найменування колонки ціни
                String fallbackQuery = "SELECT service_name, price_at_sale FROM receipt_services WHERE receipt_id = ?";
                try (PreparedStatement getServStmt = conn2.prepareStatement(fallbackQuery)) {
                    getServStmt.setLong(1, receiptId);
                    try (ResultSet rs = getServStmt.executeQuery()) {
                        while (rs.next()) {
                            String name = rs.getString("service_name");
                            String lowerName = name.toLowerCase();
                            if (lowerName.contains("налаштування") || lowerName.contains("поклейка")) {
                                serviceNames.add(name);
                                servicePrices.add(rs.getDouble("price_at_sale"));
                            }
                        }
                    }
                } catch (SQLException ex2) {
                    return;
                }
            }

            if (!serviceNames.isEmpty()) {
                try (PreparedStatement insertExecStmt = conn2.prepareStatement(insertServiceExecQuery)) {
                    for (int i = 0; i < serviceNames.size(); i++) {
                        insertExecStmt.setLong(1, receiptId);
                        insertExecStmt.setString(2, serviceNames.get(i));
                        insertExecStmt.setDouble(3, servicePrices.get(i));
                        insertExecStmt.addBatch();
                    }
                    insertExecStmt.executeBatch();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Отримання історії закритих касових змін (Z-звіти)
    @Override
    public List<String> getHistoricalCashReports() {
        List<String> reports = new ArrayList<>();
        String query = "SELECT id, employee_name, opened_at, closed_at, cash_turnover FROM cashier_shifts WHERE status = 'CLOSED' ORDER BY id DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                Timestamp opened = rs.getTimestamp("opened_at");
                Timestamp closed = rs.getTimestamp("closed_at");
                String openStr = (opened != null) ? opened.toString().substring(0, 16) : "---";
                String closeStr = (closed != null) ? closed.toString().substring(0, 16) : "---";

                reports.add(String.format("Зміна №%d | Логін: %s | Відкрита: %s | Закрита: %s | Готівка (Z-Звіт): %.2f ₴",
                        rs.getInt("id"),
                        rs.getString("employee_name"),
                        openStr,
                        closeStr,
                        rs.getDouble("cash_turnover")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return reports;
    }

    // Підрахунок готівкового обороту поточної відкритої зміни
    @Override
    public double calculateCurrentShiftCashTurnover() {
        String query = "SELECT COALESCE(SUM(total_price), 0) FROM receipts WHERE UPPER(payment_method) = 'ГОТІВКА' AND UPPER(status) = 'REDEEMED' " +
                "AND payment_time >= (SELECT opened_at FROM cashier_shifts WHERE status = 'OPEN' ORDER BY id DESC LIMIT 1)";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                return 1000.00 + rs.getDouble(1); // 1000 ₴ службового внесення + виручка зміна
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 1000.00;
    }

    // Перевірка статусу та оператора останньої касової зміни
    @Override
    public String getActiveShiftStatus() {
        String query = "SELECT status, employee_name FROM cashier_shifts ORDER BY id DESC LIMIT 1";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                return rs.getString("status") + ":" + rs.getString("employee_name");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "CLOSED:None";
    }

    // Отримання зареєстрованих логінів користувачів із системи
    public List<String> getActualUserLoginsFromDb() {
        List<String> logins = new ArrayList<>();
        String query = "SELECT username FROM users ORDER BY id ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                logins.add(rs.getString("username"));
            }
        } catch (SQLException e) { e.printStackTrace(); }

        if (logins.isEmpty()) {
            logins.addAll(List.of("Boyko", "Kovalchuk", "petrovich"));
        }
        return logins;
    }

    // Відкриття нової касової зміни
    @Override
    public void openCashierShift(String name, String role) {
        String query = "INSERT INTO cashier_shifts (employee_name, employee_role, status, opening_cash, cash_turnover) VALUES (?, ?, 'OPEN', 1000.00, 0.0)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, name);
            pstmt.setString(2, role);
            pstmt.executeUpdate();

            if (!conn.getAutoCommit()) {
                conn.commit();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Закриття поточної касової зміни із анулюванням незавершених чеків
    @Override
    public void closeCashierShift(double finalCash) {
        String updateShiftQuery = "UPDATE cashier_shifts SET status = 'CLOSED', closed_at = CURRENT_TIMESTAMP, closing_cash = ?, cash_turnover = ? WHERE status = 'OPEN'";
        String cancelReceiptsQuery = "UPDATE receipts SET status = 'CANCELLED' WHERE status = 'SUBMITTED'";

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement pstmtShift = conn.prepareStatement(updateShiftQuery)) {
                pstmtShift.setDouble(1, finalCash);
                pstmtShift.setDouble(2, finalCash - 1000.00);
                pstmtShift.executeUpdate();
            }
            try (Statement stmtCancel = conn.createStatement()) {
                stmtCancel.executeUpdate(cancelReceiptsQuery);
            }
            conn.commit();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Вивантаження загального списку рахунків для архіву CRM
    @Override
    public List<String> getAllReceiptsForArchive() {
        List<String> list = new ArrayList<>();
        String query = "SELECT id, status, order_date, seller_name, customer_phone FROM receipts ORDER BY id DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                String phone = rs.getString("customer_phone");
                String displayPhone = (phone != null && !phone.isEmpty()) ? " | Тел: " + phone : " | Анонімно";

                list.add("Рахунок №" + rs.getLong("id") +
                        " | Статус: [" + rs.getString("status") + "]" +
                        " | Продавець: " + rs.getString("seller_name") +
                        " | Дата створення: " + rs.getDate("order_date") +
                        displayPhone);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // Відновлення товарів з рахунку в об'єкти CartItem
    @Override
    public List<crm.core.model.CartItem> getCartItemsByReceiptId(long receiptId) {
        List<crm.core.model.CartItem> list = new ArrayList<>();
        String query = "SELECT ri.product_id, p.name, p.brand, p.category, p.price, p.purchase_price, p.stock_quantity, p.central_stock_quantity, " +
                "ri.quantity, ri.price_at_sale FROM receipt_items ri " +
                "JOIN products p ON ri.product_id = p.id WHERE ri.receipt_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setLong(1, receiptId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    crm.core.model.Product p = new crm.core.model.Product(
                            rs.getLong("product_id"),
                            rs.getString("name"),
                            rs.getString("brand"),
                            rs.getString("category"),
                            rs.getDouble("price"),
                            rs.getDouble("purchase_price"),
                            rs.getInt("stock_quantity"),
                            0
                    );
                    p.setCentralStockQuantity(rs.getInt("central_stock_quantity"));
                    list.add(new crm.core.model.CartItem(p, rs.getInt("quantity"), rs.getDouble("price_at_sale")));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // Отримання списку доступних сервісних послуг
    @Override
    public List<String> getAllAvailableServices() {
        List<String> services = new ArrayList<>();
        String query = "SELECT name, price FROM services ORDER BY id ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                services.add(rs.getString("name") + " (+" + rs.getDouble("price") + " ₴)");
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return services;
    }

    // Пакетне збереження супутніх послуг для конкретного рахунку
    @Override
    public void saveReceiptServices(long receiptId, List<String> serviceNames) {
        String query = "INSERT INTO receipt_services (receipt_id, service_name, price_at_sale) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            for (String fullServiceName : serviceNames) {
                String name;
                double price = 0.0;

                if (fullServiceName.contains("(+")) {
                    name = fullServiceName.split(" \\(\\+")[0];
                    String priceStr = fullServiceName.split("\\(\\+")[1]
                            .replace(" ₴)", "")
                            .replace(",", ".")
                            .trim();
                    price = Double.parseDouble(priceStr);
                } else {
                    name = fullServiceName;
                }

                pstmt.setLong(1, receiptId);
                pstmt.setString(2, name);
                pstmt.setDouble(3, price);
                pstmt.addBatch();
            }
            pstmt.executeBatch();
        } catch (Exception e) { e.printStackTrace(); }
    }

    // Видалення товару з черги рахунку з коригуванням його фінальної вартості
    @Override
    public void removeProductFromReceipt(long receiptId, long productId, double priceToSubtract) {
        String deleteItemQuery = "DELETE FROM receipt_items WHERE receipt_id = ? AND product_id = ?";
        String updateReceiptQuery = "UPDATE receipts SET total_price = total_price - ? WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement delStmt = conn.prepareStatement(deleteItemQuery);
                 PreparedStatement updStmt = conn.prepareStatement(updateReceiptQuery)) {

                delStmt.setLong(1, receiptId);
                delStmt.setLong(2, productId);
                delStmt.executeUpdate();

                updStmt.setDouble(1, priceToSubtract);
                updStmt.setLong(2, receiptId);
                updStmt.executeUpdate();
            }
            conn.commit();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // Видалення послуги з рахунку з коригуванням фінальної вартості
    @Override
    public void removeServiceFromReceipt(long receiptId, String serviceName, double priceToSubtract) {
        String deleteServiceQuery = "DELETE FROM receipt_services WHERE receipt_id = ? AND service_name = ?";
        String updateReceiptQuery = "UPDATE receipts SET total_price = total_price - ? WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement delStmt = conn.prepareStatement(deleteServiceQuery);
                 PreparedStatement updStmt = conn.prepareStatement(updateReceiptQuery)) {

                delStmt.setLong(1, receiptId);
                delStmt.setString(2, serviceName);
                delStmt.executeUpdate();

                updStmt.setDouble(1, priceToSubtract);
                updStmt.setLong(2, receiptId);
                updStmt.executeUpdate();
            }
            conn.commit();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // Фільтроване вивантаження рахунків для архіву касира (тільки завершені/скасовані)
    @Override
    public List<String> getCashierReceiptsForArchive() {
        List<String> list = new ArrayList<>();
        String query = "SELECT id, status, order_date, customer_phone FROM receipts WHERE status IN ('REDEEMED', 'CANCELLED') ORDER BY id DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                String phone = rs.getString("customer_phone");
                String displayPhone = (phone != null && !phone.isEmpty()) ? " | Тел: " + phone : " | Анонімно";
                list.add("Рахунок №" + rs.getLong("id") +
                        " | Status: [" + rs.getString("status") + "]" +
                        " | Дата: " + rs.getDate("order_date") + displayPhone);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // Деталізований список послуг конкретного рахунку
    @Override
    public List<String> getReceiptServicesDetails(long receiptId) {
        List<String> services = new ArrayList<>();
        String query = "SELECT service_name, price_at_sale FROM receipt_services WHERE receipt_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setLong(1, receiptId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    services.add("🛠️ Послуга: " + rs.getString("service_name") + " — " + rs.getDouble("price_at_sale") + " ₴");
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return services;
    }

    // Отримання номера телефону покупця за ID рахунку
    @Override
    public String getCustomerPhoneByReceiptId(long receiptId) {
        String query = "SELECT customer_phone FROM receipts WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setLong(1, receiptId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String phone = rs.getString("customer_phone");
                    return phone != null ? phone : "";
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return "";
    }

    // Повне видалення рахунку при його відновленні/переоформленні
    @Override
    public void deleteOldReceipt(long receiptId) {
        String query = "DELETE FROM receipts WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setLong(1, receiptId);
            pstmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // Формування розширених фінансових мета-даних для картки архіву
    @Override
    public String getReceiptMetaDetails(long receiptId) {
        String query = "SELECT seller_name, total_price, payment_method, receipt_type, payment_time, needs_delivery, delivery_type, tracking_number, delivery_status FROM receipts WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setLong(1, receiptId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String method = rs.getString("payment_method");
                    String type = rs.getString("receipt_type");
                    Timestamp payTime = rs.getTimestamp("payment_time");
                    String timeStr = (payTime != null) ? payTime.toString().substring(0, 16) : "---";

                    boolean needsDel = rs.getBoolean("needs_delivery");
                    String tracking = rs.getString("tracking_number");

                    StringBuilder meta = new StringBuilder();
                    meta.append("• Оформлював продавець: ").append(rs.getString("seller_name")).append("\n");
                    meta.append("• Загальна сума рахунку: ").append(String.format("%.2f", rs.getDouble("total_price"))).append(" ₴\n");
                    meta.append("• Спосіб оплати: ").append(method != null ? method : "Не оплачено").append("\n");
                    meta.append("• Тип чека: ").append(type != null ? type : "Відсутній").append("\n");
                    meta.append("• ⏰ Час оплати: ").append(timeStr).append("\n");
                    meta.append("• 🚚 Спосіб логістики: ").append(rs.getString("delivery_type")).append("\n");

                    if (needsDel) {
                        meta.append("• 📦 Трекінг ТТН: ").append(tracking != null ? tracking : "НЕ ЗГЕНЕРОВАНО").append("\n");
                        meta.append("• 📍 Статус доставки: ").append(rs.getString("delivery_status"));
                    }

                    return meta.toString();
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return "• Інформація про фінанси відсутня.";
    }

    // Перевірка активного відсотка знижки для товарної категорії
    @Override
    public int getActiveDiscountForCategory(String category) {
        String query = "SELECT discount_percent FROM active_promotions WHERE category_target = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, category);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("discount_percent");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Встановлення/оновлення знижки на категорію товарів
    @Override
    public void setCategoryDiscount(String category, int percent) {
        String deleteQuery = "DELETE FROM active_promotions WHERE category_target = ?";
        String insertQuery = "INSERT INTO active_promotions (category_target, discount_percent) VALUES (?, ?)";

        try (Connection conn = DatabaseConfig.getConnection()) {
            try (PreparedStatement delStmt = conn.prepareStatement(deleteQuery)) {
                delStmt.setString(1, category);
                delStmt.executeUpdate();
            }
            try (PreparedStatement insStmt = conn.prepareStatement(insertQuery)) {
                insStmt.setString(1, category);
                insStmt.setInt(2, percent);
                insStmt.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Перевірка типу логістики рахунку
    public String getDeliveryTypeByReceiptId(long receiptId) {
        String query = "SELECT delivery_type FROM receipts WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setLong(1, receiptId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getString("delivery_type");
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // Отримання адреси доставки рахунку
    public String getDeliveryAddressByReceiptId(long receiptId) {
        String query = "SELECT delivery_address FROM receipts WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setLong(1, receiptId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getString("delivery_address");
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // Вивантаження черги оплачених замовлень для модуля логістики
    public List<String> getDeliveryReceiptsStrings() {
        List<String> list = new ArrayList<>();
        String query = "SELECT id, customer_phone, delivery_address, tracking_number, delivery_status, total_price " +
                "FROM receipts WHERE needs_delivery = true AND UPPER(status) = 'REDEEMED' ORDER BY id DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                String ttn = rs.getString("tracking_number");
                if (ttn == null) ttn = "НЕ СФОРМОВАНО";

                list.add(String.format("Рахунок №%d | Тел: %s | Статус: %s | ТТН: %s | Сума: %.2f ₴ | Адреса: %s",
                        rs.getLong("id"),
                        rs.getString("customer_phone"),
                        rs.getString("delivery_status"),
                        ttn,
                        rs.getDouble("total_price"),
                        rs.getString("delivery_address")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // Прив'язка ТТН та оновлення статусу відправлення
    public void updateTrackingNumber(long receiptId, String ttn) {
        String query = "UPDATE receipts SET tracking_number = ?, delivery_status = 'ВІДПРАВЛЕНО' WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, ttn);
            pstmt.setLong(2, receiptId);
            pstmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // Точкове оновлення статусу доставки
    public void updateDeliveryStatus(long receiptId, String status) {
        String query = "UPDATE receipts SET delivery_status = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, status);
            pstmt.setLong(2, receiptId);
            pstmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // Транзакційна обробка повернення рахунку та коригування складських залишків
    public void executeReceiptReturn(long receiptId, String operatorName, boolean isGoodCondition, String actNumber, double refundAmount) {
        String targetStatus = isGoodCondition ? "RETURNED" : "IN_SERVICE";

        String updateReceiptQuery = "UPDATE receipts SET status = ?, payment_method = 'ПОВЕРНЕННЯ', total_price = 0 WHERE id = ?";
        String insertReturnQuery = "INSERT INTO receipt_returns (receipt_id, operator_name, is_good_condition, service_act_number, refund_amount) VALUES (?, ?, ?, ?, ?)";
        String getItemsQuery = "SELECT product_id, quantity FROM receipt_items WHERE receipt_id = ?";

        String updateStockQuery = "UPDATE products SET " +
                "central_stock_quantity = CASE WHEN (SELECT is_central_stock FROM receipts WHERE id = ?) = true THEN central_stock_quantity + ? ELSE central_stock_quantity END, " +
                "stock_quantity = CASE WHEN (SELECT is_central_stock FROM receipts WHERE id = ?) = false THEN stock_quantity + ? ELSE stock_quantity END " +
                "WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);

            // 1. Зміна статусу рахунку
            try (PreparedStatement pstmt = conn.prepareStatement(updateReceiptQuery)) {
                pstmt.setString(1, targetStatus);
                pstmt.setLong(2, receiptId);
                pstmt.executeUpdate();
            }

            // 2. Реверсне повернення товару на склад (якщо стан належний)
            if (isGoodCondition) {
                try (PreparedStatement getItemsStmt = conn.prepareStatement(getItemsQuery);
                     PreparedStatement updateStockStmt = conn.prepareStatement(updateStockQuery)) {
                    getItemsStmt.setLong(1, receiptId);
                    try (ResultSet rs = getItemsStmt.executeQuery()) {
                        while (rs.next()) {
                            long pId = rs.getLong("product_id");
                            int qty = rs.getInt("quantity");

                            updateStockStmt.setLong(1, receiptId);
                            updateStockStmt.setInt(2, qty);
                            updateStockStmt.setLong(3, receiptId);
                            updateStockStmt.setInt(4, qty);
                            updateStockStmt.setLong(5, pId);
                            updateStockStmt.addBatch();
                        }
                    }
                    updateStockStmt.executeBatch();
                }
            }

            // 3. Логування операції повернення коштів
            try (PreparedStatement returnStmt = conn.prepareStatement(insertReturnQuery)) {
                returnStmt.setLong(1, receiptId);
                returnStmt.setString(2, operatorName);
                returnStmt.setBoolean(3, isGoodCondition);
                returnStmt.setString(4, actNumber == null || actNumber.trim().isEmpty() ? null : actNumber.trim());
                returnStmt.setDouble(5, refundAmount);
                returnStmt.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // Отримання журналу фіскальних повернень для інтерфейсу касира
    public List<String> getReturnsLogStrings() {
        List<String> list = new ArrayList<>();
        String query = "SELECT r.id, r.receipt_id, r.returned_at, r.operator_name, r.is_good_condition, r.service_act_number, r.refund_amount, rc.customer_phone " +
                "FROM receipt_returns r JOIN receipts rc ON r.receipt_id = rc.id ORDER BY r.id DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                boolean good = rs.getBoolean("is_good_condition");
                String conditionStr = good ? "🟢 Належний стан (Повернено на склад)" : "🔴 Брак/Сервіс (Відправлено в СЦ)";
                String act = rs.getString("service_act_number");
                String actStr = act != null ? " | Акт СЦ №: " + act : "";

                list.add(String.format("Повернення №%d | Чек №%d | Клієнт: %s | Касир: %s | Сума: %.2f ₴\n   └ Статус: %s%s",
                        rs.getInt("id"),
                        rs.getLong("receipt_id"),
                        rs.getString("customer_phone"),
                        rs.getString("operator_name"),
                        rs.getDouble("refund_amount"),
                        conditionStr,
                        actStr
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // Швидка перевірка фінальної вартості рахунку за ID
    public double getReceiptTotalPriceById(long receiptId) {
        String query = "SELECT total_price FROM receipts WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setLong(1, receiptId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total_price");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    // Вивантаження черги завдань (активних/виконаних) для екрана сервісного майстра
    public List<String> getMasterServicesList(boolean showCompleted) {
        List<String> list = new ArrayList<>();
        String statusFilter = showCompleted ? "COMPLETED" : "PENDING";

        String query = "SELECT e.id, e.receipt_id, e.service_name, e.price_at_sale, e.status, e.assigned_master, e.act_number, e.bonus_earned, r.customer_phone " +
                "FROM receipt_services_execution e JOIN receipts r ON e.receipt_id = r.id " +
                "WHERE e.status = ? ORDER BY e.id DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, statusFilter);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    if (showCompleted) {
                        list.add(String.format("Завдання №%d | Чек №%d | %s | Клієнт: %s | Майстер: %s | Акт: %s | Бонус: %.2f ₴",
                                rs.getInt("id"), rs.getLong("receipt_id"), rs.getString("service_name"),
                                rs.getString("customer_phone"), rs.getString("assigned_master"),
                                rs.getString("act_number"), rs.getDouble("bonus_earned")));
                    } else {
                        list.add(String.format("Завдання №%d | Чек №%d | %s | Ціна послуги: %.2f ₴ | Клієнт: %s",
                                rs.getInt("id"), rs.getLong("receipt_id"), rs.getString("service_name"),
                                rs.getDouble("price_at_sale"), rs.getString("customer_phone")));
                    }
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // Фіксація виконання послуги майстром із розрахунком диференційованого бонусу
    public void completeServiceExecution(int taskId, String masterName, String actNumber) {
        String getServiceNameQuery = "SELECT service_name FROM receipt_services_execution WHERE id = ?";
        String updateQuery = "UPDATE receipt_services_execution SET " +
                "status = 'COMPLETED', assigned_master = ?, act_number = ?, " +
                "bonus_earned = ?, completed_at = CURRENT_TIMESTAMP " +
                "WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);

            String serviceName = "";
            try (PreparedStatement pstmtGet = conn.prepareStatement(getServiceNameQuery)) {
                pstmtGet.setInt(1, taskId);
                try (ResultSet rs = pstmtGet.executeQuery()) {
                    if (rs.next()) {
                        serviceName = rs.getString("service_name");
                    }
                }
            }

            // Розрахунок тарифної сітки бонусів за категоріями послуг
            double calculatedBonus = 0.0;
            String lowerName = serviceName.toLowerCase();

            if (lowerName.contains("віндовс") || lowerName.contains("windows") || lowerName.contains("macos") || lowerName.contains("макос")) {
                calculatedBonus = 500.00; // Налаштування ОС ПК
            } else if (lowerName.contains("телефон") || lowerName.contains("смартфон") || lowerName.contains("планшет") || lowerName.contains("годинник") || lowerName.contains("watch")) {
                calculatedBonus = 150.00; // Мобільні пристрої
            } else if (lowerName.contains("скло") || lowerName.contains("поклейка") || lowerName.contains("плівка")) {
                calculatedBonus = 20.00;  // Захисні аксесуари
            } else {
                calculatedBonus = 50.00;  // Базовий тариф
            }

            try (PreparedStatement pstmtUpdate = conn.prepareStatement(updateQuery)) {
                pstmtUpdate.setString(1, masterName);
                pstmtUpdate.setString(2, actNumber);
                pstmtUpdate.setDouble(3, calculatedBonus);
                pstmtUpdate.setInt(4, taskId);
                pstmtUpdate.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Моніторинг статусу виплати заробітної плати з автоматичним контролем дедлайнів та авансів
    public String getPayoutStatusWithAutoRelease(String name, int year, int month, double base, double bonus, double service, double total) {
        String select = "SELECT status FROM staff_salary_payouts WHERE employee_name = ? AND year_num = ? AND month_num = ?";
        String insert = "INSERT INTO staff_salary_payouts (employee_name, role_name, year_num, month_num, base_salary, bonuses_earned, services_earned, total_calculated) " +
                "VALUES (?, 'STAFF', ?, ?, ?, ?, ?, ?) ON CONFLICT (employee_name, year_num, month_num) DO UPDATE SET bonuses_earned = ?, services_earned = ?, total_calculated = ?";

        String currentStatus = "CALCULATED";
        try (Connection conn = DatabaseConfig.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(select)) {
                ps.setString(1, name); ps.setInt(2, year); ps.setInt(3, month);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) currentStatus = rs.getString("status");
                }
            }

            // Автоматичний перехід за датами (авансова частина після 14 числа)
            LocalDate today = LocalDate.now();
            if (currentStatus.equals("CALCULATED") && today.getYear() == year && today.getMonthValue() == month && today.getDayOfMonth() > 14) {
                currentStatus = "ADVANCE_PAID";
                executePayoutStep(name, year, month, "ADVANCE_PAID", total * 0.40, 0.0);
            }
            // Повне закриття виплати після 20 числа наступного місяця
            if (!currentStatus.equals("FULLY_PAID")) {
                LocalDate targetDeadline = LocalDate.of(year, month, 1).plusMonths(1).withDayOfMonth(20);
                if (today.isAfter(targetDeadline) || today.isEqual(targetDeadline)) {
                    currentStatus = "FULLY_PAID";
                    executePayoutStep(name, year, month, "FULLY_PAID", 0.0, total);
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(insert)) {
                ps.setString(1, name); ps.setInt(2, year); ps.setInt(3, month);
                ps.setDouble(4, base); ps.setDouble(5, bonus); ps.setDouble(6, service); ps.setDouble(7, total);
                ps.setDouble(8, bonus); ps.setDouble(9, service); ps.setDouble(10, total);
                ps.executeUpdate();
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return currentStatus;
    }

    // Оновлення фінансових етапів виплати та логування часу транзакції
    public void executePayoutStep(String name, int year, int month, String targetStatus, double advAmount, double mainAmount) {
        String dateCol = targetStatus.equals("ADVANCE_PAID") ? "advance_payout_date = CURRENT_TIMESTAMP" : "main_payout_date = CURRENT_TIMESTAMP";
        String query = "UPDATE staff_salary_payouts SET status = ?, advance_paid = advance_paid + ?, main_salary_paid = main_salary_paid + ?, " + dateCol + " WHERE employee_name = ? AND year_num = ? AND month_num = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, targetStatus); ps.setDouble(2, advAmount); ps.setDouble(3, mainAmount);
            ps.setString(4, name); ps.setInt(5, year); ps.setInt(6, month);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // Вивантаження історії проведених виплат для фінансового звіту бухгалтера
    public List<String> getPayoutsHistoryLog() {
        List<String> log = new ArrayList<>();
        String query = "SELECT employee_name, year_num, month_num, advance_paid, main_salary_paid, status, updated_at FROM staff_salary_payouts WHERE status IN ('ADVANCE_PAID', 'FULLY_PAID') ORDER BY updated_at DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                log.add(String.format("Транзакція від %s | Співробітник: %s | Період: %02d.%d | Аванс: %.2f ₴ | Основна ЗП: %.2f ₴ | Статус: %s",
                        rs.getTimestamp("updated_at").toString().substring(0, 16),
                        rs.getString("employee_name"), rs.getInt("month_num"), rs.getInt("year_num"),
                        rs.getDouble("advance_paid"), rs.getDouble("main_salary_paid"), rs.getString("status")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return log;
    }

    // Отримання повного системного логу касових змін
    public List<String> getCashRegisterHistoryLog() {
        List<String> log = new ArrayList<>();
        String query = "SELECT id, operator_login, open_time, close_time, initial_cash, final_cash, status FROM cash_registers ORDER BY id DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String closeStr = rs.getTimestamp("close_time") != null ? rs.getTimestamp("close_time").toString().substring(0, 16) : "🔐 Зміна Активна";
                log.add(String.format("Зміна №%d | Касир: %s | Відкрита: %s | Закрита: %s | Початок: %.2f ₴ | Інкасація Z: %.2f ₴ | [%s]",
                        rs.getInt("id"), rs.getString("operator_login"),
                        rs.getTimestamp("open_time").toString().substring(0, 16), closeStr,
                        rs.getDouble("initial_cash"), rs.getDouble("final_cash"), rs.getString("status")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return log;
    }

    // Лог фіскальних повернень та видачі грошей покупцям
    public List<String> getReturnsHistoryLog() {
        List<String> log = new ArrayList<>();
        String query = "SELECT id, receipt_id, operator_login, is_good_condition, act_number, refund_amount, returned_at FROM receipt_returns ORDER BY id DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String condition = rs.getBoolean("is_good_condition") ? "🍏 Належний стан (Склад)" : "🚨 Брак / Сервіс";
                log.add(String.format("Повернення №%d | Чек №%d | Видав: %s | Сума видачі: %.2f ₴ | %s | Акт: %s | Час: %s",
                        rs.getInt("id"), rs.getLong("receipt_id"), rs.getString("operator_login"),
                        rs.getDouble("refund_amount"), condition, rs.getString("act_number"),
                        rs.getTimestamp("returned_at").toString().substring(0, 16)));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return log;
    }
}