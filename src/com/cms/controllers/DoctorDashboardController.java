/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */

package com.cms.controllers;

import javafx.animation.PauseTransition;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.scene.Node;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Font;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.Stop;
import com.cms.models.Doctor;
import com.cms.models.Notification;
import com.cms.models.ConsultationNote;
import com.cms.db.DatabaseConnection;
import com.cms.models.Message;
import com.cms.models.MessageTemplate;
import com.cms.services.MessageService;
import com.cms.ui.Session;
import java.awt.Canvas;
import java.io.File;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.image.ImageView;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import java.net.URL;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.animation.Animation;
import javafx.animation.TranslateTransition;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.shape.ArcType;
import javafx.scene.text.TextAlignment;
import javafx.stage.FileChooser;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import javafx.animation.ScaleTransition;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.Point2D;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

public class DoctorDashboardController implements Initializable {

    // FXML Injections
    @FXML private BorderPane mainContainer;
    @FXML private TextField txtSearch;
    @FXML private Button btnNotifications;
    @FXML private Label lblNotificationBadge;
    @FXML private Button btnThemeToggle;
    @FXML private Label lblDoctorName;
    @FXML private Label lblDoctorSpecialty;
    @FXML private ImageView imgDoctorProfile;
    @FXML private Label lblDoctorGreeting;
    @FXML private Label lblTodayDate;
    @FXML private Label lblTodayAppointments;
    @FXML private Label lblWaitingPatients;
    @FXML private Label lblUrgentCases;
    @FXML private Label lblCompletedToday;
    @FXML private HBox appointmentsCarousel;
    @FXML private ImageView imgModalPatientPhoto;
    // ADD THESE @FXML DECLARATIONS
@FXML private VBox mainDashboard;
@FXML private VBox fullScheduleView;
@FXML private VBox allPatientsView;
@FXML private StackPane modalOverlay;
@FXML private ScrollPane carouselScrollPane;
@FXML private HBox carouselIndicators;
// Full Schedule View Components
@FXML private ComboBox<String> cbScheduleFilter;
@FXML private DatePicker dpScheduleDate;
@FXML private TextField txtScheduleSearch;
@FXML private VBox appointmentsGridContainer;
@FXML private TabPane tabPaneAppointmentDetails;
@FXML private VBox appointmentsGridView;
// Messaging System Components
@FXML private VBox messagesContainer;
@FXML private ScrollPane messagesScrollPane;
@FXML private VBox messagesArea;
@FXML private TextArea txtMessageInput;
@FXML private Button btnSendMessage;
@FXML private HBox templateQuickSelect;
@FXML private HBox quickTemplatesContainer;
@FXML private Label lblChatPatientName;
@FXML private Label lblChatAppointmentInfo;
@FXML private Label lblTypingIndicator;
// All Patients View Components  
@FXML private ComboBox<String> cbPatientFilter;
@FXML private TextField txtPatientSearch;
@FXML private FlowPane patientsFlowPane;
// Appointment Modal Components
@FXML private Label lblModalPatientName;
@FXML private Label lblModalAppointmentTime;
@FXML private Label lblModalFullName;
@FXML private Label lblModalDOB;
@FXML private Label lblModalBloodType;
@FXML private Label lblModalPhone;
@FXML private Label lblModalEmergency;
@FXML private Label lblModalAddress;
@FXML private Label lblModalAppointmentDate;
@FXML private Label lblModalTimeSlot;
@FXML private Label lblModalDepartment;
@FXML private Label lblModalReason;
@FXML private Label lblModalStatus;
@FXML private Label lblModalStatusBadge;
@FXML private Label lblModalPatientInitials;
@FXML private Label lblModalAgeGender;
@FXML private TextArea txtMedicalNotes;
@FXML private Label lblModalStatusActions;
@FXML private Label lblModalStatusBadgeActions;
// ==== ADD THESE @FXML DECLARATIONS ====
@FXML private Label lblLiveClock;
@FXML private Label lblLastSync;
@FXML private Pane syncIndicator;
@FXML private Label lblAnimatedTotal;
@FXML private Label lblAnimatedCompleted;
@FXML private Label lblAnimatedPending;
@FXML private Label lblAnimatedConfirmed;
@FXML private Label lblResultsCount;

// ==== ADD THESE CHART CONTAINER DECLARATIONS ====
@FXML private Pane chartContainer1;
@FXML private Pane chartContainer2;
@FXML private Pane chartContainer3;
@FXML private Pane chartContainer4;
@FXML private Pane donutContainer;
@FXML private Pane lineContainer;
@FXML private PieChart donutChart; 
// ==== ADD THESE AI ASSISTANT DECLARATIONS ====
@FXML private Label lblAIAssistant;
@FXML private Label lblWelcomeDoctor;
@FXML private VBox aiAssistantPanel;
@FXML private FlowPane todayFocusContainer;
@FXML private StackPane radarMenu;
@FXML private Pane radarCenter;
// ADD THESE LINES to your existing @FXML declarations:
@FXML private Label educationText;
@FXML private Label educationCounter;
@FXML private VBox educationContent;
@FXML private Label autoTransitionIndicator;
// Sidebar components
    @FXML private Pane sidebarBackdrop;
    @FXML private VBox sidebarContent;
    @FXML private VBox globalMessagesView;
    // Data
    private Doctor currentDoctor;
    private ObservableList<Notification> notifications = FXCollections.observableArrayList();
    private boolean sidebarVisible = false;
    private String currentTheme = "theme-blue"; // Default theme
private boolean isModalOpen = false;
private int currentAppointmentId = -1;
private ObservableList<Node> appointmentCards = FXCollections.observableArrayList();
private ObservableList<Node> patientCards = FXCollections.observableArrayList();
private final double SCROLL_AMOUNT = 300; // Pixels to scroll per click
private Timeline autoScrollTimeline;
private final double AUTO_SCROLL_STEP = 0.0015;     // adjust speed: smaller = slower
private final Duration AUTO_SCROLL_INTERVAL = Duration.millis(40); // 25 FPS-ish
private final double CARD_SPACING = 20;
private final double CARD_MIN_WIDTH = 240; // minimum card width
private final double CARD_MAX_WIDTH = 320; // maximum card width
// Animated statistics for appointments view
private IntegerProperty animatedTotal = new SimpleIntegerProperty(0);
private IntegerProperty animatedCompleted = new SimpleIntegerProperty(0);
private IntegerProperty animatedPending = new SimpleIntegerProperty(0);
private IntegerProperty animatedConfirmed = new SimpleIntegerProperty(0);
// Real-time features
private Timeline liveClockTimeline;
private Timeline autoRefreshTimeline;
private Timeline statsAnimationTimeline;
// Education Nudge variables - ADD THESE:
private String currentEducationCategory = "Guidelines";
private int currentTipIndex = 0;
private Map<String, List<String>> educationTips = new HashMap<>();
private Timeline educationTimeline; // NEW: Auto-transition timeline
private int newAppointmentCount = 0;
private int cancelledAppointmentCount = 0;
private List<String> recentAppointmentChanges = new ArrayList<>();
 @Override
public void initialize(URL location, ResourceBundle resources) {
    // Apply initial theme to main container first
    mainContainer.getStyleClass().add(currentTheme);
    
    // Initialize sidebar state
    sidebarVisible = false;
    sidebarContent.setVisible(false);
    sidebarContent.setManaged(false);
    sidebarBackdrop.setVisible(false);
    sidebarBackdrop.setManaged(false);
    sidebarBackdrop.setOpacity(0);
    sidebarContent.setTranslateX(-250);
    
    loadDoctorData();
    setupUI();
    loadDashboardData();
    loadNotifications();
    createAppointmentCarousel();
    // In initialize() method, add:
setupEnhancedMonitoring();
    initializeMessagingSystem();

    // Add mouse wheel support for the carousel
    carouselScrollPane.setOnScroll(event -> {
        double deltaY = event.getDeltaY() * 2; // Scroll speed
        double width = carouselScrollPane.getContent().getBoundsInLocal().getWidth();
        double hvalue = carouselScrollPane.getHvalue();
        carouselScrollPane.setHvalue(hvalue + -deltaY / width);
        event.consume();
    });

    // In initialize() method, replace the delayed start with:
    Platform.runLater(() -> {
        Timeline delayedStart = new Timeline(new KeyFrame(Duration.seconds(3), e -> {
            System.out.println("⏰ FINAL auto-scroll start attempt");
            startAutoScroll();
        }));
        delayedStart.play();
    });
    
    // Setup sidebar backdrop click
    sidebarBackdrop.setOnMouseClicked(e -> {
        if (sidebarVisible) {
            toggleSidebar();
        }
    });
    
    // NEW: Initialize all views
    initializeFullScheduleView();
    initializeAllPatientsView();
    initializeSearchFunctionality();
    
    // Initialize theme system - FIXED: Wait for scene to be available
    initializeThemeSystem();
    
    // NEW: Initialize charts after UI is loaded
    Platform.runLater(() -> {
        initializeCharts();
        initializeAIAssistant();
        initializeEducationNudge();
    });
}

// ADD THIS NEW METHOD TO YOUR CONTROLLER:
private void initializeCharts() {
    try {
        // 1. Initialize Mini Line Charts
        initializeMiniLineCharts();
        
        // 2. Initialize Donut Chart
        initializeDonutChart();
        
        // 3. Initialize Line Chart
        initializeLineChart();
        
        System.out.println("✅ All charts initialized successfully!");
    } catch (Exception e) {
        System.out.println("❌ Error initializing charts: " + e.getMessage());
        e.printStackTrace();
    }
}
 private void loadDoctorData() {
    this.currentDoctor = getCurrentDoctorFromSession();
    
    if (currentDoctor != null) {
        // Safely set labels that exist
        if (lblDoctorName != null) {
            lblDoctorName.setText(currentDoctor.getFullName());
        }
        if (lblDoctorSpecialty != null) {
            lblDoctorSpecialty.setText(currentDoctor.getSpecialty());
        }
        
        // Keep the time-based greeting if the label exists
       if (lblWelcomeDoctor != null) {
    String greeting = getTimeBasedGreeting();
    lblWelcomeDoctor.setText(greeting + ", Dr. " + currentDoctor.getFullName() + "!");
}
        
        // Set AI assistant initial message if it exists
        if (lblAIAssistant != null) {
            lblAIAssistant.setText("Your AI medical assistant is analyzing today's schedule...");
        }
    }
    
    // SAFELY set today's date - only if the label exists
    if (lblTodayDate != null) {
        lblTodayDate.setText("Today: " + LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy")));
    }
    // If lblTodayDate doesn't exist, that's fine - we removed it from the new design
}
    private String getTimeBasedGreeting() {
        int hour = java.time.LocalDateTime.now().getHour();
        if (hour < 12) return "Good morning";
        else if (hour < 17) return "Good afternoon";
        else return "Good evening";
    }

    private void setupUI() {
        // Search functionality
        txtSearch.textProperty().addListener((observable, oldValue, newValue) -> {
            searchAppointmentsAndPatients(newValue);
        });
    }

  private void loadDashboardData() {
    loadTodayStats();
    refreshAIAssistant();
    loadTodayFocusCards();
}

private void loadTodayStats() {
    // CHANGE the SQL to count ALL appointments, not just today's
    String sql = """
        SELECT 
            COUNT(*) as total_appointments,
            SUM(CASE WHEN Status = 'Pending' THEN 1 ELSE 0 END) as pending_count,
            SUM(CASE WHEN Status = 'Confirmed' THEN 1 ELSE 0 END) as confirmed_count,
            SUM(CASE WHEN Status = 'Completed' THEN 1 ELSE 0 END) as completed_count,
            SUM(CASE WHEN Status = 'Urgent' THEN 1 ELSE 0 END) as urgent_count
        FROM Appointments 
        WHERE DoctorID = ? AND Status != 'Cancelled'  
        """;

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setInt(1, currentDoctor.getDoctorID());
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            int total = rs.getInt("total_appointments");
            int pending = rs.getInt("pending_count");
            int confirmed = rs.getInt("confirmed_count");
            int completed = rs.getInt("completed_count");
            int urgent = rs.getInt("urgent_count");
            
            // DEBUG OUTPUT
            System.out.println("📊 TODAY'S APPOINTMENTS:");
            System.out.println("   Total: " + total);
            System.out.println("   Pending: " + pending);
            System.out.println("   Confirmed: " + confirmed);
            System.out.println("   Completed: " + completed);
            System.out.println("   Urgent: " + urgent);
            
            // Update animated properties
            if (animatedTotal != null) animatedTotal.set(total);
            if (animatedPending != null) animatedPending.set(pending);
            if (animatedConfirmed != null) animatedConfirmed.set(confirmed);
            if (animatedCompleted != null) animatedCompleted.set(completed);
            
            // Also update the waiting patients label if it exists
            if (lblWaitingPatients != null) {
                lblWaitingPatients.setText(String.valueOf(pending + confirmed));
            }
            if (lblCompletedToday != null) {
                lblCompletedToday.setText(String.valueOf(completed));
            }
            if (lblUrgentCases != null) {
                lblUrgentCases.setText(String.valueOf(urgent));
            }
            
            System.out.println("✅ Today's statistics loaded!");
            
        } else {
            System.out.println("❌ No appointments for today!");
            // Set zeros for today
            if (animatedTotal != null) animatedTotal.set(0);
            if (animatedPending != null) animatedPending.set(0);
            if (animatedConfirmed != null) animatedConfirmed.set(0);
            if (animatedCompleted != null) animatedCompleted.set(0);
        }
        
    } catch (SQLException e) {
        System.out.println("❌ SQL Error: " + e.getMessage());
        e.printStackTrace();
        
        // Set fallback values for animated properties
        if (animatedTotal != null) animatedTotal.set(0);
        if (animatedPending != null) animatedPending.set(0);
        if (animatedConfirmed != null) animatedConfirmed.set(0);
        if (animatedCompleted != null) animatedCompleted.set(0);
    }
}
private void updateNotificationBadge() {
    String sql = "SELECT COUNT(*) as total, " +
                 "SUM(CASE WHEN NotificationType = 'new_appointment' THEN 1 ELSE 0 END) as new_count, " +
                 "SUM(CASE WHEN NotificationType = 'cancellation' THEN 1 ELSE 0 END) as cancelled_count " +
                 "FROM Notifications WHERE DoctorID = ? AND IsRead = 0";
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setInt(1, currentDoctor.getDoctorID());
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            int total = rs.getInt("total");
            int newCount = rs.getInt("new_count");
            int cancelledCount = rs.getInt("cancelled_count");
            
            if (total > 0) {
                lblNotificationBadge.setText(String.valueOf(total));
                lblNotificationBadge.setVisible(true);
                
                // Color coding for mixed notifications
                if (newCount > 0 && cancelledCount > 0) {
                    lblNotificationBadge.setStyle("-fx-background-color: linear-gradient(to right, #10b981, #ef4444);");
                } else if (newCount > 0) {
                    lblNotificationBadge.setStyle("-fx-background-color: #10b981;"); // Green for new
                } else {
                    lblNotificationBadge.setStyle("-fx-background-color: #ef4444;"); // Red for cancellations
                }
            } else {
                lblNotificationBadge.setVisible(false);
            }
        }
        
    } catch (SQLException e) {
        e.printStackTrace();
    }
}
private void debugNotifications() {
    String sql = "SELECT COUNT(*) as count FROM Notifications WHERE DoctorID = ? AND IsRead = 0";
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setInt(1, currentDoctor.getDoctorID());
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            int count = rs.getInt("count");
            System.out.println("🔍 DEBUG: Notifications in database: " + count);
            
            if (count > 0) {
                // Show what's actually in the database
                String detailSql = "SELECT Title, Message, NotificationType FROM Notifications WHERE DoctorID = ? AND IsRead = 0";
                PreparedStatement detailStmt = conn.prepareStatement(detailSql);
                detailStmt.setInt(1, currentDoctor.getDoctorID());
                ResultSet detailRs = detailStmt.executeQuery();
                
                while (detailRs.next()) {
                    System.out.println("📢 NOTIFICATION: " + 
                        detailRs.getString("Title") + " - " + 
                        detailRs.getString("Message") + " - " + 
                        detailRs.getString("NotificationType"));
                }
            }
        }
        
    } catch (SQLException e) {
        e.printStackTrace();
    }
}
 private void createNotification(String patientName, String department, String type) {
    String sql = """
        INSERT INTO Notifications (PatientID, DoctorID, Title, Message, NotificationType, IsRead)
        SELECT p.PatientID, a.DoctorID, ?, ?, ?, 0
        FROM Appointments a
        INNER JOIN Patients p ON a.PatientID = p.PatientID
        WHERE p.Username = ? AND a.Department = ?
        AND a.AppointmentDate > DATEADD(minute, -10, GETDATE())
        """;
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        String title = type.equals("new_appointment") ? "New Appointment" : "Appointment Cancelled";
        String message = type.equals("new_appointment") 
            ? "➕ " + patientName + " booked " + department
            : "❌ " + patientName + " cancelled " + department;
        
        stmt.setString(1, title);
        stmt.setString(2, message);
        stmt.setString(3, type);
        stmt.setString(4, patientName);
        stmt.setString(5, department);
        
        stmt.executeUpdate();
        
    } catch (SQLException e) {
        e.printStackTrace();
    }
}
  private void loadNotifications() {
    checkAppointmentChanges();
    updateNotificationBadge();
    setupAssistantMessages(); 
}

private void checkAppointmentChanges() {
    checkNewAppointments();
    checkCancelledAppointments();
}

private void checkNewAppointments() {
    String sql = """
        SELECT a.AppointmentID, p.Username, a.Department, a.AppointmentDate
        FROM Appointments a
        INNER JOIN Patients p ON a.PatientID = p.PatientID
        WHERE a.DoctorID = ? 
        AND a.CreatedAt > DATEADD(minute, -10, GETDATE())
        AND a.Status IN ('Pending', 'Confirmed')
        AND NOT EXISTS (
            SELECT 1 FROM Notifications n 
            WHERE n.Title LIKE '%New Appointment%' 
            AND n.Message LIKE CONCAT('%', p.Username, '%', a.Department, '%')
        )
        """;
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setInt(1, currentDoctor.getDoctorID());
        ResultSet rs = stmt.executeQuery();
        
        while (rs.next()) {
            String patientName = rs.getString("Username");
            String department = rs.getString("Department");
            
            // Create notification WITHOUT AppointmentID
            createNotification(patientName, department, "new_appointment");
            
            // Add to recent changes for assistant
            recentAppointmentChanges.add("➕ " + patientName + " booked " + department);
        }
        
    } catch (SQLException e) {
        e.printStackTrace();
    }
}

private void checkCancelledAppointments() {
    String sql = """
        SELECT a.AppointmentID, p.Username, a.Department, a.AppointmentDate
        FROM Appointments a
        INNER JOIN Patients p ON a.PatientID = p.PatientID
        WHERE a.DoctorID = ?
        AND a.Status = 'Cancelled'
        AND a.AppointmentDate > DATEADD(minute, -10, GETDATE())
        AND NOT EXISTS (
            SELECT 1 FROM Notifications n 
            WHERE n.Title LIKE '%Appointment Cancelled%' 
            AND n.Message LIKE CONCAT('%', p.Username, '%', a.Department, '%')
        )
        """;
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setInt(1, currentDoctor.getDoctorID());
        ResultSet rs = stmt.executeQuery();
        
        while (rs.next()) {
            String patientName = rs.getString("Username");
            String department = rs.getString("Department");
            
            // Create notification WITHOUT AppointmentID
            createNotification(patientName, department, "cancellation");
            
            // Add to recent changes for assistant
            recentAppointmentChanges.add("❌ " + patientName + " cancelled " + department);
        }
        
    } catch (SQLException e) {
        e.printStackTrace();
    }
}

// Navigation methods
@FXML
private void scrollCarouselLeft() {
    double newHvalue = carouselScrollPane.getHvalue() - 0.3;
    carouselScrollPane.setHvalue(Math.max(0, newHvalue));
   
}

@FXML
private void scrollCarouselRight() {
    double newHvalue = carouselScrollPane.getHvalue() + 0.3;
    carouselScrollPane.setHvalue(Math.min(1, newHvalue));
    
}

// Update the createAppointmentCarousel method
private void createAppointmentCarousel() {
    appointmentsCarousel.getChildren().clear();
    appointmentsCarousel.setSpacing(15);
    appointmentsCarousel.setAlignment(Pos.CENTER_LEFT);
    appointmentsCarousel.setPadding(new Insets(10, 20, 10, 20));

    String sql = """
        SELECT TOP 20 a.AppointmentID, p.Username, a.AppointmentDate, a.Status, a.TimeSlot,
               p.Gender, c.Description AS Complaint, p.ProfilePhoto
        FROM Appointments a
        INNER JOIN Patients p ON a.PatientID = p.PatientID
        LEFT JOIN Complaints c ON a.ComplaintID = c.ComplaintID
        WHERE a.DoctorID = ?
          AND a.Status IN ('Pending', 'Confirmed')  -- Only status filter, no date restriction
        ORDER BY a.AppointmentDate, a.TimeSlot
        """;

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setInt(1, currentDoctor.getDoctorID());
        ResultSet rs = stmt.executeQuery();

        int count = 0;
        while (rs.next()) {
            int appointmentId = rs.getInt("AppointmentID");
            String patient = rs.getString("Username");
            String status = rs.getString("Status");
            String complaint = rs.getString("Complaint");
            String gender = rs.getString("Gender");
            String time = rs.getString("TimeSlot");
            String photo = rs.getString("ProfilePhoto");

            AppointmentCard card = new AppointmentCard(
                    appointmentId, patient, time, status, complaint, gender, photo
            );

            card.setOnMouseEntered(e -> stopAutoScroll());
            card.setOnMouseExited(e -> startAutoScroll());

            appointmentsCarousel.getChildren().add(card);
            count++;
        }

        System.out.println("📊 CAROUSEL NOW SHOWING: " + count + " appointments");

        // Add "See More" card only when there are appointments
        if (count > 0) {
            VBox seeMore = createSeeMoreCard();
            appointmentsCarousel.getChildren().add(seeMore);
        }

        // Setup carousel features
        setupNetflixCarouselScroll();
        setupResponsiveCardSizing();
        startAutoScroll();

    } catch (SQLException e) {
        e.printStackTrace();
        showAlert("Database Error", "Failed to load appointments: " + e.getMessage());
    }
}

private VBox createSeeMoreCard() {
    VBox seeMoreCard = new VBox();
    seeMoreCard.getStyleClass().add("see-more-card");
    seeMoreCard.setAlignment(Pos.CENTER);
    seeMoreCard.setSpacing(10);
    seeMoreCard.setPadding(new Insets(20));
    seeMoreCard.setPrefSize(120, 160);
    
    Label arrow = new Label("→");
    arrow.setStyle("-fx-font-size: 24px; -fx-text-fill: #64748b;");
    
    Label text = new Label("See All\nAppointments");
    text.getStyleClass().add("see-more-text");
    text.setTextAlignment(TextAlignment.CENTER);
    text.setStyle("-fx-text-fill: #64748b; -fx-font-weight: bold;");
    
    seeMoreCard.getChildren().addAll(arrow, text);
    seeMoreCard.setOnMouseClicked(e -> showFullSchedule());
    
    // Hover effects
    seeMoreCard.setOnMouseEntered(e -> {
        seeMoreCard.setStyle("-fx-background-color: #e0f2fe; -fx-border-color: #3b82f6;");
        arrow.setStyle("-fx-font-size: 24px; -fx-text-fill: #3b82f6;");
        text.setStyle("-fx-text-fill: #3b82f6; -fx-font-weight: bold;");
        stopAutoScroll();
    });
    
    seeMoreCard.setOnMouseExited(e -> {
        seeMoreCard.setStyle("");
        arrow.setStyle("-fx-font-size: 24px; -fx-text-fill: #64748b;");
        text.setStyle("-fx-text-fill: #64748b; -fx-font-weight: bold;");
        startAutoScroll();
    });
    
    return seeMoreCard;
}

