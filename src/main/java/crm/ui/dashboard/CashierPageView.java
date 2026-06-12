package crm.ui.dashboard;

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
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class CashierPageView implements CrmPage {

    private final OrderRepositoryImpl orderRepository = new OrderRepositoryImpl();
    private final TabPane mainTabPane = new TabPane();
    private final VBox root = new VBox(15);

    // Вкладка 1: Черга рахунків
    private final TextField txtSearchQueue = new TextField();
    private final ListView<String> unpaidReceiptsList = new ListView<>();
    private final Button btnOpenReceipt = new Button("📂 Відкрити обраний рахунок");
    private final Button btnRefresh = new Button("🔄 Оновити чергу");
    private final Button btnOpenArchive = new Button("🗄️ Відкрити загальний АРХІВ");
    private final Label lblStatus = new Label();

    // Вкладка 2: Логістика та доставки
    private final ListView<String> deliveryListView = new ListView<>();
    private final ObservableList<String> deliveryData = FXCollections.observableArrayList();
    private final Button btnDeliveryTTN = new Button("📦 Згенерувати ТТН");
    private final Button btnMarkDelivered = new Button("✅ Позначити як 'Доставлено'");
    private final Button btnRefreshDeliveries = new Button("🔄 Оновити доставки");

    // Вкладка 3: Журнал повернень
    private final ListView<String> returnsListView = new ListView<>();
    private final ObservableList<String> returnsLogData = FXCollections.observableArrayList();
    private final Button btnRefreshReturns = new Button("🔄 Оновити журнал повернень");

    // Фіскальна панель керування зміною
    private final Label lblShiftStatus = new Label("🔒 Каса закрита");
    private final Button btnOpenShift = new Button("🔑 Відкрити Касу");
    private final Button btnXReport = new Button("📊 X-Звіт (Готівка)");
    private final Button btnZReport = new Button("🧾 Z-Звіт (Закриття)");
    private final Button btnViewDailyReports = new Button("📜 Журнал касових звітів");
    private final ComboBox<String> comboOperators = new ComboBox<>();

    private double currentTotalPrice = 0.0;
    private final List<String> masterQueueData = new ArrayList<>();
    private final ObservableList<String> filteredQueueData = FXCollections.observableArrayList();
    private final ObservableList<String> masterArchiveData = FXCollections.observableArrayList();
    private final ObservableList<String> filteredArchiveData = FXCollections.observableArrayList();

    public CashierPageView() {
        root.setPadding(new Insets(20));

        // Фіскальна панель керування зміною
        HBox shiftControlPanel = new HBox(12);
        shiftControlPanel.setAlignment(Pos.CENTER_LEFT);
        shiftControlPanel.setStyle("-fx-background-color: #dfe4ea; -fx-padding: 10; -fx-border-radius: 5; -fx-border-color: #ced6e0;");

        lblShiftStatus.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50; -fx-font-size: 13px;");
        btnOpenShift.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
        btnXReport.setStyle("-fx-background-color: #f1c40f; -fx-text-fill: #2c3e50; -fx-font-weight: bold;");
        btnZReport.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
        btnViewDailyReports.setStyle("-fx-background-color: #2c3e50; -fx-text-fill: white; -fx-font-weight: bold;");

        comboOperators.setItems(FXCollections.observableArrayList(orderRepository.getActualUserLoginsFromDb()));
        if (!comboOperators.getItems().isEmpty()) {
            if (comboOperators.getItems().contains("petrovich")) comboOperators.setValue("petrovich");
            else comboOperators.getSelectionModel().selectFirst();
        }
        comboOperators.setStyle("-fx-font-weight: bold; -fx-background-color: #ffffff; -fx-border-color: #b2bec3;");

        shiftControlPanel.getChildren().addAll(
                new Label("👤 Логін каси:"), comboOperators, new Separator(javafx.geometry.Orientation.VERTICAL),
                lblShiftStatus, btnOpenShift, btnXReport, btnZReport, btnViewDailyReports
        );

        // Вкладка 1: Черга рахунків на опрацюванні
        Tab tabQueue = new Tab("💰 Черга рахунків");
        tabQueue.setClosable(false);
        VBox queueBox = new VBox(12);
        queueBox.setPadding(new Insets(15, 0, 0, 0));

        Label title = new Label("💰 Каса: Поточна черга рахунків на опрацюванні");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        txtSearchQueue.setPromptText("🔢 Номер кошика або 📱 телефон покупця...");
        txtSearchQueue.setPrefWidth(350);
        txtSearchQueue.setStyle("-fx-font-size: 13px; -fx-padding: 6;");

        HBox searchQueuePanel = new HBox(10, new Label("🔍 Швидкий пошук у черзі:"), txtSearchQueue);
        searchQueuePanel.setAlignment(Pos.CENTER_LEFT);
        searchQueuePanel.setStyle("-fx-background-color: #f8f9fa; -fx-padding: 8; -fx-border-color: #dcdde1; -fx-border-radius: 5;");

        unpaidReceiptsList.setItems(filteredQueueData);
        unpaidReceiptsList.setPrefHeight(400);
        unpaidReceiptsList.setCellFactory(lv -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null); setStyle(null);
                } else {
                    setText(item.split(" \\| СТАТУС:")[0]);
                    setStyle("-fx-background-color: #ffcccc; -fx-text-fill: #c0392b; -fx-font-weight: bold; -fx-border-color: #e74c3c; -fx-border-width: 0 0 1 0;");
                }
            }
        });

        btnOpenReceipt.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15;");
        btnRefresh.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15;");
        btnOpenArchive.setStyle("-fx-background-color: #2c3e50; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15;");

        HBox actionsBox = new HBox(15, btnOpenReceipt, btnRefresh, btnOpenArchive, lblStatus);
        actionsBox.setAlignment(Pos.CENTER_LEFT);

        queueBox.getChildren().addAll(title, searchQueuePanel, unpaidReceiptsList, actionsBox);
        tabQueue.setContent(queueBox);

        // Вкладка 2: Логістика та доставки
        Tab tabDelivery = new Tab("🚚 Доставки (Нова Пошта)");
        tabDelivery.setClosable(false);
        VBox deliveryBox = new VBox(12);
        deliveryBox.setPadding(new Insets(15, 0, 0, 0));

        deliveryListView.setItems(deliveryData);
        deliveryListView.setPrefHeight(400);
        deliveryListView.setCellFactory(lv -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null); setStyle(null);
                } else {
                    setText(item);
                    if (item.contains("ВІДПРАВЛЕНО")) {
                        setStyle("-fx-background-color: #fff3cd; -fx-text-fill: #856404; -fx-font-weight: bold; -fx-border-color: #ffeeba; -fx-border-width: 0 0 1 0;");
                    } else if (item.contains("ДОСТАВЛЕНО")) {
                        setStyle("-fx-background-color: #d4edda; -fx-text-fill: #155724; -fx-border-color: #c3e6cb; -fx-border-width: 0 0 1 0;");
                    } else {
                        setStyle("-fx-background-color: #f8d7da; -fx-text-fill: #721c24; -fx-font-weight: bold; -fx-border-color: #f5c6cb; -fx-border-width: 0 0 1 0;");
                    }
                }
            }
        });

        btnDeliveryTTN.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15;");
        btnMarkDelivered.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15;");
        btnRefreshDeliveries.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15;");

        HBox deliveryActions = new HBox(15, btnDeliveryTTN, btnMarkDelivered, btnRefreshDeliveries);
        deliveryActions.setAlignment(Pos.CENTER_LEFT);

        deliveryBox.getChildren().addAll(
                new Label("📦 Актуальні відправлення замовлень покупцям (Тільки оплачені рахунки з доставкою):"),
                deliveryListView, deliveryActions
        );
        tabDelivery.setContent(deliveryBox);

        // Вкладка 3: Журнал повернень
        Tab tabReturns = new Tab("⏪ Журнал повернень");
        tabReturns.setClosable(false);
        VBox returnsBox = new VBox(12);
        returnsBox.setPadding(new Insets(15, 0, 0, 0));

        returnsListView.setItems(returnsLogData);
        returnsListView.setPrefHeight(400);
        returnsListView.setCellFactory(lv -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null); setStyle(null);
                } else {
                    setText(item);
                    setStyle("-fx-background-color: #f5f6fa; -fx-text-fill: #2f3542; -fx-font-weight: bold; -fx-border-color: #dcdde1; -fx-border-width: 0 0 1 0;");
                }
            }
        });

        btnRefreshReturns.setStyle("-fx-background-color: #d35400; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15;");
        btnRefreshReturns.setOnAction(e -> updateReturnsList());

        returnsBox.getChildren().addAll(
                new Label("📜 Фіскальна історія видатків РРО та анулювання чеків:"),
                returnsListView, btnRefreshReturns
        );
        tabReturns.setContent(returnsBox);

        mainTabPane.getTabs().addAll(tabQueue, tabDelivery, tabReturns);

        // Обробка подій фіскальної панелі та відкриття зміни
        updateShiftInterfaceStatus();
        comboOperators.setOnAction(e -> updateShiftInterfaceStatus());

        btnOpenShift.setOnAction(e -> {
            String activeUser = comboOperators.getValue();
            orderRepository.openCashierShift(activeUser, "OPERATOR");

            Alert zeroCheckAlert = new Alert(Alert.AlertType.INFORMATION);
            zeroCheckAlert.setTitle("🧾 СЛУЖБОВЕ ВНЕСЕННЯ (0-ЧЕК)");
            zeroCheckAlert.setHeaderText("Фіскальний документ відкриття зміни");
            zeroCheckAlert.setContentText(String.format(
                    "• Касу успішно ВІДКРИТО!\n• Оператор: %s\n• Автоматичний 0-чек (Службове внесення розмінної монети): 1000.00 ₴\n• Стан сейфу: Сформовано початковий баланс.",
                    activeUser));
            zeroCheckAlert.showAndWait();

            javafx.application.Platform.runLater(() -> {
                renderShiftStyle(true, activeUser);
                updateListFromDatabase();
                updateDeliveryList();
                updateReturnsList();
            });
        });

        btnXReport.setOnAction(e -> {
            double currentCash = orderRepository.calculateCurrentShiftCashTurnover();
            Alert xAlert = new Alert(Alert.AlertType.INFORMATION);
            xAlert.setTitle("📊 ОПЕРАТИВНИЙ Х-ЗВІТ КАСИ");
            xAlert.setHeaderText("Поточний стан готівки (Враховуючи внесок)");
            xAlert.setContentText(String.format(
                    "• Поточний operator каси: %s\n• Початковий внесок: 1000.00 ₴\n• Загальна сума в касовій шухляді: %.2f ₴\n\n*Примітка: Звіт інформаційний, каса не закривається.",
                    comboOperators.getValue(), currentCash));
            xAlert.showAndWait();
        });

        btnZReport.setOnAction(e -> {
            double finalCash = orderRepository.calculateCurrentShiftCashTurnover();
            orderRepository.closeCashierShift(finalCash);

            Alert zAlert = new Alert(Alert.AlertType.INFORMATION);
            zAlert.setTitle("🧾 КАСОВИЙ Z-ЗВІТ (ЗАКРИТТЯ)");
            zAlert.setHeaderText("Фіскальний z-звіт закриття каси (ОБОРОТ ОБНУЛЕНО)");
            zAlert.setContentText(String.format(
                    "• КАСУ ЗАКРИТО УСПІШНО!\n• Зміну здав (логін): %s\n• Кінцева сума готівкової інкасації: %.2f ₴\n• Усі нереалізовані рахунки автоматично анульовано.",
                    comboOperators.getValue(), finalCash));
            zAlert.showAndWait();

            javafx.application.Platform.runLater(() -> {
                renderShiftStyle(false, "None");
                updateListFromDatabase();
                updateDeliveryList();
                updateReturnsList();
            });
        });

        // Слухачі для кнопок керування кошиками та логістикою
        btnViewDailyReports.setOnAction(e -> openDailyReportsLogWindow());
        btnRefresh.setOnAction(e -> { txtSearchQueue.clear(); updateListFromDatabase(); });
        btnOpenReceipt.setOnAction(e -> openReceiptDetailsWindow());
        btnOpenArchive.setOnAction(e -> openArchiveWindow());
        btnRefreshDeliveries.setOnAction(e -> updateDeliveryList());

        btnDeliveryTTN.setOnAction(e -> {
            String selected = deliveryListView.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            try {
                long id = Long.parseLong(selected.split(" №")[1].split(" \\|")[0]);
                String ttn = "204500" + (100000 + id * 17);
                orderRepository.updateTrackingNumber(id, ttn);
                new Alert(Alert.AlertType.INFORMATION, "Сформовано ТТН: " + ttn + "\nЗамовлення переведено в статус 'ВІДПРАВЛЕНО'").showAndWait();
                updateDeliveryList();
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        btnMarkDelivered.setOnAction(e -> {
            String selected = deliveryListView.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            try {
                long id = Long.parseLong(selected.split(" №")[1].split(" \\|")[0]);
                orderRepository.updateDeliveryStatus(id, "ДОСТАВЛЕНО");
                updateDeliveryList();
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        txtSearchQueue.textProperty().addListener((observable, oldValue, newValue) -> filterQueue(newValue));

        root.getChildren().addAll(shiftControlPanel, mainTabPane);

        updateListFromDatabase();
        updateDeliveryList();
        updateReturnsList();
    }

    // Перевірка поточного фіскального статусу зміни
    private void updateShiftInterfaceStatus() {
        String status = orderRepository.getActiveShiftStatus();
        if (status == null || !status.contains(":")) {
            renderShiftStyle(false, "None");
            return;
        }
        String[] statusData = status.split(":");
        renderShiftStyle(statusData[0].equals("OPEN"), statusData.length > 1 ? statusData[1] : "None");
    }

    // Візуальне перемикання доступності інтерфейсу залежно від зміни каси
    public void renderShiftStyle(boolean isOpen, String operatorName) {
        if (isOpen) {
            lblShiftStatus.setText("🔓 Каса ВІДКРИТА | Працює логін: " + operatorName);
            lblShiftStatus.setStyle("-fx-font-weight: bold; -fx-text-fill: #2ecc71; -fx-font-size: 13px;");
            btnOpenShift.setDisable(true); btnXReport.setDisable(false); btnZReport.setDisable(false);
            btnOpenReceipt.setDisable(false); unpaidReceiptsList.setDisable(false);
            btnDeliveryTTN.setDisable(false); btnMarkDelivered.setDisable(false); btnRefreshReturns.setDisable(false);
        } else {
            lblShiftStatus.setText("🔒 Каса ЗАКРИТА | Очікування відкриття зміни");
            lblShiftStatus.setStyle("-fx-font-weight: bold; -fx-text-fill: #e74c3c; -fx-font-size: 13px;");
            btnOpenShift.setDisable(false); btnXReport.setDisable(true); btnZReport.setDisable(true);
            btnOpenReceipt.setDisable(true); unpaidReceiptsList.setDisable(true);
            btnDeliveryTTN.setDisable(true); btnMarkDelivered.setDisable(true); btnRefreshReturns.setDisable(true);
        }
    }

    private void updateDeliveryList() {
        List<String> deliveries = orderRepository.getDeliveryReceiptsStrings();
        deliveryData.clear();
        deliveryData.addAll(deliveries);
    }

    private void updateReturnsList() {
        List<String> returns = orderRepository.getReturnsLogStrings();
        returnsLogData.clear();
        if (returns.isEmpty()) {
            returnsLogData.add("ℹ Офіційні повернення коштів за чеками в базі даних поки що відсутні.");
        } else {
            returnsLogData.addAll(returns);
        }
    }

    private void updateListFromDatabase() {
        String status = orderRepository.getActiveShiftStatus();
        if (status == null || !status.contains(":")) { filteredQueueData.clear(); masterQueueData.clear(); return; }
        boolean isOpen = status.split(":")[0].equals("OPEN");

        if (!isOpen) { filteredQueueData.clear(); masterQueueData.clear(); return; }

        List<String> receipts = orderRepository.getUnpaidReceiptsStrings();
        masterQueueData.clear(); masterQueueData.addAll(receipts);
        filteredQueueData.clear(); filteredQueueData.addAll(receipts);

        unpaidReceiptsList.setItems(null);
        unpaidReceiptsList.setItems(filteredQueueData);
    }

    private void filterQueue(String query) {
        if (query == null || query.trim().isEmpty()) {
            filteredQueueData.clear(); filteredQueueData.addAll(masterQueueData); return;
        }
        String lowerCaseQuery = query.trim().toLowerCase();
        List<String> filtered = masterQueueData.stream()
                .filter(row -> row.toLowerCase().contains(lowerCaseQuery))
                .collect(Collectors.toList());
        filteredQueueData.clear(); filteredQueueData.addAll(filtered);
    }

    // Модальне вікно обробки та оплати обраного рахунку
    private void openReceiptDetailsWindow() {
        String selectedStr = unpaidReceiptsList.getSelectionModel().getSelectedItem();
        if (selectedStr == null) return;

        int selectedIndex = unpaidReceiptsList.getSelectionModel().getSelectedIndex();
        long receiptId = Long.parseLong(selectedStr.split(" №")[1].split(" \\|")[0]);

        currentTotalPrice = 0.0;
        try {
            String[] parts = selectedStr.split("Сума: ");
            if (parts.length > 1) currentTotalPrice = Double.parseDouble(parts[1].split(" ₴")[0].trim());
        } catch (Exception ex) {}

        Stage payStage = new Stage();
        payStage.initModality(Modality.APPLICATION_MODAL);
        payStage.setTitle("Керування рахунком №" + receiptId);

        VBox payRoot = new VBox(12); payRoot.setPadding(new Insets(20));
        Label lblReceiptHeader = new Label("📄 Обробка кошика №" + receiptId + " | Сума: " + String.format("%.2f", currentTotalPrice) + " ₴");
        lblReceiptHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        Label lblCustomer = new Label(orderRepository.getCustomerInfoByReceiptId(receiptId));
        lblCustomer.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        ListView<String> itemsListView = new ListView<>(); itemsListView.setPrefHeight(140);
        List<String> allPositions = new ArrayList<>(orderRepository.getReceiptItemsDetails(receiptId));
        allPositions.addAll(orderRepository.getReceiptServicesDetails(receiptId));
        itemsListView.setItems(FXCollections.observableArrayList(allPositions));

        HBox deliveryPanel = new HBox(15);
        deliveryPanel.setAlignment(Pos.CENTER_LEFT);
        deliveryPanel.setStyle("-fx-background-color: #f1f2f6; -fx-padding: 10; -fx-border-radius: 5;");

        CheckBox chkPickup = new CheckBox("Самовивіз з магазину");
        chkPickup.setDisable(true);

        Button btnGenerateTTNInternal = new Button("📦 Сформувати накладну ТТН");
        btnGenerateTTNInternal.setStyle("-fx-background-color: #ff4757; -fx-text-fill: white; -fx-font-weight: bold;");
        btnGenerateTTNInternal.setVisible(false); btnGenerateTTNInternal.setManaged(false);

        String dbDeliveryType = orderRepository.getDeliveryTypeByReceiptId(receiptId);
        if (dbDeliveryType != null && dbDeliveryType.contains("Доставка")) {
            chkPickup.setSelected(false); btnGenerateTTNInternal.setVisible(true); btnGenerateTTNInternal.setManaged(true);
        } else {
            chkPickup.setSelected(true);
        }

        btnGenerateTTNInternal.setOnAction(e -> {
            String address = orderRepository.getDeliveryAddressByReceiptId(receiptId);
            Alert ttnAlert = new Alert(Alert.AlertType.INFORMATION);
            ttnAlert.setTitle("Нова Пошта API");
            ttnAlert.setHeaderText("Електронну накладну успішно згенеровано!");
            ttnAlert.setContentText(String.format("• Рахунок: №%d\n• Адреса доставки: %s\n• Сформовано ТТН: 2045 0098 %d %d", receiptId, (address != null ? address : "Не вказано"), receiptId * 3, receiptId + 7));
            ttnAlert.showAndWait();
        });

        deliveryPanel.getChildren().addAll(chkPickup, btnGenerateTTNInternal);

        ComboBox<String> comboMethod = new ComboBox<>(FXCollections.observableArrayList("Картка", "Готівка")); comboMethod.setValue("Картка");
        ComboBox<String> comboType = new ComboBox<>(FXCollections.observableArrayList("Друкований паперовий чек", "Електронний чек (в базі)")); comboType.setValue("Електронний чек (в базі)");

        VBox cashBox = new VBox(8); TextField txtAmountFromCustomer = new TextField(); Label lblChange = new Label("Решта: 0.00 ₴");
        cashBox.getChildren().addAll(new Label("Отримано готівки:"), txtAmountFromCustomer, lblChange); cashBox.setVisible(false); cashBox.setManaged(false);

        comboMethod.setOnAction(e -> {
            boolean isCash = comboMethod.getValue().equals("Готівка");
            cashBox.setVisible(isCash); cashBox.setManaged(isCash);
            payStage.sizeToScene();
        });

        txtAmountFromCustomer.textProperty().addListener((observable, oldValue, newValue) -> {
            try {
                double change = Double.parseDouble(newValue) - currentTotalPrice;
                lblChange.setText(change >= 0 ? String.format("Решта: %.2f ₴", change) : "Недостатньо коштів!");
            } catch (Exception ex) { lblChange.setText("Решта: 0.00 ₴"); }
        });

        // Можливість коригування позицій кошика перед проведенням транзакції
        Button btnDeletePosition = new Button("❌ Видалити виділену позицію з рахунку");
        btnDeletePosition.setStyle("-fx-background-color: #d35400; -fx-text-fill: white; -fx-font-weight: bold;");
        btnDeletePosition.setOnAction(e -> {
            String selectedItem = itemsListView.getSelectionModel().getSelectedItem(); if (selectedItem == null) return;
            double priceToSubtract = 0.0;
            if (selectedItem.contains("🛠️ Послуга:")) {
                String serviceName = selectedItem.split("Послуга: ")[1].split(" — ")[0].trim();
                priceToSubtract = Double.parseDouble(selectedItem.split(" — ")[1].replace(" ₴", "").trim());
                orderRepository.removeServiceFromReceipt(receiptId, serviceName, priceToSubtract);
            } else {
                priceToSubtract = Double.parseDouble(selectedItem.split(" — ")[1].split(" ₴")[0].trim());
                String productName = selectedItem.split(" x")[0].trim();
                try (java.sql.Connection conn = crm.database.api.DatabaseConfig.getConnection();
                     java.sql.PreparedStatement pstmt = conn.prepareStatement("DELETE FROM receipt_items WHERE receipt_id = ? AND product_id = (SELECT id FROM products WHERE name = ? LIMIT 1)")) {
                    pstmt.setLong(1, receiptId); pstmt.setString(2, productName); pstmt.executeUpdate();
                    try (java.sql.PreparedStatement updPstmt = conn.prepareStatement("UPDATE receipts SET total_price = total_price - ? WHERE id = ?")) {
                        updPstmt.setDouble(1, priceToSubtract); updPstmt.setLong(2, receiptId); updPstmt.executeUpdate();
                    }
                } catch (Exception ex) { ex.printStackTrace(); }
            }
            currentTotalPrice -= priceToSubtract;
            lblReceiptHeader.setText("📄 Обробка кошика №" + receiptId + " | Сума: " + String.format("%.2f", currentTotalPrice) + " ₴");
            List<String> updatedPositions = new ArrayList<>(orderRepository.getReceiptItemsDetails(receiptId));
            updatedPositions.addAll(orderRepository.getReceiptServicesDetails(receiptId));
            itemsListView.setItems(FXCollections.observableArrayList(updatedPositions));
        });

        Button btnExecute = new Button("💳 Провести оплату (" + comboOperators.getValue() + ")");
        btnExecute.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold;");

        Button btnReturnToDraft = new Button("📁 Повернути в Чорновик"); btnReturnToDraft.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white;");
        Button btnCancel = new Button("❌ Анулювати рахунок"); btnCancel.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");

        btnExecute.setOnAction(e -> {
            if (comboMethod.getValue().equals("Готівка") && (txtAmountFromCustomer.getText().isEmpty() || Double.parseDouble(txtAmountFromCustomer.getText()) < currentTotalPrice)) return;
            orderRepository.finalizeReceiptPayment(receiptId, comboMethod.getValue(), comboType.getValue(), comboOperators.getValue());
            payStage.close();

            javafx.application.Platform.runLater(() -> {
                if (selectedIndex >= 0 && selectedIndex < filteredQueueData.size()) {
                    filteredQueueData.remove(selectedIndex);
                    if (selectedIndex < masterQueueData.size()) masterQueueData.remove(selectedIndex);
                } else {
                    filteredQueueData.remove(selectedStr); masterQueueData.remove(selectedStr);
                }
                unpaidReceiptsList.getSelectionModel().clearSelection();
                unpaidReceiptsList.refresh();
                updateListFromDatabase();
                updateShiftInterfaceStatus();
                updateDeliveryList();
            });
        });

        btnReturnToDraft.setOnAction(e -> {
            orderRepository.updateReceiptStatus(receiptId, "DRAFT"); payStage.close();
            javafx.application.Platform.runLater(() -> {
                if (selectedIndex >= 0 && selectedIndex < filteredQueueData.size()) {
                    filteredQueueData.remove(selectedIndex); if (selectedIndex < masterQueueData.size()) masterQueueData.remove(selectedIndex);
                } else { filteredQueueData.remove(selectedStr); masterQueueData.remove(selectedStr); }
                unpaidReceiptsList.getSelectionModel().clearSelection(); unpaidReceiptsList.refresh(); updateListFromDatabase();
            });
        });

        btnCancel.setOnAction(e -> {
            orderRepository.updateReceiptStatus(receiptId, "CANCELLED"); payStage.close();
            javafx.application.Platform.runLater(() -> {
                if (selectedIndex >= 0 && selectedIndex < filteredQueueData.size()) {
                    filteredQueueData.remove(selectedIndex); if (selectedIndex < masterQueueData.size()) masterQueueData.remove(selectedIndex);
                } else { filteredQueueData.remove(selectedStr); masterQueueData.remove(selectedStr); }
                unpaidReceiptsList.getSelectionModel().clearSelection(); unpaidReceiptsList.refresh(); updateListFromDatabase();
            });
        });

        payRoot.getChildren().addAll(lblReceiptHeader, lblCustomer, itemsListView, btnDeletePosition, new Separator(),
                new Label("🚚 Статус логістики рахунку:"), deliveryPanel, new Separator(),
                new Label("Форма оплати:"), comboMethod, cashBox, new Label("Тип чеку:"), comboType, new Separator(), btnExecute, btnReturnToDraft, btnCancel);

        payStage.setScene(new Scene(payRoot, 540, 720)); payStage.show();
    }

    // Перегляд фінансового архіву касових операцій
    private void openArchiveWindow() {
        Stage archiveStage = new Stage();
        archiveStage.initModality(Modality.APPLICATION_MODAL);
        archiveStage.setTitle("🗄️ ФІНАНСОВИЙ АРХІВ КАСИ (Тільки оплачені та скасовані)");

        VBox archiveRoot = new VBox(12); archiveRoot.setPadding(new Insets(20));
        TextField txtSearchPhone = new TextField(); txtSearchPhone.setPromptText("🔍 Введіть номер телефону для пошуку...");
        ComboBox<String> comboSortDate = new ComboBox<>(FXCollections.observableArrayList("Спочатку нові", "Спочатку старі")); comboSortDate.setValue("Спочатку нові");

        HBox searchSortPanel = new HBox(15, new Label("Пошук по тел:"), txtSearchPhone, new Label("Сортування дати:"), comboSortDate);
        searchSortPanel.setAlignment(Pos.CENTER_LEFT);

        ListView<String> archiveListView = new ListView<>();
        archiveListView.setCellFactory(lv -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(null); }
                else {
                    setText(item);
                    String upper = item.toUpperCase();
                    if (upper.contains("[REDEEMED]")) setStyle("-fx-background-color: #d4edda; -fx-text-fill: #155724; -fx-font-weight: bold;");
                    else if (upper.contains("[CANCELLED]")) setStyle("-fx-background-color: #e2e3e5; -fx-text-fill: #383d41; -fx-strikethrough: true;");
                    else if (upper.contains("[RETURNED]")) setStyle("-fx-background-color: #e8f4f8; -fx-text-fill: #2980b9; -fx-font-style: italic;");
                    else if (upper.contains("[IN_SERVICE]")) setStyle("-fx-background-color: #f5f0f6; -fx-text-fill: #8e44ad; -fx-font-weight: bold;");
                }
            }
        });

        masterArchiveData.clear(); masterArchiveData.addAll(orderRepository.getCashierReceiptsForArchive());
        filteredArchiveData.clear(); filteredArchiveData.addAll(masterArchiveData);
        archiveListView.setItems(filteredArchiveData);

        txtSearchPhone.textProperty().addListener((observable, oldValue, newValue) -> applyFiltersAndSort(txtSearchPhone.getText(), comboSortDate.getValue()));
        comboSortDate.setOnAction(e -> applyFiltersAndSort(txtSearchPhone.getText(), comboSortDate.getValue()));

        Button btnViewDetails = new Button("🔍 Переглянути деталі");
        btnViewDetails.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15;");
        btnViewDetails.setOnAction(e -> {
            String selected = archiveListView.getSelectionModel().getSelectedItem(); if (selected == null) return;
            try {
                long archiveReceiptId = Long.parseLong(selected.split(" №")[1].split(" ")[0]);
                openArchiveDetailsModal(archiveReceiptId);
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        Button btnClose = new Button("Закрити"); btnClose.setOnAction(e -> archiveStage.close());
        HBox archiveButtons = new HBox(15, btnViewDetails, btnClose); archiveButtons.setAlignment(Pos.CENTER_LEFT);

        archiveRoot.getChildren().addAll(new Label("🗄️ Завершені фінансові операції:"), searchSortPanel, archiveListView, archiveButtons);
        archiveStage.setScene(new Scene(archiveRoot, 750, 550)); archiveStage.show();
    }

    private void applyFiltersAndSort(String phoneQuery, String sortType) {
        List<String> result = new ArrayList<>(masterArchiveData);
        if (phoneQuery != null && !phoneQuery.trim().isEmpty()) {
            String query = phoneQuery.trim(); result = result.stream().filter(item -> item.contains(query)).collect(Collectors.toList());
        }
        if (sortType.equals("Спочатку старі")) Collections.reverse(result);
        filteredArchiveData.clear(); filteredArchiveData.addAll(result);
    }

    // Деталізована архівна виписка по чеку з можливістю ініціації повернення
    private void openArchiveDetailsModal(long receiptId) {
        Stage detailsStage = new Stage(); detailsStage.initModality(Modality.APPLICATION_MODAL); detailsStage.setTitle("📜 Архівна виписка №" + receiptId);
        VBox layout = new VBox(15); layout.setPadding(new Insets(20)); layout.setStyle("-fx-background-color: #f8f9fa;");
        Label header = new Label("📜 Рахунок-фактура №" + receiptId); header.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        String metaText = orderRepository.getReceiptMetaDetails(receiptId);
        TextArea txtMetaInfo = new TextArea(metaText); txtMetaInfo.setEditable(false); txtMetaInfo.setPrefHeight(150);
        ListView<String> itemsListView = new ListView<>(); itemsListView.setPrefHeight(130);

        List<String> specifications = new ArrayList<>(orderRepository.getReceiptItemsDetails(receiptId));
        specifications.addAll(orderRepository.getReceiptServicesDetails(receiptId));
        itemsListView.setItems(FXCollections.observableArrayList(specifications));

        Button btnInitiateReturn = new Button("⏪ Оформити повернення за чеком");
        btnInitiateReturn.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15;");

        String upperMeta = metaText.toUpperCase();
        if (upperMeta.contains("ПОВЕРНЕННЯ") || upperMeta.contains("RETURNED") || upperMeta.contains("IN_SERVICE") || upperMeta.contains("CANCELLED")) {
            btnInitiateReturn.setDisable(true);
            btnInitiateReturn.setText("⏪ Повернення неможливе / проведено");
        }

        btnInitiateReturn.setOnAction(e -> {
            detailsStage.close();
            double totalAmount = orderRepository.getReceiptTotalPriceById(receiptId);
            javafx.application.Platform.runLater(() -> openReturnProcessingModal(receiptId, totalAmount));
        });

        Button btnCloseModal = new Button("❌ Закрити"); btnCloseModal.setOnAction(e -> detailsStage.close());
        HBox modalActions = new HBox(15, btnInitiateReturn, btnCloseModal); modalActions.setAlignment(Pos.CENTER_LEFT);

        layout.getChildren().addAll(header, txtMetaInfo, itemsListView, modalActions);
        detailsStage.setScene(new Scene(layout, 540, 500)); detailsStage.showAndWait();
    }

    // Вікно обробки повернення та видачі готівкових коштів покупцю
    private void openReturnProcessingModal(long receiptId, double refundSum) {
        Stage returnStage = new Stage();
        returnStage.initModality(Modality.APPLICATION_MODAL);
        returnStage.setTitle("Фіскальне повернення за чеком №" + receiptId);

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: #ffffff;");

        Label lblHeader = new Label("⚠️ Запуск процедури видачі коштів за чеком №" + receiptId);
        lblHeader.setStyle("-fx-font-weight: bold; -fx-text-fill: #c0392b; -fx-font-size: 14px;");

        CheckBox chkGoodCondition = new CheckBox("Товар у належному стані (Повернення на склад залишків)");
        chkGoodCondition.setSelected(true);
        chkGoodCondition.setStyle("-fx-font-size: 13px; -fx-font-weight: bold;");

        VBox serviceBlock = new VBox(8);
        TextField txtActNumber = new TextField();
        txtActNumber.setPromptText("Введіть nomor акту про непридатність/обмін...");
        txtActNumber.setPrefHeight(35);
        txtActNumber.setStyle("-fx-font-size: 13px;");

        serviceBlock.getChildren().addAll(new Label("📋 Номер акту Сервісного Центру (Обов'язково для браку):"), txtActNumber);
        serviceBlock.setVisible(false);
        serviceBlock.setManaged(false);

        chkGoodCondition.setOnAction(e -> {
            boolean isDefect = !chkGoodCondition.isSelected();
            serviceBlock.setVisible(isDefect);
            serviceBlock.setManaged(isDefect);
            returnStage.sizeToScene();
            if (isDefect) {
                txtActNumber.requestFocus();
            } else {
                txtActNumber.clear();
            }
        });

        Label lblRefundAmount = new Label(String.format("💰 Сума фіскальної видачі клієнту: %.2f ₴", refundSum));
        lblRefundAmount.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #27ae60;");

        Button btnConfirmReturn = new Button("🛑 Підтвердити та виплатити гроші");
        btnConfirmReturn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20; -fx-font-size: 13px;");

        btnConfirmReturn.setOnAction(e -> {
            if (!chkGoodCondition.isSelected() && txtActNumber.getText().trim().isEmpty()) {
                Alert errAlert = new Alert(Alert.AlertType.ERROR);
                errAlert.setTitle("Помилка валідації");
                errAlert.setHeaderText("Відсутній супровідний документ!");
                errAlert.setContentText("Без номера акта Сервісного Центру завершити повернення бракованого товару неможливо.");
                errAlert.showAndWait();
                return;
            }

            String activeOperator = comboOperators.getValue();
            if (activeOperator == null || activeOperator.isEmpty()) activeOperator = "system";

            orderRepository.executeReceiptReturn(
                    receiptId,
                    activeOperator,
                    chkGoodCondition.isSelected(),
                    txtActNumber.getText(),
                    refundSum
            );

            new Alert(Alert.AlertType.INFORMATION, "⏪ Повернення успішно зафіксовано!").showAndWait();
            returnStage.close();

            javafx.application.Platform.runLater(() -> {
                updateListFromDatabase();
                updateDeliveryList();
                updateReturnsList();
            });
        });

        Button btnClose = new Button("Скасувати операцію");
        btnClose.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-padding: 10 20; -fx-font-size: 13px;");
        btnClose.setOnAction(e -> returnStage.close());

        HBox windowButtons = new HBox(15, btnConfirmReturn, btnClose);
        windowButtons.setAlignment(Pos.CENTER_LEFT);

        layout.getChildren().addAll(lblHeader, chkGoodCondition, serviceBlock, lblRefundAmount, new Separator(), windowButtons);

        returnStage.setScene(new Scene(layout, 520, 340));
        returnStage.showAndWait();
    }

    // Вікно перегляду Z-звітів касових змін за днями
    private void openDailyReportsLogWindow() {
        Stage reportsStage = new Stage(); reportsStage.initModality(Modality.APPLICATION_MODAL); reportsStage.setTitle("📊 Журнал щоденних фіскальних звітів каси");
        VBox layout = new VBox(12); layout.setPadding(new Insets(20)); layout.setStyle("-fx-background-color: #f1f2f6;");

        Label lblHeader = new Label("📜 Архів добових Z-звітів (Готівкова каса за днями):");
        lblHeader.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #2c3e50;");

        ListView<String> reportsListView = new ListView<>(); reportsListView.setPrefHeight(300);
        reportsListView.setCellFactory(lv -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(null); }
                else { setText(item); setStyle("-fx-background-color: #edeff5; -fx-text-fill: #2f3542; -fx-font-weight: bold; -fx-border-color: #ffffff; -fx-border-width: 0 0 2 0;"); }
            }
        });
        reportsListView.setItems(FXCollections.observableArrayList(orderRepository.getHistoricalCashReports()));

        Button btnClose = new Button("❌ Закрити журнал"); btnClose.setStyle("-fx-background-color: #57606f; -fx-text-fill: white; -fx-font-weight: bold;");
        btnClose.setOnAction(e -> reportsStage.close());

        layout.getChildren().addAll(lblHeader, reportsListView, btnClose);
        reportsStage.setScene(new Scene(layout, 720, 400)); reportsStage.show();
    }

    @Override public String getPageTitle() { return "💰 Каса (Касир)"; }
    @Override public Node getViewNode() { return root; }
    @Override public Set<Role> getAllowedRoles() { return Set.of(Role.CASHIER, Role.DIRECTOR); }

    @Override
    public void refreshData(List<Order> orders, List<Product> products) {
        javafx.application.Platform.runLater(() -> { updateShiftInterfaceStatus(); updateListFromDatabase(); updateDeliveryList(); updateReturnsList(); });
    }
}