package application;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.sql.*;

public class LoginApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        VBox root = new VBox();
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: #f0f2f5;");

        VBox loginCard = new VBox(20);
        loginCard.setMaxWidth(350);
        loginCard.setPadding(new Insets(30));
        loginCard.setAlignment(Pos.CENTER);
        loginCard.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 5);");

        Label title = new Label("HAMRO CAFE");
        title.setFont(Font.font("System", FontWeight.BOLD, 24));
        
        TextField userField = new TextField();
        userField.setPromptText("Username");
        userField.setPrefHeight(40);

        PasswordField passField = new PasswordField();
        passField.setPromptText("Password");
        passField.setPrefHeight(40);

        Button loginBtn = new Button("Sign In");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setPrefHeight(40);
        loginBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");

       
        HBox regBox = new HBox(5);
        regBox.setAlignment(Pos.CENTER);
        Label regLabel = new Label("New here?");
        Hyperlink registerLink = new Hyperlink("Register as New Customer");
        registerLink.setOnAction(e -> {
            new RegisterApp().start(new Stage());
            primaryStage.close();
        });
        regBox.getChildren().addAll(regLabel, registerLink);

        
        loginBtn.setOnAction(e -> {
            String username = userField.getText();
            String password = passField.getText();

            try (Connection c = DatabaseHandler.getConnection();
                 PreparedStatement ps = c.prepareStatement("SELECT role FROM users WHERE username = ? AND password = ?")) {
                
                ps.setString(1, username);
                ps.setString(2, password);
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    String role = rs.getString("role");
                    
                    if (role.equalsIgnoreCase("Admin")) {
                        new AdminDashboard().start(new Stage());
                    } else if (role.equalsIgnoreCase("Staff")) {
                        new StaffDashboard().start(new Stage());
                    } else {
                        
                        new FoodMenu(username).start(new Stage()); 
                    }
                    primaryStage.close();
                } else {
                    new Alert(Alert.AlertType.ERROR, "Invalid Credentials").show();
                }
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        loginCard.getChildren().addAll(title, new Label("Sign in to your account"), userField, passField, loginBtn, regBox);
        root.getChildren().add(loginCard);

        primaryStage.setScene(new Scene(root, 500, 600));
        primaryStage.setTitle("Hamro Cafe | Login");
        primaryStage.show();
    }

    public static void main(String[] args) { launch(args); }
}

