package crm.ui.login;

import crm.core.model.Role;
import crm.database.api.DatabaseConfig; // або твій менеджер підключення
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.function.BiConsumer;

public class LoginView {


    private final BiConsumer<String, Role> loginSuccessHandler;
    private final TextField txtUsername = new TextField();
    private final PasswordField txtPassword = new PasswordField();
    private final Label lblError = new Label("");
    private Stage loginStage;

    public LoginView(BiConsumer<String, Role> loginSuccessHandler) {
        this.loginSuccessHandler = loginSuccessHandler;
    }

    public void show(Stage primaryStage) {
        this.loginStage = primaryStage;
        primaryStage.setTitle("Авторизація в системі");

        VBox layout = new VBox(12);
        layout.setPadding(new Insets(30));
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-background-color: #f4f6f9;");

        Label lblTitle = new Label("Вхід до CRM");
        lblTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        txtUsername.setPromptText("Логін користувача");
        txtUsername.setPrefWidth(220);

        txtPassword.setPromptText("Пароль");
        txtPassword.setPrefWidth(220);

        Button btnLogin = new Button("Увійти");
        btnLogin.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 25; -fx-background-radius: 4;");
        btnLogin.setDefaultButton(true);

        lblError.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");

        btnLogin.setOnAction(e -> handleLogin());

        layout.getChildren().addAll(lblTitle, new Label("Логін:"), txtUsername, new Label("Пароль:"), txtPassword, btnLogin, lblError);

        Scene scene = new Scene(layout, 350, 320);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            lblError.setText("Заповніть усі поля!");
            return;
        }


        String sql = "SELECT role FROM users WHERE username = ? AND password = ?";


        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String roleStr = rs.getString("role");
                    Role userRole = Role.valueOf(roleStr.toUpperCase());


                    loginStage.close();


                    loginSuccessHandler.accept(username, userRole);
                } else {
                    lblError.setText("Невірний логін або пароль!");
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            lblError.setText("Помилка підключення до БД!");
        }
    }
}