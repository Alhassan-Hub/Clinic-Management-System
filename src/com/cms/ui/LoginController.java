/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */

package com.cms.ui;


// --- NEW API IMPORT ADDED ---
import com.cms.services.ApiService;

import com.cms.MainApp;
import com.cms.controllers.DoctorDashboardController;
import java.net.URL;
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
    private TextField txtUsername; // This accepts Email or Username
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
        String usernameOrEmail = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();

        if (usernameOrEmail.isEmpty() || password.isEmpty()) {
            lblStatus.setText("Please enter username and password");
            return;
        }
        
        lblStatus.setText("Connecting to server...");

        // ============================================================
        // 🚀 NEW API LOGIN LOGIC
        // ============================================================
        // We assume the user types their Email/Username. 
        // The API takes "email" and "password".
        boolean success = ApiService.login(usernameOrEmail, password);

        if (success) {
            lblStatus.setText("Login successful!");

            // 1. GET DATA FROM API SERVICE
            // The ApiService stored these variables automatically when login succeeded
            String role = ApiService.CURRENT_ROLE;
            int linkedId = ApiService.CURRENT_LINKED_ID;
            
            // 2. UPDATE SESSION
            // Note: The API currently doesn't send 'UserID' (Primary Key of Users table), 
            // but it sends 'LinkedID' (PatientID/DoctorID) which is what you actually need.
            Session.setRole(role);
            Session.setLinkedId(linkedId);
            
            // We set UserID to 0 or LinkedID for now to prevent crashes if Session needs it.
            Session.setUserId(linkedId); 

            // 3. REDIRECT BASED ON ROLE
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

    // --- OLD PASSWORD HASHING METHOD REMOVED ---
    // The Backend API now handles checking the hash. You send the password plain,
    // and the server compares it safely.

    // ---------------------------------------------------------
    // DASHBOARD LOADERS (KEPT EXACTLY THE SAME AS BEFORE)
    // ---------------------------------------------------------

    private void openPatientDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/PatientDashboard.fxml"));
            Parent root = loader.load();
            
            // Note: If you need to pass data to the controller, do it here
             PatientDashboardController patientController = loader.getController();
            
            Stage patientStage = new Stage();
            patientStage.setTitle("MediCare - Patient Dashboard");
            
            Scene scene = new Scene(root, 1200, 800);
            patientStage.setScene(scene);
            
            patientStage.setMinWidth(1000);
            patientStage.setMinHeight(700);
            patientStage.setMaximized(true); 
            
            Stage loginStage = (Stage) btnLogin.getScene().getWindow();
            loginStage.close();
            
            patientStage.show();
            
        } catch (Exception e) {
            e.printStackTrace();
            lblStatus.setText("Error loading patient dashboard: " + e.getMessage());
            System.out.println("Error details: " + e.getMessage());
        }
    }

    private void openDoctorDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/DoctorDashboard.fxml"));
            Parent root = loader.load();
            
             DoctorDashboardController doctorController = loader.getController();
            
            Stage doctorStage = new Stage();
            doctorStage.setTitle("MediCare - Doctor Dashboard");
            
            Scene scene = new Scene(root, 1400, 800);
            doctorStage.setScene(scene);
            
            doctorStage.setMinWidth(1200);
            doctorStage.setMinHeight(700);
            doctorStage.setMaximized(true); 
            
            Stage loginStage = (Stage) btnLogin.getScene().getWindow();
            loginStage.close();
            
            doctorStage.show();
            
        } catch (Exception e) {
            e.printStackTrace();
            lblStatus.setText("Error loading doctor dashboard: " + e.getMessage());
            System.out.println("Error details: " + e.getMessage());
        }
    }
}