private void setupNetflixCarouselScroll() {
    carouselScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    carouselScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    carouselScrollPane.setPannable(true);
    carouselScrollPane.setFitToHeight(true);

    // Mouse wheel scrolling
    carouselScrollPane.setOnScroll(event -> {
        stopAutoScroll();
        double deltaY = event.getDeltaY();
        double deltaX = event.getDeltaX();
        
        if (Math.abs(deltaX) > Math.abs(deltaY)) {
            carouselScrollPane.setHvalue(carouselScrollPane.getHvalue() - deltaX / carouselScrollPane.getWidth());
        } else {
            carouselScrollPane.setHvalue(carouselScrollPane.getHvalue() - deltaY / carouselScrollPane.getWidth());
        }
        
        // Restart auto-scroll after a delay
        Timeline restartTimeline = new Timeline(new KeyFrame(Duration.seconds(2), e -> startAutoScroll()));
        restartTimeline.play();
    });

    // Drag scrolling
    final double[] dragStartX = {0};
    final double[] dragStartHvalue = {0};
    
    carouselScrollPane.setOnMousePressed(event -> {
        stopAutoScroll();
        dragStartX[0] = event.getScreenX();
        dragStartHvalue[0] = carouselScrollPane.getHvalue();
    });
    
    carouselScrollPane.setOnMouseDragged(event -> {
        double deltaX = dragStartX[0] - event.getScreenX();
        double contentWidth = carouselScrollPane.getContent().getBoundsInLocal().getWidth();
        double viewportWidth = carouselScrollPane.getViewportBounds().getWidth();
        double scrollableWidth = contentWidth - viewportWidth;
        
        if (scrollableWidth > 0) {
            double deltaH = deltaX / scrollableWidth;
            carouselScrollPane.setHvalue(Math.max(0, Math.min(1, dragStartHvalue[0] + deltaH)));
        }
    });
    
    carouselScrollPane.setOnMouseReleased(event -> {
        // Restart auto-scroll after dragging stops
        Timeline restartTimeline = new Timeline(new KeyFrame(Duration.seconds(2), e -> startAutoScroll()));
        restartTimeline.play();
    });

    // Hover pause on scrollpane itself
    carouselScrollPane.setOnMouseEntered(e -> stopAutoScroll());
    carouselScrollPane.setOnMouseExited(e -> {
        Timeline restartTimeline = new Timeline(new KeyFrame(Duration.seconds(1), ev -> startAutoScroll()));
        restartTimeline.play();
    });
}

private void startAutoScroll() {
    if (autoScrollTimeline != null) {
        autoScrollTimeline.stop();
        autoScrollTimeline = null;
    }
    
    autoScrollTimeline = new Timeline(new KeyFrame(Duration.millis(40), e -> {
        try {
            if (carouselScrollPane != null && carouselScrollPane.getContent() != null) {
                double current = carouselScrollPane.getHvalue();
                double next = current + 0.003; // INCREASED FROM 0.001 to 0.003
                
                if (next >= 1.0) {
                    carouselScrollPane.setHvalue(0);
                } else {
                    carouselScrollPane.setHvalue(next);
                }
            }
        } catch (Exception ex) {
            System.out.println("❌ Auto-scroll error: " + ex.getMessage());
        }
    }));
    
    autoScrollTimeline.setCycleCount(Animation.INDEFINITE);
    autoScrollTimeline.play();
    System.out.println("🎯 AUTO-SCROLL ACTIVATED - Faster speed");
}

private void stopAutoScroll() {
    // This will show which method is stopping the auto-scroll
    StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
    String callerMethod = stackTrace[2].getMethodName();
    String callerClass = stackTrace[2].getClassName();
    System.out.println("🛑 STOPPING AUTO-SCROLL - Called from: " + callerClass + "." + callerMethod);
    
    if (autoScrollTimeline != null) {
        autoScrollTimeline.stop();
        autoScrollTimeline = null;
    }
}

// Improved responsive card sizing
private void setupResponsiveCardSizing() {
    // Set initial sizes
    applyCardSizing();
    
    // Update on width changes
    carouselScrollPane.widthProperty().addListener((obs, oldVal, newVal) -> {
        applyCardSizing();
    });
}

private void applyCardSizing() {
    double viewportWidth = carouselScrollPane.getWidth();
    
    if (viewportWidth <= 0) return;
    
    // Calculate optimal card width based on viewport
    double cardWidth;
    if (viewportWidth < 800) {
        cardWidth = 280; // Show 2 cards
    } else if (viewportWidth < 1100) {
        cardWidth = 260; // Show 3 cards
    } else if (viewportWidth < 1400) {
        cardWidth = 240; // Show 4 cards
    } else {
        cardWidth = 220; // Show 5-6 cards
    }
    
    // Apply to all cards
    for (Node node : appointmentsCarousel.getChildren()) {
        if (node instanceof Region) {
            Region card = (Region) node;
            card.setPrefWidth(cardWidth);
            card.setMinWidth(cardWidth);
            card.setMaxWidth(cardWidth);
        }
    }
}
private void loadTodaysPatients() {
    // This container was removed from the new design, so skip this functionality
    System.out.println("ℹ Today's patients feature not available in current design");
    
    // If you want to keep this functionality, you'll need to add a container 
    // for today's patients in your FXML and update the @FXML reference
}

// ===== STATUS MANAGEMENT METHODS =====
private void updateModalStatusUI(String newStatus) {
    // Update modal header status
    lblModalStatus.setText(newStatus);
    lblModalStatusBadge.setText(newStatus.toUpperCase());
    
    // Update actions tab status
    if (lblModalStatusActions != null) {
        lblModalStatusActions.setText(newStatus);
    }
    if (lblModalStatusBadgeActions != null) {
        lblModalStatusBadgeActions.setText(newStatus.toUpperCase());
    }
    
    // Update badge styles
    updateStatusBadgeStyle(lblModalStatusBadge, newStatus);
    if (lblModalStatusBadgeActions != null) {
        updateStatusBadgeStyle(lblModalStatusBadgeActions, newStatus);
    }
}

private void updateStatusBadgeStyle(Label badge, String status) {
    if (badge != null) {
        badge.getStyleClass().removeAll("confirmed", "pending", "completed", "cancelled", "urgent");
        badge.getStyleClass().add(getStatusStyle(status));
    }
}

private void refreshDashboardAfterStatusChange() {
    System.out.println("🔄 Refreshing dashboard after status change...");
    
    // Refresh dashboard stats (this will update the counters)
    loadTodayStats();
    
    // Refresh carousel to show updated status
    createAppointmentCarousel();
    
    // Refresh full schedule view if it's open
    if (fullScheduleView.isVisible()) {
        loadFullSchedule();
    }
    
    // Refresh patients view if it's open  
    if (allPatientsView.isVisible()) {
        loadAllPatients();
    }
    
    // Show visual feedback
    showStatusChangeAnimation();
    
    System.out.println("✅ Dashboard refresh completed!");
}

private void animateCounter(Label label, int newValue) {
    int currentValue = Integer.parseInt(label.getText());
    
    if (currentValue == newValue) return;
    
    Timeline timeline = new Timeline();
    final IntegerProperty currentCount = new SimpleIntegerProperty(currentValue);
    
    currentCount.addListener((obs, oldVal, newVal) -> {
        label.setText(String.valueOf(newVal.intValue()));
    });
    
    KeyFrame keyFrame = new KeyFrame(
        Duration.millis(500),
        new KeyValue(currentCount, newValue, Interpolator.EASE_BOTH)
    );
    
    timeline.getKeyFrames().add(keyFrame);
    timeline.play();
}

private void showStatusChangeAnimation() {
    // Simple animation to show something happened
    if (lblModalStatusBadge != null) {
        FadeTransition fade = new FadeTransition(Duration.millis(300), lblModalStatusBadge);
        fade.setFromValue(1.0);
        fade.setToValue(0.5);
        fade.setCycleCount(2);
        fade.setAutoReverse(true);
        fade.play();
    }
}

@FXML
private void confirmAppointment() {
    if (currentAppointmentId == -1) return;
    
    // Check if already confirmed
    if ("Confirmed".equals(lblModalStatus.getText())) {
        showAlert("Info", "Appointment is already confirmed!");
        return;
    }
    
    updateAppointmentStatus("Confirmed", "Appointment confirmed successfully!");
}

@FXML
private void completeConsultation() {
    if (currentAppointmentId == -1) return;
    
    // Validate workflow: Can only complete confirmed appointments
    if (!"Confirmed".equals(lblModalStatus.getText())) {
        showAlert("Workflow Error", "Please confirm the appointment before completing the consultation.");
        return;
    }
    
    updateAppointmentStatus("Completed", "Consultation marked as completed!");
}

@FXML
private void cancelAppointment() {
    if (currentAppointmentId == -1) return;
    
    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
    alert.setTitle("Cancel Appointment");
    alert.setHeaderText("Confirm Cancellation");
    alert.setContentText("Are you sure you want to cancel this appointment? This action cannot be undone.");
    
    Optional<ButtonType> result = alert.showAndWait();
    if (result.isPresent() && result.get() == ButtonType.OK) {
        updateAppointmentStatus("Cancelled", "Appointment cancelled successfully!");
    }
}
private void updateAppointmentStatus(String newStatus, String successMessage) {
    if (currentAppointmentId == -1) {
        showAlert("Error", "No appointment selected!");
        return;
    }
    
    System.out.println("🔄 Updating appointment " + currentAppointmentId + " to status: " + newStatus);
    
    String sql = "UPDATE Appointments SET Status = ? WHERE AppointmentID = ?";
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setString(1, newStatus);
        stmt.setInt(2, currentAppointmentId);
        
        int rowsAffected = stmt.executeUpdate();
        
        if (rowsAffected > 0) {
            System.out.println("✅ Status updated successfully!");
            showAlert("Success", successMessage);
            
            // Update ALL status labels in modal
            updateModalStatusUI(newStatus);
            
            // Refresh dashboard data in real-time
            refreshDashboardAfterStatusChange();
        } else {
            showAlert("Error", "Failed to update appointment status.");
        }
        
    } catch (SQLException e) {
        e.printStackTrace();
        showAlert("Error", "Failed to update appointment status: " + e.getMessage());
    }
}

private void debugAppointmentStatus(int appointmentId) {
    String sql = "SELECT Status FROM Appointments WHERE AppointmentID = ?";
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setInt(1, appointmentId);
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            String currentStatus = rs.getString("Status");
            System.out.println("🔍 DEBUG: Appointment " + appointmentId + " current status: " + currentStatus);
        }
        
    } catch (SQLException e) {
        System.out.println("❌ DEBUG: Error checking status: " + e.getMessage());
    }
}

// ===== ENHANCED REAL-TIME MESSAGING =====
private Timeline messageRefreshTimeline;
private int lastMessageCount = 0;


private void setupTabChangeListener() {
    if (tabPaneAppointmentDetails != null) {
        tabPaneAppointmentDetails.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldTab, newTab) -> {
                if (newTab != null && newTab.getText().contains("Messages")) {
                    // Messages tab selected - start auto-refresh
                    startMessageRefresh();
                    System.out.println("🔔 Starting message auto-refresh");
                } else {
                    // Other tab selected - stop auto-refresh
                    stopMessageRefresh();
                    System.out.println("🔕 Stopping message auto-refresh");
                }
            }
        );
    }
}

private void startMessageRefresh() {
    stopMessageRefresh(); // Stop any existing timeline
    
    messageRefreshTimeline = new Timeline(new KeyFrame(Duration.seconds(2), e -> {
        checkForNewMessages();
    }));
    messageRefreshTimeline.setCycleCount(Timeline.INDEFINITE);
    messageRefreshTimeline.play();
}

private void stopMessageRefresh() {
    if (messageRefreshTimeline != null) {
        messageRefreshTimeline.stop();
        messageRefreshTimeline = null;
    }
}

private void checkForNewMessages() {
    if (currentAppointmentId == -1) return;
    
    List<Message> currentMessages = MessageService.getMessagesForAppointment(currentAppointmentId);
    int currentCount = currentMessages.size();
    
    // Check if new messages arrived
    if (currentCount > lastMessageCount) {
        System.out.println("🆕 New messages detected! Refreshing...");
        loadMessagesForAppointment();
        lastMessageCount = currentCount;
        
        // Show subtle notification
        showNewMessageNotification(currentCount - lastMessageCount);
    }
}

private void showNewMessageNotification(int newMessageCount) {
    if (newMessageCount > 0) {
        // Flash the messages tab
        Tab messagesTab = tabPaneAppointmentDetails.getTabs().get(3);
        messagesTab.setStyle("-fx-background-color: #dcf8c6;");
        
        Timeline flash = new Timeline(
            new KeyFrame(Duration.millis(300), e -> messagesTab.setStyle("")),
            new KeyFrame(Duration.millis(600), e -> messagesTab.setStyle("-fx-background-color: #dcf8c6;")),
            new KeyFrame(Duration.millis(900), e -> messagesTab.setStyle(""))
        );
        flash.play();
        
        System.out.println("💬 " + newMessageCount + " new message(s)");
    }
}
// Enhanced message display with status indicators
private void addMessageToUI(String messageText, String senderType, String senderName, 
                           LocalDateTime timestamp, boolean isRead) {
    HBox messageBubble = createMessageBubble(messageText, senderType, senderName, timestamp, isRead);
    messagesArea.getChildren().add(messageBubble);
}

private HBox createMessageBubble(String messageText, String senderType, String senderName, 
                                LocalDateTime timestamp, boolean isRead) {
    HBox messageContainer = new HBox();
    messageContainer.getStyleClass().add("message-container");
    
    VBox messageBubble = new VBox(5);
    messageBubble.getStyleClass().add("message-bubble");
    messageBubble.getStyleClass().add(senderType.equalsIgnoreCase("Doctor") ? "doctor-message" : "patient-message");
    
    // Message header (name and time)
    HBox messageHeader = new HBox(10);
    messageHeader.setAlignment(Pos.CENTER_LEFT);
    
    Label nameLabel = new Label(senderName);
    nameLabel.getStyleClass().add("message-sender");
    
    Label timeLabel = new Label(formatMessageTime(timestamp));
    timeLabel.getStyleClass().add("message-time");
    
    messageHeader.getChildren().addAll(nameLabel, timeLabel);
    
    // Message text
    Label textLabel = new Label(messageText);
    textLabel.getStyleClass().add("message-text");
    textLabel.setWrapText(true);
    textLabel.setMaxWidth(400);
    
    messageBubble.getChildren().addAll(messageHeader, textLabel);
    
    // Add status indicator for doctor messages
    if (senderType.equalsIgnoreCase("Doctor")) {
        HBox statusContainer = new HBox(5);
        statusContainer.setAlignment(Pos.CENTER_RIGHT);
        
        Label statusLabel = new Label(isRead ? "✓✓" : "✓");
        statusLabel.getStyleClass().add("message-status");
        statusLabel.getStyleClass().add(isRead ? "message-read" : "message-sent");
        
        statusContainer.getChildren().add(statusLabel);
        messageBubble.getChildren().add(statusContainer);
    }
    
    // === ADD CONTEXT MENU FOR DOCTOR MESSAGES ===
    // MOVED THIS BEFORE THE ALIGNMENT AND RETURN
    if (senderType.equalsIgnoreCase("Doctor")) {
        setupMessageContextMenu(messageContainer, messageBubble, messageText, timestamp);
    }
    
    // Alignment: Doctor messages on right, Patient on left
    if (senderType.equalsIgnoreCase("Doctor")) {
        messageContainer.setAlignment(Pos.CENTER_RIGHT);
        HBox.setHgrow(messageContainer, Priority.ALWAYS);
    } else {
        messageContainer.setAlignment(Pos.CENTER_LEFT);
    }
    
    messageContainer.getChildren().add(messageBubble);
    return messageContainer; // ONLY ONE RETURN STATEMENT AT THE END
}
private void updateMessageInDatabase(String originalText, String newText, LocalDateTime timestamp) {
    String sql = "UPDATE Messages SET MessageText = ? WHERE MessageText = ? AND CreatedAt = ? AND SenderType = 'Doctor'";
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setString(1, newText);
        stmt.setString(2, originalText);
        stmt.setTimestamp(3, Timestamp.valueOf(timestamp));
        
        stmt.executeUpdate();
        
    } catch (SQLException e) {
        e.printStackTrace();
        showAlert("Error", "Failed to update message in database.");
    }
}

private void deleteMessageFromDatabase(LocalDateTime timestamp) {
    String sql = "DELETE FROM Messages WHERE CreatedAt = ? AND SenderType = 'Doctor'";
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setTimestamp(1, Timestamp.valueOf(timestamp));
        stmt.executeUpdate();
        
    } catch (SQLException e) {
        e.printStackTrace();
        showAlert("Error", "Failed to delete message from database.");
    }
}
private void deleteMessage(HBox messageContainer, LocalDateTime timestamp) {
    Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
    confirmAlert.setTitle("Delete Message");
    confirmAlert.setHeaderText("Delete this message?");
    confirmAlert.setContentText("This action cannot be undone. The message will be removed from the conversation.");
    
    Optional<ButtonType> result = confirmAlert.showAndWait();
    if (result.isPresent() && result.get() == ButtonType.OK) {
        // Remove from UI
        VBox messagesArea = (VBox) messageContainer.getParent();
        messagesArea.getChildren().remove(messageContainer);
        
        // Remove from database
        deleteMessageFromDatabase(timestamp);
       showAlert("Success", "Message deleted successfully!");
    }
}

private void editMessage(VBox messageBubble, String originalText, LocalDateTime timestamp) {
    // Create edit dialog
    Dialog<String> editDialog = new Dialog<>();
    editDialog.setTitle("Edit Message");
    editDialog.setHeaderText("Edit your message:");
    
    // Set button types
    ButtonType saveButton = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
    editDialog.getDialogPane().getButtonTypes().addAll(saveButton, ButtonType.CANCEL);
    
    // Create text area with original message
    TextArea editArea = new TextArea(originalText);
    editArea.setPrefSize(400, 200);
    editArea.setWrapText(true);
    
    editDialog.getDialogPane().setContent(editArea);
    
    // Convert result when save is clicked
    editDialog.setResultConverter(dialogButton -> {
        if (dialogButton == saveButton) {
            return editArea.getText().trim();
        }
        return null;
    });
    
    Optional<String> result = editDialog.showAndWait();
    result.ifPresent(newText -> {
        if (!newText.isEmpty() && !newText.equals(originalText)) {
            updateMessageInUI(messageBubble, newText);
            updateMessageInDatabase(originalText, newText, timestamp);
           showAlert("Success", "Message updated successfully!");
        }
    });
}

private void updateMessageInUI(VBox messageBubble, String newText) {
    // Find the message text label and update it
    for (Node node : messageBubble.getChildren()) {
        if (node instanceof Label) {
            Label label = (Label) node;
            if (label.getStyleClass().contains("message-text")) {
                label.setText(newText);
                break;
            }
        }
    }
}
// === MESSAGE CONTEXT MENU METHODS ===
private void setupMessageContextMenu(HBox messageContainer, VBox messageBubble, String messageText, LocalDateTime timestamp) {
    ContextMenu contextMenu = new ContextMenu();
    contextMenu.setStyle("-fx-font-size: 13px; -fx-padding: 4px;");
    
    MenuItem editMessage = new MenuItem("✏ Edit Message");
    MenuItem deleteMessage = new MenuItem("🗑 Delete Message");
    
    // Style menu items
    String menuStyle = "-fx-padding: 10 15; -fx-cursor: hand; -fx-font-size: 13px;";
    editMessage.setStyle(menuStyle);
    deleteMessage.setStyle(menuStyle + " -fx-text-fill: #dc2626;");
    
    // Add event handlers
    editMessage.setOnAction(e -> editMessage(messageBubble, messageText, timestamp));
    deleteMessage.setOnAction(e -> deleteMessage(messageContainer, timestamp));
    
    contextMenu.getItems().addAll(editMessage, deleteMessage);
    
    // === FIX: Attach to BOTH container and bubble ===
    messageContainer.setOnContextMenuRequested(e -> {
        System.out.println("🎯 Right-click detected on message!"); // Debug
        contextMenu.show(messageContainer, e.getScreenX(), e.getScreenY());
        e.consume();
    });
    
    messageBubble.setOnContextMenuRequested(e -> {
        System.out.println("🎯 Right-click detected on bubble!"); // Debug
        contextMenu.show(messageBubble, e.getScreenX(), e.getScreenY());
        e.consume();
    });
    
    // Close menu when clicking elsewhere
    messageContainer.setOnMouseClicked(e -> {
        if (e.getButton() != javafx.scene.input.MouseButton.SECONDARY) {
            contextMenu.hide();
        }
    });
}
private void updateMessageTabCounter(int messageCount) {
    Tab messagesTab = tabPaneAppointmentDetails.getTabs().get(3);
    if (messageCount > 0) {
        messagesTab.setText("💬 Messages (" + messageCount + ")");
    } else {
        messagesTab.setText("💬 Messages");
    }
}
// ===== MODAL ACTION METHODS =====

@FXML
private void startConsultationFromModal() {
    if (currentAppointmentId != -1) {
        startConsultation(currentAppointmentId);
    }
}

@FXML
private void sendMessageToPatient() {
    showAlert("Send Message", "Messaging system will be implemented in Phase 2");
}

    private void loadMedicalAlerts() {
    // This feature removed in redesign - using focus cards instead
    System.out.println("✅ Medical alerts panel removed - using focus cards instead");
}
    
    // ===== MESSAGING SYSTEM METHODS =====
private void initializeMessagingSystem() {
    // Setup message input listener
    txtMessageInput.textProperty().addListener((obs, oldVal, newVal) -> {
        if (newVal != null && !newVal.trim().isEmpty()) {
            btnSendMessage.setDisable(false);
        } else {
            btnSendMessage.setDisable(true);
        }
    });
    
    // Enter key to send message
    txtMessageInput.setOnKeyPressed(event -> {
        if (event.getCode() == KeyCode.ENTER && !event.isShiftDown()) {
            event.consume();
            sendMessage();
        }
    });
}

@FXML
private void sendMessage() {
    String messageText = txtMessageInput.getText().trim();
    if (messageText.isEmpty() || currentAppointmentId == -1) return;
    
    // Send to Messages table (for doctor's chat view)
    boolean doctorSuccess = MessageService.sendMessage(
        currentAppointmentId,
        currentDoctor.getDoctorID(),
        "Doctor",
        messageText,
        "Text",
        null
    );
    
    // Also send to PatientMessages table (for patient dashboard)
    boolean patientSuccess = sendMessageToPatientMessages(currentAppointmentId, messageText);
    
    if (doctorSuccess || patientSuccess) {
        // Add message to UI
        addMessageToUI(messageText, "Doctor", currentDoctor.getFullName(), LocalDateTime.now());
        
        // Clear input
        txtMessageInput.clear();
        btnSendMessage.setDisable(true);
        
        // Scroll to bottom
        scrollMessagesToBottom();
        
        System.out.println("✅ Message sent to both systems");
    } else {
        showAlert("Error", "Failed to send message. Please try again.");
    }
}

// UPDATED METHOD: Send to PatientMessages
private boolean sendMessageToPatientMessages(int appointmentId, String messageText) {
    String sql = """
        INSERT INTO PatientMessages (PatientID, DoctorID, DoctorName, MessageText, MessageType, IsRead) 
        SELECT a.PatientID, ?, ?, ?, 'General', 0
        FROM Appointments a 
        WHERE a.AppointmentID = ?
        """;
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setInt(1, currentDoctor.getDoctorID());
        stmt.setString(2, currentDoctor.getFullName());
        stmt.setString(3, messageText);
        stmt.setInt(4, appointmentId);
        
        return stmt.executeUpdate() > 0;
        
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}



