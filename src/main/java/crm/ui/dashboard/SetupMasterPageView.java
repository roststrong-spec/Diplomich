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

import java.util.List;
import java.util.Set;

public class SetupMasterPageView implements CrmPage {

    private final OrderRepositoryImpl orderRepository = new OrderRepositoryImpl();
    private final VBox root = new VBox(15);

    private final ListView<String> tasksListView = new ListView<>();
    private final ObservableList<String> tasksData = FXCollections.observableArrayList();

    private final CheckBox chkShowCompleted = new CheckBox("📋 Показати архів виконаних налаштувань/актів");
    private final Button btnCompleteTask = new Button("🛠️ Взяти в роботу та закрити Акт");
    private final Button btnRefresh = new Button("🔄 Оновити список завдань");

    private final ComboBox<String> comboMasters = new ComboBox<>();

    public SetupMasterPageView() {
        root.setPadding(new Insets(20));


        HBox topPanel = new HBox(15);
        topPanel.setAlignment(Pos.CENTER_LEFT);
        topPanel.setStyle("-fx-background-color: #f1f2f6; -fx-padding: 10; -fx-border-radius: 5; -fx-border-color: #dcdde1;");

        comboMasters.setItems(FXCollections.observableArrayList(orderRepository.getActualUserLoginsFromDb()));
        if (!comboMasters.getItems().isEmpty()) {
            comboMasters.getSelectionModel().selectFirst();
        }
        comboMasters.setStyle("-fx-font-weight: bold;");

        chkShowCompleted.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        topPanel.getChildren().addAll(
                new Label("👤 Виконавець сервісу (Логін):"), comboMasters,
                new Separator(javafx.geometry.Orientation.VERTICAL), chkShowCompleted
        );


        Label lblTitle = new Label("🛠️ Екран інженера-налаштувальника (Поклейка плівок / Налаштування ОС)");
        lblTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2f3542;");

        tasksListView.setItems(tasksData);
        tasksListView.setPrefHeight(420);


        tasksListView.setCellFactory(lv -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null); setStyle(null);
                } else {
                    setText(item);
                    if (item.contains("Бонус:")) {
                        setStyle("-fx-background-color: #d4edda; -fx-text-fill: #155724; -fx-font-size: 13px;");
                    } else {
                        setStyle("-fx-background-color: #fef1d2; -fx-text-fill: #856404; -fx-font-weight: bold; -fx-font-size: 13px; -fx-border-color: #ffeeba; -fx-border-width: 0 0 1 0;");
                    }
                }
            }
        });


        btnCompleteTask.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20;");
        btnRefresh.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20;");

        HBox actionPanel = new HBox(15, btnCompleteTask, btnRefresh);
        actionPanel.setAlignment(Pos.CENTER_LEFT);


        chkShowCompleted.setOnAction(e -> {
            btnCompleteTask.setDisable(chkShowCompleted.isSelected());
            updateTasksFromDb();
        });

        btnRefresh.setOnAction(e -> updateTasksFromDb());
        btnCompleteTask.setOnAction(e -> openActSigningModal());

        root.getChildren().addAll(topPanel, lblTitle, tasksListView, actionPanel);
        updateTasksFromDb();
    }

    private void updateTasksFromDb() {
        List<String> services = orderRepository.getMasterServicesList(chkShowCompleted.isSelected());
        tasksData.clear();
        tasksData.addAll(services);
    }


    private void openActSigningModal() {
        String selected = tasksListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            new Alert(Alert.AlertType.WARNING, "Будь ласка, виберіть послугу з черги!").showAndWait();
            return;
        }

        int taskId = Integer.parseInt(selected.split("Завдання №")[1].split(" \\|")[0]);
        String serviceName = selected.split(" \\| ")[2];

        Stage actStage = new Stage();
        actStage.initModality(Modality.APPLICATION_MODAL);
        actStage.setTitle("📝 Закриття Акту виконаних робіт");

        VBox layout = new VBox(12);
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: #ffffff;");

        Label lblHeader = new Label("📝 Оформлення Акту здачі-приймання сервісу");
        lblHeader.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #2c3e50;");

        Label lblService = new Label("• Робота: " + serviceName);
        lblService.setStyle("-fx-font-weight: bold;");

        TextField txtActNumber = new TextField();
        txtActNumber.setPrefHeight(35);

        txtActNumber.setText("АКТ-" + taskId + "/2026");

        Button btnSign = new Button("✅ Підписати Акт та нарахувати бонус");
        btnSign.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 15;");

        btnSign.setOnAction(e -> {
            if (txtActNumber.getText().trim().isEmpty()) {
                new Alert(Alert.AlertType.ERROR, "Введіть номер Акту виконаних робіт!").showAndWait();
                return;
            }

            String lowerService = serviceName.toLowerCase();
            String bonusAlertText = "50.00 ₴"; // дефолт
            if (lowerService.contains("windows") || lowerService.contains("віндовс") || lowerService.contains("macos") || lowerService.contains("макос")) {
                bonusAlertText = "500.00 ₴";
            } else if (lowerService.contains("телефон") || lowerService.contains("смартфон") || lowerService.contains("планшет") || lowerService.contains("годинник")) {
                bonusAlertText = "150.00 ₴";
            } else if (lowerService.contains("скло") || lowerService.contains("поклейка") || lowerService.contains("плівка")) {
                bonusAlertText = "20.00 ₴";
            }

            orderRepository.completeServiceExecution(taskId, comboMasters.getValue(), txtActNumber.getText().trim());

            new Alert(Alert.AlertType.INFORMATION, "🎉 Роботу успішно здано!\n• Акт підписано.\n• Вам нараховано бонус за тарифною сіткою: " + bonusAlertText).showAndWait();
            actStage.close();
            updateTasksFromDb();
        });

        Button btnCancel = new Button("Скасувати");
        btnCancel.setOnAction(e -> actStage.close());

        HBox modalButtons = new HBox(12, btnSign, btnCancel);
        layout.getChildren().addAll(lblHeader, lblService, new Label("Введіть офіційний номер Акту:"), txtActNumber, new Separator(), modalButtons);

        actStage.setScene(new Scene(layout, 450, 260));
        actStage.showAndWait();
    }

    @Override public String getPageTitle() { return "🛠️ Налаштування (Майстер)"; }
    @Override public Node getViewNode() { return root; }

    @Override public Set<Role> getAllowedRoles() { return Set.of(Role.SELLER, Role.DIRECTOR); }

    @Override public void refreshData(List<Order> orders, List<Product> products) {
        javafx.application.Platform.runLater(this::updateTasksFromDb);
    }
}