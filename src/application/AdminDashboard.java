package application;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Callback;
import javafx.util.Duration;
import java.sql.*;
import java.time.LocalDate;

public class AdminDashboard extends Application {

    private TableView<Order> orderTable = new TableView<>();
    private ListView<String> feedbackList = new ListView<>();
    private TableView<User> userTable = new TableView<>();
    
    private Label todayRev = new Label("Rs. 0.00");
    private Label monthRev = new Label("Rs. 0.00");
    private Label salLabel = new Label("Rs. 0.00");
    private Label netProfit = new Label("Rs. 0.00");

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f4f7f6;");

        
        HBox topBar = new HBox(60);
        topBar.setPadding(new Insets(20, 40, 20, 40));
        topBar.setAlignment(Pos.CENTER);
        topBar.setStyle("-fx-background-color: #2c3e50; -fx-border-color: #1a252f; -fx-border-width: 0 0 2 0;");

        todayRev.setStyle("-fx-text-fill: #2ecc71; -fx-font-weight: bold; -fx-font-size: 22px;");
        monthRev.setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold; -fx-font-size: 22px;");
        salLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold; -fx-font-size: 22px;");
        netProfit.setStyle("-fx-font-weight: bold; -fx-font-size: 22px;"); 

        topBar.getChildren().addAll(
            createStatBlock("TODAY'S SALES", todayRev, true),
            createStatBlock("MONTHLY SALES", monthRev, true),
            createStatBlock("TOTAL SALARIES", salLabel, true),
            createStatBlock("EST. NET PROFIT", netProfit, true)
        );
        root.setTop(topBar);

       
        VBox sidebar = new VBox(15);
        sidebar.setPadding(new Insets(30, 15, 20, 15));
        sidebar.setPrefWidth(280);
        sidebar.setStyle("-fx-background-color: #ebf5fb; -fx-border-color: #d6eaf8; -fx-border-width: 0 1 0 0;");
        sidebar.setAlignment(Pos.TOP_CENTER);

        Circle avatar = new Circle(45, Color.web("#3498db"));
        Label nameLbl = new Label("Surya Sah");
        nameLbl.setStyle("-fx-font-weight: bold; -fx-font-size: 20px; -fx-text-fill: #2c3e50;");
        
        GridPane details = new GridPane();
        details.setVgap(12); details.setHgap(10);
        details.setAlignment(Pos.CENTER_LEFT);
        details.setPadding(new Insets(20, 0, 20, 10));

        addDetailRow(details, "ID:", "ADM-2026-001", 0);
        addDetailRow(details, "Phone:", "+977-98XXXXXXXX", 1);
        addDetailRow(details, "Gmail:", "surya@hamro.cafe", 2);
        addDetailRow(details, "Location:", "Kathmandu, Nepal", 3);
        
        Label statusLbl = new Label("Status:");
        statusLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #5dade2;");
        Label statusVal = new Label("● Active Now"); 
        statusVal.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
        details.add(statusLbl, 0, 4);
        details.add(statusVal, 1, 4);

        Button btnRefresh = new Button("🔄 Sync Database");
        btnRefresh.setMaxWidth(Double.MAX_VALUE);
        btnRefresh.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-padding: 10; -fx-cursor: hand; -fx-background-radius: 5;");
        btnRefresh.setOnAction(e -> loadData());

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logout = new Button("🚪 Logout Account"); 
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setStyle("-fx-background-color: white; -fx-border-color: #3498db; -fx-text-fill: #2980b9; -fx-cursor: hand;");
        logout.setOnAction(e -> { 
            new LoginApp().start(new Stage()); 
            primaryStage.close(); 
        });

        sidebar.getChildren().addAll(avatar, nameLbl, new Separator(), details, new Separator(), btnRefresh, spacer, logout);
        root.setLeft(sidebar);

      
        TabPane tabs = new TabPane();
        tabs.getTabs().addAll(
            new Tab("📦 Orders", createOrderPanel()), 
            new Tab("💬 Feedback", createFeedbackPanel()),
            new Tab("👥 Manage Profiles", createProfilePanel())
        );
        tabs.getTabs().forEach(t -> t.setClosable(false));
        root.setCenter(tabs);

        loadData();
        Timeline t = new Timeline(new KeyFrame(Duration.seconds(30), e -> loadData()));
        t.setCycleCount(Timeline.INDEFINITE); t.play();