// NEW METHOD: Send message to PatientMessages table
private boolean sendMessageToPatientMessages(int patientId, int doctorId, String doctorName, 
                                           String messageText, String messageType) {
    String sql = """
        INSERT INTO PatientMessages (PatientID, DoctorID, DoctorName, MessageText, MessageType, IsRead) 
        VALUES (?, ?, ?, ?, ?, 0)
        """;
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setInt(1, patientId);
        stmt.setInt(2, doctorId);
        stmt.setString(3, doctorName);
        stmt.setString(4, messageText);
        stmt.setString(5, messageType);
        
        return stmt.executeUpdate() > 0;
        
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}
private void loadMessagesForAppointment() {
    if (currentAppointmentId == -1) return;
    
    messagesArea.getChildren().clear();
    
    // Load from Messages table (doctor's existing system)
    List<Message> messages = MessageService.getMessagesForAppointment(currentAppointmentId);
    
    for (Message message : messages) {
        addMessageToUI(
            message.getMessageText(),
            message.getSenderType(),
            message.getSenderName(),
            message.getCreatedAt()
        );
    }
    
    // ALSO load from PatientMessages table
    loadPatientMessagesForAppointment(currentAppointmentId);
    
    // Mark messages as read
    MessageService.markMessagesAsRead(currentAppointmentId, "Doctor");
    
    // Scroll to bottom
    scrollMessagesToBottom();
    
    // Load quick templates
    loadQuickTemplates();
}

// NEW SIMPLE METHOD: Load from PatientMessages table
private void loadPatientMessagesForAppointment(int appointmentId) {
    String sql = """
        SELECT pm.DoctorName, pm.MessageText, pm.CreatedAt 
        FROM PatientMessages pm
        INNER JOIN Appointments a ON pm.PatientID = a.PatientID
        WHERE a.AppointmentID = ? AND pm.DoctorID = ?
        ORDER BY pm.CreatedAt ASC
        """;
        
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setInt(1, appointmentId);
        stmt.setInt(2, currentDoctor.getDoctorID());
        ResultSet rs = stmt.executeQuery();
        
        while (rs.next()) {
            // Add these messages to the UI as doctor messages
            addMessageToUI(
                rs.getString("MessageText"),
                "Doctor",
                rs.getString("DoctorName"),
                rs.getTimestamp("CreatedAt").toLocalDateTime()
            );
        }
        
    } catch (SQLException e) {
        e.printStackTrace();
    }
}

// Helper class to combine messages
private static class CombinedMessage {
    private String messageText;
    private String senderType;
    private String senderName;
    private LocalDateTime createdAt;
    
    public CombinedMessage(String messageText, String senderType, String senderName, LocalDateTime createdAt) {
        this.messageText = messageText;
        this.senderType = senderType;
        this.senderName = senderName;
        this.createdAt = createdAt;
    }
    
    // Getters
    public String getMessageText() { return messageText; }
    public String getSenderType() { return senderType; }
    public String getSenderName() { return senderName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}

private void addMessageToUI(String messageText, String senderType, String senderName, LocalDateTime timestamp) {
    HBox messageBubble = createMessageBubble(messageText, senderType, senderName, timestamp);
    messagesArea.getChildren().add(messageBubble);
}

private HBox createMessageBubble(String messageText, String senderType, String senderName, LocalDateTime timestamp) {
    HBox messageContainer = new HBox();
    messageContainer.getStyleClass().add("message-container");
    
    VBox messageBubble = new VBox(5);
    messageBubble.getStyleClass().add("message-bubble");
    messageBubble.getStyleClass().add(senderType.equalsIgnoreCase("Doctor") ? "doctor-message" : "patient-message");
    
    // Message header (name and time)
    HBox messageHeader = new HBox(10);
    messageHeader.setAlignment(Pos.CENTER_LEFT);
    
    Label nameLabel = new Label(senderName);
    nameLabel.getStyleClass().add("message-sender");
    
    Label timeLabel = new Label(formatMessageTime(timestamp));
    timeLabel.getStyleClass().add("message-time");
    
    messageHeader.getChildren().addAll(nameLabel, timeLabel);
    
    // Message text
    Label textLabel = new Label(messageText);
    textLabel.getStyleClass().add("message-text");
    textLabel.setWrapText(true);
    textLabel.setMaxWidth(400);
    
    messageBubble.getChildren().addAll(messageHeader, textLabel);
    // In createMessageBubble method, after the context menu setup:
if (senderType.equalsIgnoreCase("Doctor")) {
    setupMessageContextMenu(messageContainer, messageBubble, messageText, timestamp);
    System.out.println("✅ Context menu setup for doctor message: " + messageText.substring(0, Math.min(20, messageText.length())));
}
    // Alignment: Doctor messages on right, Patient on left
    if (senderType.equalsIgnoreCase("Doctor")) {
        messageContainer.setAlignment(Pos.CENTER_RIGHT);
        HBox.setHgrow(messageContainer, Priority.ALWAYS);
    } else {
        messageContainer.setAlignment(Pos.CENTER_LEFT);
    }
    
    messageContainer.getChildren().add(messageBubble);
    return messageContainer;
}


private String formatMessageTime(LocalDateTime timestamp) {
    LocalDateTime now = LocalDateTime.now();
    LocalDate timestampDate = timestamp.toLocalDate();
    LocalDate nowDate = now.toLocalDate();
    
    if (timestampDate.equals(nowDate)) {
        // Today - show time only
        return timestamp.format(DateTimeFormatter.ofPattern("h:mm a"));
    } else if (timestampDate.equals(nowDate.minusDays(1))) {
        // Yesterday
        return "Yesterday";
    } else if (timestampDate.isAfter(nowDate.minusDays(7))) {
        // Within last week - show day name
        return timestamp.format(DateTimeFormatter.ofPattern("EEEE"));
    } else {
        // Older - show date
        return timestamp.format(DateTimeFormatter.ofPattern("MMM d"));
    }
}

private void scrollMessagesToBottom() {
    Platform.runLater(() -> {
        messagesScrollPane.setVvalue(1.0);
    });
}

@FXML
private void showTemplatesPopup() {
    List<MessageTemplate> templates = MessageService.getTemplatesForDoctor(currentDoctor.getDoctorID());
    
    // Show templates in quick select area
    quickTemplatesContainer.getChildren().clear();
    
    for (MessageTemplate template : templates) {
        Button templateBtn = new Button(template.getTemplateName());
        templateBtn.getStyleClass().add("template-quick-btn");
        templateBtn.setOnAction(e -> {
            txtMessageInput.setText(template.getTemplateText());
            templateQuickSelect.setVisible(false);
            txtMessageInput.requestFocus();
        });
        quickTemplatesContainer.getChildren().add(templateBtn);
    }
    
    templateQuickSelect.setVisible(true);
}

@FXML
private void hideTemplates() {
    templateQuickSelect.setVisible(false);
}

@FXML
private void openAttachment() {
    // File attachment functionality
    FileChooser fileChooser = new FileChooser();
    fileChooser.setTitle("Select File to Send");
    fileChooser.getExtensionFilters().addAll(
        new FileChooser.ExtensionFilter("Images", ".png", ".jpg", ".jpeg", ".gif"),
        new FileChooser.ExtensionFilter("Documents", ".pdf", ".doc", ".docx", ".txt"),
        new FileChooser.ExtensionFilter("All Files", ".")
    );
    
    File selectedFile = fileChooser.showOpenDialog(null);
    if (selectedFile != null) {
        // For now, just send file path as message
        String message = "📎 File: " + selectedFile.getName();
        txtMessageInput.setText(message);
    }
}

@FXML
private void startVoiceCall() {
    showAlert("Voice Call", "Voice call functionality will be implemented in Phase 4");
}

@FXML
private void toggleEmojiPicker() {
    showAlert("Emoji Picker", "Emoji picker will be implemented in Phase 4");
}

private void loadQuickTemplates() {
    // Load 3 most used templates for quick access
    List<MessageTemplate> templates = MessageService.getTemplatesForDoctor(currentDoctor.getDoctorID());
    if (templates.size() > 3) {
        templates = templates.subList(0, 3);
    }
    
    quickTemplatesContainer.getChildren().clear();
    
    for (MessageTemplate template : templates) {
        Button templateBtn = new Button(template.getTemplateName());
        templateBtn.getStyleClass().add("template-quick-btn");
        templateBtn.setOnAction(e -> {
            txtMessageInput.setText(template.getTemplateText());
            txtMessageInput.requestFocus();
        });
        quickTemplatesContainer.getChildren().add(templateBtn);
    }
}

// Update chat header when appointment is selected
private void updateChatHeader(String patientName, String appointmentInfo) {
    if (lblChatPatientName != null) {
        lblChatPatientName.setText("Chat with " + patientName);
    }
    if (lblChatAppointmentInfo != null) {
        lblChatAppointmentInfo.setText(appointmentInfo);
    }
}

 private void setupModalPatientPhoto(String photoPath, String patientName) {
    double diameter = 100;
    
    // Set initials first
    if (lblModalPatientInitials != null) {
        lblModalPatientInitials.setText(getInitials(patientName));
        lblModalPatientInitials.setVisible(true);
    }
    
    // Load image if available
    if (photoPath != null && !photoPath.trim().isEmpty()) {
        File imageFile = new File(photoPath);
        loadCircularProfileImage(imgModalPatientPhoto, imageFile, lblModalPatientInitials, diameter);
    } else {
        imgModalPatientPhoto.setImage(null);
        imgModalPatientPhoto.setClip(null);
    }
}
private void setupFallbackAvatar(String patientName) {
    imgModalPatientPhoto.setImage(null);
    lblModalPatientInitials.setText(getInitials(patientName));
    lblModalPatientInitials.setVisible(true);
    
    // Remove any existing clip
    imgModalPatientPhoto.setClip(null);
}
 
   // Appointment Card Inner Class - COMPLETE REDESIGN
private class AppointmentCard extends VBox {
    public AppointmentCard(int appointmentId, String patientName, String timeSlot, 
                          String status, String complaint, String gender, String profilePhoto) {
        getStyleClass().add("appointment-card");
        setPrefSize(280, 200); // Increased height
        setMinSize(280, 200);
        setMaxSize(280, 200);
        setPadding(new Insets(15));
        setSpacing(10);
        setAlignment(Pos.TOP_LEFT);
        
        // === 1. TOP SECTION: Patient Info ===
        HBox topSection = new HBox(10);
        topSection.setAlignment(Pos.CENTER_LEFT);
        topSection.setMaxWidth(Double.MAX_VALUE);
        
        // Avatar
        StackPane avatar = createSmallAvatar(patientName, gender, profilePhoto);
        
        // Patient details
        VBox patientDetails = new VBox(3);
        patientDetails.setAlignment(Pos.CENTER_LEFT);
        
        Label nameLabel = new Label(patientName);
        nameLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
        nameLabel.setMaxWidth(150);
        nameLabel.setWrapText(true);
        
        Label genderLabel = new Label(gender != null ? gender : "Unknown");
        genderLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");
        
        patientDetails.getChildren().addAll(nameLabel, genderLabel);
        topSection.getChildren().addAll(avatar, patientDetails);
        
        // === 2. MIDDLE SECTION: Appointment Details ===
        VBox middleSection = new VBox(8);
        middleSection.setAlignment(Pos.CENTER_LEFT);
        VBox.setVgrow(middleSection, Priority.ALWAYS); // This makes it expand
        
        // Time
        Label timeLabel = new Label("⏰ " + formatTime(timeSlot));
        timeLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b; -fx-font-weight: 600;");
        
        // Status
        Label statusLabel = new Label(status);
        statusLabel.setStyle("-fx-background-color: " + getStatusColor(status) + "; " +
                           "-fx-text-fill: white; -fx-padding: 4 12; " +
                           "-fx-background-radius: 12; -fx-font-size: 11px;");
        statusLabel.setMaxWidth(Double.MAX_VALUE);
        statusLabel.setAlignment(Pos.CENTER);
        
        // Complaint
        Label complaintLabel = new Label(complaint != null && !complaint.isEmpty() ? complaint : "Regular checkup");
        complaintLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #475569; -fx-wrap-text: true;");
        complaintLabel.setMaxWidth(250);
        complaintLabel.setPrefHeight(35);
        
        middleSection.getChildren().addAll(timeLabel, statusLabel, complaintLabel);
        
        // === 3. BOTTOM SECTION: Buttons - FORCE TO BOTTOM ===
        HBox buttonSection = new HBox(8);
        buttonSection.setAlignment(Pos.CENTER);
        buttonSection.setPadding(new Insets(5, 0, 0, 0));
        buttonSection.setMaxWidth(Double.MAX_VALUE);
        
        Button viewBtn = createButton("View Details", "#1e40af", appointmentId, true);
        Button consultBtn = createButton("Start Consult", "#10b981", appointmentId, false);
        
        buttonSection.getChildren().addAll(viewBtn, consultBtn);
        
        // === FINAL LAYOUT ===
        getChildren().addAll(topSection, middleSection, buttonSection);
        
        // Force layout to use all space
        VBox.setVgrow(middleSection, Priority.ALWAYS);
        
        // Hover effects
        setupHoverEffects();
    }
    
    private StackPane createSmallAvatar(String patientName, String gender, String profilePhoto) {
        StackPane avatar = new StackPane();
        avatar.setPrefSize(40, 40);
        avatar.setMinSize(40, 40);
        
        Circle bg = new Circle(20);
        bg.setFill(getGenderColor(gender));
        
        ImageView imageView = new ImageView();
        imageView.setFitWidth(40);
        imageView.setFitHeight(40);
        imageView.setPreserveRatio(false);
        
        Label initials = new Label(getInitials(patientName));
        initials.setStyle("-fx-text-fill: white; -fx-font-size: 12px; -fx-font-weight: bold;");
        
        File photoFile = (profilePhoto != null && !profilePhoto.isEmpty()) ? new File(profilePhoto) : null;
        loadSmallCircularProfileImage(imageView, photoFile, initials, 40);
        
        avatar.getChildren().addAll(bg, imageView, initials);
        return avatar;
    }
    
    private Button createButton(String text, String color, int appointmentId, boolean isViewBtn) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: " + color + "; " +
                   "-fx-text-fill: white; -fx-font-size: 11px; " +
                   "-fx-font-weight: bold; -fx-padding: 8 12; " +
                   "-fx-background-radius: 6; -fx-cursor: hand;");
        btn.setPrefSize(110, 32);
        btn.setMinSize(110, 32);
        btn.setMaxSize(110, 32);
        
        if (isViewBtn) {
            btn.setOnAction(e -> openAppointmentDetails(appointmentId));
        } else {
            btn.setOnAction(e -> startConsultation(appointmentId));
        }
        
        // Hover effect
        btn.setOnMouseEntered(e -> {
            String darkerColor = color.equals("#1e40af") ? "#1e3a8a" : "#059669";
            btn.setStyle("-fx-background-color: " + darkerColor + "; " +
                       "-fx-text-fill: white; -fx-font-size: 11px; " +
                       "-fx-font-weight: bold; -fx-padding: 8 12; " +
                       "-fx-background-radius: 6; -fx-cursor: hand;");
        });
        
        btn.setOnMouseExited(e -> {
            btn.setStyle("-fx-background-color: " + color + "; " +
                       "-fx-text-fill: white; -fx-font-size: 11px; " +
                       "-fx-font-weight: bold; -fx-padding: 8 12; " +
                       "-fx-background-radius: 6; -fx-cursor: hand;");
        });
        
        return btn;
    }
    
    private void setupHoverEffects() {
        setOnMouseEntered(e -> {
            setStyle("-fx-background-color: #f0f4ff; -fx-border-color: #1e40af; -fx-border-width: 1;");
            stopAutoScroll();
        });
        setOnMouseExited(e -> {
            setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0; -fx-border-width: 1;");
            startAutoScroll();
        });
    }
    
    private String getStatusColor(String status) {
        return switch (status.toLowerCase()) {
            case "completed" -> "#10b981";
            case "pending" -> "#f59e0b";
            case "urgent" -> "#ef4444";
            case "confirmed" -> "#3b82f6";
            default -> "#64748b";
        };
    }
    
    private String formatTime(String timeSlot) {
        return (timeSlot == null || timeSlot.equals("Time not set")) ? "Time not set" : timeSlot;
    }
}
    private VBox createTodaysPatientCard(ResultSet rs) throws SQLException {
        VBox card = new VBox(5);
        card.getStyleClass().add("todays-patient-card");
        card.setPadding(new Insets(10));
        
        HBox header = new HBox(8);
        header.setAlignment(Pos.CENTER_LEFT);
        
        // Avatar with gender-based color
        Circle avatar = new Circle(20);
        avatar.setFill(getGenderColor(rs.getString("Gender")));
        
        VBox info = new VBox(2);
        Label name = new Label(rs.getString("Username"));
        name.getStyleClass().add("patient-name-small");
        
        String timeSlot = rs.getString("TimeSlot");
        if (timeSlot == null) timeSlot = "Time not set";
        
        Label details = new Label(timeSlot + " • " + rs.getString("Status"));
        details.getStyleClass().add("patient-details");
        
        info.getChildren().addAll(name, details);
        header.getChildren().addAll(avatar, info);
        
        card.getChildren().addAll(header);
        return card;
    }

    private HBox createAlertItem(ResultSet rs) throws SQLException {
        HBox alert = new HBox(10);
        alert.setAlignment(Pos.CENTER_LEFT);
        alert.setPadding(new Insets(8));
        alert.getStyleClass().add("alert-item");
        
        Label icon = new Label("⚠");
        VBox content = new VBox(2);
        
        Label type = new Label(rs.getString("InsightType"));
        type.getStyleClass().add("alert-type");
        
        Label message = new Label(rs.getString("Message"));
        message.getStyleClass().add("alert-message");
        message.setWrapText(true);
        
        content.getChildren().addAll(type, message);
        alert.getChildren().addAll(icon, content);
        
        return alert;
    }

    // Utility methods
    private Color getGenderColor(String gender) {
        if ("Male".equalsIgnoreCase(gender)) {
            return Color.web("#3b82f6");
        } else if ("Female".equalsIgnoreCase(gender)) {
            return Color.web("#ec4899");
        } else {
            return Color.web("#64748b");
        }
    }
    
    private String calculateAgeFromDB(Date dateOfBirth) {
        // Simplified - you'll need to implement proper age calculation
        return "Adult";
    }
    
    private Doctor getCurrentDoctorFromSession() {
        int doctorId = Session.getLinkedId();
        
        String sql = "SELECT * FROM Doctors WHERE DoctorID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, doctorId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return new Doctor(
                    rs.getInt("DoctorID"),
                    rs.getString("FullName"), 
                    rs.getString("Specialty"),
                    rs.getString("Phone"),
                    rs.getString("Email"),
                    rs.getString("Availability")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return new Doctor(1, "Dr. Sana", "General Medicine", "", "", "");
    }

    // ===== FIXED SIDEBAR TOGGLE =====
   
@FXML
private void toggleSidebar() {
    sidebarVisible = !sidebarVisible;
    System.out.println("Hamburger clicked → sidebarVisible = " + sidebarVisible);

    TranslateTransition slide = new TranslateTransition(Duration.millis(300), sidebarContent);
    FadeTransition fade = new FadeTransition(Duration.millis(300), sidebarBackdrop);

    if (sidebarVisible) {
        sidebarContent.setVisible(true);
        sidebarContent.setManaged(true);
        sidebarBackdrop.setVisible(true);
        sidebarBackdrop.setManaged(true);

        // bring above all other layers
        sidebarBackdrop.toFront();
        sidebarContent.toFront();

        // reset starting points
        sidebarContent.setTranslateX(-250);
        slide.setFromX(-250);
        slide.setToX(0);

        fade.setFromValue(0);
        fade.setToValue(1);

        slide.play();
        fade.play();
    } else {
        slide.setFromX(0);
        slide.setToX(-250);
        fade.setFromValue(1);
        fade.setToValue(0);

        slide.setOnFinished(e -> {
            sidebarContent.setVisible(false);
            sidebarContent.setManaged(false);
            sidebarBackdrop.setVisible(false);
            sidebarBackdrop.setManaged(false);
        });

        slide.play();
        fade.play();
    }
}

// === SIMPLE LIGHT/DARK THEME ===
private String[] themes = {"theme-light", "theme-dark"};
private int currentThemeIndex = 0;

private void initializeThemeSystem() {
    // Apply initial theme
    applyTheme(themes[currentThemeIndex]);
    updateThemeToggleButton();
}

@FXML
private void toggleTheme() {
    currentThemeIndex = (currentThemeIndex + 1) % themes.length;
    applyTheme(themes[currentThemeIndex]);
    updateThemeToggleButton();
    
    // Refresh UI components to apply theme changes
    refreshUIForTheme();
}

private void applyTheme(String theme) {
    // Remove all theme classes first
    mainContainer.getStyleClass().removeAll("theme-light", "theme-dark", "theme-blue", "theme-clean", "theme-professional");
    
    // Add the selected theme
    mainContainer.getStyleClass().add(theme);
    
    // Also apply to modal overlay if open
    if (modalOverlay.isVisible()) {
        modalOverlay.getStyleClass().removeAll("theme-light", "theme-dark", "theme-blue", "theme-clean", "theme-professional");
        modalOverlay.getStyleClass().add(theme);
    }
}

private void updateThemeToggleButton() {
    String[] themeIcons = {"☀", "🌙"};
    btnThemeToggle.setText(themeIcons[currentThemeIndex]);
}

private void refreshUIForTheme() {
    // Refresh components that might need theme updates
    if (fullScheduleView.isVisible()) {
        loadFullSchedule(); // This will refresh the analytics dashboard
    }
    
    // Refresh appointment cards if carousel is visible
    if (appointmentsCarousel.getChildren().size() > 0) {
        createAppointmentCarousel();
    }
    
    // Refresh patient cards if patients view is visible
    if (allPatientsView.isVisible()) {
        loadAllPatients();
    }
}

