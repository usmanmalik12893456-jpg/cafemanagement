package com.cafee;

import javafx.application.Application;
import javafx.stage.Stage;
import com.cafe.scenes.LoginScene;

public class CafeManagementApp extends Application {
    
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Cafe Management System");
        
        LoginScene loginScene = new LoginScene(primaryStage);
        primaryStage.setScene(loginScene.getScene());
        primaryStage.show();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}