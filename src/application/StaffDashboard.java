package application;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.sql.*;

public class StaffDashboard extends Application {

    private TableView<Order> liveOrderTable = new TableView<>();
    private ListView<String> adminMessages = new ListView<>();
    private ListView<String> feedbackList = new ListView<>(); // New Feedback List
    private String currentStaffUser = "Sita"; 

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #fdfefe;");

        
        HBox topBar = new HBox(20);
        topBar.setPadding(new Insets(15, 30, 15, 30));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: #e67e22; -fx-border-color: #d35400; -fx-border-width: 0 0 3 0;");

        Label title = new Label("🍊 HAMRO CAFE - STAFF CONSOLE");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");
        
        Region spacerHeader = new Region();
        HBox.setHgrow(spacerHeader, Priority.ALWAYS);

        Button btnManualRefresh = new Button("🔄 Sync All Data");
        btnManualRefresh.setStyle("-fx-background-color: #d35400; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand; -fx-background-radius: 20;");
        btnManualRefresh.setOnAction(e -> loadStaffData());

        topBar.getChildren().addAll(title, spacerHeader, btnManualRefresh);
        root.setTop(topBar);

       
        VBox sidebar = new VBox(20);
        sidebar.setPadding(new Insets(25));
        sidebar.setPrefWidth(260);
        sidebar.setStyle("-fx-background-color: #fdf2e9; -fx-border-color: #fad7a0; -fx-border-width: 0 1 0 0;");
        sidebar.setAlignment(Pos.TOP_CENTER);

        Circle avatar = new Circle(40, Color.web("#e67e22"));
        Label nameLbl = new Label("Staff: " + currentStaffUser);
        nameLbl.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #a04000;");
        
        VBox shiftInfo = new VBox(5);
        shiftInfo.setAlignment(Pos.CENTER);
        Label statusLabel = new Label("● System Online");
        statusLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
        shiftInfo.getChildren().addAll(new Label("Role: Service Staff"), statusLabel);

        Label msgTitle = new Label("MESSAGES FROM ADMIN:");
        msgTitle.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #7d6608;");
        adminMessages.setPrefHeight(200);
        adminMessages.setStyle("-fx-background-radius: 5; -fx-border-color: #fad7a0;");

        Button logout = new Button("🚪 Logout");
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setStyle("-fx-background-color: white; -fx-border-color: #e67e22; -fx-text-fill: #e67e22; -fx-cursor: hand;");
        logout.setOnAction(e -> { 
            new LoginApp().start(new Stage()); 
            primaryStage.close(); 
        });

        sidebar.getChildren().addAll(avatar, nameLbl, shiftInfo, new Separator(), msgTitle, adminMessages, logout);
        root.setLeft(sidebar);

        
        TabPane tabPane = new TabPane();
        tabPane.setStyle("-fx-tab-min-width: 150;");

        Tab ordersTab = new Tab("📦 Kitchen Queue", createOrderPanel());
        Tab feedbackTab = new Tab("💬 Customer Feedback", createFeedbackPanel());
        
        ordersTab.setClosable(false);
        feedbackTab.setClosable(false);
        
        tabPane.getTabs().addAll(ordersTab, feedbackTab);
        root.setCenter(tabPane);

       
        loadStaffData();
        Timeline autoRefresh = new Timeline(new KeyFrame(Duration.seconds(10), e -> loadStaffData()));
        autoRefresh.setCycleCount(Timeline.INDEFINITE);
        autoRefresh.play();