@FXML
private void showNotificationsPopup() {
    debugNotifications(); // Keep this for now
    
    // Create the main container
    VBox popupContent = new VBox();
    popupContent.setStyle("-fx-background-color: white;");
    
    // Header
    HBox header = new HBox(10);
    header.setAlignment(Pos.CENTER_LEFT);
    header.setPadding(new Insets(15, 20, 15, 20));
    header.setStyle("-fx-background-color: #f8fafc; -fx-background-radius: 12 12 0 0;");
    
    Label title = new Label("🔔 Notifications");
    title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
    
    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);
    
    // Get counts
    Map<String, Integer> counts = getNotificationCounts();
    String countText = counts.get("total") + " total";
    if (counts.get("new") > 0) countText += " • " + counts.get("new") + " new";
    if (counts.get("cancelled") > 0) countText += " • " + counts.get("cancelled") + " cancelled";
    
    Label countLabel = new Label(countText);
    countLabel.setStyle("-fx-text-fill: #64748b; -fx-font-weight: 600;");
    
    header.getChildren().addAll(title, spacer, countLabel);
    
    // NOTIFICATIONS LIST - THIS IS THE KEY FIX
    VBox notificationsList = new VBox();
    notificationsList.setPadding(new Insets(10));
    
    // LOAD NOTIFICATIONS DIRECTLY
    loadEnhancedNotifications(notificationsList);
    
    // Scroll pane
    ScrollPane scrollPane = new ScrollPane(notificationsList);
    scrollPane.setFitToWidth(true);
    scrollPane.setStyle("-fx-background: transparent; -fx-border-color: transparent;");
    scrollPane.setVvalue(0);
    scrollPane.setPrefHeight(300);
    
    // Footer
    HBox footer = new HBox(10);
    footer.setAlignment(Pos.CENTER_RIGHT);
    footer.setPadding(new Insets(10, 20, 10, 20));
    footer.setStyle("-fx-background-color: #f8fafc; -fx-background-radius: 0 0 12 12;");
    
    Button markReadBtn = new Button("Mark All Read");
    markReadBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #2563eb; -fx-font-weight: 600; -fx-cursor: hand;");
    markReadBtn.setOnAction(e -> {
        markAllNotificationsAsRead();
        // Close popup by getting stage
        Stage stage = (Stage) markReadBtn.getScene().getWindow();
        stage.close();
    });
    
    footer.getChildren().addAll(markReadBtn);
    
    // Assemble everything
    popupContent.getChildren().addAll(header, scrollPane, footer);
    
    // Show popup - USE YOUR EXISTING POPUP CODE
    StackPane popupContainer = new StackPane(popupContent);
    popupContainer.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.15), 15, 0, 0, 5);");

    Scene popupScene = new Scene(popupContainer, 350, 400);
    Stage popupStage = new Stage();
    popupStage.initStyle(StageStyle.UTILITY);
    popupStage.initModality(Modality.NONE);
    popupStage.setScene(popupScene);

    // Position near notification button
    Point2D location = btnNotifications.localToScreen(0, 0);
    popupStage.setX(location.getX() - 280);
    popupStage.setY(location.getY() + 50);

    popupStage.show();
}
private void markAllNotificationsAsRead() {
    String sql = "UPDATE Notifications SET IsRead = 1 WHERE DoctorID = ? AND IsRead = 0";
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setInt(1, currentDoctor.getDoctorID());
        stmt.executeUpdate();
        
        // Refresh UI
        loadNotifications();
        
    } catch (SQLException e) {
        e.printStackTrace();
    }
}
private void markNotificationAsRead(HBox notificationItem) {
    // Extract notification ID from the item and mark as read
    // For now, just remove from UI
    ((VBox) notificationItem.getParent()).getChildren().remove(notificationItem);
    updateNotificationBadge();
}
  private void loadEnhancedNotifications(VBox notificationsList) {
    notificationsList.getChildren().clear(); // Clear first
    
    String sql = "SELECT Title, Message, NotificationType, CreatedAt FROM Notifications WHERE DoctorID = ? AND IsRead = 0 ORDER BY CreatedAt DESC";
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setInt(1, currentDoctor.getDoctorID());
        ResultSet rs = stmt.executeQuery();
        
        boolean hasNotifications = false;
        while (rs.next()) {
            hasNotifications = true;
            HBox notificationItem = createEnhancedNotificationItem(
                rs.getString("NotificationType"),
                rs.getString("Title"), 
                rs.getString("Message"),
                rs.getTimestamp("CreatedAt").toLocalDateTime()
            );
            notificationsList.getChildren().add(notificationItem);
        }
        
        if (!hasNotifications) {
            Label emptyLabel = new Label("No new notifications");
            emptyLabel.setStyle("-fx-text-fill: #64748b; -fx-font-style: italic; -fx-padding: 30 20; -fx-alignment: center;");
            notificationsList.getChildren().add(emptyLabel);
        }
        
    } catch (SQLException e) {
        e.printStackTrace();
        Label errorLabel = new Label("Error loading notifications");
        errorLabel.setStyle("-fx-text-fill: #ef4444; -fx-padding: 20; -fx-alignment: center;");
        notificationsList.getChildren().add(errorLabel);
    }
}

private HBox createEnhancedNotificationItem(String type, String title, String message, LocalDateTime timestamp) {
    HBox item = new HBox(12);
    item.setPadding(new Insets(12, 15, 12, 15));
    item.setStyle("-fx-border-color: #e2e8f0; -fx-border-width: 0 0 1 0; -fx-background-color: transparent; -fx-cursor: hand;");
    
    // Type icon with color coding
    Label iconLabel = new Label();
    if ("new_appointment".equals(type)) {
        iconLabel.setText("➕");
        iconLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #10b981;");
    } else {
        iconLabel.setText("❌");
        iconLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #ef4444;");
    }
    
    VBox content = new VBox(3);
    
    Label titleLabel = new Label(title);
    titleLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #1e293b; -fx-font-size: 13px;");
    
    Label messageLabel = new Label(message);
    messageLabel.setStyle("-fx-text-fill: #475569; -fx-font-size: 12px; -fx-wrap-text: true;");
    
    String timeText = formatNotificationTime(timestamp);
    Label timeLabel = new Label(timeText);
    timeLabel.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 10px;");
    
    content.getChildren().addAll(titleLabel, messageLabel, timeLabel);
    
    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);
    
    item.getChildren().addAll(iconLabel, content, spacer);
    
    // Hover effects
    item.setOnMouseEntered(e -> item.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-width: 0 0 1 0;"));
    item.setOnMouseExited(e -> item.setStyle("-fx-background-color: transparent; -fx-border-color: #e2e8f0; -fx-border-width: 0 0 1 0;"));
    
    item.setOnMouseClicked(e -> markNotificationAsRead(item));
    
    return item;
}
  // ===== MODERN VIEW INITIALIZATION METHODS =====

private void initializeFullScheduleView() {
   
}
private void initializeAllPatientsView() {
    // Setup filter combobox
    cbPatientFilter.getItems().addAll("All Patients", "Recent", "Active", "Follow-up", "New");
    cbPatientFilter.setValue("All Patients");
    
    // Setup search functionality
    txtPatientSearch.textProperty().addListener((obs, oldVal, newVal) -> {
        filterPatients();
    });
    
    loadAllPatients();
}

private void initializeSearchFunctionality() {
    // Only keep the main dashboard search
    txtSearch.textProperty().addListener((observable, oldValue, newValue) -> {
        if (newValue == null || newValue.trim().isEmpty()) {
            showDashboard();
        } else {
            performGlobalSearch(newValue.trim());
        }
    });
    
    // Only keep the new glass search field
    txtScheduleSearch.textProperty().addListener((obs, oldVal, newVal) -> {
        filterAppointments();
    });
}

private void performGlobalSearch(String searchText) {
    if (searchText == null || searchText.trim().isEmpty()) {
        showDashboard();
        return;
    }
    
    // For now, let's search appointments and show in full schedule view
    showFullSchedule();
    
    try {
        searchAppointments("%" + searchText.toLowerCase() + "%");
    } catch (SQLException e) {
        e.printStackTrace();
        showAlert("Search Error", "Failed to perform search: " + e.getMessage());
    }
}

private void searchAppointments(String searchTerm) throws SQLException {
    String sql = """
        SELECT a.AppointmentID, p.Username, a.AppointmentDate, a.Status, a.TimeSlot,
               p.Gender, p.DateOfBirth, a.Department, a.Reason, p.ProfilePhoto,
               p.Phone, p.BloodType, p.EmergencyContact
        FROM Appointments a
        INNER JOIN Patients p ON a.PatientID = p.PatientID
        WHERE a.DoctorID = ?
          AND (LOWER(p.Username) LIKE LOWER(?)
            OR LOWER(a.Department) LIKE LOWER(?)
            OR LOWER(a.Reason) LIKE LOWER(?)
            OR LOWER(a.Status) LIKE LOWER(?))
        ORDER BY a.AppointmentDate DESC
        """;
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setInt(1, currentDoctor.getDoctorID());
        stmt.setString(2, searchTerm);
        stmt.setString(3, searchTerm);
        stmt.setString(4, searchTerm);
        stmt.setString(5, searchTerm);
        
        ResultSet rs = stmt.executeQuery();
        
        // Display results in the appointments grid
        appointmentsGridView.getChildren().clear();
        
        int resultCount = 0;
        while (rs.next()) {
            VBox appointmentCard = createModernAppointmentCard(rs);
            appointmentsGridView.getChildren().add(appointmentCard);
            resultCount++;
        }
        
        if (resultCount == 0) {
            Label noResults = new Label("No appointments found for: " + searchTerm.replace("%", ""));
            noResults.getStyleClass().add("empty-state");
            appointmentsGridView.getChildren().add(noResults);
        }
    }
}
private void searchPatients(String searchTerm) throws SQLException {
    String sql = """
        SELECT p.PatientID, p.Username, p.Gender, p.DateOfBirth, p.BloodType,
               p.Phone, p.EmergencyContact, p.Address
        FROM Patients p
        INNER JOIN Appointments a ON p.PatientID = a.PatientID
        WHERE a.DoctorID = ?
          AND (LOWER(p.Username) LIKE LOWER(?)
            OR LOWER(p.Phone) LIKE LOWER(?)
            OR LOWER(p.BloodType) LIKE LOWER(?)
            OR LOWER(p.Address) LIKE LOWER(?))
        GROUP BY p.PatientID, p.Username, p.Gender, p.DateOfBirth, p.BloodType,
                 p.Phone, p.EmergencyContact, p.Address
        ORDER BY p.Username
        """;
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setInt(1, currentDoctor.getDoctorID());
        for (int i = 2; i <= 5; i++) {
            stmt.setString(i, searchTerm);
        }
        
        ResultSet rs = stmt.executeQuery();
        displaySearchPatients(rs);
    }
}

// ===== MODERN NAVIGATION METHODS =====

@FXML
private void showDashboard() {
    System.out.println("🔄 Showing Dashboard");
    
    // SHOW main dashboard
    setViewVisibility(mainDashboard, true);
    
    // HIDE all other views  
    setViewVisibility(fullScheduleView, false);
    setViewVisibility(allPatientsView, false);
    
    // HIDE global messages if it exists
    if (globalMessagesView != null) {
        setViewVisibility(globalMessagesView, false);
    }
    
    closeAppointmentModal();
    
    if (sidebarVisible) {
        toggleSidebar();
    }
    
    loadDashboardData();
    
    System.out.println("✅ Dashboard shown successfully");
}
// ===== MODERN FULL SCHEDULE IMPLEMENTATION =====


private VBox createModernAppointmentCard(ResultSet rs) throws SQLException {
    VBox card = new VBox(15);
    card.getStyleClass().add("modern-appointment-card");
    card.setPrefSize(380, 240);
    card.setPadding(new Insets(20));
    
    // ✅ Get appointmentId FIRST before using it in lambda
    int appointmentId = rs.getInt("AppointmentID");
    String profilePhoto = rs.getString("ProfilePhoto");
    
    // Header with patient info and status
    HBox header = new HBox(15);
    header.setAlignment(Pos.CENTER_LEFT);
    
    // Patient avatar with photo support
    StackPane avatar = createPatientAvatar(rs.getString("Username"), rs.getString("Gender"), profilePhoto);
    
    // Patient info
    VBox patientInfo = new VBox(3);
    Label name = new Label(rs.getString("Username"));
    name.getStyleClass().add("patient-name-medium");
    
    String age = calculateAge(rs.getDate("DateOfBirth"));
    Label details = new Label(age + " • " + rs.getString("Gender"));
    details.getStyleClass().add("patient-details-small");
    
    patientInfo.getChildren().addAll(name, details);
    
    // Status badge
    Label statusBadge = new Label(rs.getString("Status").toUpperCase());
    statusBadge.getStyleClass().addAll("status-badge-small", getStatusStyle(rs.getString("Status")));
    
    header.getChildren().addAll(avatar, patientInfo, statusBadge);
    
    // Appointment details
    VBox appointmentDetails = new VBox(8);
    
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE, MMM d 'at' h:mm a");
    String appointmentTime = rs.getTimestamp("AppointmentDate").toLocalDateTime().format(formatter);
    
    Label time = new Label("🕒 " + appointmentTime);
    time.getStyleClass().add("appointment-time-medium");
    
    Label department = new Label("🏥 " + rs.getString("Department"));
    department.getStyleClass().add("appointment-detail");
    
    Label reason = new Label("📋 " + rs.getString("Reason"));
    reason.getStyleClass().add("appointment-detail");
    reason.setWrapText(true);
    
    appointmentDetails.getChildren().addAll(time, department, reason);
    
    // ✅ FIXED: Use the already stored appointmentId variable
    HBox actions = new HBox(10);
    actions.setAlignment(Pos.CENTER_LEFT);

    Button viewBtn = new Button("View Details");
    viewBtn.getStyleClass().add("modern-card-btn");
    viewBtn.setOnAction(e -> openAppointmentDetails(appointmentId)); // ✅ Now works correctly
    
    Button consultBtn = new Button("Start Consult");
    consultBtn.getStyleClass().add("modern-card-btn-primary");
    consultBtn.setOnAction(e -> startConsultation(appointmentId)); // ✅ Now works correctly
    
    actions.getChildren().addAll(viewBtn, consultBtn);
    
    card.getChildren().addAll(header, appointmentDetails, actions);
    return card;
}
private StackPane createPatientAvatar(String patientName, String gender, String profilePhoto) {
    double diameter = 50;
    StackPane avatar = new StackPane();
    avatar.setPrefSize(diameter, diameter);
    
    // Background circle
    Circle background = new Circle(diameter / 2);
    background.setFill(getGenderColor(gender));
    
    // Image view
    ImageView imageView = new ImageView();
    imageView.setFitWidth(diameter);
    imageView.setFitHeight(diameter);
    imageView.setPreserveRatio(false);
    
    // Initials label
    Label initials = new Label(getInitials(patientName));
    initials.getStyleClass().add("patient-initials-small");
    
    // Load profile photo using appropriate method based on size
    if (profilePhoto != null && !profilePhoto.trim().isEmpty()) {
        File imageFile = new File(profilePhoto);
        if (diameter <= 50) {
            loadSmallCircularProfileImage(imageView, imageFile, initials, diameter);
        } else {
            loadCircularProfileImage(imageView, imageFile, initials, diameter);
        }
    } else {
        initials.setVisible(true);
    }
    
    avatar.getChildren().addAll(background, imageView, initials);
    return avatar;
}
// ===== MODERN PATIENTS VIEW IMPLEMENTATION =====

private void loadAllPatients() {
    patientsFlowPane.getChildren().clear();
    
    String sql = """
        SELECT p.PatientID, p.Username, p.Gender, p.DateOfBirth, p.BloodType,
               p.Phone, p.EmergencyContact, p.Address,
               COUNT(a.AppointmentID) as AppointmentCount,
               MAX(a.AppointmentDate) as LastVisit
        FROM Patients p
        LEFT JOIN Appointments a ON p.PatientID = a.PatientID
        WHERE a.DoctorID = ? OR a.DoctorID IS NULL
        GROUP BY p.PatientID, p.Username, p.Gender, p.DateOfBirth, p.BloodType,
                 p.Phone, p.EmergencyContact, p.Address
        ORDER BY LastVisit DESC
        """;

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setInt(1, currentDoctor.getDoctorID());
        ResultSet rs = stmt.executeQuery();
        
        while (rs.next()) {
            VBox patientCard = createModernPatientCard(rs);
            patientsFlowPane.getChildren().add(patientCard);
        }
        
    } catch (SQLException e) {
        e.printStackTrace();
        showAlert("Error", "Failed to load patients: " + e.getMessage());
    }
}

private VBox createModernPatientCard(ResultSet rs) throws SQLException {
    VBox card = new VBox(15);
    card.getStyleClass().add("modern-patient-card");
    card.setPrefSize(280, 320);
    card.setPadding(new Insets(25));
    
    // Patient avatar and basic info
    VBox profileSection = new VBox(15);
    profileSection.setAlignment(Pos.TOP_CENTER);
    
    StackPane avatar = new StackPane();
    Circle circle = new Circle(40);
    circle.setFill(createPatientGradient(rs.getString("Username")));
    
    Label initials = new Label(getInitials(rs.getString("Username")));
    initials.getStyleClass().add("patient-initials-large");
    
    avatar.getChildren().addAll(circle, initials);
    
    VBox patientInfo = new VBox(5);
    patientInfo.setAlignment(Pos.CENTER);
    
    Label name = new Label(rs.getString("Username"));
    name.getStyleClass().add("patient-name-card");
    
    String age = calculateAge(rs.getDate("DateOfBirth"));
    Label details = new Label(age + " • " + rs.getString("Gender"));
    details.getStyleClass().add("patient-details-card");
    
    Label bloodType = new Label("🩸 " + rs.getString("BloodType"));
    bloodType.getStyleClass().add("patient-blood-type");
    
    patientInfo.getChildren().addAll(name, details, bloodType);
    profileSection.getChildren().addAll(avatar, patientInfo);
    
    // Patient stats
    VBox statsSection = new VBox(8);
    statsSection.setAlignment(Pos.CENTER_LEFT);
    
    HBox appointmentsStat = new HBox(10);
    appointmentsStat.setAlignment(Pos.CENTER_LEFT);
    
    Label appointmentsIcon = new Label("📅");
    appointmentsIcon.getStyleClass().add("stat-icon");
    
    Label appointmentsText = new Label(rs.getInt("AppointmentCount") + " visits");
    appointmentsText.getStyleClass().add("stat-text");
    
    appointmentsStat.getChildren().addAll(appointmentsIcon, appointmentsText);
    
    HBox contactStat = new HBox(10);
    contactStat.setAlignment(Pos.CENTER_LEFT);
    
    Label phoneIcon = new Label("📞");
    phoneIcon.getStyleClass().add("stat-icon");
    
    Label phoneText = new Label(rs.getString("Phone"));
    phoneText.getStyleClass().add("stat-text");
    
    contactStat.getChildren().addAll(phoneIcon, phoneText);
    
    statsSection.getChildren().addAll(appointmentsStat, contactStat);
    
    // Action buttons
    HBox actions = new HBox(10);
    actions.setAlignment(Pos.CENTER);
    
    Button viewBtn = new Button("View Profile");
    viewBtn.getStyleClass().add("modern-patient-btn");
    viewBtn.setOnAction(e -> {
        try {
            openPatientDetails(rs.getInt("PatientID"));
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    });
    
    Button appointBtn = new Button("Book Visit");
    appointBtn.getStyleClass().add("modern-patient-btn-primary");
    appointBtn.setOnAction(e -> {
        try {
            bookAppointmentForPatient(rs.getInt("PatientID"));
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    });
    
    actions.getChildren().addAll(viewBtn, appointBtn);
    
    card.getChildren().addAll(profileSection, statsSection, actions);
    return card;
}
// ===== MODERN APPOINTMENT MODAL IMPLEMENTATION =====

private void populateAppointmentModal(ResultSet rs) throws SQLException {
    // Patient basic info
    String patientName = rs.getString("Username");
    lblModalPatientName.setText(patientName);
    lblModalFullName.setText(patientName);
    lblModalPatientInitials.setText(getInitials(patientName));
    // Load profile photo
String photoPath = rs.getString("ProfilePhoto");
setupModalPatientPhoto (photoPath,
patientName) ;
if (photoPath != null && !photoPath.trim().isEmpty()) {
    File imageFile = new File(photoPath);
    if (imageFile.exists()) {
        Image image = new Image(imageFile.toURI().toString());
        imgModalPatientPhoto.setImage(image);

        // Make circular
        Circle clip = new Circle(50, 50, 50);
        imgModalPatientPhoto.setClip(clip);
        lblModalPatientInitials.setVisible(false);
    } else {
        lblModalPatientInitials.setVisible(true);
    }
} else {
    lblModalPatientInitials.setVisible(true);
}
    // Calculate age
    String age = calculateAge(rs.getDate("DateOfBirth"));
    lblModalAgeGender.setText(age + " • " + rs.getString("Gender"));
    
    // Patient details
    lblModalDOB.setText(rs.getDate("DateOfBirth") != null ? 
        rs.getDate("DateOfBirth").toLocalDate().format(DateTimeFormatter.ofPattern("MMM d, yyyy")) : "Not set");
    
    lblModalBloodType.setText(rs.getString("BloodType") != null ? rs.getString("BloodType") : "Not set");
    lblModalPhone.setText(rs.getString("Phone") != null ? rs.getString("Phone") : "Not set");
    lblModalEmergency.setText(rs.getString("EmergencyContact") != null ? rs.getString("EmergencyContact") : "Not set");
    lblModalAddress.setText(rs.getString("Address") != null ? rs.getString("Address") : "Not set");
    
    // Appointment details
DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy 'at' h:mm a");
Timestamp ts = rs.getTimestamp("AppointmentDate"); // <- corrected column name
String appointmentTime = ts != null
    ? ts.toLocalDateTime().format(formatter)
    : "Date/time not set";
lblModalAppointmentTime.setText(appointmentTime);
lblModalAppointmentDate.setText(appointmentTime);
    
    lblModalTimeSlot.setText(rs.getString("TimeSlot") != null ? rs.getString("TimeSlot") : "Not set");
    lblModalDepartment.setText(rs.getString("Department"));
    lblModalReason.setText(rs.getString("Reason"));
    
    String status = rs.getString("Status");
    lblModalStatus.setText(status);
    lblModalStatusBadge.setText(status.toUpperCase());
    lblModalStatusBadge.getStyleClass().removeAll("confirmed", "pending", "completed", "cancelled");
    lblModalStatusBadge.getStyleClass().add(getStatusStyle(status));
    
    // Add these lines in your populateAppointmentModal method:
if (lblModalStatusActions != null) {
    lblModalStatusActions.setText(status);
}
if (lblModalStatusBadgeActions != null) {
    lblModalStatusBadgeActions.setText(status.toUpperCase());
    lblModalStatusBadgeActions.getStyleClass().removeAll("confirmed", "pending", "completed", "cancelled");
    lblModalStatusBadgeActions.getStyleClass().add(getStatusStyle(status));
    
    // Update badge styles for ALL status labels
    updateStatusBadgeStyle(lblModalStatusBadge, status);
    if (lblModalStatusBadgeActions != null) {
        updateStatusBadgeStyle(lblModalStatusBadgeActions, status);
    }
    
    // Load existing medical notes
    loadMedicalNotesForAppointment(currentAppointmentId);
}
}

@FXML
private void showAppointmentModal() {
    modalOverlay.setVisible(true);
    modalOverlay.setManaged(true);
    isModalOpen = true;
}

@FXML
private void closeAppointmentModal() {
    modalOverlay.setVisible(false);
    modalOverlay.setManaged(false);
    isModalOpen = false;
    currentAppointmentId = -1;
}

// ===== MEDICAL NOTES FUNCTIONALITY =====
private void loadMedicalNotesForAppointment(int appointmentId) {
    String sql = "SELECT Notes FROM Consultations WHERE AppointmentID = ?";
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setInt(1, appointmentId);
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            txtMedicalNotes.setText(rs.getString("Notes"));
        } else {
            txtMedicalNotes.clear();
        }
        
    } catch (SQLException e) {
        // Table might not exist yet, that's okay
        txtMedicalNotes.clear();
    }
}

@FXML
private void saveMedicalNotes() {
    if (currentAppointmentId == -1) return;
    
    String sql = """
        MERGE Consultations AS target
        USING (SELECT ? AS AppointmentID) AS source
        ON target.AppointmentID = source.AppointmentID
        WHEN MATCHED THEN
            UPDATE SET Notes = ?, UpdatedAt = GETDATE()
        WHEN NOT MATCHED THEN
            INSERT (AppointmentID, Notes, CreatedAt) VALUES (?, ?, GETDATE());
        """;

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setInt(1, currentAppointmentId);
        stmt.setString(2, txtMedicalNotes.getText());
        stmt.setInt(3, currentAppointmentId);
        stmt.setString(4, txtMedicalNotes.getText());
        
        int rowsAffected = stmt.executeUpdate();
        
        if (rowsAffected > 0) {
            showAlert("Success", "Medical notes saved successfully!");
        }
        
    } catch (SQLException e) {
        e.printStackTrace();
        showAlert("Error", "Failed to save medical notes: " + e.getMessage());
    }
}

@FXML
private void clearMedicalNotes() {
    txtMedicalNotes.clear();
}

@FXML
private void saveAndPrintNotes() {
    saveMedicalNotes();
    showAlert("Print", "Medical notes ready for printing!");
}