        primaryStage.setScene(new Scene(root, 1300, 850));
        primaryStage.setTitle("Hamro Cafe - Master Admin Dashboard");
        primaryStage.show();
    }

    private void addDetailRow(GridPane grid, String label, String value, int row) {
        Label l = new Label(label);
        l.setStyle("-fx-font-weight: bold; -fx-text-fill: #2e86c1;");
        Label v = new Label(value);
        v.setStyle("-fx-text-fill: #2c3e50;");
        grid.add(l, 0, row);
        grid.add(v, 1, row);
    }

    private VBox createStatBlock(String title, Label val, boolean darkBg) {
        VBox block = new VBox(5);
        block.setAlignment(Pos.CENTER);
        Label t = new Label(title);
        t.setStyle("-fx-font-size: 11px; -fx-text-fill: " + (darkBg ? "#bdc3c7" : "#95a5a6") + "; -fx-font-weight: bold;");
        block.getChildren().addAll(t, val);
        return block;
    }

    private void loadData() {
        double tR = 0, mR = 0, totalSal = 0;
        try (Connection c = DatabaseHandler.getConnection()) {
            orderTable.getItems().clear();
            ResultSet rs = c.createStatement().executeQuery("SELECT * FROM orders");
            while (rs.next()) {
                double amt = rs.getDouble("total_amount");
                Date sqlDate = rs.getDate("order_date");
                if (sqlDate != null) {
                    LocalDate ld = sqlDate.toLocalDate();
                    if (ld.equals(LocalDate.now())) tR += amt;
                    if (ld.getMonth() == LocalDate.now().getMonth()) mR += amt;
                }
                orderTable.getItems().add(new Order(
                    rs.getInt("order_id"), 
                    rs.getString("customer_username"), 
                    rs.getString("items_summary"), 
                    amt,
                    rs.getString("status") 
                ));
            }
            todayRev.setText("Rs. " + String.format("%.2f", tR));
            monthRev.setText("Rs. " + String.format("%.2f", mR));

            userTable.getItems().clear();
            ResultSet rsU = c.createStatement().executeQuery("SELECT username, role, salary FROM users");
            while (rsU.next()) {
                double s = rsU.getDouble("salary");
                totalSal += s;
                userTable.getItems().add(new User(rsU.getString("username"), rsU.getString("role"), s));
            }
            salLabel.setText("Rs. " + String.format("%.2f", totalSal));
            
            double profitValue = mR - totalSal;
            netProfit.setText("Rs. " + String.format("%.2f", profitValue));
            if (profitValue < 0) {
                netProfit.setStyle("-fx-text-fill: #ff7675; -fx-font-weight: bold; -fx-font-size: 22px;"); 
            } else {
                netProfit.setStyle("-fx-text-fill: #55efc4; -fx-font-weight: bold; -fx-font-size: 22px;");
            }

            feedbackList.getItems().clear();
            ResultSet rsF = c.createStatement().executeQuery("SELECT * FROM feedback ORDER BY id DESC");
            while (rsF.next()) feedbackList.getItems().add(rsF.getString("username") + ": " + rsF.getString("comments"));
        } catch (Exception e) { e.printStackTrace(); }
    }

    private VBox createOrderPanel() {
        TableColumn<Order, Integer> colId = new TableColumn<>("Order ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<Order, String> colUser = new TableColumn<>("Customer");
        colUser.setCellValueFactory(new PropertyValueFactory<>("customerUser"));
        TableColumn<Order, String> colSum = new TableColumn<>("Items");
        colSum.setCellValueFactory(new PropertyValueFactory<>("summary"));
        colSum.setPrefWidth(350); 
        
        TableColumn<Order, Double> colPrice = new TableColumn<>("Amount");
        colPrice.setCellValueFactory(new PropertyValueFactory<>("amount"));
        
        TableColumn<Order, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        
        
        colStatus.setCellFactory(new Callback<TableColumn<Order, String>, TableCell<Order, String>>() {
            @Override
            public TableCell<Order, String> call(TableColumn<Order, String> param) {
                return new TableCell<Order, String>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        
                        if (empty || item == null) {
                            setText(null);
                            setGraphic(null);
                            setStyle("");
                        } else {
                            
                            Label tag = new Label(item.toUpperCase());
                            tag.setPadding(new Insets(3, 8, 3, 8));
                            tag.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 10px; -fx-background-radius: 10;");
                            
                            
                            String bgColor;
                            String status = item.equalsIgnoreCase("READY TO SERVE") ? "READY" : item.toUpperCase();

                            switch (status) {
                                case "PENDING":
                                    bgColor = "#ff9f43"; 
                                    tag.setText("PENDING");
                                    break;
                                case "PREPARING":
                                    bgColor = "#48dbfb"; 
                                    break;
                                case "READY":
                                    bgColor = "#2ecc71"; 
                                    tag.setText("READY");
                                    break;
                                case "SERVED":
                                    bgColor = "#bdc3c7"; 
                                    tag.setText("SERVED");
                                    break;
                                default:
                                    bgColor = "#2c3e50"; 
                                    break;
                            }
                            
                            
                            tag.setStyle(tag.getStyle() + "-fx-background-color: " + bgColor + ";");
                            
                            
                            setGraphic(tag);
                            setAlignment(Pos.CENTER);
                            setText(null);
                        }
                    }
                };
            }
        });
        
        orderTable.getColumns().setAll(colId, colUser, colSum, colPrice, colStatus);
        orderTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        return new VBox(orderTable);
    }

    private VBox createFeedbackPanel() {
        VBox b = new VBox(10); b.setPadding(new Insets(15));
        Button reply = new Button("Reply to Feedback");
        reply.setStyle("-fx-background-color: #2c3e50; -fx-text-fill: white;");
        reply.setOnAction(e -> {
            String sel = feedbackList.getSelectionModel().getSelectedItem();
            if (sel != null) showReplyPopup(sel.split(":")[0]);
        });
        b.getChildren().addAll(feedbackList, reply);
        return b;
    }

    private VBox createProfilePanel() {
        VBox b = new VBox(10); b.setPadding(new Insets(15));
        TableColumn<User, String> uName = new TableColumn<>("Username");
        uName.setCellValueFactory(new PropertyValueFactory<>("username"));
        TableColumn<User, String> uRole = new TableColumn<>("Role");
        uRole.setCellValueFactory(new PropertyValueFactory<>("role"));
        TableColumn<User, Double> uSal = new TableColumn<>("Salary");
        uSal.setCellValueFactory(new PropertyValueFactory<>("salary"));
        userTable.getColumns().setAll(uName, uRole, uSal);
        userTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        HBox controls = new HBox(10);
        Button addStaff = new Button("➕ Add Staff");
        Button delUser = new Button("🗑️ Delete Account");
        addStaff.setOnAction(e -> showAddUserPopup());
        delUser.setOnAction(e -> {
            User selected = userTable.getSelectionModel().getSelectedItem();
            if(selected != null) deleteUser(selected.getUsername());
        });
        controls.getChildren().addAll(addStaff, delUser);
        b.getChildren().addAll(userTable, controls);
        return b;
    }

    private void showAddUserPopup() {
        Stage p = new Stage(); p.initModality(Modality.APPLICATION_MODAL);
        VBox b = new VBox(12); b.setPadding(new Insets(25));
        TextField user = new TextField(); user.setPromptText("Username");
        PasswordField pass = new PasswordField(); pass.setPromptText("Password");
        TextField sal = new TextField(); sal.setPromptText("Salary Amount");
        ComboBox<String> roles = new ComboBox<>(FXCollections.observableArrayList("Staff", "Manager", "Admin"));
        roles.setValue("Staff"); roles.setMaxWidth(Double.MAX_VALUE);
        Button save = new Button("Save Profile");
        save.setMaxWidth(Double.MAX_VALUE);
        save.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        save.setOnAction(e -> {
            try (Connection c = DatabaseHandler.getConnection();
                 PreparedStatement ps = c.prepareStatement("INSERT INTO users (username, password, role, salary) VALUES (?,?,?,?)")) {
                ps.setString(1, user.getText()); ps.setString(2, pass.getText());
                ps.setString(3, roles.getValue());
                ps.setDouble(4, Double.parseDouble(sal.getText().isEmpty() ? "0" : sal.getText()));
                ps.executeUpdate(); p.close(); loadData();
            } catch (Exception ex) { ex.printStackTrace(); }
        });
        b.getChildren().addAll(new Label("New Account"), user, pass, roles, sal, save);
        p.setScene(new Scene(b, 320, 400)); p.show();
    }

    private void deleteUser(String username) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Delete " + username + "?");
        if(confirm.showAndWait().get() == ButtonType.OK) {
            try (Connection c = DatabaseHandler.getConnection();
                 PreparedStatement ps = c.prepareStatement("DELETE FROM users WHERE username = ?")) {
                ps.setString(1, username); ps.executeUpdate(); loadData();
            } catch (Exception ex) { ex.printStackTrace(); }
        }
    }

    private void showReplyPopup(String user) {
        Stage p = new Stage(); p.initModality(Modality.APPLICATION_MODAL);
        VBox b = new VBox(10); b.setPadding(new Insets(20));
        TextArea t = new TextArea("Dear " + user + ", ");
        Button s = new Button("Send Reply");
        s.setOnAction(e -> {
            try (Connection c = DatabaseHandler.getConnection();
                 PreparedStatement ps = c.prepareStatement("INSERT INTO notifications (username, message) VALUES (?,?)")) {
                ps.setString(1, user); ps.setString(2, t.getText()); ps.executeUpdate(); p.close();
            } catch (Exception ex) { ex.printStackTrace(); }
        });
        b.getChildren().addAll(new Label("Reply to: " + user), t, s);
        p.setScene(new Scene(b, 350, 250)); p.show();
    }

    
    public static class Order {
        private int id; private String customerUser, summary, status; private double amount;
        public Order(int i, String cu, String s, double a, String st) { id = i; customerUser = cu; summary = s; amount = a; status = st; }
        public int getId() { return id; } public String getCustomerUser() { return customerUser; }
        public String getSummary() { return summary; } public double getAmount() { return amount; }
        public String getStatus() { return status; }
    }

    public static class User {
        private String username, role; private double salary;
        public User(String u, String r, double s) { username = u; role = r; salary = s; }
        public String getUsername() { return username; } public String getRole() { return role; }
        public double getSalary() { return salary; }
    }

    public static void main(String[] args) { launch(args); }
}