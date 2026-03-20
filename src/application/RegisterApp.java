package application;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.sql.*;

public class RegisterApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        VBox root = new VBox(10);
        root.setPadding(new Insets(25));
        root.setAlignment(Pos.CENTER);

        Label head = new Label("Customer Registration");
        head.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TextField uName = new TextField(); uName.setPromptText("Username");
        PasswordField pass = new PasswordField(); pass.setPromptText("Password");
        TextField phone = new TextField(); phone.setPromptText("Phone Number");
        TextField loc = new TextField(); loc.setPromptText("Location (e.g. Kathmandu)");

        Button regBtn = new Button("Register & Order Food");
        regBtn.setPrefWidth(Double.MAX_VALUE);
        regBtn.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white;");

        Hyperlink backToLogin = new Hyperlink("Already have an account? Login");
        backToLogin.setOnAction(e -> {
            new LoginApp().start(new Stage());
            primaryStage.close();
        });

        regBtn.setOnAction(e -> {
            
            String sql = "INSERT INTO users (username, password, role, phone_number, location) VALUES (?, ?, 'customer', ?, ?)";
            
            try (Connection conn = DatabaseHandler.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                
                ps.setString(1, uName.getText());
                ps.setString(2, pass.getText());
                ps.setString(3, phone.getText());
                ps.setString(4, loc.getText());
                
                ps.executeUpdate();
                new Alert(Alert.AlertType.INFORMATION, "Registration Successful! Please Login.").show();
                new LoginApp().start(new Stage());
                primaryStage.close();
                
            } catch (SQLException ex) {
                new Alert(Alert.AlertType.ERROR, "Error: " + ex.getMessage()).show();
            }
        });

        root.getChildren().addAll(head, uName, pass, phone, loc, regBtn, backToLogin);
        primaryStage.setScene(new Scene(root, 400, 450));
        primaryStage.show();
    }
}