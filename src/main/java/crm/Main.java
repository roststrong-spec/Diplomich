package crm;

import crm.analytics.impl.AnalyticsServiceImpl;
import crm.analytics.AnalyticsDirc;
import crm.core.model.Order;
import crm.core.model.Product;
import crm.core.model.Role;
import crm.database.api.OrderRepository;
import crm.database.api.ProductRepository;
import crm.database.impl.OrderRepositoryImpl;
import crm.database.impl.ProductRepositoryImpl;
import crm.ui.api.CrmPage;
import crm.ui.ThemeManager;
import crm.ui.dashboard.DashboardPageView;
import crm.ui.dashboard.SalesPageView;
import crm.ui.dashboard.CashierPageView;
import crm.ui.dashboard.AccountantPageView;
import crm.ui.login.LoginView;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import crm.ui.dashboard.SetupMasterPageView;

import java.util.ArrayList;
import java.util.List;

public class Main extends Application {

    private final List<CrmPage> activePages = new ArrayList<>();
    private final OrderRepository orderRepository = new OrderRepositoryImpl();
    private final ProductRepository productRepository = new ProductRepositoryImpl();

    @Override
    public void start(Stage primaryStage) {

        LoginView loginView = new LoginView((username, role) -> {
            showMainWindow(username, role);
        });

        loginView.show(primaryStage);
    }


    private void showMainWindow(String username, Role userRole) {
        Stage mainStage = new Stage();
        TabPane mainTabPane = new TabPane();


        activePages.clear();


        activePages.add(new DashboardPageView(new crm.analytics.AnalyticsDirc()));
        activePages.add(new SalesPageView(username, userRole));
        activePages.add(new CashierPageView());
        activePages.add(new AccountantPageView());
        activePages.add(new SetupMasterPageView());


        for (CrmPage page : activePages) {
            if (page.getAllowedRoles().contains(userRole)) {
                Tab tab = new Tab(page.getPageTitle(), page.getViewNode());
                tab.setClosable(false);
                mainTabPane.getTabs().add(tab);
            }
        }


        List<Order> orders = orderRepository.getAllOrders();
        List<Product> products = productRepository.getAllProducts();
        for (CrmPage page : activePages) {
            page.refreshData(orders, products);
        }


        HBox headerPanel = new HBox();
        headerPanel.setPadding(new Insets(10, 26, 10, 26));
        headerPanel.setAlignment(Pos.CENTER_RIGHT);
        headerPanel.setStyle("-fx-border-color: -fx-border-color-custom; -fx-border-width: 0 0 1px 0;");

        ToggleButton btnToggleTheme = new ToggleButton("🌙 Темна тема");
        btnToggleTheme.getStyleClass().add("button-secondary");
        btnToggleTheme.setSelected(ThemeManager.isDarkMode());

        if (ThemeManager.isDarkMode()) {
            btnToggleTheme.setText("☀️ Світла тема");
        }

        btnToggleTheme.setOnAction(e -> {

            ThemeManager.toggleTheme();


            if (ThemeManager.isDarkMode()) {
                btnToggleTheme.setText("☀️ Світла тема");
            } else {
                btnToggleTheme.setText("🌙 Темна тема");
            }
        });

        headerPanel.getChildren().add(btnToggleTheme);


        VBox globalLayout = new VBox(0);
        VBox.setVgrow(mainTabPane, Priority.ALWAYS);
        globalLayout.getChildren().addAll(headerPanel, mainTabPane);


        Scene scene = new Scene(globalLayout, 1280, 750);


        try {
            scene.getStylesheets().add(getClass().getResource("/corporate-theme.css").toExternalForm());
            scene.getStylesheets().add(getClass().getResource("/sales-theme.css").toExternalForm());
        } catch (Exception e) {
            System.out.println("⚠️ Помилка завантаження файлів стилів у Main: " + e.getMessage());
        }


        ThemeManager.registerScene(scene);


        String windowTitle = String.format(
                "CEA SYSTEM (Користувач: %s | Доступ: %s)",
                username,
                userRole.name()
        );

        mainStage.setTitle(windowTitle);
        mainStage.setScene(scene);
        mainStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}