        primaryStage.setScene(new Scene(root, 1150, 750));
        primaryStage.setTitle("Hamro Cafe | Staff Terminal");
        primaryStage.show();
    }

    private VBox createOrderPanel() {
        VBox container = new VBox(15);
        container.setPadding(new Insets(20));

        Label tableTitle = new Label("Active Orders");
        tableTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        setupOrderTable();
        
        HBox actionButtons = new HBox(15);
        Button btnPreparing = new Button("👨‍🍳 Start Cooking");
        Button btnReady = new Button("✅ Ready to Serve");
        Button btnServed = new Button("🍽️ Order Served");

        String btnStyle = "-fx-background-color: #e67e22; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 12 25; -fx-cursor: hand; -fx-background-radius: 5;";
        btnPreparing.setStyle(btnStyle);
        btnReady.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 12 25; -fx-cursor: hand; -fx-background-radius: 5;");
        btnServed.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 12 25; -fx-cursor: hand; -fx-background-radius: 5;");

        btnPreparing.setOnAction(e -> updateStatus("Preparing"));
        btnReady.setOnAction(e -> updateStatus("Ready"));
        btnServed.setOnAction(e -> updateStatus("Served"));

        actionButtons.getChildren().addAll(btnPreparing, btnReady, btnServed);
        container.getChildren().addAll(tableTitle, liveOrderTable, actionButtons);
        return container;
    }

    private VBox createFeedbackPanel() {
        VBox container = new VBox(15);
        container.setPadding(new Insets(20));

        Label title = new Label("What Customers Are Saying");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        feedbackList.setPrefHeight(550);
        feedbackList.setPlaceholder(new Label("No feedback to display."));
        feedbackList.setStyle("-fx-border-color: #fad7a0; -fx-background-radius: 5;");

        container.getChildren().addAll(title, feedbackList);
        return container;
    }

    private void setupOrderTable() {
        TableColumn<Order, Integer> colId = new TableColumn<>("Order ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<Order, String> colUser = new TableColumn<>("Customer");
        colUser.setCellValueFactory(new PropertyValueFactory<>("customer"));
        TableColumn<Order, String> colItems = new TableColumn<>("Items");
        colItems.setCellValueFactory(new PropertyValueFactory<>("items"));
        TableColumn<Order, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        liveOrderTable.getColumns().setAll(colId, colUser, colItems, colStatus);
        liveOrderTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void loadStaffData() {
        ObservableList<Order> orderList = FXCollections.observableArrayList();
        try (Connection c = DatabaseHandler.getConnection()) {
            
            ResultSet rs = c.createStatement().executeQuery("SELECT * FROM orders WHERE status != 'Served' ORDER BY order_id DESC");
            while (rs.next()) {
                orderList.add(new Order(rs.getInt("order_id"), rs.getString("customer_username"), rs.getString("items_summary"), rs.getString("status")));
            }
            liveOrderTable.setItems(orderList);

            
            adminMessages.getItems().clear();
            PreparedStatement ps = c.prepareStatement("SELECT message FROM notifications WHERE username = ? OR username = 'All Staff' ORDER BY id DESC");
            ps.setString(1, currentStaffUser);
            ResultSet rsN = ps.executeQuery();
            while (rsN.next()) adminMessages.getItems().add("Admin: " + rsN.getString("message"));

            
            feedbackList.getItems().clear();
            ResultSet rsF = c.createStatement().executeQuery("SELECT username, comments FROM feedback ORDER BY id DESC");
            while (rsF.next()) {
                feedbackList.getItems().add("👤 " + rsF.getString("username") + ": " + rsF.getString("comments"));
            }

        } catch (Exception e) { e.printStackTrace(); }
    }

    private void updateStatus(String newStatus) {
        Order selected = liveOrderTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try (Connection c = DatabaseHandler.getConnection();
                 PreparedStatement ps = c.prepareStatement("UPDATE orders SET status = ? WHERE order_id = ?")) {
                ps.setString(1, newStatus);
                ps.setInt(2, selected.getId());
                ps.executeUpdate();
                loadStaffData(); 
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    public static class Order {
        private int id; private String customer, items, status;
        public Order(int i, String c, String it, String s) { id = i; customer = c; items = it; status = s; }
        public int getId() { return id; } public String getCustomer() { return customer; }
        public String getItems() { return items; } public String getStatus() { return status; }
    }

    public static void main(String[] args) { launch(args); }
}