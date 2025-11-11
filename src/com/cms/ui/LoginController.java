/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */

package com.cms.ui;

import com.cms.db.DatabaseConnection;
import com.cms.MainApp;
import com.cms.controllers.DoctorDashboardController;
import java.net.URL;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;

public class LoginController implements Initializable {

    @FXML
    private TextField txtUsername;
    @FXML
    private PasswordField txtPassword;
    @FXML
    private TextField txtPasswordVisible;
    @FXML
    private FontIcon iconTogglePassword;
    @FXML
    private Button btnLogin;
    @FXML
    private Button btnSignup;
    @FXML
    private Label lblStatus;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Initially hide visible TextField
        txtPasswordVisible.setVisible(false);
        txtPasswordVisible.managedProperty().bind(txtPasswordVisible.visibleProperty());
        txtPasswordVisible.textProperty().bindBidirectional(txtPassword.textProperty());

        // Set initial icon and click handler
        iconTogglePassword.setIconCode(FontAwesomeSolid.EYE);
        iconTogglePassword.setOnMouseClicked(this::togglePasswordVisibility);
    }

    @FXML
    private void togglePasswordVisibility(MouseEvent event) {
        boolean visible = !txtPasswordVisible.isVisible();
        txtPasswordVisible.setVisible(visible);
        txtPassword.setVisible(!visible);
        iconTogglePassword.setIconCode(visible ? FontAwesomeSolid.EYE_SLASH : FontAwesomeSolid.EYE);
    }

    @FXML
    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            lblStatus.setText("Please enter username and password");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT UserID, PasswordHash, Role, LinkedID FROM Users WHERE Username=? OR Email=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String storedHash = rs.getString("PasswordHash");
                String role = rs.getString("Role");
                int userId = rs.getInt("UserID");
                int linkedId = rs.getInt("LinkedID");

                if (storedHash.equals(hashPassword(password))) {
                    lblStatus.setText("Login successful!");
                    
                    // ✅ SESSION LINES ARE ACTIVE (since you have Session class)
                    Session.setUserId(userId);
                    Session.setRole(role);
                    Session.setLinkedId(linkedId);

                    // Redirect based on role
if ("Patient".equalsIgnoreCase(role)) {
    openPatientDashboard();
} else if ("Doctor".equalsIgnoreCase(role)) {
    openDoctorDashboard();
} else {
    lblStatus.setText("Unauthorized role: " + role);
}
                } else {
                    lblStatus.setText("Invalid username or password");
                }
            } else {
                lblStatus.setText("Invalid username or password");
            }

        } catch (SQLException e) {
            lblStatus.setText("Database error: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            lblStatus.setText("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleSignup() {
        try {
            MainApp.showSignup();
        } catch (Exception e) {
            e.printStackTrace();
            lblStatus.setText("Error redirecting to signup");
        }
    }

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }

    // NEW METHOD: Properly opens the Patient Dashboard with correct sizing
private void openPatientDashboard() {
    try {
        // Load the Patient Dashboard FXML - CORRECT PATH for your structure
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/PatientDashboard.fxml"));
        Parent root = loader.load();
        
        // Get the controller
        PatientDashboardController patientController = loader.getController();
        
        // Create a new stage for the patient dashboard
        Stage patientStage = new Stage();
        patientStage.setTitle("MediCare - Patient Dashboard");
        
        // Create scene with proper size
        Scene scene = new Scene(root, 1200, 800);
        patientStage.setScene(scene);
        
        // Set stage properties for proper sizing
        patientStage.setMinWidth(1000);
        patientStage.setMinHeight(700);
        patientStage.setMaximized(true); // This makes it full screen
        
        // Close the current login stage
        Stage loginStage = (Stage) btnLogin.getScene().getWindow();
        loginStage.close();
        
        // Show the patient dashboard
        patientStage.show();
        
    } catch (Exception e) {
        e.printStackTrace();
        lblStatus.setText("Error loading patient dashboard: " + e.getMessage());
        
        // Debug info
        System.out.println("Error details: " + e.getMessage());
    }
}
// NEW METHOD: Opens the Doctor Dashboard
private void openDoctorDashboard() {
    try {
        // Load the Doctor Dashboard FXML
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/DoctorDashboard.fxml"));
        Parent root = loader.load();
        
        // Get the controller
        DoctorDashboardController doctorController = loader.getController();
        
        // Create a new stage for the doctor dashboard
        Stage doctorStage = new Stage();
        doctorStage.setTitle("MediCare - Doctor Dashboard");
        
        // Create scene with proper size
        Scene scene = new Scene(root, 1400, 800);
        doctorStage.setScene(scene);
        
        // Set stage properties for proper sizing
        doctorStage.setMinWidth(1200);
        doctorStage.setMinHeight(700);
        doctorStage.setMaximized(true); // This makes it full screen
        
        // Close the current login stage
        Stage loginStage = (Stage) btnLogin.getScene().getWindow();
        loginStage.close();
        
        // Show the doctor dashboard
        doctorStage.show();
        
    } catch (Exception e) {
        e.printStackTrace();
        lblStatus.setText("Error loading doctor dashboard: " + e.getMessage());
        
        // Debug info
        System.out.println("Error details: " + e.getMessage());
    }
}
}