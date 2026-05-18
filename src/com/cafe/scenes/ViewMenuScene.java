package com.cafe.scenes;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import com.cafe.db.DBConnection;
import com.cafe.model.Product;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ViewMenuScene {
    private Scene scene;
    private Stage stage;
    
    public ViewMenuScene(Stage stage) {
        this.stage = stage;
        createScene();
    }
    
    private void createScene() {
        BorderPane mainLayout = new BorderPane();
        mainLayout.setPadding(new Insets(20));
        
        VBox topBox = new VBox(10);
        topBox.setAlignment(Pos.CENTER);
        
        Label titleLabel = new Label("MENU ITEMS");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        
        Button backButton = new Button("Back to Main Menu");
        backButton.setStyle("-fx-background-color: #607D8B; -fx-text-fill: white;");
        backButton.setOnAction(e -> {
            MainMenuScene mainMenuScene = new MainMenuScene(stage);
            stage.setScene(mainMenuScene.getScene());
        });
        
        topBox.getChildren().addAll(titleLabel, backButton);
        mainLayout.setTop(topBox);
        
        TableView<Product> tableView = new TableView<>();
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        TableColumn<Product, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleIntegerProperty(data.getValue().getProductId()).asObject());
        
        TableColumn<Product, String> nameCol = new TableColumn<>("Product Name");
        nameCol.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(data.getValue().getProductName()));
        
        TableColumn<Product, Double> priceCol = new TableColumn<>("Price ($)");
        priceCol.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleDoubleProperty(data.getValue().getPrice()).asObject());
        
        TableColumn<Product, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(data.getValue().getCategory()));
        
        TableColumn<Product, String> availabilityCol = new TableColumn<>("Availability");
        availabilityCol.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(
                data.getValue().getAvailability() == 1 ? "Available" : "Not Available"));
        
        tableView.getColumns().addAll(idCol, nameCol, priceCol, categoryCol, availabilityCol);
        
        List<Product> products = getAllProducts();
        tableView.getItems().addAll(products);
        
        mainLayout.setCenter(tableView);
        
        scene = new Scene(mainLayout, 800, 600);
    }
    
    private List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        
        try {
            String sql = "SELECT * FROM Products";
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
            showAlert("Error", "Failed to load products from database!");
        } finally {
            DBConnection.closeConnection(conn);
        }
        
        return products;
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