// ===== MODERN UTILITY METHODS =====
private String getInitials(String name) {
    if (name == null || name.trim().isEmpty()) return "??";
    String[] parts = name.split(" ");
    if (parts.length >= 2) {
        return String.valueOf(parts[0].charAt(0)) + String.valueOf(parts[parts.length - 1].charAt(0));
    }
    return name.substring(0, Math.min(2, name.length())).toUpperCase();
}

private String calculateAge(Date dateOfBirth) {
    if (dateOfBirth == null) return "Unknown age";
    
    LocalDate birthDate = dateOfBirth.toLocalDate();
    LocalDate currentDate = LocalDate.now();
    
    int age = Period.between(birthDate, currentDate).getYears();
    return age + " years";
}

private String getStatusStyle(String status) {
    return switch (status.toLowerCase()) {
        case "confirmed" -> "confirmed";
        case "completed" -> "completed";
        case "pending" -> "pending";
        case "cancelled" -> "cancelled";
        case "urgent" -> "urgent";
        default -> "pending";
    };
}

private LinearGradient createPatientGradient(String patientName) {
    // Create unique gradient based on patient name for consistent colors
    int hash = patientName.hashCode();
    Color color1 = Color.hsb(Math.abs(hash % 360), 0.7, 0.9);
    Color color2 = Color.hsb((Math.abs(hash) + 120) % 360, 0.7, 0.8);
    
    return new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
            new Stop(0, color1), new Stop(1, color2));
}

// ===== FILTER METHODS =====

@FXML
private void filterAppointments() {
    try {
        String searchText = txtScheduleSearch.getText();
        String statusFilter = cbScheduleFilter.getValue();
        LocalDate dateFilter = dpScheduleDate.getValue();
        
        StringBuilder sql = new StringBuilder("""
            SELECT a.AppointmentID, p.Username, a.AppointmentDate, a.Status, a.TimeSlot,
                   p.Gender, p.DateOfBirth, a.Department, a.Reason, p.ProfilePhoto,
                   p.Phone, p.BloodType, p.EmergencyContact
            FROM Appointments a
            INNER JOIN Patients p ON a.PatientID = p.PatientID
            WHERE a.DoctorID = ?
            """);
        
        List<Object> parameters = new ArrayList<>();
        parameters.add(currentDoctor.getDoctorID());
        
        // Apply status filter
        if (statusFilter != null && !statusFilter.equals("All")) {
            sql.append(" AND a.Status = ?");
            parameters.add(statusFilter);
        }
        
        // Apply date filter
        if (dateFilter != null) {
            sql.append(" AND CAST(a.AppointmentDate AS DATE) = ?");
            parameters.add(java.sql.Date.valueOf(dateFilter));
        }
        
        // Apply search text filter
        if (searchText != null && !searchText.trim().isEmpty()) {
            String searchTerm = "%" + searchText.toLowerCase() + "%";
            sql.append(" AND (LOWER(p.Username) LIKE LOWER(?)");
            sql.append(" OR LOWER(a.Department) LIKE LOWER(?)");
            sql.append(" OR LOWER(a.Reason) LIKE LOWER(?))");
            parameters.add(searchTerm);
            parameters.add(searchTerm);
            parameters.add(searchTerm);
        }
        
        sql.append(" ORDER BY a.AppointmentDate DESC, a.TimeSlot");
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            
            for (int i = 0; i < parameters.size(); i++) {
                stmt.setObject(i + 1, parameters.get(i));
            }
            
            ResultSet rs = stmt.executeQuery();
            
            // Display filtered results
            appointmentsGridView.getChildren().clear();
            
            int resultCount = 0;
            while (rs.next()) {
                VBox appointmentCard = createModernAppointmentCard(rs);
                appointmentsGridView.getChildren().add(appointmentCard);
                resultCount++;
            }
            
            if (resultCount == 0) {
                Label noResults = new Label("No appointments match the current filters");
                noResults.getStyleClass().add("empty-state");
                appointmentsGridView.getChildren().add(noResults);
            }
            
        }
        
    } catch (SQLException e) {
        e.printStackTrace();
        showAlert("Filter Error", "Failed to filter appointments: " + e.getMessage());
    }
}

private void displaySearchAppointments(ResultSet rs) throws SQLException {
    // This would display in a dedicated search results area
    // For now, we'll use the existing appointments grid
    appointmentsGridView.getChildren().clear();
    
    int resultCount = 0;
    while (rs.next()) {
        VBox appointmentCard = createModernAppointmentCard(rs);
        appointmentsGridView.getChildren().add(appointmentCard);
        resultCount++;
    }
    
    if (resultCount == 0) {
        Label noResults = new Label("No appointments found matching your search");
        noResults.getStyleClass().add("empty-state");
        appointmentsGridView.getChildren().add(noResults);
    }
}

private void displaySearchPatients(ResultSet rs) throws SQLException {
    // This would display in a dedicated search results area
    // For now, we'll just log the results
    int resultCount = 0;
    while (rs.next()) {
        resultCount++;
        // You could display these in a separate section
    }
    System.out.println("Found " + resultCount + " patients matching search");
}

private void displayFilteredAppointments(ResultSet rs) throws SQLException {
    appointmentsGridView.getChildren().clear();
    
    int resultCount = 0;
    while (rs.next()) {
        VBox appointmentCard = createModernAppointmentCard(rs);
        appointmentsGridView.getChildren().add(appointmentCard);
        resultCount++;
    }
    
    if (resultCount == 0) {
        Label noResults = new Label("No appointments match the current filters");
        noResults.getStyleClass().add("empty-state");
        appointmentsGridView.getChildren().add(noResults);
    }
}

@FXML
private void filterPatients() {
    try {
        String searchText = txtPatientSearch.getText();
        String patientFilter = cbPatientFilter.getValue();
        
        StringBuilder sql = new StringBuilder("""
            SELECT p.PatientID, p.Username, p.Gender, p.DateOfBirth, p.BloodType,
                   p.Phone, p.EmergencyContact, p.Address,
                   COUNT(a.AppointmentID) as AppointmentCount,
                   MAX(a.AppointmentDate) as LastVisit
            FROM Patients p
            LEFT JOIN Appointments a ON p.PatientID = a.PatientID
            WHERE (a.DoctorID = ? OR a.DoctorID IS NULL)
            """);
        
        List<Object> parameters = new ArrayList<>();
        parameters.add(currentDoctor.getDoctorID());
        
        // Apply patient type filter
        if (patientFilter != null && !patientFilter.equals("All Patients")) {
            switch (patientFilter) {
                case "Recent":
                    sql.append(" AND a.AppointmentDate >= DATEADD(DAY, -30, GETDATE())");
                    break;
                case "Active":
                    sql.append(" AND a.Status IN ('Confirmed', 'Pending')");
                    break;
                case "Follow-up":
                    sql.append(" AND (a.Reason LIKE '%follow%up%' OR a.Reason LIKE '%followup%')");
                    break;
                case "New":
                    sql.append(" AND a.AppointmentDate >= DATEADD(DAY, -7, GETDATE())");
                    break;
            }
        }
        
        // Apply search text filter
        if (searchText != null && !searchText.trim().isEmpty()) {
            String searchTerm = "%" + searchText.toLowerCase() + "%";
            sql.append(" AND (LOWER(p.Username) LIKE LOWER(?)");
            sql.append(" OR LOWER(p.Phone) LIKE LOWER(?)");
            sql.append(" OR LOWER(p.BloodType) LIKE LOWER(?)");
            sql.append(" OR LOWER(p.Address) LIKE LOWER(?))");
            parameters.add(searchTerm);
            parameters.add(searchTerm);
            parameters.add(searchTerm);
            parameters.add(searchTerm);
        }
        
        sql.append(" GROUP BY p.PatientID, p.Username, p.Gender, p.DateOfBirth, p.BloodType,");
        sql.append(" p.Phone, p.EmergencyContact, p.Address");
        sql.append(" ORDER BY LastVisit DESC");
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            
            for (int i = 0; i < parameters.size(); i++) {
                stmt.setObject(i + 1, parameters.get(i));
            }
            
            ResultSet rs = stmt.executeQuery();
            
            // Display filtered results
            patientsFlowPane.getChildren().clear();
            
            int resultCount = 0;
            while (rs.next()) {
                VBox patientCard = createModernPatientCard(rs);
                patientsFlowPane.getChildren().add(patientCard);
                resultCount++;
            }
            
            if (resultCount == 0) {
                Label noResults = new Label("No patients match the current filters");
                noResults.getStyleClass().add("empty-state");
                patientsFlowPane.getChildren().add(noResults);
            }
            
        }
        
    } catch (SQLException e) {
        e.printStackTrace();
        showAlert("Filter Error", "Failed to filter patients: " + e.getMessage());
    }
}

private void displayFilteredPatients(ResultSet rs) throws SQLException {
    patientsFlowPane.getChildren().clear();
    
    int resultCount = 0;
    while (rs.next()) {
        VBox patientCard = createModernPatientCard(rs);
        patientsFlowPane.getChildren().add(patientCard);
        resultCount++;
    }
    
    if (resultCount == 0) {
        Label noResults = new Label("No patients match the current filters");
        noResults.getStyleClass().add("empty-state");
        patientsFlowPane.getChildren().add(noResults);
    }
}

// ===== MODAL ACTION METHODS =====
@FXML
private void prescribeMedicationFromModal() {
    showAlert("Prescription", "Prescription feature coming soon!");
}

@FXML
private void orderLabTestsFromModal() {
    showAlert("Lab Tests", "Lab test ordering feature coming soon!");
}

@FXML
private void rescheduleAppointment() {
    showAlert("Reschedule", "Reschedule feature coming soon!");
}


@FXML
private void viewFullPatientHistory() {
    showAlert("Patient History", "Full patient history feature coming soon!");
}

private void openPatientDetails(int patientId) {
    showAlert("Patient Details", "Opening patient details for ID: " + patientId);
}

private void bookAppointmentForPatient(int patientId) {
    showAlert("Book Appointment", "Booking appointment for patient ID: " + patientId);
}

    @FXML
    private void showAppointments() {
        System.out.println("Showing appointments view");
        if (sidebarVisible) {
            toggleSidebar();
        }
    }

    @FXML
    private void showPatients() {
        System.out.println("Showing patients view");
        if (sidebarVisible) {
            toggleSidebar();
        }
    }

    @FXML
    private void showPrescriptions() {
        System.out.println("Showing prescriptions");
        if (sidebarVisible) {
            toggleSidebar();
        }
    }

    @FXML
    private void showLabResults() {
        System.out.println("Showing lab results");
        if (sidebarVisible) {
            toggleSidebar();
        }
    }

    @FXML
    private void showAnalytics() {
        System.out.println("Showing analytics");
        if (sidebarVisible) {
            toggleSidebar();
        }
    }

    @FXML
    private void showSettings() {
        System.out.println("Showing settings");
        if (sidebarVisible) {
            toggleSidebar();
        }
    }

    @FXML
    private void handleLogout() {
        System.out.println("Logging out");
        if (sidebarVisible) {
            toggleSidebar();
        }
    }

    @FXML
private void showFullSchedule() {
    // Show full schedule view and load items
    setViewVisibility(mainDashboard, false);
    setViewVisibility(fullScheduleView, true);
    setViewVisibility(allPatientsView, false);

    // Load premium appointments view
    loadFullSchedule();

    if (sidebarVisible) toggleSidebar();
}

    @FXML
    private void addNewPatient() {
        System.out.println("Adding new patient");
    }

    @FXML
    private void writeMedicalNotes() {
        System.out.println("Writing medical notes");
    }

    @FXML
    private void prescribeMedication() {
        System.out.println("Prescribing medication");
    }

    @FXML
    private void orderLabTests() {
        System.out.println("Ordering lab tests");
    }

    @FXML
    private void viewPatientRecords() {
        System.out.println("Viewing patient records");
    }

// ===== PREMIUM APPOINTMENTS VIEW METHODS =====

private void initializePremiumAppointmentsView() {
    setupLiveClock();
    setupAutoRefresh();
    setupAnimatedStats();
    setupSearchFunctionality();
}

private void updateLastSyncText() {
    Platform.runLater(() -> {
        lblLastSync.setText("Just now");
        
        Timeline timeline = new Timeline(
            new KeyFrame(Duration.seconds(5), e -> lblLastSync.setText("5 seconds ago")),
            new KeyFrame(Duration.seconds(10), e -> lblLastSync.setText("10 seconds ago")),
            new KeyFrame(Duration.seconds(15), e -> lblLastSync.setText("15 seconds ago"))
        );
        timeline.play();
    });
}

private void animateViewEntrance() {
    fullScheduleView.setOpacity(0);
    fullScheduleView.setTranslateY(20);
    
    Timeline entrance = new Timeline(
        new KeyFrame(Duration.millis(400),
            new KeyValue(fullScheduleView.opacityProperty(), 1),
            new KeyValue(fullScheduleView.translateYProperty(), 0)
        )
    );
    entrance.play();
}

/**
 * Load appointments as modern list instead of cards
 */
private void loadAppointmentsList() {
    appointmentsGridView.getChildren().clear();

    String sql = """
        SELECT a.AppointmentID, p.Username, a.AppointmentDate, a.Status, a.TimeSlot,
               p.Gender, p.DateOfBirth, a.Department, a.Reason, p.ProfilePhoto,
               p.Phone, p.BloodType, p.EmergencyContact
        FROM Appointments a
        INNER JOIN Patients p ON a.PatientID = p.PatientID
        WHERE a.DoctorID = ?
        ORDER BY a.AppointmentDate DESC
        """;

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setInt(1, currentDoctor.getDoctorID());
        ResultSet rs = stmt.executeQuery();

        int appointmentCount = 0;
        while (rs.next()) {
            HBox listItem = createModernAppointmentListItem(rs);
            appointmentsGridView.getChildren().add(listItem);
            appointmentCount++;
            
            // Add entrance animation with delay
            animateListItemEntrance(listItem, appointmentCount * 80);
        }

        // Update results count
        updateResultsCount(appointmentCount);

    } catch (SQLException e) {
        e.printStackTrace();
        showAlert("Error", "Failed to load appointments: " + e.getMessage());
    }
}

/**
 * Create modern list item for appointments
 */
private HBox createModernAppointmentListItem(ResultSet rs) throws SQLException {
    HBox listItem = new HBox(20);
    listItem.getStyleClass().add("modern-list-item");
    listItem.setPrefSize(800, 80);
    listItem.setPadding(new Insets(15, 20, 15, 20));
    listItem.setAlignment(Pos.CENTER_LEFT);
    
    int appointmentId = rs.getInt("AppointmentID");
    
    // Patient Avatar
    StackPane avatar = createPatientAvatar(rs.getString("Username"), rs.getString("Gender"), rs.getString("ProfilePhoto"));
    
    // Patient Info Column
    VBox patientInfo = new VBox(4);
    patientInfo.setAlignment(Pos.CENTER_LEFT);
    patientInfo.setPrefWidth(180);
    
    Label nameLabel = new Label(rs.getString("Username"));
    nameLabel.getStyleClass().add("list-patient-name");
    
    String age = calculateAge(rs.getDate("DateOfBirth"));
    Label detailsLabel = new Label(age + " • " + rs.getString("Gender"));
    detailsLabel.getStyleClass().add("list-patient-details");
    
    patientInfo.getChildren().addAll(nameLabel, detailsLabel);
    
    // Appointment Details Column
    VBox appointmentInfo = new VBox(4);
    appointmentInfo.setAlignment(Pos.CENTER_LEFT);
    appointmentInfo.setPrefWidth(200);
    
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE, MMM d 'at' h:mm a");
    String appointmentTime = rs.getTimestamp("AppointmentDate").toLocalDateTime().format(formatter);
    
    Label timeLabel = new Label("🕒 " + appointmentTime);
    timeLabel.getStyleClass().add("list-appointment-time");
    
    Label departmentLabel = new Label("🏥 " + rs.getString("Department"));
    departmentLabel.getStyleClass().add("list-appointment-department");
    
    appointmentInfo.getChildren().addAll(timeLabel, departmentLabel);
    
    // Reason Column
    Label reasonLabel = new Label(rs.getString("Reason"));
    reasonLabel.getStyleClass().add("list-reason");
    reasonLabel.setPrefWidth(200);
    reasonLabel.setWrapText(true);
    
    // Status Badge
    Label statusBadge = new Label(rs.getString("Status").toUpperCase());
    statusBadge.getStyleClass().addAll("status-badge-list", getStatusStyle(rs.getString("Status")));
    
    // Action Buttons
    HBox actions = new HBox(8);
    actions.setAlignment(Pos.CENTER_RIGHT);
    
    Button viewBtn = new Button("View");
    viewBtn.getStyleClass().add("list-action-btn");
    viewBtn.setOnAction(e -> openAppointmentDetails(appointmentId));
    
    Button consultBtn = new Button("Consult");
    consultBtn.getStyleClass().add("list-action-btn-primary");
    consultBtn.setOnAction(e -> startConsultation(appointmentId));
    
    actions.getChildren().addAll(viewBtn, consultBtn);
    
    // Add all components to list item
    listItem.getChildren().addAll(avatar, patientInfo, appointmentInfo, reasonLabel, statusBadge, actions);
    
    // Add click handler for the entire list item
    listItem.setOnMouseClicked(e -> openAppointmentDetails(appointmentId));
    
    return listItem;
}

/**
 * Animate list item entrance with delay
 */
private void animateListItemEntrance(Node listItem, double delay) {
    listItem.setOpacity(0);
    listItem.setTranslateX(-20);
    
    PauseTransition pause = new PauseTransition(Duration.millis(delay));
    pause.setOnFinished(e -> {
        FadeTransition fadeIn = new FadeTransition(Duration.millis(300), listItem);
        fadeIn.setToValue(1);
        
        TranslateTransition slideIn = new TranslateTransition(Duration.millis(300), listItem);
        slideIn.setToX(0);
        
        ParallelTransition parallel = new ParallelTransition(fadeIn, slideIn);
        parallel.play();
    });
    pause.play();
}

private void setupLiveClock() {
    // Update clock immediately
    updateLiveClock();
    
    // Update every second
    liveClockTimeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> updateLiveClock()));
    liveClockTimeline.setCycleCount(Timeline.INDEFINITE);
    liveClockTimeline.play();
}

private void updateLiveClock() {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy | hh:mm:ss a");
    String currentTime = LocalDateTime.now().format(formatter);
    Platform.runLater(() -> lblLiveClock.setText(currentTime));
}

/**
 * Setup auto-refresh every 30 seconds
 */
private void setupAutoRefresh() {
    autoRefreshTimeline = new Timeline(new KeyFrame(Duration.seconds(30), e -> {
        refreshAppointmentsData();
        animateSyncIndicator();
    }));
    autoRefreshTimeline.setCycleCount(Timeline.INDEFINITE);
    autoRefreshTimeline.play();
}

/**
 * Animate the sync indicator when data refreshes
 */
private void animateSyncIndicator() {
    Platform.runLater(() -> {
        lblLastSync.setText("Just now");
        
        // Pulse animation for sync indicator
        FadeTransition pulse = new FadeTransition(Duration.millis(500), syncIndicator);
        pulse.setFromValue(1.0);
        pulse.setToValue(0.3);
        pulse.setCycleCount(4);
        pulse.setAutoReverse(true);
        pulse.play();
    });
}

/**
 * Setup animated statistics counting
 */
private void setupAnimatedStats() {
    // Bind labels to animated properties
    lblAnimatedTotal.textProperty().bind(animatedTotal.asString());
    lblAnimatedCompleted.textProperty().bind(animatedCompleted.asString());
    lblAnimatedPending.textProperty().bind(animatedPending.asString());
    lblAnimatedConfirmed.textProperty().bind(animatedConfirmed.asString());
}

/**
 * Animate statistics counting up
 */
private void animateStatisticsCounters(int total, int completed, int pending, int confirmed) {
    animateCounter(animatedTotal, total, 1500);
    animateCounter(animatedCompleted, completed, 1500);
    animateCounter(animatedPending, pending, 1500);
    animateCounter(animatedConfirmed, confirmed, 1500);
}

/**
 * Generic counter animation
 */
private void animateCounter(IntegerProperty property, int targetValue, int duration) {
    Timeline timeline = new Timeline();
    KeyValue keyValue = new KeyValue(property, targetValue, Interpolator.EASE_OUT);
    KeyFrame keyFrame = new KeyFrame(Duration.millis(duration), keyValue);
    timeline.getKeyFrames().add(keyFrame);
    timeline.play();
}

/**
 * Enhanced search functionality
 */
private void setupSearchFunctionality() {
    txtScheduleSearch.textProperty().addListener((observable, oldValue, newValue) -> {
        PauseTransition pause = new PauseTransition(Duration.millis(300));
        pause.setOnFinished(e -> filterAppointments());
        pause.play();
    });
}

/**
 * Load and display appointment statistics
 */
private void loadAppointmentStatistics() {
    String sql = """
        SELECT 
            COUNT(*) as total,
            SUM(CASE WHEN Status = 'Completed' THEN 1 ELSE 0 END) as completed,
            SUM(CASE WHEN Status = 'Pending' THEN 1 ELSE 0 END) as pending,
            SUM(CASE WHEN Status = 'Confirmed' THEN 1 ELSE 0 END) as confirmed
        FROM Appointments 
        WHERE DoctorID = ?
        """;

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setInt(1, currentDoctor.getDoctorID());
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            int total = rs.getInt("total");
            int completed = rs.getInt("completed");
            int pending = rs.getInt("pending");
            int confirmed = rs.getInt("confirmed");
            
            // Animate the counters
            animateStatisticsCounters(total, completed, pending, confirmed);
        }
        
    } catch (SQLException e) {
        e.printStackTrace();
    }
}

/**
 * Enhanced full schedule loading with animations
 */
private void loadFullSchedule() {
    System.out.println("🔄 Loading premium appointments analytics dashboard...");
    
    // Clear any existing content
    appointmentsGridView.getChildren().clear();
    
    // Initialize premium features
    initializePremiumAppointmentsView();
    
    // Load statistics
    loadAppointmentStatistics();
    
    // Load appointments list
    loadAppointmentsList();
    
}

/**
 * Create premium appointment card with enhanced design
 */
private VBox createPremiumAppointmentCard(ResultSet rs) throws SQLException {
    VBox card = new VBox(15);
    card.getStyleClass().add("premium-appointment-card");
    card.setPrefSize(380, 240);
    card.setPadding(new Insets(20));
    
    int appointmentId = rs.getInt("AppointmentID");
    
    // Header with patient info and status
    HBox header = new HBox(15);
    header.setAlignment(Pos.CENTER_LEFT);
    
    // Patient avatar
    StackPane avatar = createPatientAvatar(rs.getString("Username"), rs.getString("Gender"), rs.getString("ProfilePhoto"));
    
    // Patient info
    VBox patientInfo = new VBox(3);
    Label name = new Label(rs.getString("Username"));
    name.getStyleClass().add("patient-name-medium");
    
    String age = calculateAge(rs.getDate("DateOfBirth"));
    Label details = new Label(age + " • " + rs.getString("Gender"));
    details.getStyleClass().add("patient-details-small");
    
    patientInfo.getChildren().addAll(name, details);
    
    // Status badge with animation
    Label statusBadge = new Label(rs.getString("Status").toUpperCase());
    statusBadge.getStyleClass().addAll("status-badge-small", getStatusStyle(rs.getString("Status")));
    
    header.getChildren().addAll(avatar, patientInfo, statusBadge);
    
    // Appointment details
    VBox appointmentDetails = new VBox(8);
    
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE, MMM d 'at' h:mm a");
    String appointmentTime = rs.getTimestamp("AppointmentDate").toLocalDateTime().format(formatter);
    
    Label time = new Label("🕒 " + appointmentTime);
    time.getStyleClass().add("appointment-time-medium");
    
    Label department = new Label("🏥 " + rs.getString("Department"));
    department.getStyleClass().add("appointment-detail");
    
    Label reason = new Label("📋 " + rs.getString("Reason"));
    reason.getStyleClass().add("appointment-detail");
    reason.setWrapText(true);
    
    appointmentDetails.getChildren().addAll(time, department, reason);
    
    // Action buttons
    HBox actions = new HBox(10);
    actions.setAlignment(Pos.CENTER_LEFT);

    Button viewBtn = new Button("View Details");
    viewBtn.getStyleClass().add("modern-card-btn");
    viewBtn.setOnAction(e -> openAppointmentDetails(appointmentId));
    
    Button consultBtn = new Button("Start Consult");
    consultBtn.getStyleClass().add("modern-card-btn-primary");
    consultBtn.setOnAction(e -> startConsultation(appointmentId));
    
    actions.getChildren().addAll(viewBtn, consultBtn);
    
    card.getChildren().addAll(header, appointmentDetails, actions);
    
    // Add click handler for the entire card
    card.setOnMouseClicked(e -> openAppointmentDetails(appointmentId));
    
    return card;
}

