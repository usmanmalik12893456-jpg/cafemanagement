/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.cafe.scenes;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class LoginScene {
    private Scene scene;
    private Stage stage;
    
    public LoginScene(Stage stage) {
        this.stage = stage;
        createScene();
    }
    
    private void createScene() {
        VBox mainLayout = new VBox(20);
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.setPadding(new Insets(50));
        
        Label titleLabel = new Label("CAFE MANAGEMENT SYSTEM");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        
        Label subtitleLabel = new Label("Login to Continue");
        subtitleLabel.setStyle("-fx-font-size: 14px;");
        
        VBox formBox = new VBox(15);
        formBox.setAlignment(Pos.CENTER);
        formBox.setMaxWidth(350);
        
        Label usernameLabel = new Label("Username:");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter username");
        usernameField.setMaxWidth(250);
        
        Label passwordLabel = new Label("Password:");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter password");
        passwordField.setMaxWidth(250);
        
        Label errorLabel = new Label("");
        errorLabel.setStyle("-fx-text-fill: red;");
        
        Button loginButton = new Button("Login");
        loginButton.setPrefWidth(150);
        loginButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-size: 14px;");
        
        loginButton.setOnAction(e -> {
            String username = usernameField.getText();
            String password = passwordField.getText();
            
            if (username.isEmpty() || password.isEmpty()) {
                errorLabel.setText("Please enter username and password!");
                return;
            }
            
            if (validateLogin(username, password)) {
                MainMenuScene mainMenuScene = new MainMenuScene(stage);
                stage.setScene(mainMenuScene.getScene());
            } else {
                errorLabel.setText("Invalid username or password!");
                passwordField.clear();
            }
        });
        
        passwordField.setOnAction(e -> loginButton.fire());
        
        Label infoLabel = new Label("Default: admin / admin123");
        infoLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #888;");
        
        formBox.getChildren().addAll(
            usernameLabel, usernameField,
            passwordLabel, passwordField,
            errorLabel, loginButton, infoLabel
        );
        
        mainLayout.getChildren().addAll(titleLabel, subtitleLabel, formBox);
        
        scene = new Scene(mainLayout, 600, 500);
    }
    
    private boolean validateLogin(String username, String password) {
        return (username.equals("admin") && password.equals("admin123")) ||
               (username.equals("user") && password.equals("user123"));
    }
    
    public Scene getScene() {
        return scene;
    }
}