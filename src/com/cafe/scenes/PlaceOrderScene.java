package com.cafe.scenes;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import com.cafe.db.DBConnection;
import com.cafe.model.Product;
import com.cafe.model.CartItem;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PlaceOrderScene {
    private Scene scene;
    private Stage stage;
    private List<CartItem> cart = new ArrayList<>();
    private ListView<CartItem> cartListView = new ListView<>();
    private Label totalLabel = new Label("Total: $0.00");
    
    public PlaceOrderScene(Stage stage) {
        this.stage = stage;
        createScene();
    }
    
    private void createScene() {
        BorderPane mainLayout = new BorderPane();
        mainLayout.setPadding(new Insets(20));
        
        VBox topBox = new VBox(10);
        topBox.setAlignment(Pos.CENTER);
        
        Label titleLabel = new Label("PLACE ORDER");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        
        Button backButton = new Button("Back to Main Menu");
        backButton.setStyle("-fx-background-color: #607D8B; -fx-text-fill: white;");
        backButton.setOnAction(e -> {
            MainMenuScene mainMenuScene = new MainMenuScene(stage);
            stage.setScene(mainMenuScene.getScene());
        });
        
        topBox.getChildren().addAll(titleLabel, backButton);
        mainLayout.setTop(topBox);
        
        HBox contentBox = new HBox(20);
        contentBox.setPadding(new Insets(20));
        
        VBox leftBox = createProductSection();
        VBox rightBox = createCartSection();
        
        contentBox.getChildren().addAll(leftBox, rightBox);
        mainLayout.setCenter(contentBox);
        
        scene = new Scene(mainLayout, 900, 600);
    }
    
    private VBox createProductSection() {
        VBox productBox = new VBox(10);
        productBox.setPrefWidth(400);
        
        Label menuLabel = new Label("Menu Items");
        menuLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        ListView<Product> productListView = new ListView<>();
        List<Product> products = getAvailableProducts();
        productListView.getItems().addAll(products);
        productListView.setPrefHeight(350);
        
        HBox quantityBox = new HBox(10);
        quantityBox.setAlignment(Pos.CENTER_LEFT);
        Label qtyLabel = new Label("Quantity:");
        TextField qtyField = new TextField("1");
        qtyField.setPrefWidth(80);
        quantityBox.getChildren().addAll(qtyLabel, qtyField);
        
        Button addToCartBtn = new Button("Add to Cart");
        addToCartBtn.setPrefWidth(150);
        addToCartBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        
        addToCartBtn.setOnAction(e -> {
            Product selectedProduct = productListView.getSelectionModel().getSelectedItem();
            if (selectedProduct != null) {
                try {
                    int quantity = Integer.parseInt(qtyField.getText());
                    if (quantity > 0) {
                        addToCart(selectedProduct, quantity);
                        qtyField.setText("1");
                    } else {
                        showAlert("Error", "Quantity must be positive!");
                    }
                } catch (NumberFormatException ex) {
                    showAlert("Error", "Invalid quantity!");
                }
            } else {
                showAlert("Error", "Please select a product!");
            }
        });
        
        productBox.getChildren().addAll(menuLabel, productListView, quantityBox, addToCartBtn);
        return productBox;
    }
    
    private VBox createCartSection() {
        VBox cartBox = new VBox(10);
        cartBox.setPrefWidth(400);
        
        Label cartLabel = new Label("Shopping Cart");
        cartLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        cartListView.setPrefHeight(300);
        
        totalLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        HBox paymentBox = new HBox(10);
        paymentBox.setAlignment(Pos.CENTER_LEFT);
        Label paymentLabel = new Label("Payment:");
        ComboBox<String> paymentCombo = new ComboBox<>();
        paymentCombo.getItems().addAll("Cash", "Card", "Mobile Payment");
        paymentCombo.setValue("Cash");
        paymentBox.getChildren().addAll(paymentLabel, paymentCombo);
        
        Button placeOrderBtn = new Button("Place Order");
        placeOrderBtn.setPrefWidth(150);
        placeOrderBtn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
        
        Button clearCartBtn = new Button("Clear Cart");
        clearCartBtn.setPrefWidth(150);
        
        placeOrderBtn.setOnAction(e -> {
            if (!cart.isEmpty()) {
                placeOrder(paymentCombo.getValue());
            } else {
                showAlert("Error", "Cart is empty!");
            }
        });
        
        clearCartBtn.setOnAction(e -> {
            cart.clear();
            updateCart();
        });
        
        HBox buttonBox = new HBox(10, placeOrderBtn, clearCartBtn);
        
        cartBox.getChildren().addAll(cartLabel, cartListView, totalLabel, paymentBox, buttonBox);
        return cartBox;
    }
    
    private List<Product> getAvailableProducts() {
        List<Product> products = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        
        try {
            String sql = "SELECT * FROM Products WHERE availability = 1";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                Product product = new Product();
                product.setProductId(rs.getInt("product_id"));
                product.setProductName(rs.getString("product_name"));
                product.setPrice(rs.getDouble("price"));
                product.setCategory(rs.getString("category"));
                product.setAvailability(rs.getInt("availability"));
                products.add(product);
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection(conn);
        }
        
        return products;
    }
    
    private void addToCart(Product product, int quantity) {
        boolean found = false;
        for (CartItem item : cart) {
            if (item.getProduct().getProductId() == product.getProductId()) {
                item.setQuantity(item.getQuantity() + quantity);
                found = true;
                break;
            }
        }
        
        if (!found) {
            cart.add(new CartItem(product, quantity));
        }
        
        updateCart();
    }
    
    private void updateCart() {
        cartListView.getItems().clear();
        cartListView.getItems().addAll(cart);
        
        double total = 0;
        for (CartItem item : cart) {
            total += item.getSubtotal();
        }
        totalLabel.setText("Total: $" + String.format("%.2f", total));
    }
    
    private void placeOrder(String paymentMethod) {
        double total = 0;
        for (CartItem item : cart) {
            total += item.getSubtotal();
        }
        
        Connection conn = DBConnection.getConnection();
        int orderId = -1;
        
        try {
            conn.setAutoCommit(false);
            
            String orderSql = "INSERT INTO Orders (order_date, total_amount, payment_method, order_status) VALUES (?, ?, ?, ?)";
            PreparedStatement orderStmt = conn.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS);
            orderStmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            orderStmt.setDouble(2, total);
            orderStmt.setString(3, paymentMethod);
            orderStmt.setString(4, "completed");
            
            orderStmt.executeUpdate();
            ResultSet rs = orderStmt.getGeneratedKeys();
            if (rs.next()) {
                orderId = rs.getInt(1);
            }
            rs.close();
            orderStmt.close();
            
            String detailSql = "INSERT INTO Order_Details (order_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";
            PreparedStatement detailStmt = conn.prepareStatement(detailSql);
            
            for (CartItem item : cart) {
                detailStmt.setInt(1, orderId);
                detailStmt.setInt(2, item.getProduct().getProductId());
                detailStmt.setInt(3, item.getQuantity());
                detailStmt.setDouble(4, item.getProduct().getPrice());
                detailStmt.executeUpdate();
            }
            
            detailStmt.close();
            conn.commit();
            
            showAlert("Success", "Order placed successfully!\nOrder ID: " + orderId + "\nTotal: $" + String.format("%.2f", total));
            cart.clear();
            updateCart();
            
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            showAlert("Error", "Failed to place order!");
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
            DBConnection.closeConnection(conn);
        }
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    public Scene getScene() {
        return scene;
    }
}