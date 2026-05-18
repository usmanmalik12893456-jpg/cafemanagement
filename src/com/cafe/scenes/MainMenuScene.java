package com.cafe.scenes;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class MainMenuScene {
    private Scene scene;
    private Stage stage;
    
    public MainMenuScene(Stage stage) {
        this.stage = stage;
        createScene();
    }
    
    private void createScene() {
        VBox mainLayout = new VBox(20);
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.setPadding(new Insets(50));
        
        Label titleLabel = new Label("MAIN MENU");
        titleLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");
        
        Label welcomeLabel = new Label("Welcome to Cafe Management System");
        welcomeLabel.setStyle("-fx-font-size: 14px;");
        
        VBox buttonBox = new VBox(15);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setMaxWidth(300);
        
        Button viewMenuButton = createMenuButton("View Menu Items");
        Button placeOrderButton = createMenuButton("Place Order");
        Button viewOrdersButton = createMenuButton("View Order Details");
        Button logoutButton = createMenuButton("Logout");
        
        logoutButton.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-font-size: 14px;");
        
        viewMenuButton.setOnAction(e -> {
            ViewMenuScene viewMenuScene = new ViewMenuScene(stage);
            stage.setScene(viewMenuScene.getScene());
        });
        
        placeOrderButton.setOnAction(e -> {
            PlaceOrderScene placeOrderScene = new PlaceOrderScene(stage);
            stage.setScene(placeOrderScene.getScene());
        });
        
        viewOrdersButton.setOnAction(e -> {
            OrderDetailsScene orderDetailsScene = new OrderDetailsScene(stage);
            stage.setScene(orderDetailsScene.getScene());
        });
        
        logoutButton.setOnAction(e -> {
            LoginScene loginScene = new LoginScene(stage);
            stage.setScene(loginScene.getScene());
        });
        
        buttonBox.getChildren().addAll(
            viewMenuButton, placeOrderButton, viewOrdersButton, logoutButton
        );
        
        mainLayout.getChildren().addAll(titleLabel, welcomeLabel, buttonBox);
        
        scene = new Scene(mainLayout, 700, 600);
    }
    
    private Button createMenuButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(250);
        button.setPrefHeight(50);
        button.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-size: 14px;");
        return button;
    }
    
    public Scene getScene() {
        return scene;
    }
}

