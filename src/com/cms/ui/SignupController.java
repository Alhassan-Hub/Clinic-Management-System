/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.cms.ui;

import com.cms.db.DatabaseConnection;
import com.cms.MainApp;
import java.net.URL;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;

public class SignupController implements Initializable {

    @FXML
    private TextField txtUsername;
    @FXML
    private TextField txtEmail;
    @FXML
    private PasswordField txtPassword;
    @FXML
    private TextField txtPasswordVisible;
    @FXML
    private PasswordField txtConfirmPassword;
    @FXML
    private TextField txtConfirmPasswordVisible;
    @FXML
    private FontIcon iconTogglePassword;
    @FXML
    private FontIcon iconToggleConfirmPassword;
    @FXML
    private Button btnSignup;
    @FXML
    private Button btnLogin;
    @FXML
    private Label lblStatus;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Initially hide visible TextFields
        txtPasswordVisible.setVisible(false);
        txtPasswordVisible.managedProperty().bind(txtPasswordVisible.visibleProperty());
        txtPasswordVisible.textProperty().bindBidirectional(txtPassword.textProperty());

        txtConfirmPasswordVisible.setVisible(false);
        txtConfirmPasswordVisible.managedProperty().bind(txtConfirmPasswordVisible.visibleProperty());
        txtConfirmPasswordVisible.textProperty().bindBidirectional(txtConfirmPassword.textProperty());

        // Set initial icons using enum
        iconTogglePassword.setIconCode(FontAwesomeSolid.EYE);
        iconToggleConfirmPassword.setIconCode(FontAwesomeSolid.EYE);
        
        // ✅ FIX: Add click handlers to the icons
        iconTogglePassword.setOnMouseClicked(this::togglePasswordVisibility);
        iconToggleConfirmPassword.setOnMouseClicked(this::toggleConfirmPasswordVisibility);
    }

    @FXML
    private void togglePasswordVisibility(MouseEvent event) {
        boolean visible = !txtPasswordVisible.isVisible();
        txtPasswordVisible.setVisible(visible);
        txtPassword.setVisible(!visible);
        iconTogglePassword.setIconCode(visible ? FontAwesomeSolid.EYE_SLASH : FontAwesomeSolid.EYE);
    }

    @FXML
    private void toggleConfirmPasswordVisibility(MouseEvent event) {
        boolean visible = !txtConfirmPasswordVisible.isVisible();
        txtConfirmPasswordVisible.setVisible(visible);
        txtConfirmPassword.setVisible(!visible);
        iconToggleConfirmPassword.setIconCode(visible ? FontAwesomeSolid.EYE_SLASH : FontAwesomeSolid.EYE);
    }

  @FXML
private void handleSignup() {
    String username = txtUsername.getText().trim();
    String email = txtEmail.getText().trim();
    String password = txtPassword.getText().trim();
    String confirmPassword = txtConfirmPassword.getText().trim();

    if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
        lblStatus.setText("All fields are required");
        return;
    }

    if (!password.equals(confirmPassword)) {
        lblStatus.setText("Passwords do not match!");
        return;
    }

    if (password.length() < 6) {
        lblStatus.setText("Password must be at least 6 characters");
        return;
    }

    try (Connection conn = DatabaseConnection.getConnection()) {
        // Check if username or email already exists
        String checkQuery = "SELECT * FROM Users WHERE Username=? OR Email=?";
        PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
        checkStmt.setString(1, username);
        checkStmt.setString(2, email);
        ResultSet rs = checkStmt.executeQuery();

        if (rs.next()) {
            lblStatus.setText("Username or Email already registered!");
            return;
        }

        // ✅ FIXED: Insert into Patients table with Username AND Email
        String insertPatient = "INSERT INTO Patients (Username, Email) VALUES (?, ?)";
        PreparedStatement pstPatient = conn.prepareStatement(insertPatient, PreparedStatement.RETURN_GENERATED_KEYS);
        pstPatient.setString(1, username);  // Add username here
        pstPatient.setString(2, email);     // Keep email
        pstPatient.executeUpdate();

        // Get the generated Patient ID
        ResultSet generatedKeys = pstPatient.getGeneratedKeys();
        int newPatientID = 0;
        if (generatedKeys.next()) {
            newPatientID = generatedKeys.getInt(1);
        }

        // Insert into Users table
        String insertUser = "INSERT INTO Users (Username, PasswordHash, Role, LinkedID, Email) VALUES (?, ?, 'Patient', ?, ?)";
        PreparedStatement pstUser = conn.prepareStatement(insertUser);
        pstUser.setString(1, username);
        pstUser.setString(2, hashPassword(password));
        pstUser.setInt(3, newPatientID);
        pstUser.setString(4, email);
        pstUser.executeUpdate();

        lblStatus.setText("Signup successful! Redirecting to login...");
        clearFields();
        
        // Redirect to login after 2 seconds
        new java.util.Timer().schedule(
            new java.util.TimerTask() {
                @Override
                public void run() {
                    javafx.application.Platform.runLater(() -> {
                        try {
                            handleLoginRedirect();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    });
                }
            },
            2000
        );

    } catch (SQLException e) {
        lblStatus.setText("Database error: " + e.getMessage());
        e.printStackTrace();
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

    private void clearFields() {
        txtUsername.clear();
        txtEmail.clear();
        txtPassword.clear();
        txtPasswordVisible.clear();
        txtConfirmPassword.clear();
        txtConfirmPasswordVisible.clear();
    }

    @FXML
    private void handleLoginRedirect() {
        try {
            // ✅ FIX: Use the static method directly
            MainApp.showLogin();
        } catch (Exception e) {
            e.printStackTrace();
            lblStatus.setText("Error redirecting to login");
        }
    }
}