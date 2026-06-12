package crm.ui.dashboard;

import crm.analytics.AnalyticsDirc;
import crm.core.model.Order;
import crm.core.model.Product;
import crm.core.model.Role;
import crm.ui.api.CrmPage;
import crm.database.api.DatabaseConfig;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class DashboardPageView implements CrmPage {

    private final AnalyticsDirc analyticsService;
    private final ScrollPane scrollPane = new ScrollPane();
    private final VBox root = new VBox(28);

    // Панель фільтрації періоду
    private final DatePicker dateFrom;
    private final DatePicker dateTo;
    private final Label lblDateWarning = new Label("");

    // Форми встановлення планів та коефіцієнтів
    private final VBox planContainer = new VBox(16);
    private final TextField txtRevPlan = new TextField();
    private final TextField txtServPlan = new TextField();
    private final TextField txtAccPlan = new TextField();
    private final TextField txtUptPlan = new TextField();
    private final TextField txtConvPlan = new TextField();
    private final TextField txtCheckPlan = new TextField();
    private final Button btnSavePlan = new Button("Затвердити фінансовий план місяця");

    private final VBox coefContainer = new VBox(16);
    private final TextField txtAccA = new TextField(); private final TextField txtAccB = new TextField(); private final TextField txtAccC = new TextField();
    private final TextField txtDigA = new TextField(); private final TextField txtDigB = new TextField(); private final TextField txtDigC = new TextField();
    private final TextField txtItA = new TextField();  private final TextField txtItB = new TextField();  private final TextField txtItC = new TextField();
    private final TextField txtServRate = new TextField();
    private final Button btnSaveCoef = new Button("Затвердити сітку відсотків заробітку");

    // Картки метрик KPI
    private final VBox cardRev; private final VBox cardReceipts; private final VBox cardServ; private final VBox cardAcc;
    private final VBox cardAvgCheck; private final VBox cardConversion; private final VBox cardUpt; private final VBox cardTraffic;
    private final VBox cardLogistics;

    private final Label lblTotalRevenue = new Label("0.00 ₴");
    private final Label lblTotalReceipts = new Label("0");
    private final Label lblServiceShare = new Label("0.00 %");
    private final Label lblAccessoryShare = new Label("0.00 %");

    private final Label lblRevProgress = new Label("План: не встановлено");
    private final Label lblReceiptsProgress = new Label("Отоварені кошики");
    private final Label lblServProgress = new Label("План: не встановлено");
    private final Label lblAccProgress = new Label("План: не встановлено");

    private final Label lblAvgCheckValue = new Label("0.00 ₴");
    private final Label lblConversionValue = new Label("0.00 %");
    private final Label lblUptValue = new Label("0.00 od.");
    private final Label lblTrafficValue = new Label("0 чол.");

    private final Label lblCentralOrdersCount = new Label("0 замовл.");
    private final Label lblLogisticsProgress = new Label("Усі замовлення відвантажені");

    private final Label lblAvgCheckProgress = new Label("План: не встановлено");
    private final Label lblConversionProgress = new Label("План: не встановлено");
    private final Label lblUptProgress = new Label("План: не встановлено");
    private final Label lblTrafficProgress = new Label("Вхідний потік");

    // Компоненти математичного прогнозу Run Rate
    private final Label lblRevForecastStatus = new Label("Очікування даних...");
    private final Label lblServForecastStatus = new Label("Очікування даних...");
    private final Label lblAccForecastStatus = new Label("Очікування даних...");
    private final Label lblGeneralConclusion = new Label("Введіть плани та оновіть дані.");

    // Воронка конверсії та упущена вигода
    private final Label lblConversionRate = new Label("0.00 %");
    private final Label lblLostTraffic = new Label("0 чол.");
    private final Label lblLostRevenue = new Label("0.00 ₴");

    // Компоненти візуалізації (Графіки та таблиця)
    private final AreaChart<String, Number> revenueChart;
    private final PieChart categoryPieChart = new PieChart();
    private final TableView<AnalyticsDirc.SellerKpi> sellersTable = new TableView<>();

    private Map<LocalDate, double[]> currentPeriodDataCache = new TreeMap<>();
    private final ToggleButton btnGraphTotal = new ToggleButton("💰 Товарообіг");
    private final ToggleButton btnGraphServ = new ToggleButton("🛠️ Послуги IT");
    private final ToggleButton btnGraphAcc = new ToggleButton("🔌 Аксесуари ACC");

    public DashboardPageView(AnalyticsDirc analyticsService) {
        this.analyticsService = analyticsService;

        // Завантаження корпоративної теми оформлення
        try {
            URL cssResource = getClass().getResource("/corporate-theme.css");
            if (cssResource != null) {
                scrollPane.getStylesheets().add(cssResource.toExternalForm());
            } else {
                System.out.println("⚠️ КРИТИЧНА ПОМИЛКА: Файл corporate-theme.css не знайдено в src/main/resources/");
            }
        } catch (Exception e) {
            System.out.println("⚠️ Не вдалося завантажити CSS: " + e.getMessage());
        }

        root.setPadding(new Insets(26));
        root.getStyleClass().add("root-container");
        scrollPane.setContent(root);
        scrollPane.setFitToWidth(true);

        Label mainTitle = new Label("Панель стратегічної аналітики (Директор)");
        mainTitle.getStyleClass().add("page-title");

        // Ініціалізація дат періоду за замовчуванням
        LocalDate today = LocalDate.now();
        LocalDate firstDayOfCurrentMonth = today.withDayOfMonth(1);
        LocalDate defaultEndDate = (today.getDayOfMonth() <= 7) ? firstDayOfCurrentMonth.plusDays(6) : today;

        this.dateFrom = new DatePicker(firstDayOfCurrentMonth);
        this.dateTo = new DatePicker(defaultEndDate);

        Button btnApplyFilters = new Button("🔄 Оновити аналітику періоду");
        btnApplyFilters.getStyleClass().add("button-primary");

        HBox filterPanel = new HBox(15, new Label("Період з:"), dateFrom, new Label("по:"), dateTo, btnApplyFilters, lblDateWarning);
        filterPanel.setAlignment(Pos.CENTER_LEFT);
        filterPanel.getStyleClass().add("panel-card");

        planContainer.getStyleClass().add("panel-card");
        coefContainer.getStyleClass().add("panel-card");

        txtRevPlan.getStyleClass().add("text-field"); txtServPlan.getStyleClass().add("text-field"); txtAccPlan.getStyleClass().add("text-field");
        txtUptPlan.getStyleClass().add("text-field"); txtConvPlan.getStyleClass().add("text-field"); txtCheckPlan.getStyleClass().add("text-field");
        txtAccA.getStyleClass().add("text-field"); txtAccB.getStyleClass().add("text-field"); txtAccC.getStyleClass().add("text-field");
        txtDigA.getStyleClass().add("text-field"); txtDigB.getStyleClass().add("text-field"); txtDigC.getStyleClass().add("text-field");
        txtItA.getStyleClass().add("text-field");  txtItB.getStyleClass().add("text-field");  txtItC.getStyleClass().add("text-field");
        txtServRate.getStyleClass().add("text-field");

        // Створення карток метрик
        cardRev = createKpiCard("💰 Поточний товарообіг (Fact)", lblTotalRevenue, lblRevProgress);
        cardReceipts = createKpiCard("🧾 Кількість закритих чеків", lblTotalReceipts, lblReceiptsProgress);
        cardServ = createKpiCard("📈 Актуальна доля послуг IT", lblServiceShare, lblServProgress);
        cardAcc = createKpiCard("🔌 Актуальна доля аксесуарів ACC", lblAccessoryShare, lblAccProgress);
        cardAvgCheck = createKpiCard("💵 Середній чек магазину (AOV)", lblAvgCheckValue, lblAvgCheckProgress);
        cardConversion = createKpiCard("🎯 Коефіцієнт конверсії (CR)", lblConversionValue, lblConversionProgress);
        cardUpt = createKpiCard("📦 КПЧ (Глибина кошика)", lblUptValue, lblUptProgress);
        cardTraffic = createKpiCard("👥 Авто-лічильник воріт (Трафік)", lblTrafficValue, lblTrafficProgress);
        cardLogistics = createKpiCard("🚚 Замовлення з Центрального Складу", lblCentralOrdersCount, lblLogisticsProgress);

        GridPane cardsGrid = new GridPane(); cardsGrid.setHgap(22); cardsGrid.setVgap(22);
        cardsGrid.add(cardRev, 0, 0); cardsGrid.add(cardReceipts, 1, 0); cardsGrid.add(cardServ, 2, 0); cardsGrid.add(cardAcc, 3, 0);
        cardsGrid.add(cardAvgCheck, 0, 1); cardsGrid.add(cardConversion, 1, 1); cardsGrid.add(cardUpt, 2, 1); cardsGrid.add(cardTraffic, 3, 1);
        cardsGrid.add(cardLogistics, 0, 2);

        // Компоненти аналітичних графіків динаміки
        CategoryAxis xAxis = new CategoryAxis(); xAxis.setLabel("Дні періоду");
        NumberAxis yAxis = new NumberAxis(); yAxis.setLabel("Сума (₴)");
        revenueChart = new AreaChart<>(xAxis, yAxis);

        revenueChart.setPrefHeight(430);
        categoryPieChart.setPrefHeight(430);

        ToggleGroup graphGroup = new ToggleGroup();
        btnGraphTotal.setToggleGroup(graphGroup); btnGraphServ.setToggleGroup(graphGroup); btnGraphAcc.setToggleGroup(graphGroup);
        btnGraphTotal.setSelected(true);
        btnGraphTotal.getStyleClass().add("toggle-nav-btn"); btnGraphServ.getStyleClass().add("toggle-nav-btn"); btnGraphAcc.getStyleClass().add("toggle-nav-btn");

        HBox graphSwitcherPanel = new HBox(12, new Label("📊 Режим відображення графіка:"), btnGraphTotal, btnGraphServ, btnGraphAcc);
        graphSwitcherPanel.setAlignment(Pos.CENTER_LEFT); graphSwitcherPanel.setPadding(new Insets(0, 0, 10, 10));

        btnGraphTotal.setOnAction(e -> renderSelectedChartLine(0, "💰 Загальний товарообіг (Факт)"));
        btnGraphServ.setOnAction(e -> renderSelectedChartLine(1, "🛠️ Послуги IT (Факт)"));
        btnGraphAcc.setOnAction(e -> renderSelectedChartLine(2, "🔌 Аксесуари ACC (Факт)"));

        VBox leftChartBox = new VBox(5, graphSwitcherPanel, revenueChart);
        HBox chartsContainer = new HBox(24, leftChartBox, categoryPieChart);
        chartsContainer.getStyleClass().add("panel-card");
        leftChartBox.prefWidthProperty().bind(chartsContainer.widthProperty().multiply(0.63));
        categoryPieChart.prefWidthProperty().bind(chartsContainer.widthProperty().multiply(0.37));

        // Інтелектуальний прогноз виконання плану (Run Rate)
        VBox forecastBlock = new VBox(14);
        forecastBlock.getStyleClass().add("panel-card-accent-purple");
        Label forecastBlockTitle = new Label("🔮 Інтелектуальний прогноз виконання плану на кінець місяця (Run Rate)");
        forecastBlockTitle.getStyleClass().add("section-heading-purple");
        GridPane indicatorGrid = new GridPane(); indicatorGrid.setHgap(40); indicatorGrid.setVgap(14);
        indicatorGrid.add(new Label("Аналітичний параметр"), 0, 0); indicatorGrid.add(new Label("Математичний прогноз на кінець місяця (Зона ризику)"), 1, 0);
        indicatorGrid.add(new Label("💰 Загальний товарооборот:"), 0, 1); indicatorGrid.add(lblRevForecastStatus, 1, 1);
        indicatorGrid.add(new Label("🛠️ Доля сервісних послуг:"), 0, 2); indicatorGrid.add(lblServForecastStatus, 1, 2);
        indicatorGrid.add(new Label("🔌 Доля аксесуарів:"), 0, 3); indicatorGrid.add(lblAccForecastStatus, 1, 3);
        lblGeneralConclusion.getStyleClass().add("conclusion-label");
        forecastBlock.getChildren().addAll(forecastBlockTitle, indicatorGrid, new Separator(), lblGeneralConclusion);

        // Воронка продажів та аналіз упущеної вигоди
        VBox conversionBlock = new VBox(14);
        conversionBlock.getStyleClass().add("panel-card-accent-orange");
        Label conversionBlockTitle = new Label("🛒 Воронка конверсії магазину та аналіз упущеної вигоди підприємства");
        conversionBlockTitle.getStyleClass().add("section-heading-orange");
        GridPane conversionGrid = new GridPane(); conversionGrid.setHgap(60); conversionGrid.setVgap(12);
        lblConversionRate.getStyleClass().add("metric-value-green");
        lblLostTraffic.getStyleClass().add("metric-value-gray");
        lblLostRevenue.getStyleClass().add("metric-value-red");
        conversionGrid.add(new Label("🎯 Коефіцієнт конверсії (CR):"), 0, 0); conversionGrid.add(lblConversionRate, 0, 1);
        conversionGrid.add(new Label("🚶‍♂️ Втрачений трафік залу:"), 1, 0); conversionGrid.add(lblLostTraffic, 1, 1);
        conversionGrid.add(new Label("📉 Фінансові втрати (Упущена вигода):"), 2, 0); conversionGrid.add(lblLostRevenue, 2, 1);
        conversionBlock.getChildren().addAll(conversionBlockTitle, conversionGrid);

        // Матриця ефективності торгового персоналу
        Label sellersTitle = new Label("👨‍💼 Ефективність та структура продажів торгового персоналу:");
        sellersTitle.getStyleClass().add("section-title");

        sellersTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        sellersTable.setFixedCellSize(47);
        sellersTable.prefHeightProperty().bind(sellersTable.fixedCellSizeProperty().multiply(7));
        sellersTable.minHeightProperty().bind(sellersTable.prefHeightProperty());
        sellersTable.maxHeightProperty().bind(sellersTable.prefHeightProperty());

        TableColumn<AnalyticsDirc.SellerKpi, String> nameCol = new TableColumn<>("Менеджер");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("sellerName"));

        TableColumn<AnalyticsDirc.SellerKpi, Double> revCol = new TableColumn<>("Товарообіг, ₴");
        revCol.setCellValueFactory(new PropertyValueFactory<>("revenue"));

        TableColumn<AnalyticsDirc.SellerKpi, Double> shareCol = new TableColumn<>("Частка");
        shareCol.setCellValueFactory(new PropertyValueFactory<>("storeSharePercent"));

        TableColumn<AnalyticsDirc.SellerKpi, Double> revServCol = new TableColumn<>("Послуги, ₴");
        revServCol.setCellValueFactory(new PropertyValueFactory<>("servicesRevenue"));

        TableColumn<AnalyticsDirc.SellerKpi, Double> servShareCol = new TableColumn<>("Доля послуг, %");
        servShareCol.setCellValueFactory(new PropertyValueFactory<>("serviceSharePercent"));

        TableColumn<AnalyticsDirc.SellerKpi, Double> accRevenueCol = new TableColumn<>("Аксесуари, ₴");
        accRevenueCol.setCellValueFactory(new PropertyValueFactory<>("accessoriesRevenue"));

        TableColumn<AnalyticsDirc.SellerKpi, Double> accShareCol = new TableColumn<>("Доля АСС, %");
        accShareCol.setCellValueFactory(new PropertyValueFactory<>("accessorySharePercent"));

        TableColumn<AnalyticsDirc.SellerKpi, Integer> countCol = new TableColumn<>("Чеки, шт");
        countCol.setCellValueFactory(new PropertyValueFactory<>("receiptsCount"));

        TableColumn<AnalyticsDirc.SellerKpi, Double> checkCol = new TableColumn<>("Сер. чек, ₴");
        checkCol.setCellValueFactory(new PropertyValueFactory<>("avgCheck"));

        TableColumn<AnalyticsDirc.SellerKpi, Double> sellerUptCol = new TableColumn<>("КПЧ, od.");
        sellerUptCol.setCellValueFactory(new PropertyValueFactory<>("sellerUpt"));

        TableColumn<AnalyticsDirc.SellerKpi, Double> salaryCol = new TableColumn<>("Бонус, ₴");
        salaryCol.setCellValueFactory(new PropertyValueFactory<>("earnedSalary"));

        TableColumn<AnalyticsDirc.SellerKpi, Double> servProfitCol = new TableColumn<>("Сервіс IT, ₴");
        servProfitCol.setCellValueFactory(new PropertyValueFactory<>("servicesRevenue"));

        // Кастомізація колонок та підключення стилів теплової карти
        createGenericHeatmapColumn(nameCol, kpi -> 100.0, "%s");
        createGenericHeatmapColumn(revCol, kpi -> kpi.getRevenue(), "%,.2f");
        createGenericHeatmapColumn(shareCol, kpi -> kpi.getStoreSharePercent(), "%.1f %%");
        createGenericHeatmapColumn(revServCol, kpi -> kpi.getServicesRevenue(), "%,.2f");
        createGenericHeatmapColumn(servShareCol, kpi -> kpi.getServiceSharePercent(), "%.1f %%");
        createGenericHeatmapColumn(accRevenueCol, kpi -> kpi.getAccessoriesRevenue(), "%,.2f");
        createGenericHeatmapColumn(accShareCol, kpi -> kpi.getAccessorySharePercent(), "%.1f %%");
        createGenericHeatmapColumn(countCol, kpi -> (double) kpi.getReceiptsCount(), "%.0f");
        createGenericHeatmapColumn(checkCol, kpi -> kpi.getAvgCheck(), "%,.0f ₴");
        createGenericHeatmapColumn(sellerUptCol, kpi -> kpi.getSellerUpt(), "%.2f");
        createGenericHeatmapColumn(salaryCol, kpi -> -1.0, "%,.2f");
        createGenericHeatmapColumn(servProfitCol, kpi -> -1.0, "%,.2f");

        sellersTable.getColumns().clear();
        sellersTable.getColumns().addAll(nameCol, revCol, shareCol, revServCol, servShareCol, accRevenueCol, accShareCol, countCol, checkCol, sellerUptCol, salaryCol, servProfitCol);

        // Обробка збереження планових показників магазину
        btnApplyFilters.setOnAction(e -> refreshAnalyticsData());
        btnSavePlan.getStyleClass().add("button-primary");
        btnSavePlan.setOnAction(e -> {
            try {
                LocalDate target = dateFrom.getValue();
                boolean isSaved = analyticsService.saveStorePlan(target.getMonthValue(), target.getYear(),
                        Double.parseDouble(txtRevPlan.getText()), Double.parseDouble(txtServPlan.getText()), Double.parseDouble(txtAccPlan.getText()),
                        Double.parseDouble(txtUptPlan.getText()), Double.parseDouble(txtConvPlan.getText()), Double.parseDouble(txtCheckPlan.getText()));
                if (isSaved) { refreshAnalyticsData(); new Alert(Alert.AlertType.INFORMATION, "🎯 Финансовый план зафиксировано!", ButtonType.OK).showAndWait(); }
                else { new Alert(Alert.AlertType.WARNING, "❌ План вже затверджено раніше!", ButtonType.OK).showAndWait(); }
            } catch (Exception ex) { new Alert(Alert.AlertType.ERROR, "Заповніть усі параметри планів числованими даними!", ButtonType.OK).showAndWait(); }
        });

        // Обробка збереження мотиваційної сітки відсотків
        btnSaveCoef.getStyleClass().add("button-primary");
        btnSaveCoef.setOnAction(e -> {
            try {
                LocalDate target = dateFrom.getValue();
                Map<String, Double> cMap = new HashMap<>();
                cMap.put("acc_a", Double.parseDouble(txtAccA.getText())); cMap.put("acc_b", Double.parseDouble(txtAccB.getText())); cMap.put("acc_c", Double.parseDouble(txtAccC.getText()));
                cMap.put("dig_a", Double.parseDouble(txtDigA.getText())); cMap.put("dig_b", Double.parseDouble(txtDigB.getText())); cMap.put("dig_c", Double.parseDouble(txtDigC.getText()));
                cMap.put("it_a", Double.parseDouble(txtItA.getText()));   cMap.put("it_b", Double.parseDouble(txtItB.getText()));   cMap.put("it_c", Double.parseDouble(txtItC.getText()));
                cMap.put("services_rate", Double.parseDouble(txtServRate.getText()));

                boolean isSaved = analyticsService.saveBonusCoefficients(target.getMonthValue(), target.getYear(), cMap);
                if (isSaved) { refreshAnalyticsData(); new Alert(Alert.AlertType.INFORMATION, "💰 Мотиваційну сітку зафіксовано!", ButtonType.OK).showAndWait(); }
                else { new Alert(Alert.AlertType.WARNING, "❌ Сітка на цей місяць вже є в базі!", ButtonType.OK).showAndWait(); }
            } catch (Exception ex) { new Alert(Alert.AlertType.ERROR, "Заповніть усі коефіцієнти відсотків числовими даними!", ButtonType.OK).showAndWait(); }
        });

        refreshAnalyticsData();
        root.getChildren().addAll(mainTitle, filterPanel, planContainer, coefContainer, cardsGrid, chartsContainer, forecastBlock, conversionBlock, sellersTitle, sellersTable);
    }

    // Трьохколірний розподіл комірок таблиці менеджерів за типами KPI
    private <T> void createGenericHeatmapColumn(TableColumn<AnalyticsDirc.SellerKpi, T> column, java.util.function.Function<AnalyticsDirc.SellerKpi, Double> valueExtractor, String formatPattern) {
        column.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);

                getStyleClass().removeAll("cell-heatmap-white", "cell-heatmap-red", "cell-heatmap-yellow", "cell-heatmap-green");

                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    if (item instanceof Double) {
                        setText(String.format(formatPattern, (Double) item));
                    } else if (item instanceof Integer) {
                        setText(String.format(formatPattern, ((Integer) item).doubleValue()));
                    } else {
                        setText(item.toString());
                    }

                    AnalyticsDirc.SellerKpi rowData = getTableView().getItems().get(getIndex());
                    if (rowData != null) {
                        double val = valueExtractor.apply(rowData);
                        String colName = column.getText();

                        if (colName.equals("Менеджер") || val == -1.0) {
                            getStyleClass().add("cell-heatmap-white");
                        }
                        else if (colName.contains("Доля") || colName.equals("Частка")) {
                            if (val < 2.0) getStyleClass().add("cell-heatmap-red");
                            else if (val < 3.2) getStyleClass().add("cell-heatmap-yellow");
                            else getStyleClass().add("cell-heatmap-green");
                        }
                        else if (colName.contains("Чеки") || colName.contains("КПЧ")) {
                            if (val < 1.3) getStyleClass().add("cell-heatmap-red");
                            else if (val < 2.0) getStyleClass().add("cell-heatmap-yellow");
                            else getStyleClass().add("cell-heatmap-green");
                        }
                        else {
                            if (val <= 0.0) getStyleClass().add("cell-heatmap-red");
                            else if (val < 240000.0) getStyleClass().add("cell-heatmap-yellow");
                            else getStyleClass().add("cell-heatmap-green");
                        }
                    }
                }
            }
        });
    }

    private VBox createKpiCard(String title, Label valueLabel, Label progressLabel) {
        VBox card = new VBox(6); card.setPadding(new Insets(18, 15, 18, 15)); card.setPrefWidth(265); card.setMinWidth(250);
        card.getStyleClass().add("kpi-card-default");
        Label titleLabel = new Label(title); titleLabel.getStyleClass().add("kpi-card-title");
        valueLabel.getStyleClass().add("kpi-card-value");
        progressLabel.getStyleClass().add("kpi-card-progress");
        card.getChildren().addAll(titleLabel, valueLabel, progressLabel); return card;
    }

    private void applyHeatmapStyle(VBox card, double executionPercent) {
        card.getStyleClass().removeAll("kpi-card-default", "heatmap-red", "heatmap-yellow", "heatmap-green");
        if (executionPercent < 35.0) card.getStyleClass().add("heatmap-red");
        else if (executionPercent < 85.0) card.getStyleClass().add("heatmap-yellow");
        else card.getStyleClass().add("heatmap-green");
    }

    private void formatForecastLabel(Label label, double percent, String text) {
        label.setText(text);
        label.getStyleClass().removeAll("forecast-badge-red", "forecast-badge-yellow", "forecast-badge-green");
        if (percent < 35.0) label.getStyleClass().add("forecast-badge-red");
        else if (percent < 85.0) label.getStyleClass().add("forecast-badge-yellow");
        else label.getStyleClass().add("forecast-badge-green");
    }

    private void renderSelectedChartLine(int valueIndex, String lineName) {
        revenueChart.getData().clear(); if (currentPeriodDataCache == null || currentPeriodDataCache.isEmpty()) return;
        XYChart.Series<String, Number> series = new XYChart.Series<>(); series.setName(lineName); DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM");
        for (Map.Entry<LocalDate, double[]> entry : currentPeriodDataCache.entrySet()) {
            String dateLabel = entry.getKey().format(fmt); double[] values = entry.getValue(); series.getData().add(new XYChart.Data<>(dateLabel, values[valueIndex]));
        }
        revenueChart.getData().add(series);
    }

    // Комплексне оновлення аналітичних розрахунків, планів та прогнозів періоду
    private void refreshAnalyticsData() {
        if (analyticsService == null) return;
        lblDateWarning.setText("");
        LocalDate from = dateFrom.getValue(); LocalDate to = dateTo.getValue();
        if (from == null || to == null || ChronoUnit.DAYS.between(from, to) < 0) { lblDateWarning.setText("❌ Помилка дат!"); return; }

        AnalyticsDirc.StoreKpi kpi = analyticsService.calculateStoreKpi(from, to);
        List<AnalyticsDirc.SellerKpi> sellersList = analyticsService.calculateSellersKpi(from, to, kpi.getTotalRevenue());
        int sellersCount = sellersList.isEmpty() ? 4 : sellersList.size();

        LocalDate realToday = LocalDate.now();
        boolean isPastMonth = from.getYear() < realToday.getYear() || (from.getYear() == realToday.getYear() && from.getMonthValue() < realToday.getMonthValue());

        // Обробка планової панелі (встановлення пропозиції або відображення декомпозиції)
        planContainer.getChildren().clear();
        if (kpi.getRevenuePlan() <= 0) {
            Map<String, Double> predict = analyticsService.calculateSuggestedPlan();
            Label formTitle = new Label("🎯 Фінансовий звіт не знайдено. Модель сформувала пропозицію на основі виконання за 6 міс.:");
            formTitle.getStyleClass().add("section-subheading-orange");
            txtRevPlan.setText(String.format("%.0f", predict.get("revenue"))); txtServPlan.setText(String.format("%.2f", predict.get("services")).replace(",", "."));
            txtAccPlan.setText(String.format("%.2f", predict.get("accessories")).replace(",", ".")); txtUptPlan.setText(String.format("%.2f", predict.get("upt")).replace(",", "."));
            txtConvPlan.setText(String.format("%.2f", predict.get("conversion")).replace(",", ".")); txtCheckPlan.setText(String.format("%.0f", predict.get("avg_check")));
            HBox fieldsRow1 = new HBox(12, new Label("Оборот (₴):"), txtRevPlan, new Label("Послуги %:"), txtServPlan, new Label("Аксесуари %:"), txtAccPlan); fieldsRow1.setAlignment(Pos.CENTER_LEFT);
            HBox fieldsRow2 = new HBox(12, new Label("КПЧ:"), txtUptPlan, new Label("Конверсія %:"), txtConvPlan, new Label("Сер. чек:"), txtCheckPlan, btnSavePlan); fieldsRow2.setAlignment(Pos.CENTER_LEFT);
            planContainer.getChildren().addAll(formTitle, fieldsRow1, fieldsRow2);
        } else {
            long monthsBetween = ChronoUnit.MONTHS.between(from.withDayOfMonth(1), to.withDayOfMonth(1)) + 1;
            String labelText = (monthsBetween > 1) ? String.format("📜 Консолідований фінансовий звіт за %d міс. (Сумарні плани та декомпозиція на %d ПК):", monthsBetween, sellersCount) : String.format("📜 Фінансовий план затверджено! Цільові грошові KPI на 1 ПК (Декомпозиція на %d продавців):", sellersCount);
            Label fixedTitle = new Label(labelText); fixedTitle.getStyleClass().add("section-subheading-green");
            double individualRev = kpi.getRevenuePlan() / sellersCount; double individualServMoney = (individualRev * kpi.getServicesSharePlan()) * 0.01; double individualAccMoney = (individualRev * kpi.getAccessoriesSharePlan()) * 0.01;
            GridPane planGrid = new GridPane(); planGrid.setHgap(30); planGrid.setVgap(8); gridRowsStyle(planGrid, individualRev, individualServMoney, individualAccMoney);
            planContainer.getChildren().addAll(fixedTitle, planGrid);
        }

        // Завантаження або налаштування мотиваційних коефіцієнтів
        coefContainer.getChildren().clear();
        Map<String, Double> activeCoefs = analyticsService.loadActiveCoefficients(from.getMonthValue(), from.getYear());

        if (activeCoefs.isEmpty()) {
            Map<String, Double> sug = analyticsService.generateSuggestedCoefficients();
            Label coefTitle = new Label("💰 Мотиваційну сітку не встановлено. Система розрахувала адаптивні відсотки для утримання стабільної зарплати:");
            coefTitle.getStyleClass().add("section-subheading-purple");

            txtAccA.setText(sug.get("acc_a").toString()); txtAccB.setText(sug.get("acc_b").toString()); txtAccC.setText(sug.get("acc_c").toString());
            txtDigA.setText(sug.get("dig_a").toString()); txtDigB.setText(sug.get("dig_b").toString()); txtDigC.setText(sug.get("dig_c").toString());
            txtItA.setText(sug.get("it_a").toString());   txtItB.setText(sug.get("it_b").toString());   txtItC.setText(sug.get("it_c").toString());
            txtServRate.setText(sug.get("services_rate").toString());

            txtAccA.setPrefWidth(50); txtAccB.setPrefWidth(50); txtAccC.setPrefWidth(50);
            txtDigA.setPrefWidth(50); txtDigB.setPrefWidth(50); txtDigC.setPrefWidth(50);
            txtItA.setPrefWidth(50);  txtItB.setPrefWidth(50);  txtItC.setPrefWidth(50);
            txtServRate.setPrefWidth(50);

            GridPane inputGrid = new GridPane(); inputGrid.setHgap(15); inputGrid.setVgap(8);
            inputGrid.add(new Label("Категорія:"), 0, 0); inputGrid.add(new Label("Кат. A (%)"), 1, 0); inputGrid.add(new Label("Кат. B (%)"), 2, 0); inputGrid.add(new Label("Кат. C (%)"), 3, 0);
            inputGrid.add(new Label("🔌 Аксесуари ACC:"), 0, 1); inputGrid.add(txtAccA, 1, 1); inputGrid.add(txtAccB, 2, 1); inputGrid.add(txtAccC, 3, 1);
            inputGrid.add(new Label("📱 Цифрові DIG:"), 0, 2); inputGrid.add(txtDigA, 1, 2); inputGrid.add(txtDigB, 2, 2); inputGrid.add(txtDigC, 3, 2);
            inputGrid.add(new Label("💻 Комп'ютери IT:"), 0, 3); inputGrid.add(txtItA, 1, 3); inputGrid.add(txtItB, 2, 3); inputGrid.add(txtItC, 3, 3);
            inputGrid.add(new Label("🛠️ Послуги IT (Фіксовано):"), 0, 4); inputGrid.add(txtServRate, 1, 4); inputGrid.add(btnSaveCoef, 4, 4);
            coefContainer.getChildren().addAll(coefTitle, inputGrid);
        } else {
            Label coefTitle = new Label("📜 Затверджені коефіцієнти нарахування зарплати персоналу за продаж категорій товарів та послуг:");
            coefTitle.getStyleClass().add("section-subheading-black");

            GridPane viewGrid = new GridPane(); viewGrid.setHgap(40); viewGrid.setVgap(6);
            viewGrid.add(new Label("Група товарів"), 0, 0); viewGrid.add(new Label("Категорія A"), 1, 0); viewGrid.add(new Label("Категорія B"), 2, 0); viewGrid.add(new Label("Категорія C"), 3, 0);
            viewGrid.add(new Label("🔌 Аксесуари ACC:"), 0, 1); viewGrid.add(new Label(activeCoefs.get("acc_a") + " %"), 1, 1); viewGrid.add(new Label(activeCoefs.get("acc_b") + " %"), 2, 1); viewGrid.add(new Label(activeCoefs.get("acc_c") + " %"), 3, 1);
            viewGrid.add(new Label("📱 Цифрові DIG:"), 0, 2); viewGrid.add(new Label(activeCoefs.get("dig_a") + " %"), 1, 2); viewGrid.add(new Label(activeCoefs.get("dig_b") + " %"), 2, 2); viewGrid.add(new Label(activeCoefs.get("dig_c") + " %"), 3, 2);
            viewGrid.add(new Label("💻 Комп'ютери IT:"), 0, 3); viewGrid.add(new Label(activeCoefs.get("it_a") + " %"), 1, 3); viewGrid.add(new Label(activeCoefs.get("it_b") + " %"), 2, 3); viewGrid.add(new Label(activeCoefs.get("it_c") + " %"), 3, 3);
            viewGrid.add(new Label("🛠️ Послуги IT (Єдиний відсоток з усіх категорій):"), 0, 4); viewGrid.add(new Label(activeCoefs.get("services_rate") + " %"), 1, 4);

            for (Node n : viewGrid.getChildren()) { if (GridPane.getRowIndex(n) == 0) n.getStyleClass().add("table-header-mimic"); }
            coefContainer.getChildren().addAll(coefTitle, viewGrid);
        }

        // Контроль логістичних відвантажень із центрального складу
        int centralOrders = 0; double centralMoney = 0.0;
        String sqlLogistics = "SELECT COUNT(id) as cnt, SUM(total_price) as money FROM receipts WHERE is_central_stock = true AND status = 'SUBMITTED'";
        try (Connection conn = DatabaseConfig.getConnection(); PreparedStatement ps = conn.prepareStatement(sqlLogistics); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) { centralOrders = rs.getInt("cnt"); centralMoney = rs.getDouble("money"); }
        } catch (Exception e) { e.printStackTrace(); }

        lblCentralOrdersCount.setText(centralOrders + " замовл.");
        lblLogisticsProgress.setText(String.format("В дорозі / Очікує: %.2f ₴", centralMoney));
        cardLogistics.getStyleClass().removeAll("kpi-card-default", "kpi-card-logistics-active");
        if (centralOrders > 0) cardLogistics.getStyleClass().add("kpi-card-logistics-active");
        else cardLogistics.getStyleClass().add("kpi-card-default");

        // Вивантаження числових значень у картки KPI
        lblTotalRevenue.setText(String.format("%.2f ₴", kpi.getTotalRevenue()));
        lblTotalReceipts.setText(String.valueOf(kpi.getTotalReceipts()));
        lblServiceShare.setText(String.format("%.2f %%", kpi.getServiceSharePercent()));
        lblAccessoryShare.setText(String.format("%.2f %%", kpi.getAccessorySharePercent()));
        lblAvgCheckValue.setText(String.format("%.2f ₴", kpi.getAvgReceiptPrice()));
        lblConversionValue.setText("0.00 %");
        lblTrafficValue.setText(kpi.getTotalTraffic() + " чол.");
        lblUptValue.setText(String.format("%.2f od.", kpi.getUpt()));
        int automaticTraffic = kpi.getTotalTraffic();

        // Розрахунок CR воронки
        double actualCr = 0.0;
        if (automaticTraffic > 0) {
            actualCr = ((double) kpi.getTotalReceipts() / automaticTraffic) * 100.0;
            lblConversionValue.setText(String.format("%.2f %%", actualCr)); lblConversionRate.setText(String.format("%.2f %%", actualCr));
            int lostPeople = automaticTraffic - kpi.getTotalReceipts(); lblLostTraffic.setText(lostPeople > 0 ? lostPeople + " чол." : "0 чол.");
            lblLostRevenue.setText(String.format("%.2f ₴", (lostPeople > 0) ? lostPeople * kpi.getAvgReceiptPrice() : 0.0));
        }

        // Розрахунок відсотків виконання та підключення колірної індикації карток метрик
        if (kpi.getRevenuePlan() > 0) {
            double revExecPercent = (kpi.getTotalRevenue() / kpi.getRevenuePlan()) * 100.0; lblRevProgress.setText(String.format("План: %.0f ₴ (Вик: %.1f%%)", kpi.getRevenuePlan(), revExecPercent)); applyHeatmapStyle(cardRev, revExecPercent);
            double convExecPercent = kpi.getConversionPlan() > 0 ? (actualCr / kpi.getConversionPlan()) * 100.0 : 100.0; lblReceiptsProgress.setText(String.format("Виконання норми CR: %.1f%%", convExecPercent)); applyHeatmapStyle(cardReceipts, convExecPercent);
            double servExecPercent = kpi.getServicesSharePlan() > 0 ? (kpi.getServiceSharePercent() / kpi.getServicesSharePlan()) * 100.0 : 100.0; lblServProgress.setText(String.format("Ціль: %.1f %% (Вик: %.1f%%)", kpi.getServicesSharePlan(), servExecPercent)); applyHeatmapStyle(cardServ, servExecPercent);
            double accExecPercent = kpi.getAccessoriesSharePlan() > 0 ? (kpi.getAccessorySharePercent() / kpi.getAccessoriesSharePlan()) * 100.0 : 100.0; lblAccProgress.setText(String.format("Ціль: %.1f %% (Вик: %.1f%%)", kpi.getAccessoriesSharePlan(), accExecPercent)); applyHeatmapStyle(cardAcc, accExecPercent);
            double checkExecPercent = kpi.getAvgCheckPlan() > 0 ? (kpi.getAvgReceiptPrice() / kpi.getAvgCheckPlan()) * 100.0 : 100.0; lblAvgCheckProgress.setText(String.format("Ціль: %.0f ₴ (Вик: %.1f%%)", kpi.getAvgCheckPlan(), checkExecPercent)); applyHeatmapStyle(cardAvgCheck, checkExecPercent);
            lblConversionProgress.setText(String.format("Цільовий норматив: %.1f %%", kpi.getConversionPlan())); applyHeatmapStyle(cardConversion, convExecPercent);
            double uptExecPercent = kpi.getUptPlan() > 0 ? (kpi.getUpt() / kpi.getUptPlan()) * 100.0 : 100.0; lblUptProgress.setText(String.format("Стандарт: %.2f од (Вик: %.1f%%)", kpi.getUptPlan(), uptExecPercent)); applyHeatmapStyle(cardUpt, uptExecPercent);
            lblTrafficProgress.setText("Вхідний потік (Автоматично)"); applyHeatmapStyle(cardTraffic, revExecPercent);

            // Математичний прогноз на основі Run Rate (Поточний vs Архівний місяць)
            if (isPastMonth) {
                formatForecastLabel(lblRevForecastStatus, revExecPercent, String.format("🏁 Підсумок: Оборот закритий на сумі %.2f ₴ (План виконано на %.2f%%)", kpi.getTotalRevenue(), revExecPercent));
                formatForecastLabel(lblServForecastStatus, servExecPercent, String.format("🏁 Підсумок: Доля послуг склала %.2f%% (Норматив виконано на %.2f%%)", kpi.getServiceSharePercent(), servExecPercent));
                formatForecastLabel(lblAccForecastStatus, accExecPercent, String.format("🏁 Підсумок: Доля аксесуарів склала %.2f%% (Норматив виконано на %.2f%%)", kpi.getAccessorySharePercent(), accExecPercent));
                lblGeneralConclusion.setText("🔒 Архівний звіт: Цей період завершено. Дані повністю зафіксовані в БД."); lblGeneralConclusion.setStyle("-fx-text-fill: #475569; -fx-font-weight: bold;");
            } else {
                long daysPassed = ChronoUnit.DAYS.between(from, to) + 1; int totalDaysInMonth = from.lengthOfMonth();
                double dailyAvgRev = kpi.getTotalRevenue() / daysPassed; double dailyAvgServ = kpi.getServicesRevenue() / daysPassed; double dailyAvgAcc = kpi.getAccessoriesRevenue() / daysPassed;
                double predictedFinalRev = dailyAvgRev * totalDaysInMonth; double predictedFinalServ = dailyAvgServ * totalDaysInMonth; double predictedFinalAcc = dailyAvgAcc * totalDaysInMonth;
                double revForecastPercent = (predictedFinalRev / kpi.getRevenuePlan()) * 100.0; double finalExpectedServShare = (predictedFinalServ / predictedFinalRev) * 100.0; double servForecastPercent = kpi.getServicesSharePlan() > 0 ? (finalExpectedServShare / kpi.getServicesSharePlan()) * 100.0 : 100.0; double finalExpectedAccShare = (predictedFinalAcc / predictedFinalRev) * 100.0; double accForecastPercent = kpi.getAccessoriesSharePlan() > 0 ? (finalExpectedAccShare / kpi.getAccessoriesSharePlan()) * 100.0 : 100.0;

                formatForecastLabel(lblRevForecastStatus, revForecastPercent, String.format("🔮 Прогноз: %.2f ₴ (Виконання планової цілі на %.2f%%)", predictedFinalRev, revForecastPercent));
                formatForecastLabel(lblServForecastStatus, servForecastPercent, String.format("🔮 Прогноз частки: %.2f%% (Виконання нормативу на %.2f%%)", finalExpectedServShare, servForecastPercent));
                formatForecastLabel(lblAccForecastStatus, accExecPercent, String.format("🔮 Прогноз частки: %.2f%% (Виконання нормативу на %.2f%%)", finalExpectedAccShare, accForecastPercent));

                if (revForecastPercent < 35.0 || servForecastPercent < 35.0 || accForecastPercent < 35.0) { lblGeneralConclusion.setText("🚨 Критичний стан: Система виявила відстаючі елементи в червоній зоні. Потрібне втручання!"); lblGeneralConclusion.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;"); }
                else if (revForecastPercent < 85.0 || servForecastPercent < 85.0 || accForecastPercent < 85.0) { lblGeneralConclusion.setText("⚠️ Увага: Частина показників знаходиться в жовтій зоні. Потрібно активізувати крос-продажі."); lblGeneralConclusion.setStyle("-fx-text-fill: #d97706; -fx-font-weight: bold;"); }
                else { lblGeneralConclusion.setText("🟢 Стабільно: Усі аналітичні параметри знаходяться в зеленій зоні виконання. Темп чудовий!"); lblGeneralConclusion.setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold;"); }
            }
        } else {
            cardRev.getStyleClass().add("kpi-card-default"); cardReceipts.getStyleClass().add("kpi-card-default"); cardServ.getStyleClass().add("kpi-card-default"); cardAcc.getStyleClass().add("kpi-card-default");
            cardAvgCheck.getStyleClass().add("kpi-card-default"); cardConversion.getStyleClass().add("kpi-card-default"); cardUpt.getStyleClass().add("kpi-card-default"); cardTraffic.getStyleClass().add("kpi-card-default");
        }

        // Кешування та побудова вибраної лінії AreaChart
        this.currentPeriodDataCache = analyticsService.getDailyDetailedRevenue(from, to);
        if (btnGraphTotal.isSelected()) renderSelectedChartLine(0, "💰 Загальний товарообіг (Факт)");
        else if (btnGraphServ.isSelected()) renderSelectedChartLine(1, "🛠️ Послуги IT (Факт)");
        else if (btnGraphAcc.isSelected()) renderSelectedChartLine(2, "🔌 Аксесуари ACC (Факт)");

        // Побудова структури категорій PieChart
        double totalStoreCategoriesSum = kpi.getRevenueACC() + kpi.getRevenueDIG() + kpi.getRevenueIT();
        double percentACC = totalStoreCategoriesSum > 0 ? (kpi.getRevenueACC() / totalStoreCategoriesSum) * 100.0 : 0.0;
        double percentDIG = totalStoreCategoriesSum > 0 ? (kpi.getRevenueDIG() / totalStoreCategoriesSum) * 100.0 : 0.0;
        double percentIT  = totalStoreCategoriesSum > 0 ? (kpi.getRevenueIT() / totalStoreCategoriesSum) * 100.0 : 0.0;
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList(
                new PieChart.Data(String.format("ACC (%.2f%%)", percentACC), kpi.getRevenueACC()),
                new PieChart.Data(String.format("DIG (%.2f%%)", percentDIG), kpi.getRevenueDIG()),
                new PieChart.Data(String.format("IT (%.2f%%)", percentIT), kpi.getRevenueIT())
        );
        categoryPieChart.setData(pieData);
        sellersTable.setItems(FXCollections.observableArrayList(sellersList));
    }

    private void gridRowsStyle(GridPane planGrid, double individualRev, double individualServMoney, double individualAccMoney) {
        planGrid.add(new Label(String.format("💰 Оборот на 1 ПК за період: %.2f ₴", individualRev)), 0, 0);
        planGrid.add(new Label(String.format("🛠️ Послуги на 1 ПК: %.2f ₴", individualServMoney)), 1, 0);
        planGrid.add(new Label(String.format("🔌 Аксесуари на 1 ПК: %.2f ₴", individualAccMoney)), 2, 0);
        for (Node n : planGrid.getChildren()) { if (n instanceof Label) n.setStyle("-fx-font-weight: bold; -fx-text-fill: #0f172a;"); }
    }

    @Override public Set<Role> getAllowedRoles() { return Set.of(Role.DIRECTOR); }
    @Override public String getPageTitle() { return "📊  Аналітика (Директор)"; }
    @Override public Node getViewNode() { return scrollPane; }
    @Override public void refreshData(List<Order> orders, List<Product> products) { refreshAnalyticsData(); }
}