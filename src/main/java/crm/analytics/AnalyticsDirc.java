package crm.analytics;

import crm.database.api.DatabaseConfig;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class AnalyticsDirc {

    public static class StoreKpi {
        private double totalRevenue = 0;
        private int totalReceipts = 0;
        private int totalItemsCount = 0;
        private double avgReceiptPrice = 0;
        private double upt = 0;
        private double avgItemPrice = 0;
        private double servicesRevenue = 0;
        private double accessoriesRevenue = 0;
        private double serviceSharePercent = 0;
        private double accessorySharePercent = 0;
        private double servicePenetrationPercent = 0;
        private int totalTraffic = 0;

        private double revenueACC = 0;
        private double revenueDIG = 0;
        private double revenueIT = 0;

        private double revenuePlan = -1.0;
        private double servicesSharePlan = 0;
        private double accessoriesSharePlan = 0;
        private double uptPlan = 0;
        private double conversionPlan = 0;
        private double avgCheckPlan = 0;

        public double getTotalRevenue() { return totalRevenue; }
        public void setTotalRevenue(double totalRevenue) { this.totalRevenue = totalRevenue; }
        public int getTotalReceipts() { return totalReceipts; }
        public void setTotalReceipts(int totalReceipts) { this.totalReceipts = totalReceipts; }
        public int getTotalItemsCount() { return totalItemsCount; }
        public void setTotalItemsCount(int totalItemsCount) { this.totalItemsCount = totalItemsCount; }
        public double getAvgReceiptPrice() { return avgReceiptPrice; }
        public void setAvgReceiptPrice(double avgReceiptPrice) { this.avgReceiptPrice = avgReceiptPrice; }
        public double getUpt() { return upt; }
        public void setUpt(double upt) { this.upt = upt; }
        public double getAvgItemPrice() { return avgItemPrice; }
        public void setAvgItemPrice(double avgItemPrice) { this.avgItemPrice = avgItemPrice; }
        public double getServicesRevenue() { return servicesRevenue; }
        public void setServicesRevenue(double servicesRevenue) { this.servicesRevenue = servicesRevenue; }
        public double getAccessoriesRevenue() { return accessoriesRevenue; }
        public void setAccessoriesRevenue(double accessoriesRevenue) { this.accessoriesRevenue = accessoriesRevenue; }
        public double getServiceSharePercent() { return serviceSharePercent; }
        public void setServiceSharePercent(double serviceSharePercent) { this.serviceSharePercent = serviceSharePercent; }
        public double getAccessorySharePercent() { return accessorySharePercent; }
        public void setAccessorySharePercent(double accessorySharePercent) { this.accessorySharePercent = accessorySharePercent; }
        public double getServicePenetrationPercent() { return servicePenetrationPercent; }
        public void setServicePenetrationPercent(double servicePenetrationPercent) { this.servicePenetrationPercent = servicePenetrationPercent; }
        public int getTotalTraffic() { return totalTraffic; }
        public void setTotalTraffic(int totalTraffic) { this.totalTraffic = totalTraffic; }

        public double getRevenueACC() { return revenueACC; }
        public void setRevenueACC(double revenueACC) { this.revenueACC = revenueACC; }
        public double getRevenueDIG() { return revenueDIG; }
        public void setRevenueDIG(double revenueDIG) { this.revenueDIG = revenueDIG; }
        public double getRevenueIT() { return revenueIT; }
        public void setRevenueIT(double revenueIT) { this.revenueIT = revenueIT; }

        public double getRevenuePlan() { return revenuePlan; }
        public void setRevenuePlan(double revenuePlan) { this.revenuePlan = revenuePlan; }
        public double getServicesSharePlan() { return servicesSharePlan; }
        public void setServicesSharePlan(double servicesSharePlan) { this.servicesSharePlan = servicesSharePlan; }
        public double getAccessoriesSharePlan() { return accessoriesSharePlan; }
        public void setAccessoriesSharePlan(double accessoriesSharePlan) { this.accessoriesSharePlan = accessoriesSharePlan; }
        public double getUptPlan() { return uptPlan; }
        public void setUptPlan(double uptPlan) { this.uptPlan = uptPlan; }
        public double getConversionPlan() { return conversionPlan; }
        public void setConversionPlan(double conversionPlan) { this.conversionPlan = conversionPlan; }
        public double getAvgCheckPlan() { return avgCheckPlan; }
        public void setAvgCheckPlan(double avgCheckPlan) { this.avgCheckPlan = avgCheckPlan; }
    }

    public static class SellerKpi {
        private String sellerName;
        private double revenue = 0;
        private int receiptsCount = 0;
        private double avgCheck = 0;
        private double storeSharePercent = 0;
        private double servicesRevenue = 0;
        private double accessoriesRevenue = 0;
        private double serviceSharePercent = 0;
        private double accessorySharePercent = 0;
        private int itemsCount = 0;
        private double sellerUpt = 0;
        private double earnedSalary = 0;

        public SellerKpi(String name) { this.sellerName = name; }
        public String getSellerName() { return sellerName; }
        public void setSellerName(String sellerName) { this.sellerName = sellerName; }
        public double getRevenue() { return revenue; }
        public void setRevenue(double revenue) { this.revenue = revenue; }
        public int getReceiptsCount() { return receiptsCount; }
        public void setReceiptsCount(int receiptsCount) { this.receiptsCount = receiptsCount; }
        public double getAvgCheck() { return avgCheck; }
        public void setAvgCheck(double avgCheck) { this.avgCheck = avgCheck; }
        public double getStoreSharePercent() { return storeSharePercent; }
        public void setStoreSharePercent(double storeSharePercent) { this.storeSharePercent = storeSharePercent; }
        public double getServicesRevenue() { return servicesRevenue; }
        public void setServicesRevenue(double servicesRevenue) { this.servicesRevenue = servicesRevenue; }
        public double getAccessoriesRevenue() { return accessoriesRevenue; }
        public void setAccessoriesRevenue(double accessoriesRevenue) { this.accessoriesRevenue = accessoriesRevenue; }
        public double getServiceSharePercent() { return serviceSharePercent; }
        public void setServiceSharePercent(double serviceSharePercent) { this.serviceSharePercent = serviceSharePercent; }
        public double getAccessorySharePercent() { return accessorySharePercent; }
        public void setAccessorySharePercent(double accessorySharePercent) { this.accessorySharePercent = accessorySharePercent; }
        public int getItemsCount() { return itemsCount; }
        public void setItemsCount(int itemsCount) { this.itemsCount = itemsCount; }
        public double getSellerUpt() { return sellerUpt; }
        public void setSellerUpt(double sellerUpt) { this.sellerUpt = sellerUpt; }
        public double getEarnedSalary() { return earnedSalary; }
        public void setEarnedSalary(double earnedSalary) { this.earnedSalary = earnedSalary; }
    }

    // Розрахунок KPI для всього магазину (Оборот, товари, трафік, плани)
    public StoreKpi calculateStoreKpi(LocalDate from, LocalDate to) {
        StoreKpi kpi = new StoreKpi();
        kpi.setRevenuePlan(-1.0);

        String receiptsQuery = "SELECT id, total_price FROM receipts WHERE (status IN ('REDEEMED', 'PAID', 'COMPLETED') OR is_paid = true) AND order_date BETWEEN ? AND ?";
        String itemsQuery = "SELECT ri.receipt_id, ri.quantity, ri.price_at_sale, p.category FROM receipt_items ri JOIN products p ON ri.product_id = p.id JOIN receipts r ON ri.receipt_id = r.id WHERE (r.status IN ('REDEEMED', 'PAID', 'COMPLETED') OR r.is_paid = true) AND r.order_date BETWEEN ? AND ?";
        String servicesQuery = "SELECT rs.receipt_id, rs.price_at_sale FROM receipt_services rs JOIN receipts r ON rs.receipt_id = r.id WHERE (r.status IN ('REDEEMED', 'PAID', 'COMPLETED') OR r.is_paid = true) AND r.order_date BETWEEN ? AND ?";
        String trafficQuery = "SELECT SUM(visitors_count) as total_vis FROM store_traffic WHERE traffic_date BETWEEN ? AND ?";

        try (Connection conn = DatabaseConfig.getConnection()) {
            List<Long> receiptIdsWithServices = new ArrayList<>();

            // 1. Трафік
            try (PreparedStatement ps = conn.prepareStatement(trafficQuery)) {
                ps.setDate(1, Date.valueOf(from)); ps.setDate(2, Date.valueOf(to));
                try (ResultSet rs = ps.executeQuery()) { if (rs.next()) kpi.setTotalTraffic(rs.getInt("total_vis")); }
            }
            // 2. Чеки та загальний оборот
            try (PreparedStatement ps = conn.prepareStatement(receiptsQuery)) {
                ps.setDate(1, Date.valueOf(from)); ps.setDate(2, Date.valueOf(to));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        kpi.setTotalReceipts(kpi.getTotalReceipts() + 1); kpi.setTotalRevenue(kpi.getTotalRevenue() + rs.getDouble("total_price"));
                    }
                }
            }
            // 3. Категорії товарів
            try (PreparedStatement ps = conn.prepareStatement(itemsQuery)) {
                ps.setDate(1, Date.valueOf(from)); ps.setDate(2, Date.valueOf(to));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int qty = rs.getInt("quantity"); double price = rs.getDouble("price_at_sale"); String cat = rs.getString("category");
                        double subTotal = price * qty; kpi.setTotalItemsCount(kpi.getTotalItemsCount() + qty);

                        if ("ACC".equalsIgnoreCase(cat) || "ACCESSORY".equalsIgnoreCase(cat)) {
                            kpi.setRevenueACC(kpi.getRevenueACC() + subTotal); kpi.setAccessoriesRevenue(kpi.getAccessoriesRevenue() + subTotal);
                        } else if ("DIG".equalsIgnoreCase(cat)) {
                            kpi.setRevenueDIG(kpi.getRevenueDIG() + subTotal);
                        } else if ("IT".equalsIgnoreCase(cat)) {
                            kpi.setRevenueIT(kpi.getRevenueIT() + subTotal);
                        }
                    }
                }
            }
            // 4. Послуги
            try (PreparedStatement ps = conn.prepareStatement(servicesQuery)) {
                ps.setDate(1, Date.valueOf(from)); ps.setDate(2, Date.valueOf(to));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        long rId = rs.getLong("receipt_id"); double sPrice = rs.getDouble("price_at_sale");
                        kpi.setServicesRevenue(kpi.getServicesRevenue() + sPrice); kpi.setTotalItemsCount(kpi.getTotalItemsCount() + 1);
                        if (!receiptIdsWithServices.contains(rId)) receiptIdsWithServices.add(rId);
                        kpi.setRevenueIT(kpi.getRevenueIT() + sPrice);
                    }
                }
            }

            // Розрахунок відносних показників магазину
            if (kpi.getTotalReceipts() > 0) {
                kpi.setAvgReceiptPrice(kpi.getTotalRevenue() / kpi.getTotalReceipts());
                kpi.setUpt((double) kpi.getTotalItemsCount() / kpi.getTotalReceipts());
                kpi.setAvgItemPrice(kpi.getTotalRevenue() / kpi.getTotalItemsCount());
                kpi.setServiceSharePercent((kpi.getServicesRevenue() / kpi.getTotalRevenue()) * 100.0);
                kpi.setAccessorySharePercent((kpi.getAccessoriesRevenue() / kpi.getTotalRevenue()) * 100.0);
                kpi.setServicePenetrationPercent(((double) receiptIdsWithServices.size() / kpi.getTotalReceipts()) * 100.0);
            }

            // Завантаження планових показників магазину
            int startMonthCode = from.getYear() * 12 + from.getMonthValue();
            int endMonthCode = to.getYear() * 12 + to.getMonthValue();
            String planSql = "SELECT SUM(revenue_plan) as total_rev_plan, AVG(services_share_plan) as avg_serv_plan, AVG(accessories_share_plan) as avg_acc_plan, AVG(upt_plan) as avg_upt_plan, AVG(conversion_plan) as avg_conv_plan, AVG(avg_check_plan) as avg_check_plan FROM store_plans WHERE (plan_year * 12 + plan_month) BETWEEN ? AND ?";
            try (PreparedStatement psPlan = conn.prepareStatement(planSql)) {
                psPlan.setInt(1, startMonthCode); psPlan.setInt(2, endMonthCode);
                try (ResultSet rsPlan = psPlan.executeQuery()) {
                    if (rsPlan.next() && rsPlan.getObject("total_rev_plan") != null) {
                        kpi.setRevenuePlan(rsPlan.getDouble("total_rev_plan")); kpi.setServicesSharePlan(rsPlan.getDouble("avg_serv_plan"));
                        kpi.setAccessoriesSharePlan(rsPlan.getDouble("avg_acc_plan")); kpi.setUptPlan(rsPlan.getDouble("avg_upt_plan"));
                        kpi.setConversionPlan(rsPlan.getDouble("avg_conv_plan")); kpi.setAvgCheckPlan(rsPlan.getDouble("avg_check_plan"));
                    }
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return kpi;
    }

    // Розрахунок особистих KPI та зарплати для кожного продавця
    public List<SellerKpi> calculateSellersKpi(LocalDate from, LocalDate to, double totalStoreRevenue) {
        Map<String, SellerKpi> map = new HashMap<>();
        String baseReceiptsQuery = "SELECT seller_name, total_price FROM receipts WHERE (status IN ('REDEEMED', 'PAID', 'COMPLETED') OR is_paid = true) AND order_date BETWEEN ? AND ?";
        String itemsQtyQuery = "SELECT r.seller_name, SUM(ri.quantity) as qty_sum FROM receipt_items ri JOIN receipts r ON ri.receipt_id = r.id WHERE (r.status IN ('REDEEMED', 'PAID', 'COMPLETED') OR r.is_paid = true) AND r.order_date BETWEEN ? AND ? GROUP BY r.seller_name";
        String servicesQtyQuery = "SELECT r.seller_name, COUNT(rs.id) as serv_count FROM receipt_services rs JOIN receipts r ON rs.receipt_id = r.id WHERE (r.status IN ('REDEEMED', 'PAID', 'COMPLETED') OR r.is_paid = true) AND r.order_date BETWEEN ? AND ? GROUP BY r.seller_name";
        String accQuery = "SELECT r.seller_name, SUM(ri.price_at_sale * ri.quantity) as acc_sum FROM receipt_items ri JOIN products p ON ri.product_id = p.id JOIN receipts r ON ri.receipt_id = r.id WHERE (r.status IN ('REDEEMED', 'PAID', 'COMPLETED') OR r.is_paid = true) AND (p.category = 'ACC' OR p.category = 'ACCESSORY') AND r.order_date BETWEEN ? AND ? GROUP BY r.seller_name";
        String servQuery = "SELECT r.seller_name, SUM(rs.price_at_sale) as serv_sum FROM receipt_services rs JOIN receipts r ON rs.receipt_id = r.id WHERE (r.status IN ('REDEEMED', 'PAID', 'COMPLETED') OR r.is_paid = true) AND r.order_date BETWEEN ? AND ? GROUP BY r.seller_name";
        String masterBonusQuery = "SELECT assigned_master, SUM(bonus_earned) as total_bonus FROM receipt_services_execution WHERE status = 'COMPLETED' AND completed_at BETWEEN ? AND ? GROUP BY assigned_master";

        Map<String, Double> masterBonusesMap = new HashMap<>();

        try (Connection conn = DatabaseConfig.getConnection()) {
            // 1. Оборот та кількість чеків
            try (PreparedStatement ps = conn.prepareStatement(baseReceiptsQuery)) {
                ps.setDate(1, Date.valueOf(from)); ps.setDate(2, Date.valueOf(to));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String name = rs.getString("seller_name"); double price = rs.getDouble("total_price");
                        map.putIfAbsent(name, new SellerKpi(name)); SellerKpi sk = map.get(name); sk.setRevenue(sk.getRevenue() + price); sk.setReceiptsCount(sk.getReceiptsCount() + 1);
                    }
                }
            }
            // 2. Кількість проданого товару
            try (PreparedStatement ps = conn.prepareStatement(itemsQtyQuery)) {
                ps.setDate(1, Date.valueOf(from)); ps.setDate(2, Date.valueOf(to));
                try (ResultSet rs = ps.executeQuery()) { while (rs.next()) { SellerKpi sk = map.get(rs.getString("seller_name")); if (sk != null) sk.setItemsCount(sk.getItemsCount() + rs.getInt("qty_sum")); } }
            }
            // 3. Кількість проданих послуг
            try (PreparedStatement ps = conn.prepareStatement(servicesQtyQuery)) {
                ps.setDate(1, Date.valueOf(from)); ps.setDate(2, Date.valueOf(to));
                try (ResultSet rs = ps.executeQuery()) { while (rs.next()) { SellerKpi sk = map.get(rs.getString("seller_name")); if (sk != null) sk.setItemsCount(sk.getItemsCount() + rs.getInt("serv_count")); } }
            }
            // 4. Оборот аксесуарів
            try (PreparedStatement ps = conn.prepareStatement(accQuery)) {
                ps.setDate(1, Date.valueOf(from)); ps.setDate(2, Date.valueOf(to));
                try (ResultSet rs = ps.executeQuery()) { while (rs.next()) { SellerKpi sk = map.get(rs.getString("seller_name")); if (sk != null) sk.setAccessoriesRevenue(sk.getAccessoriesRevenue() + rs.getDouble("acc_sum")); } }
            }
            // 5. Оборот сервісних послуг
            try (PreparedStatement ps = conn.prepareStatement(servQuery)) {
                ps.setDate(1, Date.valueOf(from)); ps.setDate(2, Date.valueOf(to));
                try (ResultSet rs = ps.executeQuery()) { while (rs.next()) { SellerKpi sk = map.get(rs.getString("seller_name")); if (sk != null) sk.setServicesRevenue(sk.getServicesRevenue() + rs.getDouble("serv_sum")); } }
            }
            // 6. Фіксовані бонуси за актами виконаних робіт (налаштування)
            try (PreparedStatement ps = conn.prepareStatement(masterBonusQuery)) {
                ps.setTimestamp(1, java.sql.Timestamp.valueOf(from.atStartOfDay()));
                ps.setTimestamp(2, java.sql.Timestamp.valueOf(to.atTime(23, 59, 59)));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        masterBonusesMap.put(rs.getString("assigned_master"), rs.getDouble("total_bonus"));
                    }
                }
            } catch (Exception ex) {
                System.err.println("⚠️ Попередження: Не вдалося зчитати бонуси налаштувальника, перевірте структуру бази.");
                ex.printStackTrace();
            }

            // 7. Розрахунок відсотків часток та підсумовування повної зарплати
            for (SellerKpi sk : map.values()) {
                if (sk.getReceiptsCount() > 0) {
                    sk.setAvgCheck(sk.getRevenue() / sk.getReceiptsCount());
                    sk.setSellerUpt((double) sk.getItemsCount() / sk.getReceiptsCount());
                }
                if (totalStoreRevenue > 0) sk.setStoreSharePercent((sk.getRevenue() / totalStoreRevenue) * 100.0);
                if (sk.getRevenue() > 0) {
                    sk.setServiceSharePercent((sk.getServicesRevenue() / sk.getRevenue()) * 100.0);
                    sk.setAccessorySharePercent((sk.getAccessoriesRevenue() / sk.getRevenue()) * 100.0);
                }

                double baseGoodsSalary = getSellerSalaryBudget(sk.getSellerName(), from.getMonthValue(), from.getYear());
                double masterBonus = masterBonusesMap.getOrDefault(sk.getSellerName(), 0.0);

                // Загальна зарплата: Відсоток від продажів + бонуси за актами виконаних послуг
                sk.setEarnedSalary(baseGoodsSalary + masterBonus);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return new ArrayList<>(map.values());
    }

    // Розрахунок відсоткової частини зарплати продавця на основі ABC-категорій
    public double getSellerSalaryBudget(String username, int month, int year) {
        double salary = 0.0;
        String sql = "SELECT SUM(" +
                "  CASE " +
                "    WHEN rs.price_at_sale IS NOT NULL THEN rs.price_at_sale * (c.services_rate / 100.0) " +
                "    WHEN p.category = 'ACC' AND p.abc_category = 'A' THEN (ri.price_at_sale * ri.quantity) * (c.acc_a / 100.0) " +
                "    WHEN p.category = 'ACC' AND p.abc_category = 'B' THEN (ri.price_at_sale * ri.quantity) * (c.acc_b / 100.0) " +
                "    WHEN p.category = 'ACC' AND p.abc_category = 'C' THEN (ri.price_at_sale * ri.quantity) * (c.acc_c / 100.0) " +
                "    WHEN p.category = 'DIG' AND p.abc_category = 'A' THEN (ri.price_at_sale * ri.quantity) * (c.dig_a / 100.0) " +
                "    WHEN p.category = 'DIG' AND p.abc_category = 'B' THEN (ri.price_at_sale * ri.quantity) * (c.dig_b / 100.0) " +
                "    WHEN p.category = 'DIG' AND p.abc_category = 'C' THEN (ri.price_at_sale * ri.quantity) * (c.dig_c / 100.0) " +
                "    WHEN p.category = 'IT' AND p.abc_category = 'A' THEN (ri.price_at_sale * ri.quantity) * (c.it_a / 100.0) " +
                "    WHEN p.category = 'IT' AND p.abc_category = 'B' THEN (ri.price_at_sale * ri.quantity) * (c.it_b / 100.0) " +
                "    WHEN p.category = 'IT' AND p.abc_category = 'C' THEN (ri.price_at_sale * ri.quantity) * (c.it_c / 100.0) " +
                "    ELSE 0 " +
                "  END) as salary_sum " +
                "FROM receipts r " +
                "LEFT JOIN bonus_coefficients c ON EXTRACT(MONTH FROM r.order_date) = c.coef_month AND EXTRACT(YEAR FROM r.order_date) = c.coef_year " +
                "LEFT JOIN receipt_items ri ON ri.receipt_id = r.id " +
                "LEFT JOIN products p ON ri.product_id = p.id " +
                "LEFT JOIN receipt_services rs ON rs.receipt_id = r.id " +
                "WHERE LOWER(r.seller_name) = LOWER(?) AND EXTRACT(MONTH FROM r.order_date) = ? AND EXTRACT(YEAR FROM r.order_date) = ? " +
                "AND (r.status IN ('REDEEMED', 'PAID', 'COMPLETED') OR r.is_paid = true)";

        try (Connection conn = DatabaseConfig.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username); ps.setInt(2, month); ps.setInt(3, year);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) salary = rs.getDouble("salary_sum"); }
        } catch (Exception e) { e.printStackTrace(); }
        return salary;
    }

    // Динаміка нарахування зарплати продавця по днях для BarChart
    public Map<LocalDate, Double> getSellerDailySalaryDynamics(String username, int month, int year) {
        Map<LocalDate, Double> map = new TreeMap<>();
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());
        while (!start.isAfter(end)) { map.put(start, 0.0); start = start.plusDays(1); }

        String sql = "SELECT r.order_date, SUM(" +
                "  CASE " +
                "    WHEN rs.price_at_sale IS NOT NULL THEN rs.price_at_sale * (c.services_rate / 100.0) " +
                "    WHEN p.category = 'ACC' AND p.abc_category = 'A' THEN (ri.price_at_sale * ri.quantity) * (c.acc_a / 100.0) " +
                "    WHEN p.category = 'ACC' AND p.abc_category = 'B' THEN (ri.price_at_sale * ri.quantity) * (c.acc_b / 100.0) " +
                "    WHEN p.category = 'ACC' AND p.abc_category = 'C' THEN (ri.price_at_sale * ri.quantity) * (c.acc_c / 100.0) " +
                "    WHEN p.category = 'DIG' AND p.abc_category = 'A' THEN (ri.price_at_sale * ri.quantity) * (c.dig_a / 100.0) " +
                "    WHEN p.category = 'DIG' AND p.abc_category = 'B' THEN (ri.price_at_sale * ri.quantity) * (c.dig_b / 100.0) " +
                "    WHEN p.category = 'DIG' AND p.abc_category = 'C' THEN (ri.price_at_sale * ri.quantity) * (c.dig_c / 100.0) " +
                "    WHEN p.category = 'IT' AND p.abc_category = 'A' THEN (ri.price_at_sale * ri.quantity) * (c.it_a / 100.0) " +
                "    WHEN p.category = 'IT' AND p.abc_category = 'B' THEN (ri.price_at_sale * ri.quantity) * (c.it_b / 100.0) " +
                "    WHEN p.category = 'IT' AND p.abc_category = 'C' THEN (ri.price_at_sale * ri.quantity) * (c.it_c / 100.0) " +
                "    ELSE 0 " +
                "  END) as daily_bonus " +
                "FROM receipts r " +
                "LEFT JOIN bonus_coefficients c ON EXTRACT(MONTH FROM r.order_date) = c.coef_month AND EXTRACT(YEAR FROM r.order_date) = c.coef_year " +
                "LEFT JOIN receipt_items ri ON ri.receipt_id = r.id " +
                "LEFT JOIN products p ON ri.product_id = p.id " +
                "LEFT JOIN receipt_services rs ON rs.receipt_id = r.id " +
                "WHERE LOWER(r.seller_name) = LOWER(?) AND EXTRACT(MONTH FROM r.order_date) = ? AND EXTRACT(YEAR FROM r.order_date) = ? " +
                "AND (r.status IN ('REDEEMED', 'PAID', 'COMPLETED') OR r.is_paid = true) GROUP BY r.order_date";

        try (Connection conn = DatabaseConfig.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username); ps.setInt(2, month); ps.setInt(3, year);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date sqldate = rs.getDate("order_date");
                    if (sqldate != null) map.put(sqldate.toLocalDate(), rs.getDouble("daily_bonus"));
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return map;
    }

    // Завантаження активних мотиваційних коефіцієнтів
    public Map<String, Double> loadActiveCoefficients(int month, int year) {
        Map<String, Double> coefs = new HashMap<>();
        String sql = "SELECT * FROM bonus_coefficients WHERE coef_month = ? AND coef_year = ?";
        try (Connection conn = DatabaseConfig.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, month); ps.setInt(2, year);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    coefs.put("acc_a", rs.getDouble("acc_a")); coefs.put("acc_b", rs.getDouble("acc_b")); coefs.put("acc_c", rs.getDouble("acc_c"));
                    coefs.put("dig_a", rs.getDouble("dig_a")); coefs.put("dig_b", rs.getDouble("dig_b")); coefs.put("dig_c", rs.getDouble("dig_c"));
                    coefs.put("it_a", rs.getDouble("it_a")); coefs.put("it_b", rs.getDouble("it_b")); coefs.put("it_c", rs.getDouble("it_c"));
                    coefs.put("services_rate", rs.getDouble("services_rate"));
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return coefs;
    }

    // Збереження нових мотиваційних коефіцієнтів
    public boolean saveBonusCoefficients(int month, int year, Map<String, Double> c) {
        String sql = "INSERT INTO bonus_coefficients (coef_month, coef_year, acc_a, acc_b, acc_c, dig_a, dig_b, dig_c, it_a, it_b, it_c, services_rate) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, month); ps.setInt(2, year);
            ps.setDouble(3, c.get("acc_a")); ps.setDouble(4, c.get("acc_b")); ps.setDouble(5, c.get("acc_c"));
            ps.setDouble(6, c.get("dig_a")); ps.setDouble(7, c.get("dig_b")); ps.setDouble(8, c.get("dig_c"));
            ps.setDouble(9, c.get("it_a"));  ps.setDouble(10, c.get("it_b")); ps.setDouble(11, c.get("it_c"));
            ps.setDouble(12, c.get("services_rate"));
            ps.executeUpdate(); return true;
        } catch (Exception e) { return false; }
    }

    // Генерація рекомендованих коефіцієнтів на основі порівняння виторгу за два попередні місяці
    public Map<String, Double> generateSuggestedCoefficients() {
        Map<String, Double> sug = new HashMap<>();
        sug.put("acc_a", 2.0); sug.put("acc_b", 1.5); sug.put("acc_c", 0.8);
        sug.put("dig_a", 1.1); sug.put("dig_b", 0.7); sug.put("dig_c", 0.4);
        sug.put("it_a", 1.0);  sug.put("it_b", 0.6);  sug.put("it_c", 0.3);
        sug.put("services_rate", 6.0);

        LocalDate today = LocalDate.now();
        LocalDate lastMonthStart = today.minusMonths(1).withDayOfMonth(1);
        LocalDate lastMonthEnd = today.withDayOfMonth(1).minusDays(1);
        LocalDate twoMonthsAgoStart = today.minusMonths(2).withDayOfMonth(1);
        LocalDate twoMonthsAgoEnd = today.minusMonths(1).withDayOfMonth(1).minusDays(1);

        try (Connection conn = DatabaseConfig.getConnection()) {
            double rev1 = 0, rev2 = 0;
            String sql = "SELECT SUM(total_price) as total FROM receipts WHERE (status IN ('REDEEMED', 'PAID', 'COMPLETED') OR is_paid = true) AND order_date BETWEEN ? AND ?";

            // Оборот за два місяці тому
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDate(1, Date.valueOf(twoMonthsAgoStart)); ps.setDate(2, Date.valueOf(twoMonthsAgoEnd));
                try (ResultSet rs = ps.executeQuery()) { if (rs.next()) rev1 = rs.getDouble("total"); }
            }

            // Оборот за минулий місяць
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDate(1, Date.valueOf(lastMonthStart)); ps.setDate(2, Date.valueOf(lastMonthEnd));
                try (ResultSet rs = ps.executeQuery()) { if (rs.next()) rev2 = rs.getDouble("total"); }
            }

            // Якщо виторг впав — пропонуємо підвищені коефіцієнти для стимуляції
            if (rev2 > 0 && rev2 < rev1) {
                sug.put("acc_a", 2.2); sug.put("acc_b", 1.6); sug.put("acc_c", 1.0);
                sug.put("dig_a", 1.2); sug.put("it_a", 1.1);
                sug.put("services_rate", 6.5);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return sug;
    }

    // Загальний виторг магазину по днях
    public Map<LocalDate, Double> getDailyRevenue(LocalDate from, LocalDate to) {
        Map<LocalDate, Double> map = new TreeMap<>(); LocalDate start = from;
        while (!start.isAfter(to)) { map.put(start, 0.0); start = start.plusDays(1); }
        String sql = "SELECT order_date, SUM(total_price) as daily_sum FROM receipts WHERE (status IN ('REDEEMED', 'PAID', 'COMPLETED') OR is_paid = true) AND order_date BETWEEN ? AND ? GROUP BY order_date";
        try (Connection conn = DatabaseConfig.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(from)); ps.setDate(2, Date.valueOf(to));
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) { map.put(rs.getDate("order_date").toLocalDate(), rs.getDouble("daily_sum")); } }
        } catch (Exception e) { e.printStackTrace(); }
        return map;
    }

    // Генерація базового рекомендованого плану для магазину
    public Map<String, Double> calculateSuggestedPlan() {
        Map<String, Double> suggestions = new HashMap<>();
        suggestions.put("revenue", 650000.0); suggestions.put("services", 12.0); suggestions.put("accessories", 11.0); suggestions.put("upt", 1.45); suggestions.put("conversion", 6.0); suggestions.put("avg_check", 7000.0);
        return suggestions;
    }

    // Збереження встановленого плану магазину
    public boolean saveStorePlan(int month, int year, double rev, double serv, double acc, double upt, double conv, double check) {
        String sql = "INSERT INTO store_plans (plan_month, plan_year, revenue_plan, services_share_plan, accessories_share_plan, upt_plan, conversion_plan, avg_check_plan) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, month); ps.setInt(2, year); ps.setDouble(3, rev); ps.setDouble(4, serv); ps.setDouble(5, acc); ps.setDouble(6, upt); ps.setDouble(7, conv); ps.setDouble(8, check);
            ps.executeUpdate(); return true;
        } catch (SQLException e) { return false; }
    }

    // Деталізований виторг по днях (Загальний, послуги, аксесуари) для головного графіка директора
    public Map<LocalDate, double[]> getDailyDetailedRevenue(LocalDate from, LocalDate to) {
        Map<LocalDate, double[]> map = new TreeMap<>();
        LocalDate start = from;

        while (!start.isAfter(to)) {
            map.put(start, new double[]{0.0, 0.0, 0.0});
            start = start.plusDays(1);
        }

        String sqlTotal = "SELECT order_date, SUM(total_price) as daily_sum FROM receipts WHERE (status IN ('REDEEMED', 'PAID', 'COMPLETED') OR is_paid = true) AND order_date BETWEEN ? AND ? GROUP BY order_date";
        String sqlServ = "SELECT r.order_date, SUM(rs.price_at_sale) as daily_serv FROM receipt_services rs JOIN receipts r ON rs.receipt_id = r.id WHERE (r.status IN ('REDEEMED', 'PAID', 'COMPLETED') OR r.is_paid = true) AND r.order_date BETWEEN ? AND ? GROUP BY r.order_date";
        String sqlAcc = "SELECT r.order_date, SUM(ri.price_at_sale * ri.quantity) as daily_acc FROM receipt_items ri JOIN products p ON ri.product_id = p.id JOIN receipts r ON ri.receipt_id = r.id WHERE (r.status IN ('REDEEMED', 'PAID', 'COMPLETED') OR r.is_paid = true) AND p.category IN ('ACC', 'ACCESSORY') AND r.order_date BETWEEN ? AND ? GROUP BY r.order_date";

        try (Connection conn = DatabaseConfig.getConnection()) {
            // 1. Загальний товарообіг
            try (PreparedStatement ps = conn.prepareStatement(sqlTotal)) {
                ps.setDate(1, Date.valueOf(from)); ps.setDate(2, Date.valueOf(to));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        LocalDate d = rs.getDate("order_date").toLocalDate();
                        if (map.containsKey(d)) map.get(d)[0] = rs.getDouble("daily_sum");
                    }
                }
            }
            // 2. Послуги
            try (PreparedStatement ps = conn.prepareStatement(sqlServ)) {
                ps.setDate(1, Date.valueOf(from)); ps.setDate(2, Date.valueOf(to));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        LocalDate d = rs.getDate("order_date").toLocalDate();
                        if (map.containsKey(d)) {
                            map.get(d)[1] = rs.getDouble("daily_serv");
                            map.get(d)[0] += rs.getDouble("daily_serv");
                        }
                    }
                }
            }
            // 3. Аксесуари
            try (PreparedStatement ps = conn.prepareStatement(sqlAcc)) {
                ps.setDate(1, Date.valueOf(from)); ps.setDate(2, Date.valueOf(to));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        LocalDate d = rs.getDate("order_date").toLocalDate();
                        if (map.containsKey(d)) map.get(d)[2] = rs.getDouble("daily_acc");
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return map;
    }
}