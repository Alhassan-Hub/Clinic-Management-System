package com.cms;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage primaryStage) throws Exception {
        MainApp.primaryStage = primaryStage;
        showSignup(); // ✅ START WITH SIGNUP FORM (as you want)
    }

    // ✅ PUBLIC so LoginController can call it
    public static void showSignup() throws Exception {
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/fxml/Signup.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root, 800, 600);

        primaryStage.setTitle("Clinic Management System - Sign Up");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // ✅ PUBLIC so SignupController can call it  
    public static void showLogin() throws Exception {
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/fxml/Login.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root, 800, 600);

        primaryStage.setTitle("Clinic Management System - Login");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void showDashboard() throws Exception {
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/fxml/PatientDashboard.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root, 1200, 800);

        primaryStage.setTitle("Clinic Management System - Dashboard");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}