/**
 * Animate card entrance with delay
 */
private void animateCardEntrance(Node card, double delay) {
    card.setOpacity(0);
    card.setTranslateY(20);
    
    PauseTransition pause = new PauseTransition(Duration.millis(delay));
    pause.setOnFinished(e -> {
        FadeTransition fadeIn = new FadeTransition(Duration.millis(300), card);
        fadeIn.setToValue(1);
        
        TranslateTransition slideUp = new TranslateTransition(Duration.millis(300), card);
        slideUp.setToY(0);
        
        ParallelTransition parallel = new ParallelTransition(fadeIn, slideUp);
        parallel.play();
    });
    pause.play();
}

/**
 * Update results count label
 */
private void updateResultsCount(int count) {
    String text;
    if (count == 0) {
        text = "📝 No appointments found";
        // Add empty state
        Label emptyState = new Label("No appointments match your current filters");
        emptyState.getStyleClass().add("list-empty-state");
        appointmentsGridView.getChildren().add(emptyState);
    } else if (count == 1) {
        text = "📝 1 appointment found";
    } else {
        text = "📝 " + count + " appointments found";
    }
    
    Platform.runLater(() -> {
        // ADD NULL CHECK HERE:
        if (lblResultsCount != null) {
            lblResultsCount.setText(text);
        }
    });
}

/**
 * Refresh appointments data
 */
@FXML
private void refreshAppointmentsData() {
    System.out.println("🔄 Refreshing appointments data...");
    loadAppointmentStatistics();
    animateSyncIndicator();
}

/**
 * Filter for today's appointments
 */
@FXML
private void filterTodayAppointments() {
    dpScheduleDate.setValue(LocalDate.now());
    filterAppointments();
}

/**
 * Filter for this week's appointments  
 */
@FXML
private void filterWeekAppointments() {
    dpScheduleDate.setValue(null);
    // You would implement week filtering logic here
    filterAppointments();
}

    private void searchAppointmentsAndPatients(String searchText) {
        System.out.println("Searching for: " + searchText);
    }

    
private void openAppointmentDetails(int appointmentId) {
    this.currentAppointmentId = appointmentId;
    System.out.println("🎯 Opening appointment details for ID: " + appointmentId);
    debugAppointmentStatus(appointmentId); // ADD THIS LINE

    String sql = """
        SELECT a.AppointmentID, a.AppointmentDate, a.TimeSlot, a.Department, a.Reason, a.Status,
               p.PatientID, p.Username, p.DateOfBirth, p.Gender, p.BloodType, 
               p.Phone, p.EmergencyContact, p.ProfilePhoto, p.Address
        FROM Appointments a
        INNER JOIN Patients p ON a.PatientID = p.PatientID
        WHERE a.AppointmentID = ?
        """;

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, appointmentId);

        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                // 🔹 Load patient photo & details
                String photoPath = rs.getString("ProfilePhoto");
                if (photoPath != null && !photoPath.trim().isEmpty()) {
                    File imageFile = new File(photoPath);
                    if (imageFile.exists()) {
                        Image image = new Image(imageFile.toURI().toString());
                        imgModalPatientPhoto.setImage(image);
                        // Make circular
                        Circle clip = new Circle(50, 50, 50);
                        imgModalPatientPhoto.setClip(clip);
                        lblModalPatientInitials.setVisible(false);
                    } else {
                        lblModalPatientInitials.setVisible(true);
                    }
                } else {
                    lblModalPatientInitials.setVisible(true);
                }
                  
                // NEW: Initialize messaging system
    if (tabPaneAppointmentDetails != null) {
        // Enable Messages tab
        Tab messagesTab = tabPaneAppointmentDetails.getTabs().get(3);
        messagesTab.setDisable(false);
        
        // Update chat header
        updateChatHeader(rs.getString("Username"), 
                        rs.getTimestamp("AppointmentDate").toLocalDateTime().format(
                            DateTimeFormatter.ofPattern("EEE, MMM d 'at' h:mm a")));
        
        // Load messages for this appointment
        loadMessagesForAppointment();
    }
    
    showAppointmentModal();

                // Set patient details
                lblModalFullName.setText(rs.getString("Username"));
                lblModalAgeGender.setText(rs.getString("Gender"));
                lblModalPhone.setText(rs.getString("Phone"));
                lblModalAddress.setText(rs.getString("Address"));
                lblModalBloodType.setText(rs.getString("BloodType"));
                lblModalEmergency.setText(rs.getString("EmergencyContact"));
                lblModalDOB.setText(rs.getString("DateOfBirth"));
                
                // 🔹 CRITICAL: SHOW THE MODAL
                modalOverlay.setVisible(true);
                modalOverlay.setManaged(true);
                System.out.println("Modal should be visible now!");
            }
        }
         
    } catch (SQLException e) {
        e.printStackTrace();
        showAlert("Error", "Failed to load appointment details: " + e.getMessage());
    }
    
}

    private void startConsultation(int appointmentId) {
        System.out.println("Starting consultation for: " + appointmentId);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
   
private void loadCircularProfileImage(ImageView imgView, File imageFile, Label initialsLabel, double diameter) {
    // Reset everything
    imgView.setImage(null);
    imgView.setViewport(null);
    imgView.setClip(null);
    imgView.setFitWidth(diameter);
    imgView.setFitHeight(diameter);
    imgView.setPreserveRatio(false); // Important: false for manual cropping
    
    if (initialsLabel != null) {
        initialsLabel.setVisible(true);
    }
    
    if (imageFile == null || !imageFile.exists()) {
        return;
    }
    
    try {
        Image image = new Image(imageFile.toURI().toString());
        
        if (image.isError()) {
            throw new Exception("Image loading failed");
        }
        
        double imgWidth = image.getWidth();
        double imgHeight = image.getHeight();
        
        if (imgWidth <= 0 || imgHeight <= 0) {
            return;
        }
        
        // Calculate center crop
        double cropSize = Math.min(imgWidth, imgHeight);
        double x = (imgWidth - cropSize) / 2;
        double y = (imgHeight - cropSize) / 2;
        
        // Apply viewport for center cropping
        Rectangle2D viewport = new Rectangle2D(x, y, cropSize, cropSize);
        imgView.setViewport(viewport);
        
        // Set the image
        imgView.setImage(image);
        
        // Apply circular clip
        Circle clip = new Circle(diameter / 2, diameter / 2, diameter / 2);
        imgView.setClip(clip);
        
        // Hide initials since we have an image
        if (initialsLabel != null) {
            initialsLabel.setVisible(false);
        }
        
    } catch (Exception ex) {
        System.err.println("Error loading profile image: " + ex.getMessage());
        // Keep initials visible as fallback
        if (initialsLabel != null) {
            initialsLabel.setVisible(true);
        }
    }
}

private void loadSmallCircularProfileImage(ImageView imgView, File imageFile, Label initialsLabel, double diameter) {
    // Reset everything
    imgView.setImage(null);
    imgView.setViewport(null);
    imgView.setClip(null);
    imgView.setFitWidth(diameter);
    imgView.setFitHeight(diameter);
    imgView.setPreserveRatio(false);
    
    if (initialsLabel != null) {
        initialsLabel.setVisible(true);
    }
    
    if (imageFile == null || !imageFile.exists()) {
        return;
    }
    
    try {
        // For small images, load at exact size for better performance
        Image image = new Image(imageFile.toURI().toString(), diameter, diameter, true, true);
        
        if (image.isError()) {
            throw new Exception("Image loading failed");
        }
        
        // Set the image
        imgView.setImage(image);
        
        // Apply circular clip - simplified for small sizes
        Circle clip = new Circle(diameter / 2, diameter / 2, diameter / 2);
        imgView.setClip(clip);
        
        // Hide initials since we have an image
        if (initialsLabel != null) {
            initialsLabel.setVisible(false);
        }
        
    } catch (Exception ex) {
        System.err.println("Error loading small profile image: " + ex.getMessage());
        // Keep initials visible as fallback
        if (initialsLabel != null) {
            initialsLabel.setVisible(true);
        }
    }
}
// ===== CHART INITIALIZATION METHODS =====

private void initializeMiniLineCharts() {
    try {
        // Sample data for the sparklines
        double[] totalData = {30, 45, 35, 50, 60, 55, 70, 65, 75, 80};
        double[] todayData = {40, 35, 45, 40, 42, 38, 48, 45, 50, 55};
        double[] completedData = {20, 25, 30, 28, 35, 32, 40, 38, 45, 50};
        double[] pendingData = {50, 45, 40, 35, 30, 32, 28, 25, 22, 20};

        // Create and attach mini line charts
        LineChart<String, Number> chart1 = createSparkline(totalData, "#10b981", 240, 40);
        LineChart<String, Number> chart2 = createSparkline(todayData, "#3b82f6", 240, 40);
        LineChart<String, Number> chart3 = createSparkline(completedData, "#10b981", 240, 40);
        LineChart<String, Number> chart4 = createSparkline(pendingData, "#f59e0b", 240, 40);

        // Clear and add to the panes
        if (chartContainer1 != null) {
            chartContainer1.getChildren().clear();
            chartContainer1.getChildren().add(chart1);
        }
        if (chartContainer2 != null) {
            chartContainer2.getChildren().clear();
            chartContainer2.getChildren().add(chart2);
        }
        if (chartContainer3 != null) {
            chartContainer3.getChildren().clear();
            chartContainer3.getChildren().add(chart3);
        }
        if (chartContainer4 != null) {
            chartContainer4.getChildren().clear();
            chartContainer4.getChildren().add(chart4);
        }
        
        System.out.println("✅ Mini line charts initialized");
    } catch (Exception e) {
        System.out.println("❌ Error creating mini line charts: " + e.getMessage());
    }
}

private void initializeDonutChart() {
    try {
        // Create donut chart data
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList(
            new PieChart.Data("Confirmed", 60),
            new PieChart.Data("Completed", 25),
            new PieChart.Data("Pending", 25),
            new PieChart.Data("Cancelled", 15)
        );

        // Create or configure the donut chart
        if (donutChart == null) {
            donutChart = new PieChart(pieData);
            donutChart.getStyleClass().add("donut-chart");
            donutChart.setLegendVisible(false); // We'll use custom legend
            donutChart.setLabelsVisible(true);
            donutChart.setClockwise(true);
            donutChart.setStartAngle(90);
            
            // Make it a donut by setting inner radius (CSS will handle this)
            if (donutContainer != null) {
                donutContainer.getChildren().clear();
                donutContainer.getChildren().add(donutChart);
            }
        } else {
            donutChart.setData(pieData);
        }
        
        // Set larger size
        if (donutChart != null) {
            donutChart.setPrefSize(200, 200);
            donutChart.setMinSize(200, 200);
            donutChart.setMaxSize(200, 200);
        }
        
        System.out.println("✅ Donut chart initialized");
    } catch (Exception e) {
        System.out.println("❌ Error creating donut chart: " + e.getMessage());
    }
}

private void initializeLineChart() {
    try {
        // Create line chart for daily patient flow
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        
        // Hide axes for cleaner look
        xAxis.setVisible(false);
        yAxis.setVisible(false);
        
        LineChart<String, Number> lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setLegendVisible(false);
        lineChart.setAnimated(true);
        lineChart.setCreateSymbols(false);
        lineChart.setHorizontalGridLinesVisible(false);
        lineChart.setVerticalGridLinesVisible(false);
        lineChart.getStyleClass().add("line-chart");
        
        // Sample data for daily patient flow
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
        int[] patients = {45, 52, 48, 58, 46, 35, 42};
        
        for (int i = 0; i < days.length; i++) {
            series.getData().add(new XYChart.Data<>(days[i], patients[i]));
        }
        
        lineChart.getData().add(series);
        
        // Apply styling to the line
        lineChart.lookupAll(".chart-series-line").forEach(node -> 
            node.setStyle("-fx-stroke: #3b82f6; -fx-stroke-width: 3px;")
        );
        
        // Set size
        lineChart.setPrefSize(350, 120);
        lineChart.setMinSize(350, 120);
        lineChart.setMaxSize(350, 120);
        
        if (lineContainer != null) {
            lineContainer.getChildren().clear();
            lineContainer.getChildren().add(lineChart);
        }
        
        System.out.println("✅ Line chart initialized");
    } catch (Exception e) {
        System.out.println("❌ Error creating line chart: " + e.getMessage());
    }
}

// This method already exists in your code, but make sure it's there:
private LineChart<String, Number> createSparkline(double[] values, String strokeColor, double prefWidth, double prefHeight) {
    CategoryAxis xAxis = new CategoryAxis();
    NumberAxis yAxis = new NumberAxis();
    xAxis.setAutoRanging(true);
    yAxis.setAutoRanging(true);

    // hide axes for sparkline look
    xAxis.setVisible(false);
    yAxis.setVisible(false);
    xAxis.setOpacity(0);
    yAxis.setOpacity(0);

    LineChart<String, Number> chart = new LineChart<>(xAxis, yAxis);
    chart.setLegendVisible(false);
    chart.setAnimated(false);
    chart.setCreateSymbols(false); // no dots
    chart.setHorizontalGridLinesVisible(false);
    chart.setVerticalGridLinesVisible(false);
    chart.setPrefSize(prefWidth, prefHeight);
    chart.setMinSize(prefWidth, prefHeight);
    chart.setMaxSize(prefWidth, prefHeight);
    chart.getStyleClass().add("mini-line-chart");

    XYChart.Series<String, Number> series = new XYChart.Series<>();
    for (int i = 0; i < values.length; i++) {
        series.getData().add(new XYChart.Data<>(String.valueOf(i), values[i]));
    }
    chart.getData().add(series);

    // Apply stroke color to series using CSS styling on the chart node (safe)
    chart.lookupAll(".chart-series-line").forEach(node -> node.setStyle(String.format("-fx-stroke: %s; -fx-stroke-width: 2px;", strokeColor)));

    return chart;
}

// ===== MISSING HANDLER METHODS =====
@FXML
private void generateQuickReport() {
    showAlert("Quick Report", "Generating daily summary report...");
    // You can implement actual report generation here
}

@FXML
private void syncData() {
    showAlert("Sync Data", "Synchronizing with server...");
    // Refresh all data
    loadDashboardData();
    loadNotifications();
    createAppointmentCarousel();
    refreshAIAssistant();
}

// ===== HELPER METHODS FOR AI ASSISTANT =====
private int getPendingLabResults() {
    // Mock data - replace with actual database query
    return 2;
}

private String getNextAppointmentTime() {
    // Mock data - replace with actual logic
    return "25 minutes";
}

private int getFollowUpPatients() {
    // Mock data - replace with actual database query
    return 1;
}

// ===== AI ASSISTANT SYSTEM =====
private Timeline assistantTimeline;
private String[] assistantMessages = new String[5];
private int currentMessageIndex = 0;

private void initializeAIAssistant() {
    if (lblAIAssistant != null) {
        System.out.println("🚀 Initializing AI Assistant...");
        
        // Initialize messages first
        setupAssistantMessages();
        
        // Show first message immediately
        if (assistantMessages != null && assistantMessages.length > 0 && assistantMessages[0] != null) {
            lblAIAssistant.setText(assistantMessages[0]);
            System.out.println("✅ First AI message set");
        }
        
        // Start cycling after a short delay to ensure UI is ready
        Platform.runLater(() -> {
            startAssistantTimeline();
        });
        
    } else {
        System.out.println("❌ lblAIAssistant is null - cannot initialize AI Assistant");
    }
    
    // Initialize other components if they exist
    if (todayFocusContainer != null) {
        loadTodayFocusCards();
    }
    if (radarMenu != null) {
        initializeRadarMenu();
    }
}

@FXML 
private void testAICycle() {
    System.out.println("=== MANUAL AI CYCLE TEST ===");
    System.out.println("Current index: " + currentMessageIndex);
    cycleAssistantMessage();
}

@FXML
private void debugAIAssistant() {
    System.out.println("=== AI ASSISTANT DEBUG ===");
    System.out.println("Current message index: " + currentMessageIndex);
    System.out.println("Total messages: " + (assistantMessages != null ? assistantMessages.length : "null"));
    System.out.println("lblAIAssistant is null: " + (lblAIAssistant == null));
    System.out.println("Assistant timeline is null: " + (assistantTimeline == null));
    
    if (assistantTimeline != null) {
        System.out.println("Timeline status: " + assistantTimeline.getStatus());
        System.out.println("Timeline cycle duration: " + assistantTimeline.getCycleDuration());
    }
    
    if (assistantMessages != null) {
        for (int i = 0; i < assistantMessages.length; i++) {
            String preview = assistantMessages[i] != null ? 
                assistantMessages[i].substring(0, Math.min(30, assistantMessages[i].length())) + "..." : "null";
            System.out.println("Message " + i + " [" + (i == currentMessageIndex ? "CURRENT" : "      ") + "]: " + preview);
        }
    }
    System.out.println("=== END DEBUG ===");
}
private Map<String, Integer> getNotificationCounts() {
    Map<String, Integer> counts = new HashMap<>();
    counts.put("total", 0);
    counts.put("new", 0);
    counts.put("cancelled", 0);
    
    String sql = "SELECT COUNT(*) as total, " +
                 "SUM(CASE WHEN NotificationType = 'new_appointment' THEN 1 ELSE 0 END) as new_count, " +
                 "SUM(CASE WHEN NotificationType = 'cancellation' THEN 1 ELSE 0 END) as cancelled_count " +
                 "FROM Notifications WHERE DoctorID = ? AND IsRead = 0";
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setInt(1, currentDoctor.getDoctorID());
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            counts.put("total", rs.getInt("total"));
            counts.put("new", rs.getInt("new_count"));
            counts.put("cancelled", rs.getInt("cancelled_count"));
        }
        
    } catch (SQLException e) {
        e.printStackTrace();
    }
    
    return counts;
}
private void setupEnhancedMonitoring() {
    // Enhanced monitoring for appointment changes
    Timeline appointmentMonitor = new Timeline(new KeyFrame(Duration.seconds(30), e -> {
        checkAppointmentChanges();
        refreshAIAssistant(); 
    }));
    appointmentMonitor.setCycleCount(Timeline.INDEFINITE);
    appointmentMonitor.play();
}
private String formatNotificationTime(LocalDateTime timestamp) {
    LocalDateTime now = LocalDateTime.now();
    long minutes = java.time.Duration.between(timestamp, now).toMinutes();
    long hours = java.time.Duration.between(timestamp, now).toHours();
    long days = java.time.Duration.between(timestamp, now).toDays();
    
    if (minutes < 1) return "Just now";
    if (minutes < 60) return minutes + "m ago";
    if (hours < 24) return hours + "h ago";
    return days + "d ago";
}
private void setupAssistantMessages() {
   // CORRECT - using real appointment data:
int totalAppointments = getTotalAppointmentsCount();
int pendingAppointments = getPendingAppointmentsCount(); 
int confirmedAppointments = getConfirmedAppointmentsCount();
int completedAppointments = getCompletedAppointmentsCount();
    
    String doctorName    = currentDoctor != null ? currentDoctor.getFullName().replaceAll("(?i)^Dr\\.?\\s*", "").trim() : "";
    String timeGreeting = getTimeBasedGreeting().toLowerCase();
    
    // Enhanced messages with real appointment data
    assistantMessages = new String[] {
        String.format("%s, Dr. %s! 👋\n\n📊 Practice Overview:\n• %d total appointments\n• %d pending ⏳\n• %d confirmed ✅\n• %d completed 🎯", 
             timeGreeting, doctorName, totalAppointments, pendingAppointments, confirmedAppointments, completedAppointments),

String.format("🔄 Real-time Monitoring Active\n\nYour Practice Status:\n• %d total appointments\n• %d awaiting confirmation\n• %d ready for consultation", 
             totalAppointments, pendingAppointments, confirmedAppointments),
        
        getRecentAppointmentChangeMessage(),
        
        "🧠 Medical Insight:\nPatients appreciate quick confirmation of their appointments. Consider auto-confirming routine checkups.",
        
        "⚡ Efficiency Tip:\nGroup similar appointment types together to reduce context switching and improve patient flow."
    };
}

private String getRecentAppointmentChangeMessage() {
    if (recentAppointmentChanges.isEmpty()) {
        return "📈 Practice Overview\n\nYour schedule is stable today. No recent appointment changes detected.";
    }
    
    StringBuilder changes = new StringBuilder("📈 Recent Schedule Changes:\n\n");
    int maxChanges = Math.min(3, recentAppointmentChanges.size());
    
    for (int i = 0; i < maxChanges; i++) {
        changes.append("• ").append(recentAppointmentChanges.get(i)).append("\n");
    }
    
    if (recentAppointmentChanges.size() > 3) {
        changes.append("• ...and ").append(recentAppointmentChanges.size() - 3).append(" more changes");
    }
    
    return changes.toString();
}

// NEW METHODS: Get TOTAL appointment counts (not just today's)
private int getTotalAppointmentsCount() {
    String sql = "SELECT COUNT(*) as total FROM Appointments WHERE DoctorID = ? AND Status IN ('Pending', 'Confirmed', 'Completed')";
    return getAppointmentCount(sql);
}

private int getPendingAppointmentsCount() {
    String sql = "SELECT COUNT(*) as total FROM Appointments WHERE DoctorID = ? AND Status = 'Pending'";
    return getAppointmentCount(sql);
}

private int getConfirmedAppointmentsCount() {
    String sql = "SELECT COUNT(*) as total FROM Appointments WHERE DoctorID = ? AND Status = 'Confirmed'";
    return getAppointmentCount(sql);
}

private int getCompletedAppointmentsCount() {
    String sql = "SELECT COUNT(*) as total FROM Appointments WHERE DoctorID = ? AND Status = 'Completed'";
    return getAppointmentCount(sql);
}

private int getAppointmentCount(String sql) {
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setInt(1, currentDoctor.getDoctorID());
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            return rs.getInt("total");
        }
    } catch (SQLException e) {
        System.out.println("❌ Error getting appointment count: " + e.getMessage());
        e.printStackTrace();
    }
    return 0;
}

private String getPriorityAction(int pending, int confirmed) {
    if (pending > 3) return "Focus on " + pending + " pending consultations";
    if (confirmed > 0) return "Start with " + confirmed + " confirmed appointments"; 
    if (pending > 0) return "Address " + pending + " waiting patients";
    return "Review your schedule and patient records";
}

private void startAssistantTimeline() {
    // Stop any existing timeline
    if (assistantTimeline != null) {
        assistantTimeline.stop();
        assistantTimeline = null;
    }
    
    System.out.println("🔄 Creating NEW AI Assistant timeline (10 second intervals)...");
    
    // FIXED: Added the missing cycleAssistantMessage() call
    assistantTimeline = new Timeline(new KeyFrame(Duration.seconds(10), e -> {
        System.out.println("⏰⏰⏰ 10 seconds elapsed - cycling to next AI message ⏰⏰⏰");
        cycleAssistantMessage();
    }));
    
    assistantTimeline.setCycleCount(Timeline.INDEFINITE);
    assistantTimeline.play();
    
    System.out.println("✅✅✅ AI Assistant timeline STARTED - cycling every 10 seconds ✅✅✅");
}

