package com.cafe.scenes;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import com.cafe.db.DBConnection;
import com.cafe.model.OrderDetail;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDetailsScene {

    private Scene scene;
    private Stage stage;
    private TableView<OrderDetail> detailsTableView;
    private Label orderInfoLabel;

    public OrderDetailsScene(Stage stage) {
        this.stage = stage;
        createScene();
    }

    private void createScene() {
        BorderPane mainLayout = new BorderPane();
        mainLayout.setPadding(new Insets(20));

       
        VBox topBox = new VBox(10);
        topBox.setAlignment(Pos.CENTER);

        Label titleLabel = new Label("ORDER DETAILS");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        Button backButton = new Button("Back to Main Menu");
        backButton.setStyle("-fx-background-color: #607D8B; -fx-text-fill: white;");
        backButton.setOnAction(e -> {
            MainMenuScene mainMenuScene = new MainMenuScene(stage);
            stage.setScene(mainMenuScene.getScene());
        });

        orderInfoLabel = new Label("All Orders with Items");
        orderInfoLabel.setStyle("-fx-font-size: 14px;");

        topBox.getChildren().addAll(titleLabel, orderInfoLabel, backButton);
        mainLayout.setTop(topBox);

        
        detailsTableView = new TableView<>();
        detailsTableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<OrderDetail, Integer> orderIdCol = new TableColumn<>("Order ID");
        orderIdCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleIntegerProperty(
                        data.getValue().getOrderId()).asObject());

        TableColumn<OrderDetail, Integer> productIdCol = new TableColumn<>("Product ID");
        productIdCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleIntegerProperty(
                        data.getValue().getProductId()).asObject());

        TableColumn<OrderDetail, Integer> qtyCol = new TableColumn<>("Quantity");
        qtyCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleIntegerProperty(
                        data.getValue().getQuantity()).asObject());

        TableColumn<OrderDetail, Double> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleDoubleProperty(
                        data.getValue().getPrice()).asObject());

        detailsTableView.getColumns().addAll(
                orderIdCol, productIdCol, qtyCol, priceCol
        );

        List<OrderDetail> orderDetails = getOrderDetails();
        detailsTableView.getItems().addAll(orderDetails);

        mainLayout.setCenter(detailsTableView);

        scene = new Scene(mainLayout, 800, 600);
    }

  
    private List<OrderDetail> getOrderDetails() {
        List<OrderDetail> detailsList = new ArrayList<>();
        Connection conn = DBConnection.getConnection();

        try {
            String sql = "SELECT * FROM Order_Details";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                OrderDetail detail = new OrderDetail();
                detail.setOrderDetailId(rs.getInt("order_detail_id"));
                detail.setOrderId(rs.getInt("order_id"));
                detail.setProductId(rs.getInt("product_id"));
                detail.setQuantity(rs.getInt("quantity"));
                detail.setPrice(rs.getDouble("price"));
                detailsList.add(detail);
            }

            rs.close();
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load order details!");
        } finally {
            DBConnection.closeConnection(conn);
        }

        return detailsList;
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
