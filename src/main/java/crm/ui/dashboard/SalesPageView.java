package crm.ui.dashboard;

import crm.analytics.AnalyticsDirc;
import crm.core.model.*;
import crm.database.api.DatabaseConfig;
import crm.database.impl.OrderRepositoryImpl;
import crm.database.impl.ProductRepositoryImpl;
import crm.ui.api.CrmPage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SalesPageView implements CrmPage {

    private final TabPane rootTabPane = new TabPane();
    private final VBox orderLayout = new VBox(24);
    private final VBox salaryLayout = new VBox(24);

    private final OrderRepositoryImpl orderRepository = new OrderRepositoryImpl();
    private final TableView<Product> productTable = new TableView<>();
    private final ObservableList<CartItem> cartItems = FXCollections.observableArrayList();

    private final ObservableList<Product> masterProductList = FXCollections.observableArrayList();
    private final FilteredList<Product> filteredProductList = new FilteredList<>(masterProductList, p -> true);

    private final TextField txtProductSearch = new TextField();
    private final TextField txtQuantity = new TextField("1");
    private final Button btnAddToCart = new Button("➕ Додати в кошик");
    private final Button btnOpenCart = new Button("🛒 Відкрити Кошик (0)");
    private final Button btnOpenArchive = new Button("🗄️ Відкрити загальний АРХІВ");
    private final Label lblStatus = new Label();

    private String restoredPhone = "";
    private String restoredCustomerName = "Клієнт: Не вказано (Анонімний продаж)";

    private final String currentActiveSellerName;

    private DatePicker dateFrom;
    private DatePicker dateTo;
    private Label lblDateWarning;
    private ComboBox<String> comboStatus;
    private ComboBox<String> comboSellerFilter;
    private TextField txtSearchInput;
    private ComboBox<String> comboSortDate;
    private List<String> rawDatabaseArchive;
    private ObservableList<String> currentDisplayData;

    private final Label lblSalaryTitle = new Label("");
    private final Label lblSalaryValue = new Label("0.00 ₴");
    private final Label lblSalarySubtext = new Label("Очікування розрахунку періоду...");
    private final ComboBox<String> comboMonth = new ComboBox<>();
    private final Button btnCalculateMySalary = new Button("🔄 Розрахувати показники");

    private final BarChart<String, Number> salaryChart;

    private final ProgressBar pbRevenue = new ProgressBar(0);
    private final ProgressBar pbServices = new ProgressBar(0);
    private final ProgressBar pbAccessories = new ProgressBar(0);

    private final Label lblRevPercent = new Label("0% (0 / 0 ₴)");
    private final Label lblServPercent = new Label("0% (0 / 0 ₴)");
    private final Label lblAccPercent = new Label("0% (0 / 0 ₴)");

    private final AnalyticsDirc analyticsService = new AnalyticsDirc();
    private final Role currentUserRole;

    public SalesPageView(String loggedInUsername, Role userRole) {
        this.currentActiveSellerName = loggedInUsername;
        this.currentUserRole = userRole;

        try {
            URL salesCss = getClass().getResource("/sales-theme.css");
            if (salesCss != null) {
                rootTabPane.getStylesheets().add(salesCss.toExternalForm());
            } else {
                System.out.println("⚠️ Увага: Окремий файл sales-theme.css не знайдено в src/main/resources/");
            }
        } catch (Exception e) {
            System.out.println("⚠️ Не вдалося завантажити новий CSS: " + e.getMessage());
        }

        rootTabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        orderLayout.setPadding(new Insets(26));
        orderLayout.getStyleClass().add("root-container");

        Label title = new Label("🧾 Створення рахунків та підбір товарів");
        title.getStyleClass().add("page-title");

        txtProductSearch.setPromptText("🔍 Швидкий пошук за 6-значним ID кодом або назвою гаджета...");
        txtProductSearch.getStyleClass().add("text-field");
        txtProductSearch.setPrefWidth(480);
        txtProductSearch.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredProductList.setPredicate(product -> {
                if (newValue == null || newValue.isEmpty()) return true;
                String lowerCaseFilter = newValue.toLowerCase().trim();
                String productIdStr = String.valueOf(product.getId());
                return productIdStr.contains(lowerCaseFilter) || product.getName().toLowerCase().contains(lowerCaseFilter);
            });
        });

        HBox searchBarBox = new HBox(12, new Label("Фільтр вітрини:"), txtProductSearch);
        searchBarBox.setAlignment(Pos.CENTER_LEFT);
        searchBarBox.getStyleClass().add("panel-card");

        productTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);


        productTable.setFixedCellSize(44);
        productTable.prefHeightProperty().bind(productTable.fixedCellSizeProperty().multiply(11)); // Шапка + 10 рядків
        productTable.minHeightProperty().bind(productTable.prefHeightProperty());
        productTable.maxHeightProperty().bind(productTable.prefHeightProperty());

        TableColumn<Product, Long> idCol = new TableColumn<>("ID код");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(85);
        idCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Long item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); }
                else { setText(String.valueOf(item)); setStyle("-fx-alignment: CENTER; -fx-font-weight: 800;"); }
            }
        });

        TableColumn<Product, String> nameCol = new TableColumn<>("Товар");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(220);
        nameCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); }
                else { setText(item); setStyle("-fx-padding: 0 0 0 10px; -fx-alignment: CENTER-LEFT; -fx-font-weight: 600;"); }
            }
        });

        TableColumn<Product, String> catCol = new TableColumn<>("Категорія");
        catCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        catCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); }
                else { setText(item); setStyle("-fx-alignment: CENTER; -fx-font-weight: bold;"); }
            }
        });

        TableColumn<Product, String> abcCol = new TableColumn<>("Клас");
        abcCol.setCellValueFactory(new PropertyValueFactory<>("abcCategory"));
        abcCol.setPrefWidth(65);
        abcCol.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); }
                else {
                    setText(item);
                    if ("A".equalsIgnoreCase(item)) setStyle("-fx-text-fill: #16a34a; -fx-font-weight: 900; -fx-alignment: CENTER;");
                    else if ("B".equalsIgnoreCase(item)) setStyle("-fx-text-fill: #d97706; -fx-font-weight: 900; -fx-alignment: CENTER;");
                    else setStyle("-fx-text-fill: #64748b; -fx-alignment: CENTER; -fx-font-weight: bold;");
                }
            }
        });

        TableColumn<Product, Double> priceCol = new TableColumn<>("Ціна (₴)");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); }
                else { setText(String.format("%,.2f ₴", item)); setStyle("-fx-alignment: CENTER-RIGHT; -fx-font-weight: bold; -fx-padding: 0 10px 0 0;"); }
            }
        });

        TableColumn<Product, Integer> stockCol = new TableColumn<>("Доступно (Магаз)");
        stockCol.setCellValueFactory(new PropertyValueFactory<>("stockQuantity"));
        stockCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); }
                else { setText(item + " од."); setStyle("-fx-alignment: CENTER; -fx-font-weight: 700;"); }
            }
        });

        TableColumn<Product, Integer> centralStockCol = new TableColumn<>("Центр. склад");
        centralStockCol.setCellValueFactory(cellData -> {
            int mockCentralQty = (cellData.getValue().getStockQuantity() * 5) + 42;
            return javafx.beans.binding.Bindings.createObjectBinding(() -> mockCentralQty);
        });
        centralStockCol.setPrefWidth(115);
        centralStockCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().remove("badge-stock");
                if (empty || item == null) { setText(null); setStyle(""); }
                else {
                    setText(item + " од.");
                    getStyleClass().add("badge-stock");
                    setStyle("-fx-alignment: CENTER;");
                }
            }
        });

        TableColumn<Product, Integer> reserveCol = new TableColumn<>("Резерв");
        reserveCol.setCellValueFactory(new PropertyValueFactory<>("reservedQuantity"));
        reserveCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("badge-reserve-zero", "badge-reserve-active");
                if (empty || item == null) { setText(null); setStyle(""); }
                else {
                    setText(item + " од.");
                    if (item == 0) getStyleClass().add("badge-reserve-zero");
                    else getStyleClass().add("badge-reserve-active");
                    setStyle("-fx-alignment: CENTER;");
                }
            }
        });

        productTable.getColumns().clear();
        productTable.getColumns().addAll(idCol, nameCol, catCol, abcCol, priceCol, stockCol, centralStockCol, reserveCol);
        productTable.setItems(filteredProductList);

        txtQuantity.setPrefWidth(70);
        txtQuantity.getStyleClass().add("text-field");

        btnAddToCart.getStyleClass().add("button-primary");
        btnOpenCart.getStyleClass().add("button-cart-active");
        btnOpenArchive.getStyleClass().add("button-secondary");

        HBox actionBox = new HBox(16, new Label("Кількість:"), txtQuantity, btnAddToCart, btnOpenCart, btnOpenArchive, lblStatus);
        actionBox.setAlignment(Pos.CENTER_LEFT);

        btnAddToCart.setOnAction(e -> handleAddToCart());
        btnOpenCart.setOnAction(e -> openCartWindow());
        btnOpenArchive.setOnAction(e -> openArchiveWindow());

        orderLayout.getChildren().addAll(title, searchBarBox, productTable, actionBox);
        Tab tabOrder = new Tab("🛒 Підбір та продаж", orderLayout);
        rootTabPane.getTabs().add(tabOrder);

        CategoryAxis xAxis = new CategoryAxis(); xAxis.setLabel("День місяця");
        NumberAxis yAxis = new NumberAxis(); yAxis.setLabel("Бонус (₴)");
        salaryChart = new BarChart<>(xAxis, yAxis);

        if (currentUserRole == Role.SELLER || currentUserRole == Role.DIRECTOR) {
            salaryLayout.setPadding(new Insets(26));
            salaryLayout.getStyleClass().add("root-container");

            lblSalaryTitle.setText("📈 Особистий кабінет ефективності: " + currentActiveSellerName);
            lblSalaryTitle.getStyleClass().add("page-title");
            lblSalaryValue.getStyleClass().add("metric-value-green");
            lblSalarySubtext.getStyleClass().add("conclusion-label");

            comboMonth.setItems(FXCollections.observableArrayList("Січень", "Лютий", "Березень", "Квітень", "Травень", "Червень", "Липень", "Серпень", "Вересень", "Жовтень", "Листопад", "Грудень"));
            comboMonth.getStyleClass().add("combo-box");
            int currentMonthIdx = LocalDate.now().getMonthValue() - 1;
            comboMonth.getSelectionModel().select(currentMonthIdx);

            btnCalculateMySalary.getStyleClass().add("button-primary");

            HBox topFilter = new HBox(16, new Label("Період розрахунку:"), comboMonth, btnCalculateMySalary);
            topFilter.setAlignment(Pos.CENTER_LEFT);
            topFilter.getStyleClass().add("panel-card");

            VBox totalSalaryCard = new VBox(8, new Label("💰 Твій сумарний заробіток за місяць (Товари + Акти послуг):"), lblSalaryValue, lblSalarySubtext);
            totalSalaryCard.getStyleClass().add("panel-card-accent-orange");

            VBox plansProgressCard = new VBox(12);
            plansProgressCard.getStyleClass().add("panel-card");
            Label plansTitle = new Label("🎯 Виконання моїх індивідуальних нормативів (Декомпозиція)");
            plansTitle.getStyleClass().add("section-subheading-black");

            GridPane gridPlans = new GridPane(); gridPlans.setHgap(22); gridPlans.setVgap(12);
            gridPlans.add(new Label("💰 Мій особистий товарообіг:"), 0, 0); gridPlans.add(pbRevenue, 1, 0); gridPlans.add(lblRevPercent, 2, 0);
            gridPlans.add(new Label("🛠️ Мої продані послуги:"), 0, 1); gridPlans.add(pbServices, 1, 1); gridPlans.add(lblServPercent, 2, 1);
            gridPlans.add(new Label("🔌 Мої продані аксесуари:"), 0, 2); gridPlans.add(pbAccessories, 1, 2); gridPlans.add(lblAccPercent, 2, 2);
            plansProgressCard.getChildren().addAll(plansTitle, gridPlans);

            salaryChart.setTitle("📈 Щоденний розподіл заробітку за чеками з БД");
            salaryChart.setPrefHeight(260);
            salaryChart.setAnimated(false);

            HBox middleContainer = new HBox(22, totalSalaryCard, plansProgressCard);
            middleContainer.setAlignment(Pos.TOP_LEFT);
            totalSalaryCard.prefWidthProperty().bind(middleContainer.widthProperty().multiply(0.40));
            plansProgressCard.prefWidthProperty().bind(middleContainer.widthProperty().multiply(0.60));

            salaryLayout.getChildren().addAll(lblSalaryTitle, topFilter, middleContainer, salaryChart);

            Tab tabSalary = new Tab("👤 Особистий кабінет", salaryLayout);
            rootTabPane.getTabs().add(tabSalary);
            btnCalculateMySalary.setOnAction(e -> handleFullSalaryCalculation());
        }
    }

    private void handleAddToCart() {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        try {
            int qty = Integer.parseInt(txtQuantity.getText().trim());
            if (qty <= 0) return;

            int centralStockQty = (selected.getStockQuantity() * 5) + 42;
            if (qty > (selected.getStockQuantity() + centralStockQty)) {
                lblStatus.setText("❌ Немає такої кількості на жодному зі складів!");
                lblStatus.getStyleClass().removeAll("metric-value-green");
                lblStatus.getStyleClass().add("metric-value-red");
                return;
            }

            int discountPercent = orderRepository.getActiveDiscountForCategory(selected.getCategory());
            double finalPrice = selected.getPrice() * (1 - discountPercent / 100.0);

            cartItems.add(new CartItem(selected, qty, finalPrice));
            btnOpenCart.setText("🛒 Відкрити Кошик (" + cartItems.size() + ")");
            lblStatus.setText("✅ Додано в кошик артикул №" + selected.getId());
            lblStatus.getStyleClass().removeAll("metric-value-red");
            lblStatus.getStyleClass().add("metric-value-green");
        } catch (Exception ex) {}
    }

    private void openCartWindow() {
        Stage cartStage = new Stage();
        cartStage.initModality(Modality.APPLICATION_MODAL);
        cartStage.setTitle("Оформлення рахунку та додаткових послуг");

        VBox cartRoot = new VBox(16);
        cartRoot.setPadding(new Insets(20));
        cartRoot.getStyleClass().add("root-container");

        // --- ПРИМУСОВЕ ПІДКЛЮЧЕННЯ ТВОГО НОВОГО CSS ФАЙЛУ ДЛЯ СТОРІНКИ КОШИКА ---
        try {
            URL salesCss = getClass().getResource("/sales-theme.css");
            if (salesCss != null) cartRoot.getStylesheets().add(salesCss.toExternalForm());
        } catch (Exception e) {}

        VBox deliverySection = new VBox(12);
        deliverySection.getStyleClass().add("panel-card-accent-orange");

        ComboBox<String> comboDeliveryType = new ComboBox<>(FXCollections.observableArrayList(
                "Відділення Нової Пошти",
                "Кур'єрська доставка на адресу",
                "Самовивіз з ЦС (Доставка переміщенням в магазин)"
        ));
        comboDeliveryType.setValue("Відділення Нової Пошти");
        comboDeliveryType.getStyleClass().add("combo-box");
        comboDeliveryType.setPrefWidth(340);

        Label lblEstimatedDate = new Label("📅 Очікувана дата доставки: " + calculateEstimatedDeliveryDate(1));
        lblEstimatedDate.getStyleClass().add("section-subheading-green");

        HBox npBox = new HBox(12);
        npBox.setAlignment(Pos.CENTER_LEFT);
        TextField txtNpSearch = new TextField();
        txtNpSearch.setPromptText("Введіть номер (наприклад, n14, нп 2)...");
        txtNpSearch.getStyleClass().add("text-field");
        txtNpSearch.setPrefWidth(320);
        Label lblNpResult = new Label("👉 Очікування вводу...");
        lblNpResult.getStyleClass().add("conclusion-label");
        npBox.getChildren().addAll(new Label("🏪 Пошук ВД:"), txtNpSearch, lblNpResult);

        GridPane courierGrid = new GridPane();
        courierGrid.setHgap(12); courierGrid.setVgap(10);
        TextField txtStreet = new TextField(); txtStreet.setPromptText("вулиця..."); txtStreet.getStyleClass().add("text-field"); txtStreet.setPrefWidth(180);
        TextField txtHouse = new TextField(); txtHouse.setPromptText("буд..."); txtHouse.getStyleClass().add("text-field"); txtHouse.setPrefWidth(60);
        TextField txtFlat = new TextField(); txtFlat.setPromptText("кв..."); txtFlat.getStyleClass().add("text-field"); txtFlat.setPrefWidth(50);
        TextField txtFloor = new TextField(); txtFloor.setPromptText("поверх..."); txtFloor.getStyleClass().add("text-field"); txtFloor.setPrefWidth(60);
        TextField txtEntrance = new TextField(); txtEntrance.setPromptText("під'їзд..."); txtEntrance.getStyleClass().add("text-field"); txtEntrance.setPrefWidth(60);

        courierGrid.add(new Label("📍 Вулиця:"), 0, 0); courierGrid.add(txtStreet, 1, 0);
        courierGrid.add(new Label("🏢 Будинок:"), 2, 0); courierGrid.add(txtHouse, 3, 0);
        courierGrid.add(new Label("🚪 Кв/Офіс:"), 4, 0); courierGrid.add(txtFlat, 5, 0);
        courierGrid.add(new Label("🪜 Поверх:"), 0, 1); courierGrid.add(txtFloor, 1, 1);
        courierGrid.add(new Label("⚡ Під'їзд:"), 2, 1); courierGrid.add(txtEntrance, 3, 1);

        Label lblStorePickupInfo = new Label("🏪 Товар буде доставлено внутрішньою логістикою на склад нашого магазину для видачі клієнту.");
        lblStorePickupInfo.getStyleClass().add("section-subheading-purple");
        lblStorePickupInfo.setVisible(false); lblStorePickupInfo.setManaged(false);

        deliverySection.getChildren().addAll(new Label("🚚 Налаштування каналу логістики замовлення з ЦС:"), comboDeliveryType, lblEstimatedDate, npBox, courierGrid, lblStorePickupInfo);

        deliverySection.setVisible(false); deliverySection.setManaged(false);
        courierGrid.setVisible(false); courierGrid.setManaged(false);

        Runnable evaluateDeliveryVisibility = () -> {
            boolean anyCentralSelected = false;
            for (CartItem item : cartItems) {
                if (item.getProduct().getReservedQuantity() == 777) {
                    anyCentralSelected = true;
                    break;
                }
            }
            deliverySection.setVisible(anyCentralSelected);
            deliverySection.setManaged(anyCentralSelected);
            cartStage.sizeToScene();
        };

        comboDeliveryType.setOnAction(e -> {
            String type = comboDeliveryType.getValue();
            boolean isNp = type.contains("Нової Пошти");
            boolean isCourier = type.contains("Кур'єрська");
            boolean isStorePickup = type.contains("Самовивіз з ЦС");

            npBox.setVisible(isNp); npBox.setManaged(isNp);
            courierGrid.setVisible(isCourier); courierGrid.setManaged(isCourier);
            lblStorePickupInfo.setVisible(isStorePickup); lblStorePickupInfo.setManaged(isStorePickup);

            if (isStorePickup) {
                lblEstimatedDate.setText("📅 Очікувана дата прибуття в магазин: " + calculateEstimatedDeliveryDate(2));
            } else {
                lblEstimatedDate.setText("📅 Очікувана дата доставки клієнту: " + calculateEstimatedDeliveryDate(1));
            }
            cartStage.sizeToScene();
        });

        txtNpSearch.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null || newVal.trim().isEmpty()) {
                lblNpResult.setText("👉 Очікування вводу..."); lblNpResult.getStyleClass().removeAll("metric-value-green"); return;
            }
            String clean = newVal.toLowerCase().trim();
            if (clean.matches(".*(n|нп|№)?\\s*14.*")) {
                lblNpResult.setText("✅ Відділення №14: вул. Шевченка, 122 (До 30 кг)");
                lblNpResult.getStyleClass().add("section-subheading-green");
            } else if (clean.matches(".*(n|нп|№)?\\s*2.*")) {
                lblNpResult.setText("✅ Відділення №2: вул. Галицька, 45 (Вантажне)");
                lblNpResult.getStyleClass().add("section-subheading-green");
            } else if (clean.matches(".*(n|нп|№)?\\s*1.*")) {
                lblNpResult.setText("✅ Відділення №1: вул. Коновальця, 221 (Вантажне)");
                lblNpResult.getStyleClass().add("section-subheading-green");
            } else {
                lblNpResult.setText("🔎 Пошук: Авто-підбір адреси за номером...");
                lblNpResult.getStyleClass().add("section-subheading-orange");
            }
        });

        TableView<CartItem> cartTable = new TableView<>(cartItems);
        cartTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // ⚡ ЛІКВІДАЦІЯ ЛИШНІХ НИЖНІХ РЯДКІВ У КОШИКУ
        cartTable.setFixedCellSize(52);
        cartTable.prefHeightProperty().bind(cartTable.fixedCellSizeProperty().multiply(5)); // Шапка + 4 рядки максимум
        cartTable.minHeightProperty().bind(cartTable.prefHeightProperty());
        cartTable.maxHeightProperty().bind(cartTable.prefHeightProperty());

        TableColumn<CartItem, Long> codeCol = new TableColumn<>("Код");
        codeCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleLongProperty(cellData.getValue().getProduct().getId()).asObject());
        codeCol.setPrefWidth(65);
        codeCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Long item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); }
                else { setText(String.valueOf(item)); setStyle("-fx-alignment: CENTER; -fx-font-weight: 800;"); }
            }
        });

        TableColumn<CartItem, String> nameCartCol = new TableColumn<>("Назва товару");
        nameCartCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getProductName()));
        nameCartCol.setPrefWidth(140);
        nameCartCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); }
                else { setText(item); setStyle("-fx-alignment: CENTER-LEFT; -fx-font-weight: 600; -fx-padding: 0 0 0 8px;"); }
            }
        });

        TableColumn<CartItem, Integer> qtyCol = new TableColumn<>("К-сть");
        qtyCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        qtyCol.setPrefWidth(55);
        qtyCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); }
                else { setText(String.valueOf(item)); setStyle("-fx-alignment: CENTER; -fx-font-weight: bold;"); }
            }
        });

        TableColumn<CartItem, Void> shopCol = new TableColumn<>("🏪 Магазин");
        shopCol.setPrefWidth(95);
        shopCol.setCellFactory(param -> new TableCell<>() {
            private final RadioButton rbShop = new RadioButton();
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else {
                    CartItem cartItem = getTableView().getItems().get(getIndex());
                    Product p = cartItem.getProduct();
                    rbShop.setText(p.getStockQuantity() + " од.");
                    if (cartItem.getToggleGroup() == null) cartItem.setToggleGroup(new ToggleGroup());
                    rbShop.setToggleGroup(cartItem.getToggleGroup());

                    if (p.getStockQuantity() >= cartItem.getQuantity() && p.getReservedQuantity() != 777) rbShop.setSelected(true);
                    if (p.getStockQuantity() < cartItem.getQuantity()) rbShop.setDisable(true);

                    rbShop.setOnAction(e -> { cartItem.getProduct().setReservedQuantity(0); evaluateDeliveryVisibility.run(); });
                    setGraphic(rbShop); setStyle("-fx-alignment: CENTER;");
                }
            }
        });

        TableColumn<CartItem, Void> warehouseCol = new TableColumn<>("🚚 Склад");
        warehouseCol.setPrefWidth(95);
        warehouseCol.setCellFactory(param -> new TableCell<>() {
            private final RadioButton rbCentral = new RadioButton();
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else {
                    CartItem cartItem = getTableView().getItems().get(getIndex());
                    Product p = cartItem.getProduct();
                    rbCentral.setText(p.getCentralStockQuantity() + " од.");
                    if (cartItem.getToggleGroup() == null) cartItem.setToggleGroup(new ToggleGroup());
                    rbCentral.setToggleGroup(cartItem.getToggleGroup());

                    if (p.getStockQuantity() < cartItem.getQuantity() || p.getReservedQuantity() == 777) {
                        rbCentral.setSelected(true); p.setReservedQuantity(777);
                        javafx.application.Platform.runLater(evaluateDeliveryVisibility::run);
                    }

                    rbCentral.setOnAction(e -> { cartItem.getProduct().setReservedQuantity(777); evaluateDeliveryVisibility.run(); });
                    setGraphic(rbCentral); setStyle("-fx-alignment: CENTER;");
                }
            }
        });

        TableColumn<CartItem, Void> servicesCol = new TableColumn<>("🛠️ Додатковий сервіс пристрою");
        servicesCol.setPrefWidth(310);
        servicesCol.setCellFactory(param -> new TableCell<>() {
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else {
                    CartItem cartItem = getTableView().getItems().get(getIndex());
                    Product p = cartItem.getProduct();
                    String nameLower = p.getName().toLowerCase();
                    VBox cellBox = new VBox(4); cellBox.setPadding(new Insets(4, 0, 4, 8));

                    if (p.getCategory().equalsIgnoreCase("DIG") || p.getCategory().equalsIgnoreCase("IT")) {
                        double itemWarrantyPrice = p.getPrice() * 0.10;
                        CheckBox cbWarranty = new CheckBox("Гарантія W (+" + String.format("%.0f", itemWarrantyPrice) + " ₴)");
                        cbWarranty.setSelected(cartItem.getServicesStringList().contains(cbWarranty.getText()));
                        cbWarranty.setOnAction(e -> cartItem.updateServiceSelection(cbWarranty.getText(), cbWarranty.isSelected()));
                        cellBox.getChildren().add(cbWarranty);
                    }
                    if (p.getCategory().equalsIgnoreCase("IT") || nameLower.contains("ноут") || nameLower.contains("пк")) {
                        CheckBox cbOs = new CheckBox("Налаштування ОС Windows Pro (+599 ₴)");
                        cbOs.setSelected(cartItem.getServicesStringList().contains(cbOs.getText()));
                        cbOs.setOnAction(e -> cartItem.updateServiceSelection(cbOs.getText(), cbOs.isSelected()));
                        cellBox.getChildren().add(cbOs);
                    } else if (p.getCategory().equalsIgnoreCase("DIG") || nameLower.contains("телефон") || nameLower.contains("смарт")) {
                        CheckBox cbGlass = new CheckBox("Поклейка захисного скла (+199 ₴)");
                        cbGlass.setSelected(cartItem.getServicesStringList().contains(cbGlass.getText()));
                        cbGlass.setOnAction(e -> cartItem.updateServiceSelection(cbGlass.getText(), cbGlass.isSelected()));
                        cellBox.getChildren().add(cbGlass);
                    } else if (nameLower.contains("монітор") || nameLower.contains("gaming")) {
                        CheckBox cbCalibrate = new CheckBox("Калібрування матриці монітора (+350 ₴)");
                        cbCalibrate.setSelected(cartItem.getServicesStringList().contains(cbCalibrate.getText()));
                        cbCalibrate.setOnAction(e -> cartItem.updateServiceSelection(cbCalibrate.getText(), cbCalibrate.isSelected()));
                        cellBox.getChildren().add(cbCalibrate);
                    }

                    if (cellBox.getChildren().isEmpty()) {
                        Label lblNone = new Label("Сервіс відсутній"); lblNone.getStyleClass().add("badge-reserve-zero");
                        cellBox.getChildren().add(lblNone);
                    }
                    setGraphic(cellBox);
                }
            }
        });

        TableColumn<CartItem, Double> totalCol = new TableColumn<>("Разом");
        totalCol.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));
        totalCol.setPrefWidth(85);
        totalCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); }
                else { setText(String.format("%,.1f ₴", item)); setStyle("-fx-alignment: CENTER-RIGHT; -fx-font-weight: 800; -fx-padding: 0 6px 0 0;"); }
            }
        });

        cartTable.getColumns().clear();
        cartTable.getColumns().addAll(codeCol, nameCartCol, qtyCol, shopCol, warehouseCol, servicesCol, totalCol);

        ComboBox<String> comboSellers = new ComboBox<>(FXCollections.observableArrayList("Shevchenko", "Bondarenko"));
        comboSellers.setValue(currentActiveSellerName);
        comboSellers.getStyleClass().add("combo-box");

        TextField txtPhone = new TextField(restoredPhone); txtPhone.setPromptText("+380...");
        txtPhone.getStyleClass().add("text-field");

        Button btnSearchCustomer = new Button("🔍 Пошук");
        btnSearchCustomer.getStyleClass().add("button-secondary");
        Label lblCustomerInfo = new Label(restoredCustomerName);
        lblCustomerInfo.getStyleClass().add("section-subheading-black");

        btnSearchCustomer.setOnAction(e -> {
            String phone = txtPhone.getText().trim(); if (phone.isEmpty()) return;
            Customer existingCustomer = orderRepository.findCustomerByPhone(phone);
            if (existingCustomer != null) {
                lblCustomerInfo.setText("✅ Знайдено: " + existingCustomer.getLastName() + " " + existingCustomer.getFirstName());
                lblCustomerInfo.getStyleClass().add("section-subheading-green");
            } else {
                openRegistrationWindow(phone, lblCustomerInfo);
            }
        });

        GridPane form = new GridPane(); form.setHgap(12); form.setVgap(10);
        form.add(new Label("👨 Продавець:"), 0, 0); form.add(comboSellers, 1, 0);
        form.add(new Label("📱 Телефон:"), 0, 1); form.add(new HBox(6, txtPhone, btnSearchCustomer), 1, 1);
        form.add(lblCustomerInfo, 1, 2);

        Button btnDraft = new Button("📁 Зберегти як Чорновик");
        btnDraft.getStyleClass().add("button-secondary");
        Button btnSubmit = new Button("🚀 Відправити Касиру");
        btnSubmit.getStyleClass().add("button-cart-active");
        Button btnRemoveItem = new Button("❌ Вилучити товар");
        btnRemoveItem.getStyleClass().add("button-danger");

        btnRemoveItem.setOnAction(e -> {
            CartItem selectedCartItem = cartTable.getSelectionModel().getSelectedItem();
            if (selectedCartItem != null) {
                cartItems.remove(selectedCartItem);
                btnOpenCart.setText("🛒 Відкрити Кошик (" + cartItems.size() + ")");
                cartStage.close(); openCartWindow();
            }
        });

        HBox actionsBox = new HBox(16, btnDraft, btnSubmit, btnRemoveItem);

        btnSubmit.setOnAction(e -> {
            if (cartItems.isEmpty()) return;
            boolean isCentralMode = cartItems.stream().anyMatch(item -> item.getProduct().getReservedQuantity() == 777);
            String finalAddressString = "Самовивіз з вітрини магазину";

            if (isCentralMode) {
                String selectedType = comboDeliveryType.getValue();
                if (selectedType.contains("Нової Пошти")) {
                    if (txtNpSearch.getText().trim().isEmpty()) {
                        new Alert(Alert.AlertType.ERROR, "🔒 Вкажіть номер відділення Нової Пошти!", ButtonType.OK).showAndWait(); return;
                    }
                    finalAddressString = "Нова Пошта: " + lblNpResult.getText().replace("✅ ", "") + " [Очікувана дата: " + calculateEstimatedDeliveryDate(1) + "]";
                } else if (selectedType.contains("Кур'єрська")) {
                    if (txtStreet.getText().trim().isEmpty() || txtHouse.getText().trim().isEmpty()) {
                        new Alert(Alert.AlertType.ERROR, "🔒 Повністю заповніть адресу кур'єра!", ButtonType.OK).showAndWait(); return;
                    }
                    finalAddressString = String.format("Кур'єр: вул. %s, буд. %s, кв. %s [Очікувана дата: %s]", txtStreet.getText().trim(), txtHouse.getText().trim(), txtFlat.getText().trim(), calculateEstimatedDeliveryDate(1));
                } else if (selectedType.contains("Самовивіз з ЦС")) {
                    finalAddressString = "Внутрішнє переміщення з ЦС: Самовивіз з магазину видачі [Очікувана дата: " + calculateEstimatedDeliveryDate(2) + "]";
                }
            }

            double totalServicesPrice = 0.0;
            List<String> allSelectedServices = new ArrayList<>();
            for (CartItem item : cartItems) {
                totalServicesPrice += item.calculateSelectedServicesPrice();
                allSelectedServices.addAll(item.getServicesStringList());
            }
            double finalTotal = cartItems.stream().mapToDouble(CartItem::getTotalPrice).sum() + totalServicesPrice;

            boolean isExternalDelivery = isCentralMode && !comboDeliveryType.getValue().contains("Самовивіз з ЦС");
            long receiptId = orderRepository.saveReceipt(comboSellers.getValue(), txtPhone.getText(), isExternalDelivery, finalAddressString, 0.0, finalTotal, "SUBMITTED", new ArrayList<>(cartItems));
            if (receiptId != -1 && !allSelectedServices.isEmpty()) {
                orderRepository.saveReceiptServices(receiptId, allSelectedServices);
            }

            new Alert(Alert.AlertType.INFORMATION, "Рахунок №" + receiptId + " відправлено касиру! Сума: " + String.format("%.2f", finalTotal) + " ₴").showAndWait();
            cartItems.clear(); btnOpenCart.setText("🛒 Відкрити Кошик (0)"); cartStage.close();
        });

        btnDraft.setOnAction(e -> {
            boolean isCentralMode = cartItems.stream().anyMatch(item -> item.getProduct().getReservedQuantity() == 777);
            executeSaveReceipt(comboSellers.getValue(), txtPhone.getText(), isCentralMode, "Чорновик адреси логістики ЦС", "DRAFT", new ArrayList<>(), cartStage);
        });

        evaluateDeliveryVisibility.run();

        cartRoot.getChildren().addAll(new Label("🛒 Специфікація рахунку (Товари та індивідуальні послуги):"), cartTable, form, deliverySection, actionsBox);
        cartStage.setScene(new Scene(cartRoot, 860, 580));
        cartStage.show();
    }

    private void executeSaveReceipt(String seller, String phone, boolean delivery, String address, String status, List<CheckBox> serviceCheckBoxes, Stage stage) {
        if (cartItems.isEmpty()) return;

        double totalProductsPrice = cartItems.stream().mapToDouble(CartItem::getTotalPrice).sum();
        List<String> selectedServices = new ArrayList<>();
        double totalServicesPrice = 0.0;

        for (CheckBox cb : serviceCheckBoxes) {
            if (cb.isSelected()) {
                selectedServices.add(cb.getText());
                double price = Double.parseDouble(cb.getText().split("\\(\\+")[1].replace(" ₴)", "").replace(",", ".").trim());
                totalServicesPrice += price;
            }
        }

        double finalTotal = totalProductsPrice + totalServicesPrice;
        long receiptId = orderRepository.saveReceipt(seller, phone, delivery, address, 0.0, finalTotal, status, new ArrayList<>(cartItems));

        if (receiptId != -1 && !selectedServices.isEmpty()) {
            orderRepository.saveReceiptServices(receiptId, selectedServices);
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION, "Рахунок №" + receiptId + " сформовано успішно! Сума: " + String.format("%.2f", finalTotal) + " ₴");
        alert.showAndWait();

        restoredPhone = "";
        cartItems.clear();
        btnOpenCart.setText("🛒 Відкрити Кошик (0)");

        masterProductList.clear();
        masterProductList.addAll(new ProductRepositoryImpl().getAllProducts());
        stage.close();
    }

    private void openRegistrationWindow(String phone, Label lblMainInfo) {
        Stage regStage = new Stage(); regStage.initModality(Modality.APPLICATION_MODAL); regStage.setTitle("📝 Реєстрація клієнта");
        GridPane grid = new GridPane(); grid.setPadding(new Insets(20)); grid.setHgap(10); grid.setVgap(10);
        TextField txtLName = new TextField(); TextField txtFName = new TextField(); TextField txtMName = new TextField();
        txtLName.getStyleClass().add("text-field"); txtFName.getStyleClass().add("text-field"); txtMName.getStyleClass().add("text-field");
        DatePicker dateBirth = new DatePicker(LocalDate.of(2000, 1, 1)); Button btnSave = new Button("💾 Зареєструвати");
        btnSave.getStyleClass().add("button-primary");
        grid.add(new Label("Телефон:"), 0, 0); grid.add(new Label(phone), 1, 0);
        grid.add(new Label("Прізвище:"), 0, 1); grid.add(txtLName, 1, 1);
        grid.add(new Label("Ім'я:"), 0, 2); grid.add(txtFName, 1, 2);
        grid.add(new Label("По батькові:"), 0, 3); grid.add(txtMName, 1, 3);
        grid.add(new Label("Дата народження:"), 0, 4); grid.add(dateBirth, 1, 4);
        grid.add(btnSave, 1, 5);
        btnSave.setOnAction(e -> {
            if (txtLName.getText().isEmpty() || txtFName.getText().isEmpty()) return;
            Customer newCustomer = new Customer(phone, txtFName.getText(), txtLName.getText(), txtMName.getText(), dateBirth.getValue());
            orderRepository.saveCustomer(newCustomer);
            lblMainInfo.setText("✅ Зареєстровано: " + newCustomer.getLastName() + " " + newCustomer.getFirstName());
            regStage.close();
        });
        regStage.setScene(new Scene(grid, 360, 300)); regStage.showAndWait();
    }

    private void openArchiveWindow() {
        Stage archiveStage = new Stage();
        archiveStage.initModality(Modality.APPLICATION_MODAL);
        archiveStage.setTitle("🗄️ ЦЕНТРАЛЬНИЙ АРХІВ CRM");

        VBox archiveRoot = new VBox(12); archiveRoot.setPadding(new Insets(20));
        archiveRoot.getStyleClass().add("root-container");
        try {
            URL salesCss = getClass().getResource("/sales-theme.css");
            if (salesCss != null) archiveRoot.getStylesheets().add(salesCss.toExternalForm());
        } catch (Exception e) {}

        dateFrom = new DatePicker(LocalDate.now().minusDays(30)); dateTo = new DatePicker(LocalDate.now());
        lblDateWarning = new Label(""); lblDateWarning.getStyleClass().add("metric-value-red");

        HBox dateFilterPanel = new HBox(10, new Label("Період з:"), dateFrom, new Label("по:"), dateTo, lblDateWarning);
        dateFilterPanel.setAlignment(Pos.CENTER_LEFT);

        comboStatus = new ComboBox<>(FXCollections.observableArrayList("Всі статуси", "Чорновик (DRAFT)", "Проведено (SUBMITTED)", "Отоварено (REDEEMED)", "Анульовано (CANCELLED)"));
        comboStatus.setValue("Всі статуси"); comboStatus.getStyleClass().add("combo-box");

        comboSellerFilter = new ComboBox<>(FXCollections.observableArrayList("Всі продавці", "Мої рахунки (" + currentActiveSellerName + ")", "Shevchenko", "Bondarenko", "Melnyk", "Kravchenko"));
        comboSellerFilter.setValue("Всі продавці"); comboSellerFilter.getStyleClass().add("combo-box");

        txtSearchInput = new TextField(); txtSearchInput.setPromptText("🔢 Номер чека або 📱 тел..."); txtSearchInput.getStyleClass().add("text-field"); txtSearchInput.setPrefWidth(220);

        HBox mainFilterPanel = new HBox(12, new Label("Статус:"), comboStatus, new Label("Продавець:"), comboSellerFilter, txtSearchInput);
        mainFilterPanel.setAlignment(Pos.CENTER_LEFT);

        comboSortDate = new ComboBox<>(FXCollections.observableArrayList("Спочатку нові", "Спочатку старі")); comboSortDate.setValue("Спочатку нові"); comboSortDate.getStyleClass().add("combo-box");
        HBox sortPanel = new HBox(10, new Label("Сортування хронології:"), comboSortDate); sortPanel.setAlignment(Pos.CENTER_LEFT);

        ListView<String> archiveListView = new ListView<>();
        archiveListView.setCellFactory(lv -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(null); }
                else {
                    setText(item); String upper = item.toUpperCase();
                    if (upper.contains("[REDEEMED]")) setStyle("-fx-background-color: #dcfce7; -fx-text-fill: #166534; -fx-font-weight: bold; -fx-padding: 8px;");
                    else if (upper.contains("[CANCELLED]")) setStyle("-fx-background-color: #f1f5f9; -fx-text-fill: #64748b; -fx-strikethrough: true; -fx-padding: 8px;");
                    else if (upper.contains("[DRAFT]")) setStyle("-fx-background-color: #fef3c7; -fx-text-fill: #92400e; -fx-padding: 8px;");
                    else if (upper.contains("[SUBMITTED]")) setStyle("-fx-background-color: #fee2e2; -fx-text-fill: #991b1b; -fx-font-weight: bold; -fx-padding: 8px;");
                }
            }
        });

        rawDatabaseArchive = orderRepository.getAllReceiptsForArchive();
        currentDisplayData = FXCollections.observableArrayList(); archiveListView.setItems(currentDisplayData);

        dateFrom.valueProperty().addListener((o, old, nw) -> performComplexFiltering());
        dateTo.valueProperty().addListener((o, old, nw) -> performComplexFiltering());
        comboStatus.setOnAction(e -> performComplexFiltering());
        comboSellerFilter.setOnAction(e -> performComplexFiltering());
        txtSearchInput.textProperty().addListener((o, old, nw) -> performComplexFiltering());
        comboSortDate.setOnAction(e -> performComplexFiltering());

        performComplexFiltering();

        Button btnViewDetails = new Button("🔍 Деталі рахунку"); btnViewDetails.getStyleClass().add("button-secondary");
        Button btnRestoreToCart = new Button("🔄 Відновити / Доопрацювати"); btnRestoreToCart.getStyleClass().add("button-primary");
        Button btnCloseWindow = new Button("Закрити архів"); btnCloseWindow.getStyleClass().add("button-secondary"); btnCloseWindow.setOnAction(e -> archiveStage.close());

        btnViewDetails.setOnAction(e -> {
            String selected = archiveListView.getSelectionModel().getSelectedItem(); if (selected == null) return;
            long id = Long.parseLong(selected.split(" ")[1].replace("№", "")); openArchiveDetailsModal(id);
        });

        btnRestoreToCart.setOnAction(e -> {
            String selected = archiveListView.getSelectionModel().getSelectedItem(); if (selected == null) return;
            if (selected.contains("[REDEEMED]") || selected.contains("[CANCELLED]")) {
                new Alert(Alert.AlertType.ERROR, "🔒 Отоварені чи анульовані рахунки не можна редагувати!").showAndWait(); return;
            }
            long id = Long.parseLong(selected.split(" ")[1].replace("№", ""));
            restoredPhone = orderRepository.getCustomerPhoneByReceiptId(id);
            if (restoredPhone != null && !restoredPhone.isEmpty()) {
                Customer c = orderRepository.findCustomerByPhone(restoredPhone);
                if (c != null) restoredCustomerName = "✅ Знайдено: " + c.getLastName() + " " + c.getFirstName();
            }
            cartItems.clear(); cartItems.addAll(orderRepository.getCartItemsByReceiptId(id));
            btnOpenCart.setText("🛒 Відкрити Кошик (" + cartItems.size() + ")");
            orderRepository.deleteOldReceipt(id); archiveStage.close();

            masterProductList.clear();
            masterProductList.addAll(new ProductRepositoryImpl().getAllProducts());
        });

        HBox archiveButtons = new HBox(16, btnViewDetails, btnRestoreToCart, btnCloseWindow); archiveButtons.setAlignment(Pos.CENTER_LEFT);
        archiveRoot.getChildren().addAll(new Label("📅 Вибір періоду звітності (До 1 місяця):"), dateFilterPanel, mainFilterPanel, sortPanel, archiveListView, archiveButtons);
        archiveStage.setScene(new Scene(archiveRoot, 870, 580)); archiveStage.show();
    }

    private void performComplexFiltering() {
        if (dateFrom == null || dateTo == null || rawDatabaseArchive == null) return;
        lblDateWarning.setText("");
        LocalDate from = dateFrom.getValue(); LocalDate to = dateTo.getValue();
        if (from == null || to == null) return;

        long daysBetween = ChronoUnit.DAYS.between(from, to);
        if (daysBetween < 0) { lblDateWarning.setText("⚠️ Дата 'По' менша за 'З'!"); currentDisplayData.clear(); return; }
        if (daysBetween > 31) { lblDateWarning.setText("⚠️ Максимум 1 місяць! Період звужено."); dateTo.setValue(from.plusDays(31)); return; }

        List<String> filteredList = new ArrayList<>();
        for (String row : rawDatabaseArchive) {
            try {
                if (!row.contains(" | Дата створення: ")) continue;
                String dateStr = row.split(" \\| Дата створення: ")[1].trim();
                if (dateStr.contains(" | ")) dateStr = dateStr.split(" \\| ")[0].trim();
                LocalDate rowDate = LocalDate.parse(dateStr);
                if (rowDate.isBefore(from) || rowDate.isAfter(to)) continue;

                String selectedStatus = comboStatus.getValue();
                if (!selectedStatus.equals("Всі статуси")) {
                    String statusKey = selectedStatus.contains("[") ? selectedStatus.split("\\[")[1].replace("]", "").trim() : selectedStatus.replaceAll(".*\\((.*)\\).*", "$1").trim();
                    if (!row.toUpperCase().contains(statusKey.toUpperCase())) continue;
                }

                String selectedSeller = comboSellerFilter.getValue();
                if (selectedSeller.startsWith("Мої рахунки")) {
                    if (!row.contains("Продавець: " + currentActiveSellerName)) continue;
                } else if (!selectedSeller.equals("Всі продавці")) {
                    if (!row.contains("Продавець: " + selectedSeller)) continue;
                }

                String searchQuery = txtSearchInput.getText().trim();
                if (!searchQuery.isEmpty()) {
                    if (!row.split(" \\| ")[0].replace("Рахунок №", "").trim().contains(searchQuery) && !row.contains(searchQuery)) continue;
                }
                filteredList.add(row);
            } catch (Exception ex) {}
        }
        if (comboSortDate.getValue().equals("Спочатку старі")) Collections.reverse(filteredList);
        currentDisplayData.clear(); currentDisplayData.addAll(filteredList);
    }

    private void openArchiveDetailsModal(long receiptId) {
        Stage detailsStage = new Stage(); detailsStage.initModality(Modality.APPLICATION_MODAL); detailsStage.setTitle("📜 Архівна виписка №" + receiptId);
        VBox layout = new VBox(15); layout.setPadding(new Insets(20)); layout.setStyle("-fx-background-color: #f8f9fa;");
        Label header = new Label("📜 Рахунок №" + receiptId); header.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        TextArea txtMetaInfo = new TextArea(orderRepository.getReceiptMetaDetails(receiptId)); txtMetaInfo.setEditable(false); txtMetaInfo.setPrefHeight(90);
        ListView<String> itemsListView = new ListView<>(); itemsListView.setPrefHeight(150);
        List<String> specifications = new ArrayList<>(orderRepository.getReceiptItemsDetails(receiptId));
        specifications.addAll(orderRepository.getReceiptServicesDetails(receiptId));
        itemsListView.setItems(FXCollections.observableArrayList(specifications));
        Button btnCloseModal = new Button("❌ Закрити виписку"); btnCloseModal.getStyleClass().add("button-secondary"); btnCloseModal.setOnAction(e -> detailsStage.close());
        layout.getChildren().addAll(header, new Label(orderRepository.getCustomerInfoByReceiptId(receiptId)), txtMetaInfo, new Label("📦 Специфікація рахунку (Товари + Послуги):"), itemsListView, btnCloseModal);
        detailsStage.setScene(new Scene(layout, 540, 520)); detailsStage.showAndWait();
    }

    private void handleFullSalaryCalculation() {
        int monthNum = comboMonth.getSelectionModel().getSelectedIndex() + 1;
        int currentYear = 2026;

        double baseGoodsSalary = analyticsService.getSellerSalaryBudget(currentActiveSellerName, monthNum, currentYear);
        double masterServicesBonus = 0.0;
        String masterBonusQuery = "SELECT SUM(bonus_earned) FROM receipt_services_execution WHERE assigned_master = ? AND status = 'COMPLETED' AND completed_at BETWEEN ? AND ?";

        try (java.sql.Connection conn = DatabaseConfig.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(masterBonusQuery)) {
            LocalDate fromDate = LocalDate.of(currentYear, monthNum, 1);
            LocalDate toDate = fromDate.withDayOfMonth(fromDate.lengthOfMonth());
            ps.setString(1, currentActiveSellerName);
            ps.setTimestamp(2, java.sql.Timestamp.valueOf(fromDate.atStartOfDay()));
            ps.setTimestamp(3, java.sql.Timestamp.valueOf(toDate.atTime(23, 59, 59)));
            try (java.sql.ResultSet rs = ps.executeQuery()) { if (rs.next()) masterServicesBonus = rs.getDouble(1); }
        } catch (Exception ex) { ex.printStackTrace(); }

        double finalTotalSalary = baseGoodsSalary + masterServicesBonus;
        lblSalaryValue.setText(String.format("%.2f ₴", finalTotalSalary));
        lblSalarySubtext.setText(String.format("Бонус від товарів: %.2f ₴ | Премія за Акти сервісу: %.2f ₴ (Сесія: %s)", baseGoodsSalary, masterServicesBonus, currentActiveSellerName));

        salaryChart.getData().clear();
        Map<LocalDate, Double> dailyData = analyticsService.getSellerDailySalaryDynamics(currentActiveSellerName, monthNum, currentYear);
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Зароблено за день (₴)");
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM");
        for (Map.Entry<LocalDate, Double> entry : dailyData.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey().format(fmt), entry.getValue()));
        }
        salaryChart.getData().add(series);

        LocalDate from = LocalDate.of(currentYear, monthNum, 1);
        LocalDate to = from.withDayOfMonth(from.lengthOfMonth());
        AnalyticsDirc.StoreKpi storeKpi = analyticsService.calculateStoreKpi(from, to);
        List<AnalyticsDirc.SellerKpi> sellers = analyticsService.calculateSellersKpi(from, to, storeKpi.getTotalRevenue());

        AnalyticsDirc.SellerKpi myFact = null;
        for (AnalyticsDirc.SellerKpi sk : sellers) {
            if (sk.getSellerName().equalsIgnoreCase(currentActiveSellerName)) { myFact = sk; break; }
        }
        int sellersCount = sellers.isEmpty() ? 4 : sellers.size();

        if (storeKpi.getRevenuePlan() > 0 && myFact != null) {
            double myRevPlan = storeKpi.getRevenuePlan() / sellersCount;
            double myServPlan = (myRevPlan * storeKpi.getServicesSharePlan()) / 100.0;
            double myAccPlan = (myRevPlan * storeKpi.getAccessoriesSharePlan()) / 100.0;
            double myRevFact = myFact.getRevenue(); double myServFact = myFact.getServicesRevenue(); double myAccFact = myFact.getAccessoriesRevenue();

            double pRev = myRevPlan > 0 ? (myRevFact / myRevPlan) : 0;
            double pServ = myServPlan > 0 ? (myServFact / myServPlan) : 0;
            double pAcc = myAccPlan > 0 ? (myAccFact / myAccPlan) : 0;

            pbRevenue.setProgress(Math.min(pRev, 1.0)); pbServices.setProgress(Math.min(pServ, 1.0)); pbAccessories.setProgress(Math.min(pAcc, 1.0));
            lblRevPercent.setText(String.format("%.1f%% (%.0f / %.0f ₴)", pRev * 100, myRevFact, myRevPlan));
            lblServPercent.setText(String.format("%.1f%% (%.0f / %.0f ₴)", pServ * 100, myServFact, myServPlan));
            lblAccPercent.setText(String.format("%.1f%% (%.0f / %.0f ₴)", pAcc * 100, myAccFact, myAccPlan));
        } else {
            pbRevenue.setProgress(0); pbServices.setProgress(0); pbAccessories.setProgress(0);
            String noPlanText = "0% (План не встановлено)";
            lblRevPercent.setText(noPlanText); lblServPercent.setText(noPlanText); lblAccPercent.setText(noPlanText);
        }
    }

    @Override public String getPageTitle() { return "🧾 Рахунки (Продавець)"; }
    @Override public Node getViewNode() { return rootTabPane; }
    @Override public Set<Role> getAllowedRoles() { return Set.of(Role.SELLER, Role.CASHIER, Role.DIRECTOR); }

    @Override
    public void refreshData(List<Order> orders, List<Product> products) {
        if (products != null) { masterProductList.clear(); masterProductList.addAll(products); }
        if (currentUserRole == Role.SELLER || currentUserRole == Role.DIRECTOR) {
            try { handleFullSalaryCalculation(); } catch (Exception e) {}
        }
    }

    private void createGenericHeatmapColumn(TableColumn<Product, ?> nameCol, Object object, String string) {
    }

    private String calculateEstimatedDeliveryDate(int deliveryType) {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        java.time.LocalDate baseDate = now.toLocalDate();
        if (now.getHour() >= 14) baseDate = baseDate.plusDays(1);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        return (deliveryType == 1) ? baseDate.plusDays(1).format(formatter) + " - " + baseDate.plusDays(2).format(formatter) : baseDate.plusDays(2).format(formatter) + " - " + baseDate.plusDays(3).format(formatter);
    }
}