private void cycleAssistantMessage() {
    if (assistantMessages == null || assistantMessages.length == 0) {
        System.out.println("⚠ No assistant messages found, reinitializing...");
        setupAssistantMessages();
        return;
    }
    
    int previousIndex = currentMessageIndex;
    currentMessageIndex = (currentMessageIndex + 1) % assistantMessages.length;
    
    System.out.println("🔄 Cycling AI message from index " + previousIndex + " to " + currentMessageIndex);
    
    if (lblAIAssistant != null && assistantMessages[currentMessageIndex] != null) {
        lblAIAssistant.setText(assistantMessages[currentMessageIndex]);
        System.out.println("✅ Message updated to index: " + currentMessageIndex);
    } else {
        System.out.println("❌ Cannot update AI assistant - label or message is null");
    }
}

private void typewriterEffect(String message) {
    if (lblAIAssistant == null) return;
    
    lblAIAssistant.setText("");
    final String finalMessage = message;
    
    Timeline typewriter = new Timeline();
    final int[] currentChar = {0};
    
    KeyFrame keyFrame = new KeyFrame(Duration.millis(30), e -> {
        if (currentChar[0] < finalMessage.length()) {
            lblAIAssistant.setText(finalMessage.substring(0, currentChar[0] + 1));
            currentChar[0]++;
        }
    });
    
    typewriter.getKeyFrames().add(keyFrame);
    typewriter.setCycleCount(finalMessage.length());
    typewriter.play();
}

@FXML
private void refreshAIAssistant() {
    setupAssistantMessages();
    typewriterEffect(assistantMessages[0]);
}

// ===== RADAR MENU =====
private void initializeRadarMenu() {
    if (radarMenu == null) {
        System.out.println("❌ Radar menu not found");
        return;
    }
    
    // Clear any existing items
    radarMenu.getChildren().removeIf(node -> node.getStyleClass().contains("radar-item"));
    
    // Functional Quick Access items
    String[][] radarItems = {
        {"💬", "Messages", "#3b82f6", "messages"},
        {"📅", "Schedule", "#10b981", "schedule"}, 
        {"📝", "Notes", "#8b5cf6", "notes"},
        {"🧪", "Lab Results", "#f59e0b", "lab"},
        {"📊", "Analytics", "#ef4444", "analytics"},
        {"⚙", "Settings", "#6b7280", "settings"}
    };
    
    // 🎯 INCREASED RADIUS FOR BETTER SPACING (NO OVERLAP)
    double radius = 90; // Increased from 85 for more space
    double angleStep = 2 * Math.PI / radarItems.length;
    
    for (int i = 0; i < radarItems.length; i++) {
        double angle = i * angleStep;
        double x = radius * Math.cos(angle);
        double y = radius * Math.sin(angle);
        
        StackPane radarItem = createRadarItem(radarItems[i][0], radarItems[i][1], radarItems[i][2], x, y, radarItems[i][3]);
        radarMenu.getChildren().add(radarItem);
    }
    
    System.out.println("✅ Floating Quick Access initialized with " + radarItems.length + " items - PRECISE HIT DETECTION");
}

private StackPane createRadarItem(String icon, String label, String color, double x, double y, String actionType) {
    StackPane item = new StackPane();
    item.getStyleClass().add("radar-item");
    item.setTranslateX(x);
    item.setTranslateY(y);
    
    // 🎯 PRECISE HIT DETECTION - Circle handles all mouse events
    item.setPickOnBounds(false);

    Circle bg = new Circle(24);
    bg.setFill(Color.web(color + "40"));
    bg.setStroke(Color.web(color));
    bg.setStrokeWidth(2);
    bg.setPickOnBounds(true); // Circle handles mouse events

    Label iconLabel = new Label(icon);
    iconLabel.getStyleClass().add("radar-icon");
    iconLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

    Tooltip tooltip = new Tooltip(label);
    tooltip.setShowDelay(Duration.millis(500));
    Tooltip.install(bg, tooltip);

    item.getChildren().addAll(bg, iconLabel);

    // 🎯 ALL MOUSE EVENTS ON THE CIRCLE ONLY
    bg.setOnMouseEntered(e -> {
        bg.setFill(Color.web(color + "60"));
        bg.setStrokeWidth(3);
        item.setScaleX(1.2);
        item.setScaleY(1.2);
        item.toFront();
        item.setCursor(Cursor.HAND);
        e.consume();
    });

    bg.setOnMouseExited(e -> {
        bg.setFill(Color.web(color + "40"));
        bg.setStrokeWidth(2);
        item.setScaleX(1.0);
        item.setScaleY(1.0);
        item.setCursor(Cursor.DEFAULT);
        e.consume();
    });

    bg.setOnMousePressed(e -> {
        bg.setFill(Color.web(color + "80"));
        item.setScaleX(1.1);
        item.setScaleY(1.1);
        e.consume();
    });

    bg.setOnMouseReleased(e -> {
        if (bg.isHover()) {
            bg.setFill(Color.web(color + "60"));
            item.setScaleX(1.2);
            item.setScaleY(1.2);
        } else {
            bg.setFill(Color.web(color + "40"));
            item.setScaleX(1.0);
            item.setScaleY(1.0);
        }
        e.consume();
    });

    bg.setOnMouseClicked(e -> {
        System.out.println("🎯 Quick Access clicked: " + label + " - Action: " + actionType);
        
        // Click animation
        FadeTransition pulse = new FadeTransition(Duration.millis(200), bg);
        pulse.setFromValue(1.0);
        pulse.setToValue(0.6);
        pulse.setCycleCount(2);
        pulse.setAutoReverse(true);
        pulse.play();
        
        // Handle click
        PauseTransition clickDelay = new PauseTransition(Duration.millis(150));
        clickDelay.setOnFinished(event -> handleQuickAccessClick(actionType, label));
        clickDelay.play();
        
        e.consume();
    });

    return item;
}

private void handleQuickAccessClick(String actionType, String label) {
    System.out.println("🚀 HANDLE QUICK ACCESS CLICK CALLED: " + label + " - " + actionType);
    
    // Add a small delay to ensure click animation is visible
    PauseTransition clickDelay = new PauseTransition(Duration.millis(100));
    clickDelay.setOnFinished(e -> {
        switch (actionType) {
            case "messages":
                System.out.println("📨 Opening Global Messages Dashboard...");
                openGlobalMessages();
                break;
            case "schedule":
                System.out.println("📅 Opening Full Schedule...");
                showFullSchedule();
                break;
            case "notes":
                System.out.println("📝 Opening Quick Notes...");
                openQuickNotes();
                break;
            case "lab":
                System.out.println("🧪 Lab Results - Coming Soon");
                showComingSoon("Lab Results", "Lab results dashboard coming in the next update!");
                break;
            case "analytics":
                System.out.println("📊 Analytics - In Development");
                showComingSoon("Analytics", "Advanced analytics dashboard in development!");
                break;
            case "settings":
                System.out.println("⚙ Settings - Next Update");
                showComingSoon("Settings", "Quick settings panel coming soon!");
                break;
            default:
                System.out.println("❓ Unknown Quick Access item: " + label);
        }
    });
    clickDelay.play();
}

private void openGlobalMessages() {
    System.out.println("🚀 Opening Global Messages Dashboard (Fixed)");
    
    try {
        // HIDE all other views
        setViewVisibility(mainDashboard, false);
        setViewVisibility(fullScheduleView, false);
        setViewVisibility(allPatientsView, false);
        
        // Create global messages view if it doesn't exist
        if (globalMessagesView == null) {
            createGlobalMessagesView();
        }
        
        // SHOW global messages
        setViewVisibility(globalMessagesView, true);
        
        System.out.println("✅ Global Messages opened properly");
        
    } catch (Exception e) {
        System.out.println("❌ Error opening global messages: " + e.getMessage());
        e.printStackTrace();
        showAlert("Error", "Failed to open global messages: " + e.getMessage());
    }
}

private void createGlobalMessagesView() {
    globalMessagesView = new VBox();
    globalMessagesView.setStyle("-fx-background-color: #f8fafc;");
    globalMessagesView.setVisible(false);
    globalMessagesView.setManaged(false);
    
    // ===== HEADER =====
    HBox header = new HBox(15);
    header.setPadding(new Insets(20));
    header.setStyle("-fx-background-color: #1e40af; -fx-text-fill: white;");
    header.setAlignment(Pos.CENTER_LEFT);
    
    Button backBtn = new Button("← Back to Dashboard");
    backBtn.setStyle("-fx-background-color: rgba(255,255,255,0.2); -fx-text-fill: white; -fx-background-radius: 8; -fx-padding: 8 16; -fx-font-size: 13px; -fx-font-weight: 600; -fx-cursor: hand;");
    backBtn.setOnAction(e -> showDashboard());
    
    VBox titleBox = new VBox(5);
    Label title = new Label("💬 Patient Conversations");
    title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");
    
    Label subtitle = new Label("Patients you've exchanged messages with");
    subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: rgba(255,255,255,0.9);");
    
    titleBox.getChildren().addAll(title, subtitle);
    
    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);
    
    Label totalCount = new Label("Loading...");
    totalCount.setStyle("-fx-text-fill: white; -fx-font-size: 12px; -fx-font-weight: bold;");
    
    header.getChildren().addAll(backBtn, titleBox, spacer, totalCount);
    
    // ===== FILTER BAR =====
    HBox filterBar = new HBox(15);
    filterBar.setPadding(new Insets(15, 20, 15, 20));
    filterBar.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0; -fx-border-width: 0 0 1 0;");
    filterBar.setAlignment(Pos.CENTER_LEFT);
    
    TextField searchField = new TextField();
    searchField.setPromptText("🔍 Search patients...");
    searchField.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 8 15; -fx-pref-width: 250;");
    
    HBox filterTabs = new HBox(5);
    filterTabs.setAlignment(Pos.CENTER_LEFT);
    
    ToggleGroup filterGroup = new ToggleGroup();
    
    ToggleButton allBtn = new ToggleButton("All");
    ToggleButton unreadBtn = new ToggleButton("Unread");
    ToggleButton recentBtn = new ToggleButton("Recent");
    
    allBtn.setToggleGroup(filterGroup);
    unreadBtn.setToggleGroup(filterGroup);
    recentBtn.setToggleGroup(filterGroup);
    allBtn.setSelected(true);
    
    // Style filter buttons
    for (ToggleButton btn : Arrays.asList(allBtn, unreadBtn, recentBtn)) {
        btn.setStyle("-fx-background-color: #f1f5f9; -fx-text-fill: #475569; -fx-background-radius: 15; -fx-padding: 6 12; -fx-font-size: 12px; -fx-font-weight: bold; -fx-cursor: hand;");
        btn.setUserData(btn.getText().toLowerCase());
    }
    
    allBtn.setStyle("-fx-background-color: #1e40af; -fx-text-fill: white; -fx-background-radius: 15; -fx-padding: 6 12; -fx-font-size: 12px; -fx-font-weight: bold; -fx-cursor: hand;");
    
    filterTabs.getChildren().addAll(allBtn, unreadBtn, recentBtn);
    
    Region filterSpacer = new Region();
    HBox.setHgrow(filterSpacer, Priority.ALWAYS);
    
    filterBar.getChildren().addAll(searchField, filterTabs, filterSpacer);
    
    // ===== PATIENTS LIST =====
    VBox patientsList = new VBox();
    patientsList.setPadding(new Insets(10));
    patientsList.setSpacing(2);
    
    ScrollPane scrollPane = new ScrollPane(patientsList);
    scrollPane.setFitToWidth(true);
    scrollPane.setStyle("-fx-background: transparent; -fx-border-color: transparent;");
    scrollPane.setVvalue(0);
    
    // ===== ASSEMBLE THE VIEW =====
    globalMessagesView.getChildren().addAll(header, filterBar, scrollPane);
    
    // Add to main container
    Pane centerPane = (Pane) mainContainer.getCenter();
    if (!centerPane.getChildren().contains(globalMessagesView)) {
        centerPane.getChildren().add(globalMessagesView);
    }
    
    // ===== LOAD PATIENT CONVERSATIONS =====
    loadPatientConversations(patientsList, totalCount, "all", "");
    
    // ===== EVENT HANDLERS =====
    // Filter change handler
    filterGroup.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
        if (newToggle != null) {
            String filter = newToggle.getUserData().toString();
            String searchText = searchField.getText();
            loadPatientConversations(patientsList, totalCount, filter, searchText);
            
            // Update button styles
            for (ToggleButton btn : Arrays.asList(allBtn, unreadBtn, recentBtn)) {
                if (btn.isSelected()) {
                    btn.setStyle("-fx-background-color: #1e40af; -fx-text-fill: white; -fx-background-radius: 15; -fx-padding: 6 12; -fx-font-size: 12px; -fx-font-weight: bold; -fx-cursor: hand;");
                } else {
                    btn.setStyle("-fx-background-color: #f1f5f9; -fx-text-fill: #475569; -fx-background-radius: 15; -fx-padding: 6 12; -fx-font-size: 12px; -fx-font-weight: bold; -fx-cursor: hand;");
                }
            }
        }
    });
    
    // Search handler
    searchField.textProperty().addListener((obs, oldVal, newVal) -> {
        String filter = ((ToggleButton)filterGroup.getSelectedToggle()).getUserData().toString();
        loadPatientConversations(patientsList, totalCount, filter, newVal);
    });
}

private void loadPatientConversations(VBox patientsList, Label totalCount, String filter, String searchText) {
    patientsList.getChildren().clear();
    
    // FIXED SQL QUERY - SQL Server compatible (ORDER BY in SELECT for DISTINCT)
    String sql = """
        SELECT 
            p.PatientID,
            p.Username AS PatientName,
            (SELECT TOP 1 MessageText FROM Messages 
             WHERE AppointmentID IN (SELECT AppointmentID FROM Appointments WHERE PatientID = p.PatientID AND DoctorID = ?)
             ORDER BY CreatedAt DESC) AS LastMessage,
            (SELECT TOP 1 CreatedAt FROM Messages 
             WHERE AppointmentID IN (SELECT AppointmentID FROM Appointments WHERE PatientID = p.PatientID AND DoctorID = ?)
             ORDER BY CreatedAt DESC) AS LastMessageTime,
            (SELECT COUNT(*) FROM Messages 
             WHERE AppointmentID IN (SELECT AppointmentID FROM Appointments WHERE PatientID = p.PatientID AND DoctorID = ?)
             AND SenderType = 'Patient' AND IsRead = 0) AS UnreadCount,
            -- Add the ordering column to SELECT for DISTINCT compatibility
            CASE 
                WHEN (SELECT TOP 1 CreatedAt FROM Messages 
                      WHERE AppointmentID IN (SELECT AppointmentID FROM Appointments WHERE PatientID = p.PatientID AND DoctorID = ?)
                      ORDER BY CreatedAt DESC) IS NULL THEN 1 
                ELSE 0 
            END AS OrderPriority,
            (SELECT TOP 1 CreatedAt FROM Messages 
             WHERE AppointmentID IN (SELECT AppointmentID FROM Appointments WHERE PatientID = p.PatientID AND DoctorID = ?)
             ORDER BY CreatedAt DESC) AS OrderTime
        FROM Patients p
        INNER JOIN Appointments a ON p.PatientID = a.PatientID
        WHERE a.DoctorID = ?
        AND (? = '' OR p.Username LIKE ?)
        GROUP BY p.PatientID, p.Username  -- Use GROUP BY instead of DISTINCT
        ORDER BY OrderPriority, OrderTime DESC
        """;
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setInt(1, currentDoctor.getDoctorID());
        stmt.setInt(2, currentDoctor.getDoctorID());
        stmt.setInt(3, currentDoctor.getDoctorID());
        stmt.setInt(4, currentDoctor.getDoctorID());
        stmt.setInt(5, currentDoctor.getDoctorID());
        stmt.setInt(6, currentDoctor.getDoctorID());
        stmt.setString(7, "%" + searchText + "%");
        stmt.setString(8, "%" + searchText + "%");
        
        ResultSet rs = stmt.executeQuery();
        
        int patientCount = 0;
        int unreadTotal = 0;
        
        while (rs.next()) {
            int patientId = rs.getInt("PatientID");
            String patientName = rs.getString("PatientName");
            String lastMessage = rs.getString("LastMessage");
            Timestamp lastMessageTime = rs.getTimestamp("LastMessageTime");
            int unreadCount = rs.getInt("UnreadCount");
            
            // Apply filters
            if (filter.equals("unread") && unreadCount == 0) continue;
            if (filter.equals("recent") && (lastMessageTime == null || 
                lastMessageTime.toLocalDateTime().isBefore(LocalDateTime.now().minusDays(7)))) continue;
            
            unreadTotal += unreadCount;
            patientCount++;
            
            // Create patient conversation item
            HBox patientItem = createPatientConversationItem(
                patientId, patientName, lastMessage, lastMessageTime, unreadCount
            );
            patientsList.getChildren().add(patientItem);
        }
        
        // Update total count
        String countText = patientCount + " patients";
        if (unreadTotal > 0) {
            countText += " • " + unreadTotal + " unread";
        }
        totalCount.setText(countText);
        
        if (patientCount == 0) {
            Label emptyState = new Label("No patient conversations found");
            emptyState.setStyle("-fx-text-fill: #64748b; -fx-font-size: 14px; -fx-padding: 40; -fx-alignment: center;");
            patientsList.getChildren().add(emptyState);
        }
        
    } catch (SQLException e) {
        System.out.println("❌ Error loading patient conversations: " + e.getMessage());
        e.printStackTrace();
        
        Label errorLabel = new Label("Error loading conversations");
        errorLabel.setStyle("-fx-text-fill: #ef4444; -fx-font-size: 14px; -fx-padding: 20; -fx-alignment: center;");
        patientsList.getChildren().add(errorLabel);
    }
}
private HBox createPatientConversationItem(int patientId, String patientName, String lastMessage, 
                                         Timestamp lastMessageTime, int unreadCount) {
    HBox item = new HBox(15);
    item.setPadding(new Insets(15));
    item.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0; -fx-border-width: 0 0 1 0; -fx-cursor: hand;");
    item.setAlignment(Pos.CENTER_LEFT);
    
    // Patient avatar
    StackPane avatar = new StackPane();
    Circle circle = new Circle(25);
    circle.setFill(createPatientGradient(patientName));
    
    Label initials = new Label(getInitials(patientName));
    initials.setStyle("-fx-text-fill: white; -fx-font-size: 12px; -fx-font-weight: bold;");
    
    avatar.getChildren().addAll(circle, initials);
    
    // Patient info
    VBox patientInfo = new VBox(5);
    patientInfo.setAlignment(Pos.CENTER_LEFT);
    HBox.setHgrow(patientInfo, Priority.ALWAYS);
    
    HBox nameRow = new HBox(10);
    nameRow.setAlignment(Pos.CENTER_LEFT);
    
    Label nameLabel = new Label(patientName);
    nameLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
    
    // Unread badge
    if (unreadCount > 0) {
        Label unreadBadge = new Label(String.valueOf(unreadCount));
        unreadBadge.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 2 6; -fx-background-radius: 10;");
        nameRow.getChildren().add(unreadBadge);
    }
    
    nameRow.getChildren().add(nameLabel);
    
    // Message preview
    String previewText = lastMessage != null ? 
        (lastMessage.length() > 60 ? lastMessage.substring(0, 60) + "..." : lastMessage) 
        : "No messages yet";
    Label messagePreview = new Label(previewText);
    messagePreview.setStyle("-fx-font-size: 14px; -fx-text-fill: #64748b; -fx-wrap-text: true;");
    messagePreview.setMaxWidth(400);
    
    patientInfo.getChildren().addAll(nameRow, messagePreview);
    
    // Time
    String timeText = "No messages";
    if (lastMessageTime != null) {
        LocalDateTime messageTime = lastMessageTime.toLocalDateTime();
        timeText = formatMessageTime(messageTime);
    }
    
    Label timeLabel = new Label(timeText);
    timeLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #94a3b8; -fx-font-weight: 600;");
    
    item.getChildren().addAll(avatar, patientInfo, timeLabel);
    
    // Click handler - open this patient's conversation
    item.setOnMouseClicked(e -> {
        openPatientConversation(patientId, patientName);
    });
    
    // Hover effects
    item.setOnMouseEntered(e -> {
        item.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-width: 0 0 1 0; -fx-cursor: hand;");
    });
    
    item.setOnMouseExited(e -> {
        item.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0; -fx-border-width: 0 0 1 0; -fx-cursor: hand;");
    });
    
    return item;
}


private void setViewVisibility(Node view, boolean visible) {
    if (view != null) {
        view.setVisible(visible);
        view.setManaged(visible);
    }
}
private void loadGlobalConversationsForEmbeddedView(VBox messagesList, Label totalCount, String filter, String searchText) {
    messagesList.getChildren().clear();
    
    try {
        // SIMPLIFIED QUERY - No more LastMessageTime issues
       String sql = """
    SELECT DISTINCT 
        p.PatientID,
        p.Username AS PatientName,
        (SELECT TOP 1 MessageText FROM Messages 
         WHERE AppointmentID IN (SELECT AppointmentID FROM Appointments WHERE PatientID = p.PatientID AND DoctorID = ?)
         ORDER BY CreatedAt DESC) AS LastMessage,
        (SELECT TOP 1 CreatedAt FROM Messages 
         WHERE AppointmentID IN (SELECT AppointmentID FROM Appointments WHERE PatientID = p.PatientID AND DoctorID = ?)
         ORDER BY CreatedAt DESC) AS LastMessageTime,
        (SELECT COUNT(*) FROM Messages 
         WHERE AppointmentID IN (SELECT AppointmentID FROM Appointments WHERE PatientID = p.PatientID AND DoctorID = ?)
         AND SenderType = 'Patient' AND IsRead = 0) AS UnreadCount,
        a.Status AS AppointmentStatus
    FROM Patients p
    INNER JOIN Appointments a ON p.PatientID = a.PatientID
    WHERE a.DoctorID = ?
    AND (? = '' OR LOWER(p.Username) LIKE LOWER(?))
    ORDER BY LastMessageTime DESC
    """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
           stmt.setInt(1, currentDoctor.getDoctorID());
stmt.setInt(2, currentDoctor.getDoctorID()); 
stmt.setInt(3, currentDoctor.getDoctorID());
stmt.setInt(4, currentDoctor.getDoctorID());
stmt.setString(5, "%" + searchText + "%");
stmt.setString(6, "%" + searchText + "%");

            
            ResultSet rs = stmt.executeQuery();
            
            int conversationCount = 0;
            int unreadTotal = 0;
            
            while (rs.next()) {
                int patientId = rs.getInt("PatientID");
                String patientName = rs.getString("PatientName");
                String lastMessage = rs.getString("LastMessage");
                Timestamp lastMessageTime = rs.getTimestamp("LastMessageTime");
                int unreadCount = rs.getInt("UnreadCount");
                String appointmentStatus = rs.getString("AppointmentStatus");
                
                // Apply filters
                if (filter.equals("unread") && unreadCount == 0) continue;
                if (filter.equals("urgent") && !"Urgent".equals(appointmentStatus)) continue;
                
                unreadTotal += unreadCount;
                conversationCount++;
                
                // Create conversation item
                HBox conversationItem = createConversationItem(
                    patientId, patientName, lastMessage, lastMessageTime, unreadCount, appointmentStatus
                );
                messagesList.getChildren().add(conversationItem);
            }
            
            // Update total count
            String countText = conversationCount + " conversations";
            if (unreadTotal > 0) {
                countText += " • " + unreadTotal + " unread";
            }
            totalCount.setText(countText);
            
            if (conversationCount == 0) {
                Label emptyState = new Label("No conversations found");
                emptyState.setStyle("-fx-text-fill: #64748b; -fx-font-size: 14px; -fx-padding: 40; -fx-alignment: center;");
                messagesList.getChildren().add(emptyState);
            }
        }
        
    } catch (SQLException e) {
        System.out.println("❌ Error loading conversations: " + e.getMessage());
        e.printStackTrace();
        
        Label errorLabel = new Label("Error loading conversations");
        errorLabel.setStyle("-fx-text-fill: #ef4444; -fx-font-size: 14px; -fx-padding: 20; -fx-alignment: center;");
        messagesList.getChildren().add(errorLabel);
    }
}

