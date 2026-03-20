package application;

import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.sql.*;

public class FoodMenu extends Application {

    private String loggedInUser;
    private VBox cartItemsBox = new VBox(10);
    private Label totalLabel = new Label("Total Bill: Rs. 0.00");
    private double totalAmount = 0;

   
    public FoodMenu(String username) {
        this.loggedInUser = (username == null || username.isEmpty()) ? "Guest" : username;
    }

   
    public FoodMenu() {
        this.loggedInUser = "Guest";
    }

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));
        root.setStyle("-fx-background-color: #f1f2f6;");

       
        HBox topBar = new HBox(15);
        topBar.setAlignment(Pos.CENTER_LEFT);
        
        Label welcome = new Label("Welcome, " + loggedInUser + "!");
        welcome.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button btnFeedback = new Button("💬 Feedback");
        btnFeedback.setOnAction(e -> showFeedbackPopup());

        Button btnLogout = new Button("🚪 Logout");
        btnLogout.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        btnLogout.setOnAction(e -> {
            
            try {
                new LoginApp().start(new Stage());
                primaryStage.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        topBar.getChildren().addAll(welcome, spacer, btnFeedback, btnLogout);
        root.setTop(topBar);

        
        FlowPane menuGrid = new FlowPane(20, 20);
        menuGrid.setPadding(new Insets(15));
        
        String[][] menuItems = {
            {"Chicken MoMo", "150"}, {"Buff MoMo", "120"}, {"Veg MoMo", "100"},
            {"Chicken Choila", "200"}, {"Buff Sukuti", "180"}, {"Thakali Set", "450"},
            {"Chicken Curry", "250"}, {"Mutton Set", "550"}, {"Fried Rice", "150"},
            {"Chowmein", "130"}, {"Samosa Chat", "100"}, {"Aloo Dum", "80"},
            {"Cold Drink", "60"}, {"Lassi", "90"}, {"Milk Tea", "40"}
        };

        for (String[] item : menuItems) {
            menuGrid.getChildren().add(createFoodCard(item[0], Double.parseDouble(item[1])));
        }

        ScrollPane scroll = new ScrollPane(menuGrid);
        scroll.setFitToWidth(true);
        root.setCenter(scroll);

       
        VBox cartPanel = new VBox(10);
        cartPanel.setPadding(new Insets(10));
        cartPanel.setPrefWidth(300);
        cartPanel.setStyle("-fx-background-color: white; -fx-border-color: #ddd;");
        
        Button btnPay = new Button("Confirm & Pay");
        btnPay.setMaxWidth(Double.MAX_VALUE);
        btnPay.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        btnPay.setOnAction(e -> showQRPaymentPopup());

        cartPanel.getChildren().addAll(new Label("🛒 Your Order"), new Separator(), cartItemsBox, new Separator(), totalLabel, btnPay);
        root.setRight(cartPanel);

        primaryStage.setScene(new Scene(root, 1200, 750));
        primaryStage.setTitle("Food Menu - " + loggedInUser);
        primaryStage.show();
    }

    private VBox createFoodCard(String name, double price) {
        VBox card = new VBox(8);
        card.setAlignment(Pos.CENTER);
        card.setStyle("-fx-background-color: white; -fx-padding: 10; -fx-background-radius: 8; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5,0,0,0);");

        StackPane img = new StackPane();
        Rectangle rect = new Rectangle(100, 80, Color.web("#dfe6e9"));
        Text letter = new Text(name.substring(0, 1).toUpperCase());
        letter.setFont(Font.font("System", FontWeight.BOLD, 30));
        img.getChildren().addAll(rect, letter);

        Label nameLbl = new Label(name);
        nameLbl.setStyle("-fx-font-weight: bold;");
        Label priceLbl = new Label("Rs. " + price);

        Button add = new Button("Add to Cart");
        add.setOnAction(e -> showPlatePopup(name, price));

        card.getChildren().addAll(img, nameLbl, priceLbl, add);
        return card;
    }

    private void showPlatePopup(String name, double p) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        VBox b = new VBox(10); b.setPadding(new Insets(20)); b.setAlignment(Pos.CENTER);
        
        RadioButton full = new RadioButton("Full (Rs. "+p+")");
        RadioButton half = new RadioButton("Half (Rs. "+(p*0.6)+")");
        ToggleGroup tg = new ToggleGroup(); full.setToggleGroup(tg); half.setToggleGroup(tg); full.setSelected(true);
        
        Button confirm = new Button("Add");
        confirm.setOnAction(e -> {
            double finalP = full.isSelected() ? p : (p*0.6);
            String sz = full.isSelected() ? "Full" : "Half";
            addToCart(name, sz, finalP); popup.close();
        });
        b.getChildren().addAll(new Label("Portion for " + name), full, half, confirm);
        popup.setScene(new Scene(b)); popup.show();
    }

    private void addToCart(String name, String sz, double p) {
        HBox row = new HBox(10);
        Label l = new Label(sz + " " + name + " - " + p);
        Button del = new Button("❌");
        del.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Remove item?", ButtonType.YES, ButtonType.NO);
            if(alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
                cartItemsBox.getChildren().remove(row);
                totalAmount -= p; 
                totalLabel.setText("Total Bill: Rs. " + String.format("%.2f", totalAmount));
            }
        });
        row.getChildren().addAll(l, del);
        cartItemsBox.getChildren().add(row);
        totalAmount += p; 
        totalLabel.setText("Total Bill: Rs. " + String.format("%.2f", totalAmount));
    }

    private void showQRPaymentPopup() {
        if(totalAmount == 0) return;
        Stage popup = new Stage();
        VBox b = new VBox(15); b.setPadding(new Insets(20)); b.setAlignment(Pos.CENTER);
        
        Rectangle qr = new Rectangle(180, 180, Color.WHITE); qr.setStroke(Color.BLACK);
        Text t = new Text("Scan to Pay Rs. " + String.format("%.2f", totalAmount));
        
        Button done = new Button("I Have Paid Successfully");
        done.setOnAction(e -> { saveOrder(); popup.close(); });
        
        b.getChildren().addAll(t, qr, done);
        popup.setScene(new Scene(b, 300, 400)); popup.show();
    }


    private void showFeedbackPopup() {
        Stage p = new Stage(); 
        VBox b = new VBox(10); 
        b.setPadding(new Insets(20));
        
        Label l = new Label("Hello " + loggedInUser + ", tell us what you think:");
        TextArea t = new TextArea();
        t.setPromptText("Write your feedback here...");
        
        Button s = new Button("Submit Feedback");
        s.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        
        s.setOnAction(e -> {
            String feedbackText = t.getText().trim();
            if (feedbackText.isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Please enter some feedback!").show();
                return;
            }

           
            String sql = "INSERT INTO feedback (username, comments) VALUES (?,?)";

            try (Connection c = DatabaseHandler.getConnection();
                 PreparedStatement ps = c.prepareStatement(sql)) {
                
                ps.setString(1, loggedInUser); 
                ps.setString(2, feedbackText); 
                
                int result = ps.executeUpdate(); 
                if (result > 0) {
                    p.close();
                    new Alert(Alert.AlertType.INFORMATION, "Thank you for your feedback!").show();
                }
            } catch (SQLException ex) { 
                new Alert(Alert.AlertType.ERROR, "Database Error: " + ex.getMessage()).show();
                ex.printStackTrace(); 
            }
        });

        b.getChildren().addAll(l, t, s);
        p.setTitle("Feedback");
        p.setScene(new Scene(b, 400, 300)); 
        p.show();
    }

    private void saveOrder() {
        try (Connection c = DatabaseHandler.getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT INTO orders (customer_username, items_summary, total_amount, order_date) VALUES (?, 'Meal Order', ?, NOW())")) {
            ps.setString(1, loggedInUser); 
            ps.setDouble(2, totalAmount); 
            ps.executeUpdate();
            cartItemsBox.getChildren().clear(); 
            totalAmount = 0; 
            totalLabel.setText("Total Bill: Rs. 0.00");
            new Alert(Alert.AlertType.INFORMATION, "Order Placed!").show();
        } catch (Exception ex) { 
            new Alert(Alert.AlertType.ERROR, "Order Error: " + ex.getMessage()).show();
            ex.printStackTrace(); 
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}