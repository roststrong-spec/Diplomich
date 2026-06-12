package crm.ui.dashboard;

import crm.analytics.AnalyticsDirc;
import crm.core.model.Order;
import crm.core.model.Product;
import crm.core.model.Role;
import crm.database.impl.OrderRepositoryImpl;
import crm.ui.api.CrmPage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class AccountantPageView implements CrmPage {

    private final OrderRepositoryImpl orderRepository = new OrderRepositoryImpl();
    private final AnalyticsDirc analyticsService = new AnalyticsDirc();

    private final TabPane rootTabPane = new TabPane();

    // Панелі вкладок інтерфейсу
    private final VBox pnlProfit = new VBox(15);
    private final VBox pnlStaff = new VBox(12);
    private final VBox pnlRegisters = new VBox(12);
    private final VBox pnlReturns = new VBox(12);

    // Компоненти вкладки P&L
    private final DatePicker dateFrom = new DatePicker(LocalDate.now().withDayOfMonth(1));
    private final DatePicker dateTo = new DatePicker(LocalDate.now());
    private final Button btnRefreshPnL = new Button("🔄 Сформувати фінансовий баланс");

    private final Label lblTurnover = new Label("0.00 ₴");
    private final Label lblServices = new Label("0.00 ₴");
    private final Label lblTerminalFee = new Label("0.00 ₴");
    private final Label lblStateTaxes = new Label("0.00 ₴");
    private final Label lblStaffBonuses = new Label("0.00 ₴");
    private final Label lblStaffSetupBonus = new Label("0.00 ₴");
    private final Label lblTotalBaseSalaries = new Label("0.00 ₴");
    private final Label lblNetProfit = new Label("0.00 ₴");

    // Компоненти відомості ЗП
    private final ComboBox<String> comboMonth = new ComboBox<>();
    private final Button btnCalculateStaff = new Button("📊 Розрахувати відомість ЗП");
    private final ListView<String> salaryListView = new ListView<>();
    private final ObservableList<String> salaryListData = FXCollections.observableArrayList();
    private final Button btnReleasePayout = new Button("💸 Вивільнити виплату вручну (Аванс / Основна ЗП)");
    private final ListView<String> historyListView = new ListView<>();
    private final ObservableList<String> historyListData = FXCollections.observableArrayList();

    // Списки для касових змін та повернень
    private final ListView<String> cashRegistersListView = new ListView<>();
    private final ObservableList<String> cashRegistersData = FXCollections.observableArrayList();

    private final ListView<String> returnsListView = new ListView<>();
    private final ObservableList<String> returnsData = FXCollections.observableArrayList();

    public AccountantPageView() {
        rootTabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        // Вкладка 1: Фінансовий баланс (P&L)
        pnlProfit.setPadding(new Insets(25));
        HBox topFilterBox = new HBox(12, new Label("З:"), dateFrom, new Label("По:"), dateTo, btnRefreshPnL);
        topFilterBox.setAlignment(Pos.CENTER_LEFT);
        topFilterBox.setStyle("-fx-background-color: white; -fx-padding: 12; -fx-border-color: #e2e8f0; -fx-border-radius: 6;");

        GridPane pnlGrid = new GridPane(); pnlGrid.setHgap(35); pnlGrid.setVgap(12); pnlGrid.setPadding(new Insets(10));
        setupMetricCard(pnlGrid, "💰 Загальний товарообіг (Гроші за гаджети):", lblTurnover, 0);
        setupMetricCard(pnlGrid, "🛠️ Окремо виручка за Послуги:", lblServices, 1);

        lblTerminalFee.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #e74c3c;");
        lblStateTaxes.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #e74c3c;");
        setupMetricCard(pnlGrid, "🏦 Комісія банківського терміналу (Еквайринг 1.5% з карт):", lblTerminalFee, 2);
        setupMetricCard(pnlGrid, "🏛️ Державні збори (Податок з обороту 5%):", lblStateTaxes, 3);

        setupMetricCard(pnlGrid, "📉 Виділено на бонуси за товары (1%):", lblStaffBonuses, 4);
        setupMetricCard(pnlGrid, "📉 Виплачено за Акти Налаштувань:", lblStaffSetupBonus, 5);
        setupMetricCard(pnlGrid, "📉 Сумарний фонд розрахованих окладів:", lblTotalBaseSalaries, 6);

        lblNetProfit.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #27ae60;");
        setupMetricCard(pnlGrid, "👑 ЧИСТИЙ ПРИБУТОК ПІДПРИЄМСТВА (EBITDA):", lblNetProfit, 7);

        btnRefreshPnL.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-weight: bold;");
        btnRefreshPnL.setOnAction(e -> calculateCompanyPnL());

        pnlProfit.getChildren().addAll(new Label("📊 Управлінський фінансовий звіт (Податки, Еквайринг та Оборот)"), topFilterBox, pnlGrid);
        rootTabPane.getTabs().add(new Tab("📊 Фінансовий Баланс", pnlProfit));

        // Вкладка 2: Відомість ЗП персоналу
        pnlStaff.setPadding(new Insets(20));
        comboMonth.setItems(FXCollections.observableArrayList("Січень", "Лютий", "Березень", "Квітень", "Травень", "Червень", "Липень", "Серпень", "Вересень", "Жовтень", "Листопад", "Грудень"));
        comboMonth.getSelectionModel().select(LocalDate.now().getMonthValue() - 1);

        btnCalculateStaff.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-weight: bold;");
        btnCalculateStaff.setOnAction(e -> calculateStaffSalarySheet());

        HBox staffTopBox = new HBox(15, new Label("Звітний місяць:"), comboMonth, btnCalculateStaff);
        staffTopBox.setAlignment(Pos.CENTER_LEFT);
        staffTopBox.setStyle("-fx-background-color: white; -fx-padding: 12; -fx-border-color: #e2e8f0; -fx-border-radius: 6;");

        salaryListView.setItems(salaryListData); salaryListView.setPrefHeight(180);
        btnReleasePayout.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
        btnReleasePayout.setOnAction(e -> handleReleasePayoutDialog());

        historyListView.setItems(historyListData); historyListView.setPrefHeight(120);

        pnlStaff.getChildren().addAll(
                new Label("🧾 Розрахунково-платіжна відомість за місяць:"), staffTopBox, salaryListView, btnReleasePayout,
                new Separator(), new Label("📜 Журнал фактично вивільнених транзакцій (Каса виплат):"), historyListView
        );
        rootTabPane.getTabs().add(new Tab("👥 Відомість ЗП Персоналу", pnlStaff));

        // Вкладка 3: Журнал касових змін
        pnlRegisters.setPadding(new Insets(20));
        cashRegistersListView.setItems(cashRegistersData);
        cashRegistersListView.setPrefHeight(450);
        cashRegistersListView.setCellFactory(lv -> new ListCell<String>() {
            @Override protected void updateItem(String item, boolean em) {
                super.updateItem(item, em);
                if (em || item == null) { setText(null); setStyle(null); }
                else {
                    setText(item);
                    if (item.contains("Каса ВІДКРИТА") || item.contains("Активна")) {
                        setStyle("-fx-background-color: #ebf5fb; -fx-text-fill: #2980b9; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-background-color: #ffffff; -fx-text-fill: #2f3542; -fx-font-weight: bold; -fx-border-color: #ffffff; -fx-border-width: 0 0 2 0;");
                    }
                }
            }
        });
        Button btnRefreshRegisters = new Button("🔄 Синхронізувати зміни з РРО");
        btnRefreshRegisters.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-weight: bold;");
        btnRefreshRegisters.setOnAction(e -> reloadCashRegistersFromDatabase());

        pnlRegisters.getChildren().addAll(new Label("📋 Реєстр добових фіскальних змін каси (Z-Звіти та інкасації):"), cashRegistersListView, btnRefreshRegisters);
        rootTabPane.getTabs().add(new Tab("📋 Зміни Каси", pnlRegisters));

        // Вкладка 4: Журнал повернень
        pnlReturns.setPadding(new Insets(20));
        returnsListView.setItems(returnsData);
        returnsListView.setPrefHeight(450);
        returnsListView.setCellFactory(lv -> new ListCell<String>() {
            @Override protected void updateItem(String item, boolean em) {
                super.updateItem(item, em);
                if (em || item == null) { setText(null); setStyle(null); }
                else {
                    setText(item);
                    if (item.contains("Брак") || item.contains("Сервіс") || item.contains("Брак/Сервіс")) {
                        setStyle("-fx-background-color: #fdf2f2; -fx-text-fill: #c92a2a; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-background-color: #ebfbee; -fx-text-fill: #2b8a3e; -fx-font-weight: bold; -fx-border-color: #dcdde1; -fx-border-width: 0 0 1 0;");
                    }
                }
            }
        });
        Button btnRefreshReturns = new Button("🔄 Оновити відомість видатків каси");
        btnRefreshReturns.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-weight: bold;");
        btnRefreshReturns.setOnAction(e -> reloadReturnsFromDatabase());

        pnlReturns.getChildren().addAll(new Label("⏪ Журнал фіскальних видатків каси РРО (Повернення товарів покупцям):"), returnsListView, btnRefreshReturns);
        rootTabPane.getTabs().add(new Tab("⏪ Журнал Повернень", pnlReturns));

        refreshAllData();
    }

    private void setupMetricCard(GridPane grid, String labelText, Label valLabel, int row) {
        Label title = new Label(labelText); title.setStyle("-fx-font-weight: bold; -fx-text-fill: #57606f;");
        if (!valLabel.getStyle().contains("-fx-font-size")) valLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2f3542;");
        grid.add(title, 0, row); grid.add(valLabel, 1, row);
    }

    // Завантаження історії касових змін із бази
    private void reloadCashRegistersFromDatabase() {
        cashRegistersData.clear();
        cashRegistersData.addAll(orderRepository.getHistoricalCashReports());
    }

    // Завантаження фіскальних повернень із бази
    private void reloadReturnsFromDatabase() {
        returnsData.clear();
        List<String> returns = orderRepository.getReturnsLogStrings();
        if (returns.isEmpty()) {
            returnsData.add("ℹ Офіційні повернення коштів за чеками в базі даних поки що відсутні.");
        } else {
            returnsData.addAll(returns);
        }
    }

    // Розрахунок P&L балансу (Виторг, податки, еквайринг, витратна частина)
    private void calculateCompanyPnL() {
        LocalDate from = dateFrom.getValue(); LocalDate to = dateTo.getValue();
        AnalyticsDirc.StoreKpi storeKpi = analyticsService.calculateStoreKpi(from, to);
        List<AnalyticsDirc.SellerKpi> sellers = analyticsService.calculateSellersKpi(from, to, storeKpi.getTotalRevenue());

        double turnover = storeKpi.getTotalRevenue() - storeKpi.getServicesRevenue();
        double services = storeKpi.getServicesRevenue();
        double grandTotalRevenue = turnover + services;

        double estimatedTerminalSales = grandTotalRevenue * 0.70;
        double terminalFee = estimatedTerminalSales * 0.015;
        double stateTaxes = grandTotalRevenue * 0.05;

        double goodsBonus = 0.0;
        for (AnalyticsDirc.SellerKpi sk : sellers) goodsBonus += (sk.getRevenue() * 0.01);

        double setupBonus = 0.0;
        String sql = "SELECT SUM(bonus_earned) FROM receipt_services_execution WHERE status = 'COMPLETED' AND completed_at BETWEEN ? AND ?";
        try (java.sql.Connection conn = crm.database.api.DatabaseConfig.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, java.sql.Timestamp.valueOf(from.atStartOfDay()));
            ps.setTimestamp(2, java.sql.Timestamp.valueOf(to.atTime(23, 59, 59)));
            try (java.sql.ResultSet rs = ps.executeQuery()) { if (rs.next()) setupBonus = rs.getDouble(1); }
        } catch (Exception e) { e.printStackTrace(); }

        // Розрахунок фонду базових ставок з урахуванням виконання плану
        double planPerformance = storeKpi.getRevenuePlan() > 0 ? (storeKpi.getTotalRevenue() / storeKpi.getRevenuePlan()) : 1.0;
        double sellerBase = 20000.0;

        double cPct = planPerformance * 100.0;
        double cashierCoeff = (cPct < 65.0) ? 0.60 : (cPct < 80.0 ? 0.75 : (cPct < 95.0 ? 0.90 : 1.00));
        double cashierBase = 25000.0 * cashierCoeff;

        double servPct = (storeKpi.getServicesSharePlan() > 0 ? (storeKpi.getServiceSharePercent() / storeKpi.getServicesSharePlan()) : 1.0) * 100.0;
        double avgDirPerf = (cPct + servPct) / 2.0;
        double dirCoeff = (avgDirPerf < 50.0) ? 0.50 : (avgDirPerf < 85.0 ? 0.65 : (avgDirPerf < 95.0 ? 0.85 : (avgDirPerf < 100.0 ? 0.95 : (avgDirPerf < 115.0 ? 1.00 : 1.07))));
        double directorBase = 35000.0 * dirCoeff;

        double totalBaseSalaries = sellerBase + cashierBase + directorBase;
        double totalExpenses = goodsBonus + setupBonus + totalBaseSalaries + terminalFee + stateTaxes;
        double netProfit = grandTotalRevenue - totalExpenses;

        lblTurnover.setText(String.format("%.2f ₴", turnover));
        lblServices.setText(String.format("%.2f ₴", services));
        lblTerminalFee.setText(String.format("- %.2f ₴", terminalFee));
        lblStateTaxes.setText(String.format("- %.2f ₴", stateTaxes));
        lblStaffBonuses.setText(String.format("%.2f ₴", goodsBonus));
        lblStaffSetupBonus.setText(String.format("%.2f ₴", setupBonus));
        lblTotalBaseSalaries.setText(String.format("%.2f ₴", totalBaseSalaries));
        lblNetProfit.setText(String.format("%.2f ₴", netProfit));
    }

    // Формування розрахунково-платіжної відомості за матрицею ролей
    private void calculateStaffSalarySheet() {
        salaryListData.clear();
        int monthNum = comboMonth.getSelectionModel().getSelectedIndex() + 1;
        int yearNum = 2026;

        LocalDate from = java.time.LocalDate.of(yearNum, monthNum, 1);
        LocalDate to = from.withDayOfMonth(from.lengthOfMonth());

        AnalyticsDirc.StoreKpi storeKpi = analyticsService.calculateStoreKpi(from, to);
        List<AnalyticsDirc.SellerKpi> sellers = analyticsService.calculateSellersKpi(from, to, storeKpi.getTotalRevenue());

        // 1. Продавець
        double sellerFullBase = 20000.0;
        double sellerBonusGoods = 0.0;
        double sellerSetupBonus = 0.0;

        for (AnalyticsDirc.SellerKpi sk : sellers) {
            if (sk.getSellerName().equalsIgnoreCase("Shevchenko")) {
                sellerBonusGoods = sk.getRevenue() * 0.01;
                sellerSetupBonus = sk.getEarnedSalary() - (sk.getRevenue() * 0.01);
            }
        }
        if (sellerSetupBonus < 0) sellerSetupBonus = 0;
        double sellerTotal = sellerFullBase + sellerBonusGoods + sellerSetupBonus;
        String sStatus = orderRepository.getPayoutStatusWithAutoRelease("Shevchenko", yearNum, monthNum, sellerFullBase, sellerBonusGoods, sellerSetupBonus, sellerTotal);
        salaryListData.add(formatPayoutRow("Продавець: Shevchenko", sellerFullBase, sellerFullBase, sellerBonusGoods, sellerSetupBonus, sellerTotal, sStatus));

        // 2. Касир
        double cashierFullBase = 25000.0;
        double planPerformance = storeKpi.getRevenuePlan() > 0 ? (storeKpi.getTotalRevenue() / storeKpi.getRevenuePlan()) : 1.0;
        double cPct = planPerformance * 100.0;
        double cashierCoeff = (cPct < 65.0) ? 0.60 : (cPct < 80.0 ? 0.75 : (cPct < 95.0 ? 0.90 : 1.00));
        double cashierBaseCalculated = cashierFullBase * cashierCoeff;

        String cStatus = orderRepository.getPayoutStatusWithAutoRelease("Boyko", yearNum, monthNum, cashierBaseCalculated, 0, 0, cashierBaseCalculated);
        salaryListData.add(formatPayoutRow("Касир: Boyko", cashierFullBase, cashierBaseCalculated, 0, 0, cashierBaseCalculated, cStatus));

        // 3. Директор
        double directorFullBase = 35000.0;
        double servPct = (storeKpi.getServicesSharePlan() > 0 ? (storeKpi.getServiceSharePercent() / storeKpi.getServicesSharePlan()) : 1.0) * 100.0;
        double avgDirectorPerformance = (cPct + servPct) / 2.0;

        double directorCoeff = (avgDirectorPerformance < 50.0) ? 0.50 : (avgDirectorPerformance < 85.0 ? 0.65 : (avgDirectorPerformance < 95.0 ? 0.85 : (avgDirectorPerformance < 100.0 ? 0.95 : (avgDirectorPerformance < 115.0 ? 1.00 : 1.07))));
        double directorBaseCalculated = directorFullBase * directorCoeff;

        String dStatus = orderRepository.getPayoutStatusWithAutoRelease("petrovich", yearNum, monthNum, directorBaseCalculated, 0, 0, directorBaseCalculated);
        salaryListData.add(formatPayoutRow("Директор: petrovich", directorFullBase, directorBaseCalculated, 0, 0, directorBaseCalculated, dStatus));

        historyListData.clear(); historyListData.addAll(orderRepository.getPayoutsHistoryLog());
    }

    private String formatPayoutRow(String label, double fullBase, double factBase, double bonus, double setup, double total, String status) {
        String statusLabel = " [💸 РОЗРАХОВАНО]";
        if (status.equals("ADVANCE_PAID")) statusLabel = " [⚠️ ВИПЛАЧЕНО АВАНС]";
        if (status.equals("FULLY_PAID")) statusLabel = " [✅ ПОВНІСТЮ ВИПЛАЧЕНО]";
        return String.format("%s | Базова ставка: %.0f ₴ | Факт Ставка: %.2f ₴ | Бонуси: %.2f ₴ | Сервіс: %.2f ₴ | НА РУКИ: %.2f ₴%s",
                label, fullBase, factBase, bonus, setup, total, statusLabel);
    }

    // Модальне вікно керування виплатами (Аванс / Залишок)
    private void handleReleasePayoutDialog() {
        String selected = salaryListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            new Alert(Alert.AlertType.WARNING, "Будь ласка, оберіть співробітника зі списку!").showAndWait(); return;
        }

        String empName = selected.split(": ")[1].split(" \\|")[0].trim();
        double totalSum = Double.parseDouble(selected.split("НА РУКИ: ")[1].split(" ₴")[0].replace(",", ".").trim());
        int monthNum = comboMonth.getSelectionModel().getSelectedIndex() + 1;
        int yearNum = 2026;

        LocalDate today = LocalDate.now();
        Stage dialog = new Stage(); dialog.initModality(Modality.APPLICATION_MODAL); dialog.setTitle("Керування виплатами для " + empName);

        VBox box = new VBox(15); box.setPadding(new Insets(20));
        Label lblInfo = new Label("Працівник: " + empName + "\nНараховано до виплати: " + totalSum + " ₴");
        lblInfo.setStyle("-fx-font-weight: bold;");

        Button btnPayAdvance = new Button("⬇️ Виплатити аванс (40%)");
        btnPayAdvance.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold;");
        Button btnPayFull = new Button("✅ Виплатити залишок (Основна ЗП)");
        btnPayFull.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");

        if (today.getMonthValue() != monthNum || today.getYear() != yearNum) btnPayAdvance.setDisable(true);

        LocalDate endOfTargetMonth = LocalDate.of(yearNum, monthNum, 1).withDayOfMonth(LocalDate.of(yearNum, monthNum, 1).lengthOfMonth());
        if (today.isBefore(endOfTargetMonth) || today.isEqual(endOfTargetMonth)) btnPayFull.setDisable(true);

        if (selected.contains("[⚠️ ВИПЛАЧЕНО АВАНС]")) btnPayAdvance.setDisable(true);
        if (selected.contains("[✅ ПОВНІСТЮ ВИПЛАЧЕНО]")) { btnPayAdvance.setDisable(true); btnPayFull.setDisable(true); }

        btnPayAdvance.setOnAction(e -> {
            double adv = totalSum * 0.40;
            orderRepository.executePayoutStep(empName, yearNum, monthNum, "ADVANCE_PAID", adv, 0.0);
            new Alert(Alert.AlertType.INFORMATION, "💵 Аванс у розмірі " + String.format("%.2f", adv) + " ₴ успішно виплачено!").showAndWait();
            dialog.close(); calculateStaffSalarySheet();
        });

        btnPayFull.setOnAction(e -> {
            double remains = selected.contains("[⚠️ ВИПЛАЧЕНО АВАНС]") ? totalSum * 0.60 : totalSum;
            orderRepository.executePayoutStep(empName, yearNum, monthNum, "FULLY_PAID", 0.0, remains);
            new Alert(Alert.AlertType.INFORMATION, "🎉 Фінальний розрахунок проведено! ЗП повністю вивільнена.").showAndWait();
            dialog.close(); calculateStaffSalarySheet();
        });

        box.getChildren().addAll(lblInfo, btnPayAdvance, btnPayFull);
        dialog.setScene(new Scene(box, 380, 210)); dialog.showAndWait();
    }

    private void refreshAllData() {
        calculateCompanyPnL();
        calculateStaffSalarySheet();
        reloadCashRegistersFromDatabase();
        reloadReturnsFromDatabase();
    }

    @Override public String getPageTitle() { return "📈 Бухгалтерія (Бухгалтер)"; }
    @Override public Node getViewNode() { return rootTabPane; }
    @Override public Set<Role> getAllowedRoles() { return Set.of(Role.ACCOUNTANT, Role.DIRECTOR); }
    @Override public void refreshData(List<Order> orders, List<Product> products) {
        javafx.application.Platform.runLater(this::refreshAllData);
    }
}