// 🆕 NEW METHOD: Load Global Conversations
private void loadGlobalConversations(VBox messagesList, Label totalCount, String filter, String searchText) {
    messagesList.getChildren().clear();
    
    try {
       String sql = """
    SELECT DISTINCT 
        p.PatientID,
        p.Username AS PatientName,
        (SELECT TOP 1 MessageText FROM Messages 
         WHERE AppointmentID IN (SELECT AppointmentID FROM Appointments WHERE PatientID = p.PatientID AND DoctorID = ?)
         ORDER BY CreatedAt DESC) AS LastMessage,
        (SELECT TOP 1 CreatedAt FROM Messages 
         WHERE AppointmentID IN (SELECT AppointmentID FROM Appointments WHERE PatientID = p.PatientID AND DoctorID = ?)
         ORDER BY CreatedAt DESC) AS LastMessageTime,  // This alias is fine
        (SELECT COUNT(*) FROM Messages 
         WHERE AppointmentID IN (SELECT AppointmentID FROM Appointments WHERE PatientID = p.PatientID AND DoctorID = ?)
         AND SenderType = 'Patient' AND IsRead = 0) AS UnreadCount,
        a.Status AS AppointmentStatus
    FROM Patients p
    INNER JOIN Appointments a ON p.PatientID = a.PatientID
    WHERE a.DoctorID = ?
    AND (? = '' OR LOWER(p.Username) LIKE LOWER(?))
    ORDER BY CASE WHEN (SELECT TOP 1 CreatedAt FROM Messages 
                       WHERE AppointmentID IN (SELECT AppointmentID FROM Appointments WHERE PatientID = p.PatientID AND DoctorID = ?)
                       ORDER BY CreatedAt DESC) IS NULL THEN 1 ELSE 0 END, 
             (SELECT TOP 1 CreatedAt FROM Messages 
              WHERE AppointmentID IN (SELECT AppointmentID FROM Appointments WHERE PatientID = p.PatientID AND DoctorID = ?)
              ORDER BY CreatedAt DESC) DESC
    """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
         stmt.setInt(1, currentDoctor.getDoctorID());
stmt.setInt(2, currentDoctor.getDoctorID());
stmt.setInt(3, currentDoctor.getDoctorID());
stmt.setInt(4, currentDoctor.getDoctorID());
stmt.setString(5, "%" + searchText + "%");
stmt.setString(6, "%" + searchText + "%");
stmt.setInt(7, currentDoctor.getDoctorID());  // Additional parameter
stmt.setInt(8, currentDoctor.getDoctorID());  // Additional parameter
            
            ResultSet rs = stmt.executeQuery();
            
            int conversationCount = 0;
            int unreadTotal = 0;
            
            while (rs.next()) {
                int patientId = rs.getInt("PatientID");
                String patientName = rs.getString("PatientName");
                String lastMessage = rs.getString("LastMessage");
                Timestamp lastMessageTime = rs.getTimestamp("LastMessageTime");
                int unreadCount = rs.getInt("UnreadCount");
                String appointmentStatus = rs.getString("AppointmentStatus");
                
                // Apply filters
                if (filter.equals("unread") && unreadCount == 0) continue;
                if (filter.equals("urgent") && !"Urgent".equals(appointmentStatus)) continue;
                
                unreadTotal += unreadCount;
                conversationCount++;
                
                // Create conversation item
                HBox conversationItem = createConversationItem(
                    patientId, patientName, lastMessage, lastMessageTime, unreadCount, appointmentStatus
                );
                messagesList.getChildren().add(conversationItem);
            }
            
            // Update total count
            String countText = conversationCount + " conversations";
            if (unreadTotal > 0) {
                countText += " • " + unreadTotal + " unread";
            }
            totalCount.setText(countText);
            
            // Show empty state if no results
            if (conversationCount == 0) {
                Label emptyState = new Label("No conversations found");
                emptyState.setStyle("-fx-text-fill: #64748b; -fx-font-size: 14px; -fx-padding: 40; -fx-alignment: center;");
                emptyState.setMaxWidth(Double.MAX_VALUE);
                emptyState.setAlignment(Pos.CENTER);
                messagesList.getChildren().add(emptyState);
            }
        }
        
    } catch (SQLException e) {
        System.out.println("❌ Error loading conversations: " + e.getMessage());
        e.printStackTrace();
        
        Label errorLabel = new Label("Error loading conversations");
        errorLabel.setStyle("-fx-text-fill: #ef4444; -fx-font-size: 14px; -fx-padding: 20; -fx-alignment: center;");
        messagesList.getChildren().add(errorLabel);
    }
}

// 🆕 NEW METHOD: Create Conversation Item
private HBox createConversationItem(int patientId, String patientName, String lastMessage, 
                                   Timestamp lastMessageTime, int unreadCount, String appointmentStatus) {
    HBox item = new HBox(15);
    item.setPadding(new Insets(15));
    item.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0; -fx-border-width: 0 0 1 0; -fx-cursor: hand;");
    item.setAlignment(Pos.CENTER_LEFT);
    
    // Status indicator
    Circle statusIndicator = new Circle(5);
    if ("Urgent".equals(appointmentStatus)) {
        statusIndicator.setFill(Color.web("#ef4444")); // Red for urgent
    } else if (unreadCount > 0) {
        statusIndicator.setFill(Color.web("#3b82f6")); // Blue for unread
    } else {
        statusIndicator.setFill(Color.web("#10b981")); // Green for read/online
    }
    
    // Patient info
    VBox patientInfo = new VBox(5);
    patientInfo.setAlignment(Pos.CENTER_LEFT);
    HBox.setHgrow(patientInfo, Priority.ALWAYS);
    
    HBox nameRow = new HBox(10);
    nameRow.setAlignment(Pos.CENTER_LEFT);
    
    Label nameLabel = new Label(patientName);
    nameLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
    
    // Unread badge
    if (unreadCount > 0) {
        Label unreadBadge = new Label(String.valueOf(unreadCount));
        unreadBadge.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 2 6; -fx-background-radius: 10;");
        nameRow.getChildren().add(unreadBadge);
    }
    
    // Urgent badge
    if ("Urgent".equals(appointmentStatus)) {
        Label urgentBadge = new Label("URGENT");
        urgentBadge.setStyle("-fx-background-color: #fef3c7; -fx-text-fill: #d97706; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 2 6; -fx-background-radius: 8;");
        nameRow.getChildren().add(urgentBadge);
    }
    
    // Message preview
    Label messagePreview = new Label(lastMessage != null ? lastMessage : "No messages yet");
    messagePreview.setStyle("-fx-font-size: 14px; -fx-text-fill: #64748b; -fx-wrap-text: true;");
    messagePreview.setMaxWidth(400);
    
    // Time
    String timeText = "No messages";
    if (lastMessageTime != null) {
        LocalDateTime messageTime = lastMessageTime.toLocalDateTime();
        LocalDateTime now = LocalDateTime.now();
        
        if (messageTime.toLocalDate().equals(now.toLocalDate())) {
            // Today
            timeText = messageTime.format(DateTimeFormatter.ofPattern("h:mm a"));
        } else if (messageTime.toLocalDate().equals(now.minusDays(1).toLocalDate())) {
            // Yesterday
            timeText = "Yesterday";
        } else {
            // Older
            timeText = messageTime.format(DateTimeFormatter.ofPattern("MMM d"));
        }
    }
    
    Label timeLabel = new Label(timeText);
    timeLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #94a3b8; -fx-font-weight: 600;");
    
    patientInfo.getChildren().addAll(nameRow, messagePreview);
    
    item.getChildren().addAll(statusIndicator, patientInfo, timeLabel);
    
    // Click handler - open this conversation
    item.setOnMouseClicked(e -> {
        // Find and open the appointment for this patient
        openPatientConversation(patientId, patientName);
        ((Stage) item.getScene().getWindow()).close(); // Close the global messages window
    });
    
    // Hover effects
    item.setOnMouseEntered(e -> {
        item.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-width: 0 0 1 0; -fx-cursor: hand;");
    });
    
    item.setOnMouseExited(e -> {
        item.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0; -fx-border-width: 0 0 1 0; -fx-cursor: hand;");
    });
    
    return item;
}

// 🆕 NEW METHOD: Open Patient Conversation
private void openPatientConversation(int patientId, String patientName) {
    System.out.println("🎯 Opening conversation with patient: " + patientName);
    
    try {
        // Find the most recent appointment with this patient
        String sql = """
            SELECT TOP 1 AppointmentID 
            FROM Appointments 
            WHERE PatientID = ? AND DoctorID = ?
            ORDER BY AppointmentDate DESC
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, patientId);
            stmt.setInt(2, currentDoctor.getDoctorID());
            
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                int appointmentId = rs.getInt("AppointmentID");
                System.out.println("✅ Found appointment ID: " + appointmentId + " for patient: " + patientName);
                
                // Close global messages view first
                setViewVisibility(globalMessagesView, false);
                
                // Show the main dashboard where appointment modal exists
                showDashboard();
                
                // Open the appointment details which will show the messages tab
                openAppointmentDetails(appointmentId);
                
                // Switch to the Messages tab programmatically
                switchToMessagesTab();
                
            } else {
                showAlert("Info", "No appointments found for " + patientName);
            }
        }
        
    } catch (SQLException e) {
        System.out.println("❌ Error opening patient conversation: " + e.getMessage());
        e.printStackTrace();
        showAlert("Error", "Failed to open conversation: " + e.getMessage());
    }
}
private void switchToMessagesTab() {
    if (tabPaneAppointmentDetails != null) {
        // Wait a bit for the modal to open, then switch to Messages tab
        PauseTransition delay = new PauseTransition(Duration.millis(500));
        delay.setOnFinished(e -> {
            // Find the Messages tab (usually tab index 3)
            if (tabPaneAppointmentDetails.getTabs().size() > 3) {
                Tab messagesTab = tabPaneAppointmentDetails.getTabs().get(3);
                tabPaneAppointmentDetails.getSelectionModel().select(messagesTab);
                System.out.println("✅ Switched to Messages tab");
                
                // Ensure messages are loaded
                loadMessagesForAppointment();
            } else {
                System.out.println("❌ Messages tab not found - available tabs: " + tabPaneAppointmentDetails.getTabs().size());
            }
        });
        delay.play();
    } else {
        System.out.println("❌ tabPaneAppointmentDetails is null");
    }
}
// === REAL DOCTOR MESSAGING ===
private void sendMessageToPatient(int patientID, String patientName, String messageText, String messageType) {
    try (Connection conn = DatabaseConnection.getConnection()) {
        String sql = """
            INSERT INTO PatientMessages (PatientID, DoctorID, DoctorName, MessageText, MessageType) 
            VALUES (?, ?, ?, ?, ?)
            """;
        
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, patientID);
        stmt.setInt(2, currentDoctor.getDoctorID());
        stmt.setString(3, currentDoctor.getFullName());
        stmt.setString(4, messageText);
        stmt.setString(5, messageType);
        
        int rowsAffected = stmt.executeUpdate();
        
        if (rowsAffected > 0) {
            showAlert("Success", "Message sent to " + patientName);
            // Refresh if in messages view
            if (globalMessagesView != null && globalMessagesView.isVisible()) {
                // Refresh the messages view
            }
        } else {
            showAlert("Error", "Failed to send message");
        }
        
    } catch (SQLException e) {
        e.printStackTrace();
        showAlert("Error", "Failed to send message: " + e.getMessage());
    }
}

// Method to show message dialog in patient details
public void showSendMessageToPatientDialog(int patientID, String patientName) {
    // Create dialog
    Dialog<String> dialog = new Dialog<>();
    dialog.setTitle("Send Message to Patient");
    dialog.setHeaderText("Send message to " + patientName);

    // Set the button types
    ButtonType sendButtonType = new ButtonType("Send", ButtonBar.ButtonData.OK_DONE);
    dialog.getDialogPane().getButtonTypes().addAll(sendButtonType, ButtonType.CANCEL);

    // Create the message type and text fields
    VBox content = new VBox(10);
    content.setPadding(new Insets(20));
    
    ComboBox<String> messageTypeCombo = new ComboBox<>();
    messageTypeCombo.getItems().addAll("General", "Appointment", "Lab", "Prescription");
    messageTypeCombo.setValue("General");
    
    TextArea messageTextArea = new TextArea();
    messageTextArea.setPromptText("Enter your message here...");
    messageTextArea.setPrefRowCount(5);
    
    content.getChildren().addAll(
        new Label("Message Type:"),
        messageTypeCombo,
        new Label("Message:"),
        messageTextArea
    );
    
    dialog.getDialogPane().setContent(content);

    // Convert the result to a message when the send button is clicked
    dialog.setResultConverter(dialogButton -> {
        if (dialogButton == sendButtonType) {
            return messageTextArea.getText();
        }
        return null;
    });

    Optional<String> result = dialog.showAndWait();
    result.ifPresent(messageText -> {
        if (!messageText.trim().isEmpty()) {
            sendMessageToPatient(patientID, patientName, messageText, messageTypeCombo.getValue());
        } else {
            showAlert("Error", "Message cannot be empty");
        }
    });
}

// Example method to show message dialog for doctor
private void showSendMessageDialog(int patientID, String patientName) {
    // Create dialog
    Dialog<String> dialog = new Dialog<>();
    dialog.setTitle("Send Message to Patient");
    dialog.setHeaderText("Send message to " + patientName);

    // Set the button types
    ButtonType sendButtonType = new ButtonType("Send", ButtonBar.ButtonData.OK_DONE);
    dialog.getDialogPane().getButtonTypes().addAll(sendButtonType, ButtonType.CANCEL);

    // Create the message type and text fields
    VBox content = new VBox(10);
    content.setPadding(new Insets(20));
    
    ComboBox<String> messageTypeCombo = new ComboBox<>();
    messageTypeCombo.getItems().addAll("General", "Appointment", "Lab", "Prescription");
    messageTypeCombo.setValue("General");
    
    TextArea messageTextArea = new TextArea();
    messageTextArea.setPromptText("Enter your message here...");
    messageTextArea.setPrefRowCount(5);
    
    content.getChildren().addAll(
        new Label("Message Type:"),
        messageTypeCombo,
        new Label("Message:"),
        messageTextArea
    );
    
    dialog.getDialogPane().setContent(content);

    // Convert the result to a message when the send button is clicked
    dialog.setResultConverter(dialogButton -> {
        if (dialogButton == sendButtonType) {
            return messageTextArea.getText();
        }
        return null;
    });

    Optional<String> result = dialog.showAndWait();
    result.ifPresent(messageText -> {
        if (!messageText.trim().isEmpty()) {
            sendMessageToPatient(patientID, patientName, messageText, messageTypeCombo.getValue());
        }
    });
}

private void openQuickNotes() {
    System.out.println("🚀 Opening Quick Medical Notes");
    
    // Create a simple quick notes dialog
    TextArea notesArea = new TextArea();
    notesArea.setPromptText("Enter quick medical note or use templates...");
    notesArea.setPrefSize(400, 300);
    notesArea.setWrapText(true);
    
    Button saveBtn = new Button("Save Note");
    saveBtn.getStyleClass().add("success-btn");
    saveBtn.setOnAction(e -> {
        showAlert("Note Saved", "Medical note saved successfully!");
        // Here you would save to database
    });
    
    VBox content = new VBox(15, notesArea, saveBtn);
    content.setPadding(new Insets(20));
    
    // Simple dialog implementation
    Stage dialog = new Stage();
    dialog.setTitle("Quick Medical Notes");
    dialog.setScene(new Scene(content));
    dialog.initModality(Modality.APPLICATION_MODAL);
    dialog.show();
}

private void showComingSoon(String feature, String message) {
    System.out.println("🔄 " + feature + " - Coming Soon");
    showAlert(feature + " - Coming Soon", message + "\n\nThis feature is currently in development and will be available in the next update.");
}

// ===== TODAY'S FOCUS CARDS =====
private void loadTodayFocusCards() {
    if (todayFocusContainer == null) {
        System.out.println("❌ Today focus container not found");
        return;
    }
    
    todayFocusContainer.getChildren().clear();
    
    try {
        int waitingPatients = Integer.parseInt(lblWaitingPatients.getText());
        int completedToday = Integer.parseInt(lblCompletedToday.getText());
        
        // Dynamic focus cards based on current data
        if (waitingPatients > 0) {
            addFocusCard(waitingPatients + " Patients Waiting", "Consultation", "#ef4444", "👥");
        }
        
        if (completedToday > 0) {
            addFocusCard(completedToday + " Consultations Done", "Completed", "#10b981", "✅");
        }
        
        addFocusCard("Review Patient Notes", "Documentation", "#3b82f6", "📝");
        addFocusCard("Check Lab Results", "Results", "#8b5cf6", "🧪");
        
        System.out.println("✅ Today's focus cards loaded: " + todayFocusContainer.getChildren().size() + " cards");
    } catch (Exception e) {
        // Fallback cards
        addFocusCard("Review Appointments", "Schedule", "#3b82f6", "📅");
        addFocusCard("Check Messages", "Communication", "#10b981", "💬");
        addFocusCard("Update Records", "Administration", "#f59e0b", "📋");
    }
}

// Initialize education content
private void initializeEducationNudge() {
    loadEducationTips();
    showGuidelines();
    startEducationAutoTransition(); // ADD THIS LINE
}
// Auto-transition functionality
private void startEducationAutoTransition() {
    if (educationTimeline != null) {
        educationTimeline.stop();
    }
    
    educationTimeline = new Timeline(new KeyFrame(Duration.seconds(10), e -> {
        autoAdvanceTip();
    }));
    educationTimeline.setCycleCount(Timeline.INDEFINITE);
    educationTimeline.play();
    
    System.out.println("🔄 Education Nudge: Auto-transition started (10s intervals)");
}

private void autoAdvanceTip() {
    List<String> tips = educationTips.get(currentEducationCategory);
    if (tips != null && !tips.isEmpty()) {
        currentTipIndex = (currentTipIndex + 1) % tips.size();
        updateEducationDisplay();
        System.out.println("🔄 Auto-advanced to tip " + (currentTipIndex + 1));
    }
}

private void stopEducationAutoTransition() {
    if (educationTimeline != null) {
        educationTimeline.stop();
        System.out.println("⏸ Education Nudge: Auto-transition paused (user interaction)");
    }
}

// Restart auto-transition after 30 seconds of inactivity
private void restartAutoTransitionAfterDelay() {
    Timeline restartTimer = new Timeline(new KeyFrame(Duration.seconds(30), e -> {
        startEducationAutoTransition();
        System.out.println("🔄 Education Nudge: Auto-transition resumed after inactivity");
    }));
    restartTimer.play();
}
// Load sample medical tips
private void loadEducationTips() {
    // Guidelines
    List<String> guidelines = Arrays.asList(
        "CDC recommends BP screening annually for adults over 40.",
        "Follow ADA guidelines: A1C testing every 3-6 months for diabetics.",
        "WHO: Hand hygiene reduces HAI transmission by 50%.",
        "Screen for depression during routine physical exams.",
        "Vaccinate patients against influenza annually."
    );
    educationTips.put("Guidelines", guidelines);
    
    // Research
    List<String> research = Arrays.asList(
        "New study: Mediterranean diet reduces cardiac events by 30%.",
        "Research: Telemedicine effective for chronic condition management.",
        "Study: 15-min daily walk lowers depression risk by 26%.",
        "Latest: AI-assisted diagnostics improve accuracy by 18%.",
        "Research: Intermittent fasting shows benefits for metabolic health."
    );
    educationTips.put("Research", research);
    
    // Efficiency
    List<String> efficiency = Arrays.asList(
        "Tip: Use templates for common conditions - saves 2+ hours weekly.",
        "Batch similar tasks: Process all lab results at once.",
        "Digital forms reduce data entry time by 40%.",
        "Set specific times for calls/emails to minimize interruptions.",
        "Use voice-to-text for faster documentation."
    );
    educationTips.put("Efficiency", efficiency);
    
    // Alerts
    List<String> alerts = Arrays.asList(
        "Alert: New drug interaction warning for Medication X + Y.",
        "Recall: Certain blood pressure monitors - check your devices.",
        "Outbreak: Increased flu cases reported in our region.",
        "Update: New hypertension treatment guidelines released.",
        "Warning: Counterfeit medications circulating - verify sources."
    );
    educationTips.put("Alerts", alerts);
}

// Tab click handlers
@FXML
private void showGuidelines() { switchCategory("Guidelines"); }

@FXML
private void showResearch() { switchCategory("Research"); }

@FXML
private void showEfficiency() { switchCategory("Efficiency"); }

@FXML
private void showAlerts() { switchCategory("Alerts"); }


private void updateTabStyles(String activeCategory) {
    // This would update CSS classes on tabs - for now we'll just show the content
    System.out.println("Switched to category: " + activeCategory);
}

@FXML
private void nextTip() {
    stopEducationAutoTransition();
    List<String> tips = educationTips.get(currentEducationCategory);
    if (tips != null && !tips.isEmpty()) {
        currentTipIndex = (currentTipIndex + 1) % tips.size();
        updateEducationDisplay();
    }
    restartAutoTransitionAfterDelay(); // ADD THIS LINE
}

@FXML
private void previousTip() {
    stopEducationAutoTransition();
    List<String> tips = educationTips.get(currentEducationCategory);
    if (tips != null && !tips.isEmpty()) {
        currentTipIndex = (currentTipIndex - 1 + tips.size()) % tips.size();
        updateEducationDisplay();
    }
    restartAutoTransitionAfterDelay(); // ADD THIS LINE
}

private void switchCategory(String category) {
    stopEducationAutoTransition(); // ADD THIS LINE
    currentEducationCategory = category;
    currentTipIndex = 0;
    updateEducationDisplay();
    updateTabStyles(category);
    restartAutoTransitionAfterDelay(); // ADD THIS LINE
}

private void updateEducationDisplay() {
    List<String> tips = educationTips.get(currentEducationCategory);
    if (tips != null && !tips.isEmpty() && educationText != null) {
        educationText.setText(tips.get(currentTipIndex));
        if (educationCounter != null) {
            educationCounter.setText((currentTipIndex + 1) + "/" + tips.size());
        }
    }
}
private void addFocusCard(String title, String subtitle, String color, String icon) {
    VBox card = new VBox(10);
    card.getStyleClass().add("focus-card");
    card.setStyle("-fx-border-color: " + color + "40; -fx-background-color: " + color + "10;");
    card.setPadding(new Insets(15));
    card.setPrefSize(180, 100);
    
    HBox header = new HBox(10);
    header.setAlignment(Pos.CENTER_LEFT);
    
    Label iconLabel = new Label(icon);
    iconLabel.setStyle("-fx-font-size: 18px;");
    
    VBox textBox = new VBox(2);
    Label titleLabel = new Label(title);
    titleLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: " + color + "; -fx-font-size: 13px;");
    
    Label subtitleLabel = new Label(subtitle);
    subtitleLabel.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 11px;");
    
    textBox.getChildren().addAll(titleLabel, subtitleLabel);
    header.getChildren().addAll(iconLabel, textBox);
    
    card.getChildren().add(header);
    
    // Click action
    card.setOnMouseClicked(e -> {
        showAlert("Today's Focus", title + ": " + subtitle);
    });
    
    todayFocusContainer.getChildren().add(card);
}
}