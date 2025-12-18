package com.cms.ui;

import com.cms.db.DatabaseConnection;
import java.io.File;
import java.net.URL;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import com.cms.util.ImageCropper;
import javafx.stage.DirectoryChooser;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.attribute.BasicFileAttributes;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Parent;
import javafx.scene.Node;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import com.cms.services.ApiService;

public class PatientDashboardController implements Initializable {

    // Navigation
    @FXML private Button btnHome, btnProfile, btnAppointment, btnMessages;
    @FXML private ScrollPane profilePanel, appointmentPanel, medicationPanel;
    @FXML private StackPane centerPanels;
@FXML private Button btnAppointmentFilter;
    // Dashboard Elements
    @FXML private Label lblWelcomeMessage, lblPatientGreeting, lblPatientId, lblMemberSince;
    @FXML private Label lblBloodSugar, lblHeartRate, lblBloodPressure, lblWeight;
    @FXML private Label lblBloodSugarStatus, lblHeartRateStatus, lblBloodPressureStatus, lblWeightStatus;
    @FXML private VBox upcomingAppointmentsContainer;
    @FXML private Label lblNoAppointments;
    
    // Profile Summary Labels
    @FXML private Label lblSummaryNameValue, lblSummaryDOBValue, lblSummaryGenderValue, lblSummaryPhoneValue;
    @FXML private Label lblSummaryAddressValue, lblSummaryEmergencyValue, lblSummaryBloodTypeValue;
    
    // Profile Completion Panel
    @FXML private VBox profileCompletionPanel;

    // Calendar
    @FXML private GridPane calendarGrid, calendarHeaderGrid;
    @FXML private Label lblCalendarMonth, lblToday;
    @FXML private Button btnPrevMonth, btnNextMonth;
    private YearMonth currentYearMonth = YearMonth.now();

    // Profile Management
    @FXML private ImageView profileImageView;
    @FXML private ImageView profileImageViewSmall;
    @FXML private Label lblProfileName, lblName, lblDOB, lblGender, lblPhone, lblAddress;
    @FXML private Label lblEmergency, lblBloodType, lblWeightProfile, lblHeightProfile;
    @FXML private Label profileMessage;
    @FXML private Button btnEditProfile, btnSaveProfile, btnCancelEdit;
    @FXML private VBox profileViewGrid;
    @FXML private VBox profileEditGrid;
    @FXML private VBox profileSummaryPanel;
    
    // Profile Form Fields
    @FXML private TextField txtFullName, txtPhone, txtAddress, txtEmergency, txtWeight, txtHeight;
    @FXML private DatePicker dpDOB;
    @FXML private ComboBox<String> cbGender, cbBloodType;

    // Appointment Fields
    @FXML private VBox appointmentCardsContainer;
    @FXML private TextField txtReason;
    @FXML private ComboBox<String> cbDepartment, cbTimeSlot;
    @FXML private DatePicker dateAppointment;

    // NEW: Wellness Tips & Health Goals
    @FXML private VBox wellnessTipsContainer;
    @FXML private HBox healthGoalsContainer;
    @FXML private VBox notificationsContainer;
    
 // === MESSAGING SYSTEM ===
@FXML private ScrollPane messagesPanel;
@FXML private VBox notificationPopup;
@FXML private VBox notificationList;
@FXML private ListView<VBox> messagesListView;
@FXML private TextField messageSearchField;
@FXML private Label lblDetailDoctorName;        // ← CHANGE TO Label
@FXML private Label lblDetailMessageDate;       // ← CHANGE TO Label  
@FXML private TextArea lblDetailMessageText;    // ← KEEP AS TextArea
@FXML private VBox messageDetailPanel;
@FXML private Button btnMessage;//

private ObservableList<PatientMessage> allMessages = FXCollections.observableArrayList();
private Timeline messageRefreshTimeline;
    // Session
    private int patientID;
    private boolean isNewUser = true;
    
    // === THEME MANAGEMENT ===
    @FXML private BorderPane mainContainer;
    @FXML private Button btnThemeToggle;
    private String[] themes = {"theme-blue", "theme-clean", "theme-professional", "theme-dark"};
    private int currentThemeIndex = 0;
    
    // === NOTIFICATIONS IN NAV BAR ===
@FXML private Button btnNotifications;
@FXML private Label lblNotificationBadge;

    // === WELLNESS TIPS DATA ===
    private final String[] wellnessTips = {
        "💧 Stay hydrated! Drink at least 8 glasses of water today.",
        "🚶 Take a 10-minute walk after meals for better digestion.",
        "😌 Practice deep breathing: Inhale 4s, hold 4s, exhale 6s.",
        "🛌 Aim for 7-8 hours of quality sleep tonight.",
        "🍎 Include fruits and vegetables in every meal.",
        "📱 Take screen breaks every 30 minutes to rest your eyes.",
        "🌞 Get 15 minutes of sunlight for vitamin D boost.",
        "🧘 Stretch for 5 minutes to relieve muscle tension."
    };
    private int currentTipIndex = 0;

@Override
public void initialize(URL url, ResourceBundle rb) {
    try {
        patientID = Session.getLinkedId();
        
        setupNavigation();
        setupProfileEdit();
        setupAppointments();
        setupCalendar();
        
        // Load ALL new features
        initializeWellnessTips();
        initializeHealthGoals();
        initializeNotifications();
        initializeThemeSystem();
        initializeMessagingSystem();
        
        // IMPORTANT: Load dashboard data FIRST
        loadDashboardData();
        
if (btnAppointmentFilter != null) {
    btnAppointmentFilter.setText("Hide Cancelled");
    btnAppointmentFilter.getStyleClass().add("hide-btn");
}
        // THEN show home panel - USE Platform.runLater to ensure UI is ready
Platform.runLater(() -> {
    System.out.println("🚀 INITIALIZATION: Showing home panel");
    showHomePanel();
});
        
    } catch (Exception e) {
        e.printStackTrace();
        showAlert("Initialization Error", "Failed to initialize dashboard: " + e.getMessage());
    }
}
    // === NEW: WELLNESS TIPS METHODS ===
    private void initializeWellnessTips() {
        wellnessTipsContainer.getChildren().clear();
        
        // Create initial tip
        Label initialTip = createWellnessTipLabel(wellnessTips[0]);
        wellnessTipsContainer.getChildren().add(initialTip);
        
        // Start tip rotation
        startTipRotation();
    }

    private void startTipRotation() {
        PauseTransition pause = new PauseTransition(Duration.seconds(8));
        pause.setOnFinished(e -> {
            rotateWellnessTip();
            startTipRotation(); // Continue rotation
        });
        pause.play();
    }

    private void rotateWellnessTip() {
        if (wellnessTipsContainer.getChildren().isEmpty()) return;
        
        currentTipIndex = (currentTipIndex + 1) % wellnessTips.length;
        String nextTip = wellnessTips[currentTipIndex];
        
        // Create fade out transition
        FadeTransition fadeOut = new FadeTransition(Duration.seconds(0.5), 
                wellnessTipsContainer.getChildren().get(0));
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        
        // Create fade in transition for new tip
        Label newTip = createWellnessTipLabel(nextTip);
        newTip.setOpacity(0.0);
        
        fadeOut.setOnFinished(e -> {
            wellnessTipsContainer.getChildren().set(0, newTip);
            
            FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.5), newTip);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.play();
        });
        
        fadeOut.play();
    }

    private Label createWellnessTipLabel(String tip) {
    Label tipLabel = new Label(tip);
    tipLabel.setStyle("-fx-text-fill: #475569; -fx-font-size: 12px; -fx-wrap-text: true;");
    tipLabel.setMaxWidth(Double.MAX_VALUE);
    tipLabel.getStyleClass().add("compact-wellness-tip"); // ← CHANGE THIS LINE
    return tipLabel;
}

    // === NEW: HEALTH GOALS METHODS ===
    private void initializeHealthGoals() {
        healthGoalsContainer.getChildren().clear();
        
        // Create sample health goals
        List<HealthGoal> goals = createSampleHealthGoals();
        
        for (HealthGoal goal : goals) {
            VBox goalCard = createGoalCard(goal);
            healthGoalsContainer.getChildren().add(goalCard);
        }
    }

    private List<HealthGoal> createSampleHealthGoals() {
        List<HealthGoal> goals = new ArrayList<>();
        goals.add(new HealthGoal("💧 Hydration", "Drink 8 glasses today", 6, 8, "glasses", "hydration"));
        goals.add(new HealthGoal("🚶 Steps", "Walk 10,000 steps", 7500, 10000, "steps", "steps"));
        goals.add(new HealthGoal("⚖ Weight", "Weekly check-in", 2, 3, "times", "weight"));
        goals.add(new HealthGoal("😴 Sleep", "7+ hours nightly", 5, 7, "nights", "sleep"));
        return goals;
    }

    private VBox createGoalCard(HealthGoal goal) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(14));
        card.getStyleClass().add("health-goal-card");
        
        // Header
        HBox header = new HBox(8);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("goal-header");
        
        Label iconLabel = new Label(goal.getIcon());
        iconLabel.getStyleClass().add("goal-icon");
        
        Label titleLabel = new Label(goal.getTitle());
        titleLabel.getStyleClass().add("goal-title");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Label progressLabel = new Label(goal.getCurrent() + "/" + goal.getTarget() + " " + goal.getUnit());
        progressLabel.getStyleClass().add("goal-progress-text");
        
        header.getChildren().addAll(iconLabel, titleLabel, spacer, progressLabel);
        
        // Progress Bar
        double progress = (double) goal.getCurrent() / goal.getTarget();
        ProgressBar progressBar = new ProgressBar(progress);
        progressBar.setPrefHeight(8);
        progressBar.getStyleClass().add("health-goal-progress");
        
        // Description
        Label descLabel = new Label(goal.getDescription());
        descLabel.getStyleClass().add("goal-description");
        
        // Progress percentage
        Label percentLabel = new Label((int)(progress * 100) + "% complete");
        percentLabel.getStyleClass().add("goal-percentage");
        
        // Action Button
        Button actionButton = new Button(getActionButtonText(goal.getType()));
        actionButton.getStyleClass().add("goal-action-btn");
        actionButton.setOnAction(e -> handleGoalAction(goal.getType()));
        
        // Add achievement badge if completed
        if (progress >= 1.0) {
            Label badge = new Label("COMPLETED");
            badge.getStyleClass().addAll("goal-badge", "goal-badge-completed");
            header.getChildren().add(badge);
        }
        
        card.getChildren().addAll(header, progressBar, descLabel, percentLabel, actionButton);
        
        return card;
    }

    private String getActionButtonText(String goalType) {
        switch (goalType) {
            case "hydration": return "💧 Log Water";
            case "steps": return "🚶 Log Steps";
            case "weight": return "⚖ Check Weight";
            case "sleep": return "😴 Log Sleep";
            default: return "📝 Log Progress";
        }
    }

    private void handleGoalAction(String goalType) {
        switch (goalType) {
            case "hydration":
                logWaterIntake();
                break;
            case "steps":
                logSteps();
                break;
            case "weight":
                logWeightCheck();
                break;
            case "sleep":
                logSleep();
                break;
        }
    }

    // Simple logging methods for demo
    private void logWaterIntake() {
        showQuantityInputDialog("💧 Log Water", "How many glasses did you drink?", "glasses");
    }

    private void logSteps() {
        showQuantityInputDialog("🚶 Log Steps", "How many steps today?", "steps");
    }

    private void logWeightCheck() {
        showAlert("Success", "Weight check-in logged! Keep up the good work! ⚖");
    }

    private void logSleep() {
        showQuantityInputDialog("😴 Log Sleep", "How many hours did you sleep?", "hours");
    }

    private void showQuantityInputDialog(String title, String message, String unit) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle(title);
        dialog.setHeaderText(message);
        dialog.setContentText(unit + ":");
        
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(quantity -> {
            try {
                int qty = Integer.parseInt(quantity);
                showAlert("Success", "Great job! " + quantity + " " + unit + " logged! 🎉");
                // In a real app, you would update the goal progress here
            } catch (NumberFormatException e) {
                showAlert("Error", "Please enter a valid number");
            }
        });
    }
    // Health Goal data class
    private static class HealthGoal {
        private String icon;
        private String title;
        private String description;
        private int current;
        private int target;
        private String unit;
        private String type;
        
        public HealthGoal(String icon, String description, int current, int target, String unit, String type) {
            this.icon = icon;
            this.title = icon.split(" ")[1]; // Extract title from icon+title
            this.description = description;
            this.current = current;
            this.target = target;
            this.unit = unit;
            this.type = type;
        }
        
        // Getters
        public String getIcon() { return icon.split(" ")[0]; }
        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public int getCurrent() { return current; }
        public int getTarget() { return target; }
        public String getUnit() { return unit; }
        public String getType() { return type; }
    }

    private List<String> getSampleNotifications() {
        List<String> notifications = new ArrayList<>();
        notifications.add("Appointment with Dr. Adam confirmed.");
        notifications.add("Reminder: Check weight tomorrow.");
        notifications.add("New message from clinic.");
        notifications.add("Lab results are ready for review.");
        notifications.add("Prescription refill approved.");
        return notifications;
    }

    private HBox createNotificationItem(String notification) {
        HBox item = new HBox(10);
        item.setAlignment(Pos.CENTER_LEFT);
        item.setPadding(new Insets(8, 0, 8, 0));
        
        // Add appropriate icon based on notification type
        String icon = "🔔";
        if (notification.toLowerCase().contains("appointment")) icon = "📅";
        if (notification.toLowerCase().contains("reminder")) icon = "⏰";
        if (notification.toLowerCase().contains("message")) icon = "💬";
        if (notification.toLowerCase().contains("lab")) icon = "🧪";
        if (notification.toLowerCase().contains("prescription")) icon = "💊";
        
        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 12px;");
        
        Label text = new Label(notification);
        text.setStyle("-fx-text-fill: #475569; -fx-font-size: 13px; -fx-wrap-text: true;");
        text.setMaxWidth(Double.MAX_VALUE);
        
        item.getChildren().addAll(iconLabel, text);
        return item;
    }

    // === UPDATED CALENDAR METHODS - FIXED ALIGNMENT ===
    private void setupCalendar() {
        btnPrevMonth.setOnAction(e -> navigateCalendar(-1));
        btnNextMonth.setOnAction(e -> navigateCalendar(1));
        updateCalendar();
    }

    private void navigateCalendar(int months) {
        currentYearMonth = currentYearMonth.plusMonths(months);
        updateCalendar();
    }

    private void updateCalendar() {
        lblCalendarMonth.setText(currentYearMonth.getMonth().toString() + " " + currentYearMonth.getYear());
        lblToday.setText("Today: " + LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, MMM d")));
        
        // Clear previous calendar
        calendarGrid.getChildren().clear();
        calendarHeaderGrid.getChildren().clear();
        
        // Add COMPACT day headers - FIXED ALIGNMENT
        String[] dayNames = {"M", "T", "W", "T", "F", "S", "S"}; // Compact format
        for (int i = 0; i < 7; i++) {
            Label dayLabel = new Label(dayNames[i]);
            dayLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #475569; -fx-alignment: center; -fx-padding: 8 0;");
            dayLabel.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
            dayLabel.setMinWidth(35);
            dayLabel.setPrefWidth(35);
            dayLabel.getStyleClass().add("calendar-day-header");
            calendarHeaderGrid.add(dayLabel, i, 0);
        }
        
        // Get first day of month and determine starting position
        LocalDate firstDay = currentYearMonth.atDay(1);
        int dayOfWeek = firstDay.getDayOfWeek().getValue(); // 1=Monday, 7=Sunday
        
        // Convert to 0-6 where 0=Monday, 6=Sunday
        int startCol = (dayOfWeek + 6) % 7;
        
        // Fill calendar with all dates
        int row = 0;
        int col = startCol;
        
        for (int day = 1; day <= currentYearMonth.lengthOfMonth(); day++) {
            LocalDate currentDate = currentYearMonth.atDay(day);
            
            StackPane dayCell = createDayCell(currentDate, day);
            calendarGrid.add(dayCell, col, row);
            
            col++;
            if (col > 6) {
                col = 0;
                row++;
            }
        }
        
        // Fill remaining cells with next month's dates (grayed out)
        YearMonth nextMonthYear = currentYearMonth.plusMonths(1);
        int nextMonthDay = 1;
        while (row < 6) {
            while (col < 7) {
                if (nextMonthDay <= nextMonthYear.lengthOfMonth()) {
                    LocalDate nextMonthDate = nextMonthYear.atDay(nextMonthDay);
                    StackPane dayCell = createDayCell(nextMonthDate, nextMonthDay);
                    dayCell.getStyleClass().add("calendar-other-month");
                    calendarGrid.add(dayCell, col, row);
                    
                    nextMonthDay++;
                } else {
                    StackPane emptyCell = new StackPane();
                    emptyCell.setPrefSize(35, 35);
                    emptyCell.setMinSize(35, 35);
                    emptyCell.getStyleClass().add("calendar-day-cell");
                    emptyCell.getStyleClass().add("calendar-other-month");
                    calendarGrid.add(emptyCell, col, row);
                }
                col++;
            }
            col = 0;
            row++;
        }
    }

    private StackPane createDayCell(LocalDate date, int day) {
        StackPane cell = new StackPane();
        cell.setPrefSize(35, 35);
        cell.setMinSize(35, 35);
        cell.getStyleClass().add("calendar-day-cell");
        
        Label dayLabel = new Label(String.valueOf(day));
        dayLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: inherit;");
        
        // Highlight today with circular background
        if (date.equals(LocalDate.now())) {
            cell.getStyleClass().add("calendar-today");
            dayLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: white;");
        }
        
        cell.getChildren().add(dayLabel);
        
        // Check for appointments on this day
        if (hasAppointmentOnDate(date)) {
            Circle dot = new Circle(3, Color.web("#2563eb"));
            StackPane.setAlignment(dot, Pos.BOTTOM_CENTER);
            StackPane.setMargin(dot, new Insets(0, 0, 2, 0));
            cell.getChildren().add(dot);
        }
        
        return cell;
    }

    // === UPDATED PROFILE METHODS ===
    private void loadProfile() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM Patients WHERE PatientID = ?"
            );
            ps.setInt(1, patientID);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                String username = rs.getString("Username");
                boolean isProfileComplete = isProfileComplete(rs);
                
                lblName.setText(username != null ? username : "Complete Your Profile");
                profileMessage.setText(isProfileComplete ? 
                    "Your profile is complete and up to date." : 
                    "Please complete your profile to get personalized care.");
                profileMessage.getStyleClass().removeAll("info-message", "success-message");
                profileMessage.getStyleClass().add(isProfileComplete ? "success-message" : "info-message");
                
                updateProfileLabels(rs);
                
                String photoPath = rs.getString("ProfilePhoto");
                if (photoPath != null && !photoPath.trim().isEmpty()) {
                    File imageFile = new File(photoPath);
                    if (imageFile.exists()) {
                        Image image = new Image(imageFile.toURI().toString());
                        profileImageView.setImage(image);
                        profileImageViewSmall.setImage(image);
                        // Make image views circular
                        profileImageView.setClip(new Circle(50, 50, 50));
                        profileImageViewSmall.setClip(new Circle(30, 30, 30));
                    }
                } else {
                    // Set default circular placeholders
                    profileImageView.setClip(new Circle(50, 50, 50));
                    profileImageViewSmall.setClip(new Circle(30, 30, 30));
                }
                
                switchToViewMode();
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

@FXML
private void uploadProfileImage(ActionEvent event) {
    try {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Profile Image");

        // ✅ wide image filters (include many extensions, upper/lower)
     fileChooser.getExtensionFilters().addAll(
    new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"), // Added asterisks
    new FileChooser.ExtensionFilter("All Files", "*.*") // More explicit for all files
);

       File cameraRollDir = new File(System.getProperty("user.home"), "Pictures" + File.separator + "Camera Roll");
File picturesDir = new File(System.getProperty("user.home"), "Pictures");

File initialDir;
if (cameraRollDir.exists() && cameraRollDir.isDirectory()) {
    initialDir = cameraRollDir;
} else if (picturesDir.exists() && picturesDir.isDirectory()) {
    initialDir = picturesDir;
} else {
    initialDir = new File(System.getProperty("user.home")); // Fallback to user home
}
fileChooser.setInitialDirectory(initialDir);
System.out.println("Initial directory set to: " + initialDir.getAbsolutePath()); // Confirm the final path
        System.out.println("Initial directory: " + initialDir.getAbsolutePath());

        // --- DEBUG: list what Java sees in that directory ---
        File[] listed = initialDir.listFiles();
        if (listed == null) {
            System.out.println("Directory.listFiles() returned null (maybe permission issue).");
        } else {
            System.out.println("Files Java sees in directory (" + listed.length + "):");
            for (File f : listed) {
                System.out.println("  " + f.getName() + " | isFile=" + f.isFile() + " | size=" + f.length());
                // optional: print attributes (may show if file is online-only)
                try {
                    BasicFileAttributes attrs = Files.readAttributes(f.toPath(), BasicFileAttributes.class);
                    System.out.println("     created=" + attrs.creationTime() + " | modified=" + attrs.lastModifiedTime());
                } catch (Exception exAttr) {
                    // ignore
                }
                // Try reading it with ImageIO to see if Java's image readers can decode it
                if (f.isFile()) {
                    try {
                        BufferedImage bi = ImageIO.read(f);
                        System.out.println("     ImageIO.read -> " + (bi != null ? "OK" : "null/unreadable"));
                    } catch (Exception exRead) {
                        System.out.println("     ImageIO.read -> EXCEPTION: " + exRead.getMessage());
                    }
                }
            }
        }
        // --- end debug listing ---

        // Show FileChooser
        File selectedFile = fileChooser.showOpenDialog(profileImageView.getScene().getWindow());
        if (selectedFile == null) {
            System.out.println("FileChooser returned null (user cancelled or no selectable files).");
            // FALLBACK: let user pick directory and choose a file by clicking from printed list
            DirectoryChooser dc = new DirectoryChooser();
            dc.setInitialDirectory(initialDir);
            File pickedDir = dc.showDialog(profileImageView.getScene().getWindow());
            if (pickedDir != null) {
                System.out.println("DirectoryChooser selected: " + pickedDir.getAbsolutePath());
                File[] items = pickedDir.listFiles();
                if (items != null) {
                    for (File f : items) {
                        System.out.println("  [dirChoice] " + f.getName() + " | isFile=" + f.isFile() + " | size=" + f.length());
                    }
                }
            } else {
                System.out.println("DirectoryChooser returned null.");
            }
            showAlert("Info", "No image selected. Check console output for debugging info (extensions/availability).");
            return;
        }

        System.out.println("User selected file: " + selectedFile.getAbsolutePath());
        // Try to load via ImageIO first (gives a clearer error for unsupported formats)
        BufferedImage test = null;
        try {
            test = ImageIO.read(selectedFile);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        System.out.println("ImageIO.read(selectedFile) -> " + (test != null ? "OK" : "null/unreadable"));

        // If ImageIO can't read it but you still want to try JavaFX Image:
        Image image = null;
        try {
            image = new Image(selectedFile.toURI().toString());
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        if (image == null || image.isError()) {
            showAlert("Error", "Selected file cannot be loaded as an image by JavaFX. See console for details.");
            return;
        }

        // Save path to DB and update UI as before
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE Patients SET ProfilePhoto = ? WHERE PatientID = ?"
            );
            ps.setString(1, selectedFile.getAbsolutePath());
            ps.setInt(2, patientID);
            ps.executeUpdate();
        }

        profileImageView.setImage(image);
        profileImageView.setClip(new Circle(50, 50, 50));
        profileImageViewSmall.setImage(image);
        profileImageViewSmall.setClip(new Circle(30, 30, 30));
        showAlert("Success", "Profile image updated successfully!");

    } catch (Exception ex) {
        ex.printStackTrace();
        showAlert("Error", "Upload failed: " + ex.getMessage());
    }
}
    // === NAVIGATION METHODS ===
// === NEW SIMPLE NAVIGATION SYSTEM ===
@FXML
private void showHomePanel() {
    System.out.println("🏠 NAVIGATION: Showing HOME Dashboard");
    showPanel("HOME");
}

@FXML
private void showProfilePanel() {
    System.out.println("👤 NAVIGATION: Showing PROFILE Panel");
    showPanel("PROFILE");
}

@FXML
private void showAppointmentPanel() {
    System.out.println("📅 NAVIGATION: Showing APPOINTMENT Panel");
    showPanel("APPOINTMENT");
}

@FXML
private void showMedicationPanel() {
    System.out.println("💊 NAVIGATION: Showing MEDICATION Panel");
    showPanel("MEDICATION");
}


private void showPanel(String panelName) {
    // FIRST: Hide ALL panels
    hideAllPanels();
    
    // THEN: Show only the requested panel
    switch (panelName) {
        case "HOME":
            if (!centerPanels.getChildren().isEmpty()) {
                Node homePanel = centerPanels.getChildren().get(0);
                homePanel.setVisible(true);
                homePanel.setManaged(true);
                System.out.println("✅ HOME dashboard shown");
                
                // Refresh dashboard data when showing home
                loadDashboardData();
            }
            break;
            
        case "PROFILE":
            if (profilePanel != null) {
                profilePanel.setVisible(true);
                profilePanel.setManaged(true);
                System.out.println("✅ PROFILE panel shown");
                loadProfile();
            }
            break;
            
        case "APPOINTMENT":
            if (appointmentPanel != null) {
                appointmentPanel.setVisible(true);
                appointmentPanel.setManaged(true);
                System.out.println("✅ APPOINTMENT panel shown");
                loadAppointments();
            }
            break;
            
        case "MEDICATION":
            if (medicationPanel != null) {
                medicationPanel.setVisible(true);
                medicationPanel.setManaged(true);
                System.out.println("✅ MEDICATION panel shown");
                // Load medication data if you have that method
            }
            break;
            
        case "MESSAGES":
            if (messagesPanel != null) {
                messagesPanel.setVisible(true);
                messagesPanel.setManaged(true);
                System.out.println("✅ MESSAGES panel shown");
                loadMessages();
            }
            break;
    }
    
    // Debug current state
    printCurrentPanelState();
}

private void hideAllPanels() {
    System.out.println("🔄 Hiding ALL panels");
    
    // Hide home dashboard (first child in centerPanels)
    if (!centerPanels.getChildren().isEmpty()) {
        Node homePanel = centerPanels.getChildren().get(0);
        homePanel.setVisible(false);
        homePanel.setManaged(false);
    }
    
    // Hide all other panels
    if (profilePanel != null) {
        profilePanel.setVisible(false);
        profilePanel.setManaged(false);
    }
    
    if (appointmentPanel != null) {
        appointmentPanel.setVisible(false);
        appointmentPanel.setManaged(false);
    }
    
    if (medicationPanel != null) {
        medicationPanel.setVisible(false);
        medicationPanel.setManaged(false);
    }
    
    if (messagesPanel != null) {
        messagesPanel.setVisible(false);
        messagesPanel.setManaged(false);
    }
}

private void printCurrentPanelState() {
    System.out.println("🔍 CURRENT PANEL STATE:");
    
    // Check home panel
    if (!centerPanels.getChildren().isEmpty()) {
        Node homePanel = centerPanels.getChildren().get(0);
        System.out.println("   - 🏠 Home: " + (homePanel.isVisible() ? "VISIBLE" : "HIDDEN"));
    }
    
    // Check other panels
    System.out.println("   - 👤 Profile: " + (profilePanel != null && profilePanel.isVisible() ? "VISIBLE" : "HIDDEN"));
    System.out.println("   - 📅 Appointment: " + (appointmentPanel != null && appointmentPanel.isVisible() ? "VISIBLE" : "HIDDEN"));
    System.out.println("   - 💊 Medication: " + (medicationPanel != null && medicationPanel.isVisible() ? "VISIBLE" : "HIDDEN"));
    System.out.println("   - 💬 Messages: " + (messagesPanel != null && messagesPanel.isVisible() ? "VISIBLE" : "HIDDEN"));
    System.out.println("---");
}

// REPLACE THIS METHOD:
@FXML
private void showCancelAppointment() {
    showCancelAppointmentDialog(); // Now calls the new cancellation dialog
}
 // === APPOINTMENT CANCELLATION METHODS ===
@FXML
private void showCancelAppointmentDialog() {
    try {
        // Get upcoming appointments (Confirmed + Pending)
        List<Appointment> upcomingAppointments = getUpcomingAppointments();
        
        if (upcomingAppointments.isEmpty()) {
            showAlert("No Appointments", 
                "You have no upcoming appointments to cancel.\n\n" +
                "Only appointments with 'Confirmed' or 'Pending' status that are in the future can be cancelled.");
            return;
        }
        
        // Create cancellation dialog
        Dialog<Appointment> dialog = new Dialog<>();
        dialog.setTitle("Cancel Appointment");
        dialog.setHeaderText("Select an appointment to cancel");
        
        // Set the button types
        ButtonType cancelButtonType = new ButtonType("Cancel Appointment", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(cancelButtonType, ButtonType.CANCEL);
        
        // Style the dialog
        dialog.getDialogPane().getStyleClass().add("cancel-dialog");
        
        // Create the appointment list
        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setStyle("-fx-background-color: white;");
        
        Label instruction = new Label("Select which appointment to cancel:");
        instruction.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #1e293b;");
        
        ToggleGroup appointmentGroup = new ToggleGroup();
        VBox appointmentsList = new VBox(8);
        
        for (Appointment appointment : upcomingAppointments) {
            HBox appointmentItem = createAppointmentItem(appointment, appointmentGroup);
            appointmentsList.getChildren().add(appointmentItem);
        }
        
        // Warning label
        Label warningLabel = new Label("⚠ Cancellation cannot be undone");
        warningLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 12px; -fx-font-weight: bold;");
        
        content.getChildren().addAll(instruction, appointmentsList, warningLabel);
        dialog.getDialogPane().setContent(content);
        
        // Enable/disable cancel button based on selection
        Node cancelButton = dialog.getDialogPane().lookupButton(cancelButtonType);
        cancelButton.setDisable(true);
        
        appointmentGroup.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            cancelButton.setDisable(newToggle == null);
        });
        
        // Convert result to selected appointment
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == cancelButtonType) {
                RadioButton selectedRadio = (RadioButton) appointmentGroup.getSelectedToggle();
                return selectedRadio != null ? (Appointment) selectedRadio.getUserData() : null;
            }
            return null;
        });
        
        Optional<Appointment> result = dialog.showAndWait();
        result.ifPresent(this::confirmCancellation);
        
    } catch (Exception e) {
        e.printStackTrace();
        showAlert("Error", "Failed to load appointments: " + e.getMessage());
    }
}

private HBox createAppointmentItem(Appointment appointment, ToggleGroup group) {
    RadioButton radioBtn = new RadioButton();
    radioBtn.setToggleGroup(group);
    radioBtn.setUserData(appointment);
    radioBtn.getStyleClass().add("appointment-radio");
    
    VBox appointmentDetails = new VBox(5);
    
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy 'at' h:mm a");
    String dateTime = appointment.getAppointmentDate().format(formatter);
    
    Label dateLabel = new Label(dateTime);
    dateLabel.getStyleClass().add("appointment-date");
    
    // Status with color coding
    String statusColor = appointment.getStatus().equals("Confirmed") ? "#059669" : "#d97706";
    Label statusLabel = new Label("Status: " + appointment.getStatus());
    statusLabel.setStyle("-fx-text-fill: " + statusColor + "; -fx-font-weight: bold; -fx-font-size: 11px;");
    
    Label detailsLabel = new Label(
        String.format("Department: %s | Reason: %s", 
            appointment.getDepartment(), 
            appointment.getReason())
    );
    detailsLabel.getStyleClass().add("appointment-details");
    
    appointmentDetails.getChildren().addAll(dateLabel, statusLabel, detailsLabel);
    
    HBox container = new HBox(15);
    container.setAlignment(Pos.CENTER_LEFT);
    container.setPadding(new Insets(12));
    container.setStyle("-fx-border-color: #e5e7eb; -fx-border-radius: 8; -fx-background-radius: 8; -fx-background-color: #f9fafb;");
    container.getChildren().addAll(radioBtn, appointmentDetails);
    
    // Hover effect
    container.setOnMouseEntered(e -> {
        container.setStyle("-fx-border-color: #d1d5db; -fx-border-radius: 8; -fx-background-radius: 8; -fx-background-color: #f3f4f6;");
    });
    
    container.setOnMouseExited(e -> {
        container.setStyle("-fx-border-color: #e5e7eb; -fx-border-radius: 8; -fx-background-radius: 8; -fx-background-color: #f9fafb;");
    });
    
    // Click on entire container selects radio button
    container.setOnMouseClicked(e -> {
        radioBtn.setSelected(true);
    });
    
    return container;
}

private RadioButton createAppointmentRadioButton(Appointment appointment, ToggleGroup group) {
    RadioButton radioBtn = new RadioButton();
    radioBtn.setToggleGroup(group);
    radioBtn.setUserData(appointment);
    
    VBox appointmentDetails = new VBox(3);
    
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy 'at' h:mm a");
    String dateTime = appointment.getAppointmentDate().format(formatter);
    
    Label dateLabel = new Label(dateTime);
    dateLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #1e293b;");
    
    Label detailsLabel = new Label(
        String.format("Department: %s | Reason: %s | Status: %s", 
            appointment.getDepartment(), 
            appointment.getReason(), 
            appointment.getStatus())
    );
    detailsLabel.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");
    
    appointmentDetails.getChildren().addAll(dateLabel, detailsLabel);
    
    HBox container = new HBox(10);
    container.setAlignment(Pos.CENTER_LEFT);
    container.getChildren().addAll(radioBtn, appointmentDetails);
    
    return radioBtn;
}

private List<Appointment> getUpcomingAppointments() {
    List<Appointment> appointments = new ArrayList<>();
    
    String sql = """
        SELECT AppointmentID, AppointmentDate, Department, Reason, Status, TimeSlot
        FROM Appointments 
        WHERE PatientID = ? 
        AND Status IN ('Confirmed', 'Pending')
        AND AppointmentDate >= ?
        ORDER BY AppointmentDate ASC
        """;
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setInt(1, patientID);
        stmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
        
        System.out.println("🔍 DEBUG: Looking for appointments for PatientID: " + patientID);
        
        ResultSet rs = stmt.executeQuery();
        
        int count = 0;
        while (rs.next()) {
            count++;
            Appointment appointment = new Appointment(
                rs.getInt("AppointmentID"),
                rs.getTimestamp("AppointmentDate").toLocalDateTime(),
                rs.getString("Department"),
                rs.getString("Reason"),
                rs.getString("Status"),
                rs.getString("TimeSlot")
            );
            appointments.add(appointment);
            System.out.println("✅ Found appointment: " + appointment.getDepartment() + " - " + appointment.getAppointmentDate());
        }
        
        System.out.println("📊 DEBUG: Total upcoming appointments found: " + count);
        
    } catch (SQLException e) {
        e.printStackTrace();
        System.out.println("❌ ERROR in getUpcomingAppointments: " + e.getMessage());
    }
    
    return appointments;
}

private void confirmCancellation(Appointment appointment) {
    // Show confirmation dialog with warning
    Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
    confirmAlert.setTitle("Confirm Cancellation");
    confirmAlert.setHeaderText("Are you sure you want to cancel this appointment?");
    confirmAlert.setContentText(
        String.format(
            "Appointment Details:\n\n" +
            "Date: %s\n" +
            "Department: %s\n" +
            "Reason: %s\n" +
            "Status: %s\n\n" +
            "⚠ This action cannot be undone!",
            appointment.getAppointmentDate().format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy 'at' h:mm a")),
            appointment.getDepartment(),
            appointment.getReason(),
            appointment.getStatus()
        )
    );
    
    Optional<ButtonType> result = confirmAlert.showAndWait();
    if (result.isPresent() && result.get() == ButtonType.OK) {
        cancelAppointmentInDatabase(appointment);
    }
}

private void cancelAppointmentInDatabase(Appointment appointment) {
    String sql = "UPDATE Appointments SET Status = 'Cancelled' WHERE AppointmentID = ?";
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setInt(1, appointment.getAppointmentId());
        int rowsAffected = stmt.executeUpdate();
        
        if (rowsAffected > 0) {
            showAlert("Success", "Appointment cancelled successfully!");
            
            // Refresh the dashboard to reflect changes
            loadDashboardData();
            loadAppointments();
            
            // Send cancellation notification to doctor
            sendCancellationNotification(appointment);
        } else {
            showAlert("Error", "Failed to cancel appointment.");
        }
        
    } catch (SQLException e) {
        e.printStackTrace();
        showAlert("Error", "Failed to cancel appointment: " + e.getMessage());
    }
}

private void sendCancellationNotification(Appointment appointment) {
    // This will be used in Phase 2 to notify the doctor
    String sql = """
        INSERT INTO Notifications (PatientID, DoctorID, Title, Message, NotificationType, IsRead)
        SELECT a.PatientID, a.DoctorID, 'Appointment Cancelled', 
               CONCAT('Patient cancelled appointment: ', a.Department, ' - ', a.Reason),
               'cancellation', 0
        FROM Appointments a
        WHERE a.AppointmentID = ?
        """;
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setInt(1, appointment.getAppointmentId());
        stmt.executeUpdate();
        
    } catch (SQLException e) {
        System.out.println("Failed to send cancellation notification: " + e.getMessage());
    }
}
    
private void setAllPanelsVisible(boolean visible) {
    System.out.println("🔄 Setting ALL panels to: " + (visible ? "VISIBLE" : "HIDDEN"));
    
    // Home panel (index 0 in centerPanels) - ONLY hide if we're not showing home
    if (!centerPanels.getChildren().isEmpty()) {
        Node homePanel = centerPanels.getChildren().get(0);
        homePanel.setVisible(visible);
        homePanel.setManaged(visible);
    }
    
    // Other panels
    if (profilePanel != null) {
        profilePanel.setVisible(visible);
        profilePanel.setManaged(visible);
    }
    
    if (appointmentPanel != null) {
        appointmentPanel.setVisible(visible);
        appointmentPanel.setManaged(visible);
    }
    
    if (medicationPanel != null) {
        medicationPanel.setVisible(visible);
        medicationPanel.setManaged(visible);
    }
    
    if (messagesPanel != null) {
        messagesPanel.setVisible(visible);
        messagesPanel.setManaged(visible);
    }
    
    debugPanels();
}

private void showOnlyPanel(Node panelToShow) {
    String panelName = "Unknown";
    if (panelToShow == profilePanel) panelName = "PROFILE";
    else if (panelToShow == appointmentPanel) panelName = "APPOINTMENT";
    else if (panelToShow == medicationPanel) panelName = "MEDICATION";
    else if (panelToShow == messagesPanel) panelName = "MESSAGES";
    else if (!centerPanels.getChildren().isEmpty() && centerPanels.getChildren().get(0).equals(panelToShow)) panelName = "HOME";
    
    System.out.println("🎯 NAVIGATION: Showing " + panelName + " panel");
    
    // FIRST: Hide all other panels
    if (profilePanel != null && panelToShow != profilePanel) {
        profilePanel.setVisible(false);
        profilePanel.setManaged(false);
    }
    if (appointmentPanel != null && panelToShow != appointmentPanel) {
        appointmentPanel.setVisible(false);
        appointmentPanel.setManaged(false);
    }
    if (medicationPanel != null && panelToShow != medicationPanel) {
        medicationPanel.setVisible(false);
        medicationPanel.setManaged(false);
    }
    if (messagesPanel != null && panelToShow != messagesPanel) {
        messagesPanel.setVisible(false);
        messagesPanel.setManaged(false);
    }
    
    // Hide home panel if we're showing something else
    if (!centerPanels.getChildren().isEmpty()) {
        Node homePanel = centerPanels.getChildren().get(0);
        if (panelToShow != homePanel) {
            homePanel.setVisible(false);
            homePanel.setManaged(false);
        }
    }
    
    // THEN: Show the requested panel
    panelToShow.setVisible(true);
    panelToShow.setManaged(true);
    panelToShow.toFront();
    
    debugPanels();
}
private void debugPanels() {
    System.out.println("🔍 CURRENT PANEL STATES:");
    
    // Check home panel
    if (!centerPanels.getChildren().isEmpty()) {
        Node homePanel = centerPanels.getChildren().get(0);
        System.out.println("   - 🏠 Home Dashboard: " + (homePanel.isVisible() ? "VISIBLE" : "HIDDEN"));
    } else {
        System.out.println("   - 🏠 Home Dashboard: NOT FOUND");
    }
    
    // Check other panels
    System.out.println("   - 👤 Profile Panel: " + (profilePanel != null && profilePanel.isVisible() ? "VISIBLE" : "HIDDEN"));
    System.out.println("   - 📅 Appointment Panel: " + (appointmentPanel != null && appointmentPanel.isVisible() ? "VISIBLE" : "HIDDEN"));
    System.out.println("   - 💊 Medication Panel: " + (medicationPanel != null && medicationPanel.isVisible() ? "VISIBLE" : "HIDDEN"));
    System.out.println("   - 💬 Messages Panel: " + (messagesPanel != null && messagesPanel.isVisible() ? "VISIBLE" : "HIDDEN"));
    System.out.println("---");
}


private void setupNavigation() {
    System.out.println("🔄 SETTING UP SIMPLE NAVIGATION");
    
    // Clear all previous actions
    btnHome.setOnAction(null);
    btnProfile.setOnAction(null);
    btnAppointment.setOnAction(null);
    btnMessages.setOnAction(null);
    
    // Set simple direct actions
    btnHome.setOnAction(e -> {
        System.out.println("=== 🏠 DASHBOARD BUTTON PRESSED ===");
        showHomePanel();
    });
    
    btnProfile.setOnAction(e -> {
        System.out.println("=== 👤 PROFILE BUTTON PRESSED ===");
        showProfilePanel();
    });
    
    btnAppointment.setOnAction(e -> {
        System.out.println("=== 📅 APPOINTMENT BUTTON PRESSED ===");
        showAppointmentPanel();
    });
    
    btnMessages.setOnAction(e -> {
        System.out.println("=== 💬 MESSAGES BUTTON PRESSED ===");
        showMessagesPanel();
    });
    
    if (btnMessages != null) {
        btnMessages.setOnAction(e -> {
            System.out.println("=== 💬 MESSAGES BUTTON PRESSED ===");
            showMessagesPanel();
        });
    }
    
    System.out.println("✅ SIMPLE NAVIGATION: Setup complete");
}
    // === DASHBOARD DATA METHODS ===
    private void loadDashboardData() {
        checkUserStatus();
        checkProfileCompletion();
        loadWelcomeMessage();
        loadVitalSigns();
        loadUpcomingAppointments();
        updateCalendar();
    }

    private void checkUserStatus() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) as count FROM Appointments WHERE PatientID = ?"
            );
            ps.setInt(1, patientID);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                isNewUser = rs.getInt("count") == 0;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void checkProfileCompletion() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT Username, DateOfBirth, Gender, Phone, Address, EmergencyContact, BloodType, Weight, Height FROM Patients WHERE PatientID = ?"
            );
            ps.setInt(1, patientID);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                boolean isProfileComplete = rs.getString("Username") != null && 
                                          !rs.getString("Username").trim().isEmpty() &&
                                          rs.getDate("DateOfBirth") != null &&
                                          rs.getString("Gender") != null &&
                                          rs.getString("Phone") != null && 
                                          !rs.getString("Phone").trim().isEmpty() &&
                                          rs.getString("Address") != null && 
                                          !rs.getString("Address").trim().isEmpty() &&
                                          rs.getString("EmergencyContact") != null && 
                                          !rs.getString("EmergencyContact").trim().isEmpty();
                
                profileCompletionPanel.setVisible(!isProfileComplete);
                profileSummaryPanel.setVisible(isProfileComplete);
                
                if (isProfileComplete) {
                    loadProfileSummary(rs);
                }
                
            } else {
                profileCompletionPanel.setVisible(true);
                profileSummaryPanel.setVisible(false);
            }
            
        } catch (SQLException ex) {
            ex.printStackTrace();
            profileCompletionPanel.setVisible(true);
            profileSummaryPanel.setVisible(false);
        }
    }

    private void loadProfileSummary(ResultSet rs) throws SQLException {
        lblSummaryNameValue.setText(getValueOrPlaceholder(rs.getString("Username")));
        lblSummaryDOBValue.setText(getValueOrPlaceholder(rs.getDate("DateOfBirth") != null ? 
            rs.getDate("DateOfBirth").toLocalDate().format(DateTimeFormatter.ofPattern("MMM d, yyyy")) : null));
        lblSummaryGenderValue.setText(getValueOrPlaceholder(rs.getString("Gender")));
        lblSummaryPhoneValue.setText(getValueOrPlaceholder(rs.getString("Phone")));
        lblSummaryAddressValue.setText(getValueOrPlaceholder(rs.getString("Address")));
        lblSummaryEmergencyValue.setText(getValueOrPlaceholder(rs.getString("EmergencyContact")));
        lblSummaryBloodTypeValue.setText(getValueOrPlaceholder(rs.getString("BloodType")));
    }

    private void loadWelcomeMessage() { 
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT Username, CreatedAt FROM Patients WHERE PatientID = ?"
            );
            ps.setInt(1, patientID);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                String username = rs.getString("Username");
                Date createdAt = rs.getDate("CreatedAt");
                
                if (isNewUser) {
                    lblWelcomeMessage.setText("Welcome to MediCare!");
                    lblPatientGreeting.setText("Please complete your profile and book your first appointment.");
                } else {
                    lblWelcomeMessage.setText("Welcome back, " + (username != null ? username : "Patient") + "!");
                    lblPatientGreeting.setText("Here's your health overview for today.");
                }
                
                lblPatientId.setText("Patient ID: P-" + patientID);
                if (createdAt != null) {
                    lblMemberSince.setText("Member since: " + createdAt.toLocalDate().format(DateTimeFormatter.ofPattern("MMM yyyy")));
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
    private void loadVitalSigns() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT Weight FROM Patients WHERE PatientID = ?"
            );
            ps.setInt(1, patientID);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                Double weight = rs.getDouble("Weight");
                if (!rs.wasNull()) {
                    lblWeight.setText(weight + " kg");
                    lblWeightStatus.setText("Recorded");
                    setStatusStyle(lblWeightStatus, "normal");
                } else {
                    lblWeight.setText("-- kg");
                    lblWeightStatus.setText("Not recorded");
                    setStatusStyle(lblWeightStatus, "warning");
                }
                
                setDefaultVitalValues();
                
            } else {
                setDefaultVitalValues();
            }
            
        } catch (SQLException ex) {
            ex.printStackTrace();
            setDefaultVitalValues();
        }
    }

    private void setDefaultVitalValues() {
        lblBloodSugar.setText("-- mg/dL");
        lblHeartRate.setText("-- BPM");
        lblBloodPressure.setText("--/--");
        
        lblBloodSugarStatus.setText("Not recorded");
        lblHeartRateStatus.setText("Not recorded");
        lblBloodPressureStatus.setText("Not recorded");
        
        setStatusStyle(lblBloodSugarStatus, "warning");
        setStatusStyle(lblHeartRateStatus, "warning");
        setStatusStyle(lblBloodPressureStatus, "warning");
    }

    private void setStatusStyle(Label statusLabel, String status) {
        statusLabel.getStyleClass().removeAll("status-normal", "status-warning", "status-critical");
        switch (status) {
            case "normal":
                statusLabel.getStyleClass().add("status-normal");
                break;
            case "warning":
                statusLabel.getStyleClass().add("status-warning");
                break;
            case "critical":
                statusLabel.getStyleClass().add("status-critical");
                break;
        }
    }

   private void loadUpcomingAppointments() {
    upcomingAppointmentsContainer.getChildren().clear();
    
    try (Connection conn = DatabaseConnection.getConnection()) {
        PreparedStatement ps = conn.prepareStatement(
            "SELECT TOP 1 AppointmentID, AppointmentDate, Department, Reason, Status, TimeSlot " +  // ONLY 1
            "FROM Appointments " +
            "WHERE PatientID = ? AND Status IN ('Confirmed', 'Pending') " +
            "ORDER BY AppointmentDate DESC"  // MOST RECENT FIRST
        );
        ps.setInt(1, patientID);
        
        ResultSet rs = ps.executeQuery();
        
        boolean hasAppointments = false;
        while (rs.next()) {
            hasAppointments = true;
            VBox appointmentCard = createAppointmentCard(
                rs.getTimestamp("AppointmentDate").toLocalDateTime(),
                rs.getString("Department"),
                rs.getString("Reason"),
                rs.getString("Status")
            );
            upcomingAppointmentsContainer.getChildren().add(appointmentCard);
        }
        
        lblNoAppointments.setVisible(!hasAppointments);
        
    } catch (SQLException ex) {
        ex.printStackTrace();
        lblNoAppointments.setVisible(true);
    }
}

    private VBox createAppointmentCard(LocalDateTime dateTime, String department, String reason, String status) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 8; -fx-border-radius: 8;");
        
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        
        Label dateLabel = new Label(dateTime.format(DateTimeFormatter.ofPattern("EEE, MMM d 'at' h:mm a")));
        dateLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #2d7bf4;");
        
        Label statusLabel = new Label(status);
        statusLabel.setPadding(new Insets(2, 8, 2, 8));
        statusLabel.setStyle("-fx-background-radius: 10; -fx-font-size: 11px; -fx-font-weight: bold;");
        
        switch (status.toLowerCase()) {
            case "confirmed": 
                statusLabel.setStyle(statusLabel.getStyle() + "-fx-background-color: #28a745; -fx-text-fill: white;");
                break;
            case "pending":
                statusLabel.setStyle(statusLabel.getStyle() + "-fx-background-color: #ffc107; -fx-text-fill: black;");
                break;
            case "cancelled":
                statusLabel.setStyle(statusLabel.getStyle() + "-fx-background-color: #dc3545; -fx-text-fill: white;");
                break;
            default:
                statusLabel.setStyle(statusLabel.getStyle() + "-fx-background-color: #6c757d; -fx-text-fill: white;");
        }
        
        header.getChildren().addAll(dateLabel, statusLabel);
        
        Label deptLabel = new Label("Department: " + department);
        deptLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 13px;");
        
        Label reasonLabel = new Label("Reason: " + reason);
        reasonLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 13px;");
        reasonLabel.setWrapText(true);
        
        card.getChildren().addAll(header, deptLabel, reasonLabel);
        return card;
    }

    private boolean hasAppointmentOnDate(LocalDate date) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM Appointments WHERE PatientID = ? AND AppointmentDate = ? AND Status != 'Cancelled'"
            );
            ps.setInt(1, patientID);
            ps.setDate(2, Date.valueOf(date));
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    private void setupProfileEdit() {
        cbGender.getItems().addAll("Male", "Female", "Other", "Prefer not to say");
        cbBloodType.getItems().addAll("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-", "Don't Know");
        
      
    }

    private boolean isProfileComplete(ResultSet rs) throws SQLException {
        return rs.getString("Username") != null &&
               rs.getDate("DateOfBirth") != null &&
               rs.getString("Gender") != null &&
               rs.getString("Phone") != null &&
               rs.getString("Address") != null;
    }

    private void updateProfileLabels(ResultSet rs) throws SQLException {
        lblName.setText(getValueOrPlaceholder(rs.getString("Username")));
        lblDOB.setText(getValueOrPlaceholder(rs.getDate("DateOfBirth") != null ? 
            rs.getDate("DateOfBirth").toLocalDate().format(DateTimeFormatter.ofPattern("MMM d, yyyy")) : null));
        lblGender.setText(getValueOrPlaceholder(rs.getString("Gender")));
        lblPhone.setText(getValueOrPlaceholder(rs.getString("Phone")));
        lblAddress.setText(getValueOrPlaceholder(rs.getString("Address")));
        lblEmergency.setText(getValueOrPlaceholder(rs.getString("EmergencyContact")));
        lblBloodType.setText(getValueOrPlaceholder(rs.getString("BloodType")));
        lblWeightProfile.setText(getValueOrPlaceholder(rs.getDouble("Weight") + " kg"));
        lblHeightProfile.setText(getValueOrPlaceholder(rs.getDouble("Height") + " cm"));
    }

    private String getValueOrPlaceholder(String value) {
        return (value != null && !value.trim().isEmpty()) ? value : "Not set";
    }
    @FXML
    private void switchToEditMode() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM Patients WHERE PatientID = ?");
            ps.setInt(1, patientID);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                txtFullName.setText(rs.getString("Username") != null ? rs.getString("Username") : "");
                if (rs.getDate("DateOfBirth") != null) {
                    dpDOB.setValue(rs.getDate("DateOfBirth").toLocalDate());
                }
                cbGender.setValue(rs.getString("Gender"));
                txtPhone.setText(rs.getString("Phone") != null ? rs.getString("Phone") : "");
                txtAddress.setText(rs.getString("Address") != null ? rs.getString("Address") : "");
                txtEmergency.setText(rs.getString("EmergencyContact") != null ? rs.getString("EmergencyContact") : "");
                cbBloodType.setValue(rs.getString("BloodType"));
                txtWeight.setText(rs.getDouble("Weight") > 0 ? String.valueOf(rs.getDouble("Weight")) : "");
                txtHeight.setText(rs.getDouble("Height") > 0 ? String.valueOf(rs.getDouble("Height")) : "");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        
        profileViewGrid.setVisible(false);
        profileEditGrid.setVisible(true);
        btnEditProfile.setVisible(false);
        btnSaveProfile.setVisible(true);
        btnCancelEdit.setVisible(true);
    }
    @FXML
    private void switchToViewMode() {
        profileViewGrid.setVisible(true);
        profileEditGrid.setVisible(false);
        btnEditProfile.setVisible(true);
        btnSaveProfile.setVisible(false);
        btnCancelEdit.setVisible(false);
    }
    @FXML
    private void saveProfile() {
        if (!validateProfileForm()) return;
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE Patients SET Username = ?, DateOfBirth = ?, Gender = ?, Phone = ?, " +
                "Address = ?, EmergencyContact = ?, BloodType = ?, Weight = ?, Height = ? " +
                "WHERE PatientID = ?"
            );
            
            ps.setString(1, txtFullName.getText().trim());
            ps.setDate(2, Date.valueOf(dpDOB.getValue()));
            ps.setString(3, cbGender.getValue());
            ps.setString(4, txtPhone.getText().trim());
            ps.setString(5, txtAddress.getText().trim());
            ps.setString(6, txtEmergency.getText().trim());
            ps.setString(7, cbBloodType.getValue());
            
            try {
                Double weight = Double.parseDouble(txtWeight.getText().trim());
                ps.setDouble(8, weight);
            } catch (NumberFormatException e) {
                ps.setNull(8, Types.DOUBLE);
            }
            
            try {
                Double height = Double.parseDouble(txtHeight.getText().trim());
                ps.setDouble(9, height);
            } catch (NumberFormatException e) {
                ps.setNull(9, Types.DOUBLE);
            }
            
            ps.setInt(10, patientID);
            
            int rowsAffected = ps.executeUpdate();
            
            if (rowsAffected > 0) {
                showAlert("Success", "Profile updated successfully!");
                loadProfile();
                loadDashboardData();
            }
            
        } catch (SQLException ex) {
            ex.printStackTrace();
            showAlert("Error", "Failed to update profile: " + ex.getMessage());
        }
    }

    private boolean validateProfileForm() {
        if (txtFullName.getText().trim().isEmpty()) {
            showAlert("Validation Error", "Full name is required.");
            return false;
        }
        if (dpDOB.getValue() == null) {
            showAlert("Validation Error", "Date of birth is required.");
            return false;
        }
        if (cbGender.getValue() == null) {
            showAlert("Validation Error", "Gender is required.");
            return false;
        }
        if (txtPhone.getText().trim().isEmpty()) {
            showAlert("Validation Error", "Phone number is required.");
            return false;
        }
        if (txtAddress.getText().trim().isEmpty()) {
            showAlert("Validation Error", "Address is required.");
            return false;
        }
        if (txtEmergency.getText().trim().isEmpty()) {
            showAlert("Validation Error", "Emergency contact is required.");
            return false;
        }
        return true;
    }

    private void setupAppointments() {
        cbDepartment.getItems().addAll("General Medicine", "Cardiology", "Dermatology", "Neurology", 
                                      "Pediatrics", "Orthopedics", "Ophthalmology", "Dentistry");
        cbTimeSlot.getItems().addAll("Morning (9:00-11:00)", "Afternoon (1:00-3:00)", "Evening (4:00-6:00)");
    }

    @FXML
    private void bookAppointment() {
        // 1. Validate inputs
        if (!validateAppointmentForm()) return;
        
        int doctorId = 1; // Default
        
        // ---------------------------------------------------------
        // PART 1: SQL LOOKUP (Keep this)
        // ---------------------------------------------------------
        try (Connection conn = DatabaseConnection.getConnection()) {
            String doctorSql = "SELECT TOP 1 DoctorID FROM Doctors WHERE Specialty LIKE ? OR Availability IS NOT NULL";
            PreparedStatement doctorStmt = conn.prepareStatement(doctorSql);
            doctorStmt.setString(1, "%" + cbDepartment.getValue() + "%");
            ResultSet doctorRs = doctorStmt.executeQuery();
            
            if (doctorRs.next()) {
                doctorId = doctorRs.getInt("DoctorID");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            System.out.println("Could not auto-assign doctor via SQL. Using default.");
        }
        
        // ---------------------------------------------------------
       // 2. PREPARE DATA
        try {
            LocalDate appointmentDate = dateAppointment.getValue();
            String timeSlot = cbTimeSlot.getValue();   
            String department = cbDepartment.getValue(); 
            
            // CHANGE THIS LINE: Make sure the variable is named 'reason'
            String reason = txtReason.getText().trim();
            
            LocalDateTime appointmentDateTime = appointmentDate.atTime(getTimeFromSlot(timeSlot));
            String apiDate = appointmentDateTime.toString(); 
            if (apiDate.length() == 16) apiDate += ":00"; 

            // 3. SEND TO API
            System.out.println("Sending to API..."); 

            boolean success = com.cms.services.ApiService.bookAppointment(
                doctorId, 
                apiDate, 
                reason,    // Now this matches the variable above!
                timeSlot, 
                department
            );
            
            if (success) {
                showAlert("Success", "Appointment Booked! Check your email for confirmation.");
                clearAppointmentForm();
                
                // Refresh UI
                loadDashboardData(); 
                showHomePanel();
            } else {
                showAlert("Error", "Failed to book appointment via server.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "An unexpected error occurred: " + e.getMessage());
        }
    }
    private LocalTime getTimeFromSlot(String timeSlot) {
        if (timeSlot.contains("Morning")) {
            return LocalTime.of(9, 0);
        } else if (timeSlot.contains("Afternoon")) {
            return LocalTime.of(13, 0);
        } else if (timeSlot.contains("Evening")) {
            return LocalTime.of(16, 0);
        }
        return LocalTime.of(9, 0);
    }

    private boolean validateAppointmentForm() {
        if (cbDepartment.getValue() == null) {
            showAlert("Validation Error", "Please select a department.");
            return false;
        }
        if (dateAppointment.getValue() == null) {
            showAlert("Validation Error", "Please select an appointment date.");
            return false;
        }
        if (dateAppointment.getValue().isBefore(LocalDate.now())) {
            showAlert("Validation Error", "Appointment date cannot be in the past.");
            return false;
        }
        if (cbTimeSlot.getValue() == null) {
            showAlert("Validation Error", "Please select a time slot.");
            return false;
        }
        if (txtReason.getText().trim().isEmpty()) {
            showAlert("Validation Error", "Please provide a reason for your visit.");
            return false;
        }
        return true;
    }
    @FXML
    private void clearAppointmentForm() {
        cbDepartment.setValue(null);
        dateAppointment.setValue(null);
        cbTimeSlot.setValue(null);
        txtReason.clear();
    }
// === APPOINTMENT FILTER METHODS ===
private boolean showCancelledAppointments = false;

@FXML
private void toggleAppointmentFilter() {
    showCancelledAppointments = !showCancelledAppointments;
    loadAppointments();
    
    // Update button text dynamically
    if (btnAppointmentFilter != null) {
        if (showCancelledAppointments) {
            btnAppointmentFilter.setText("Hide Cancelled");
            btnAppointmentFilter.getStyleClass().remove("show-btn");
            btnAppointmentFilter.getStyleClass().add("hide-btn");
        } else {
            btnAppointmentFilter.setText("Show Cancelled"); 
            btnAppointmentFilter.getStyleClass().remove("hide-btn");
            btnAppointmentFilter.getStyleClass().add("show-btn");
        }
    }
    
    String status = showCancelledAppointments ? "Showing all appointments" : "Hiding cancelled appointments";
    showTemporaryStatus(status);
}
    private void loadAppointments() {
    appointmentCardsContainer.getChildren().clear();
    
    try (Connection conn = DatabaseConnection.getConnection()) {
        // Build SQL with filter
        String sql;
        if (showCancelledAppointments) {
            // Show ALL appointments including cancelled
            sql = """
                SELECT AppointmentID, AppointmentDate, Department, Reason, Status, TimeSlot 
                FROM Appointments 
                WHERE PatientID = ? 
                ORDER BY AppointmentDate DESC
                """;
        } else {
            // Hide cancelled appointments (default)
            sql = """
                SELECT AppointmentID, AppointmentDate, Department, Reason, Status, TimeSlot 
                FROM Appointments 
                WHERE PatientID = ? AND Status != 'Cancelled'
                ORDER BY AppointmentDate DESC
                """;
        }
        
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, patientID);
        ResultSet rs = ps.executeQuery();
        
        boolean hasAppointments = false;
        while (rs.next()) {
            hasAppointments = true;
            VBox appointmentCard = createDetailedAppointmentCard(
                rs.getInt("AppointmentID"),  // ADD THIS LINE - pass the appointment ID
                rs.getTimestamp("AppointmentDate").toLocalDateTime(),
                rs.getString("Department"),
                rs.getString("Reason"),
                rs.getString("Status"),
                rs.getString("TimeSlot")
            );
            appointmentCardsContainer.getChildren().add(appointmentCard);
        }
        
        if (!hasAppointments) {
            Label noAppointments = new Label("No appointments found");
            noAppointments.setStyle("-fx-text-fill: #666; -fx-font-style: italic; -fx-padding: 20; -fx-alignment: center;");
            appointmentCardsContainer.getChildren().add(noAppointments);
        }
        
        // After loading all appointments, setup context menus
        Platform.runLater(this::setupAppointmentContextMenus);
        
    } catch (SQLException ex) {
        ex.printStackTrace();
        Label errorLabel = new Label("Error loading appointments");
        errorLabel.setStyle("-fx-text-fill: #dc3545; -fx-padding: 20; -fx-alignment: center;");
        appointmentCardsContainer.getChildren().add(errorLabel);
    }
}
// === RIGHT-CLICK CONTEXT MENU FOR APPOINTMENTS ===
private void setupAppointmentContextMenus() {
    for (Node node : appointmentCardsContainer.getChildren()) {
        if (node instanceof VBox) {
            addContextMenuToAppointmentCard((VBox) node);
        }
    }
}

private void addContextMenuToAppointmentCard(VBox appointmentCard) {
    ContextMenu contextMenu = new ContextMenu();
    contextMenu.setStyle("-fx-font-size: 13px;");
    
    MenuItem viewDetails = new MenuItem("👁 View Details");
    MenuItem reschedule = new MenuItem("🔄 Reschedule"); 
    MenuItem cancelAppointment = new MenuItem("❌ Cancel Appointment");
    MenuItem copyDetails = new MenuItem("📋 Copy Details");
    
    // Style the menu items
    String menuItemStyle = "-fx-padding: 8 12; -fx-cursor: hand;";
    viewDetails.setStyle(menuItemStyle);
    reschedule.setStyle(menuItemStyle);
    cancelAppointment.setStyle(menuItemStyle + " -fx-text-fill: #dc2626;");
    copyDetails.setStyle(menuItemStyle);
    
    // Add event handlers
    viewDetails.setOnAction(e -> showAppointmentDetails(appointmentCard));
    reschedule.setOnAction(e -> showRescheduleDialog(appointmentCard));
    cancelAppointment.setOnAction(e -> cancelThisAppointment(appointmentCard));
    copyDetails.setOnAction(e -> copyAppointmentDetails(appointmentCard));
    
    contextMenu.getItems().addAll(viewDetails, reschedule, cancelAppointment, new SeparatorMenuItem(), copyDetails);
    
    // Attach context menu to the appointment card
    appointmentCard.setOnContextMenuRequested(e -> {
        // Enable/disable options based on appointment status
        String status = getAppointmentStatus(appointmentCard);
        boolean isActive = "Confirmed".equals(status) || "Pending".equals(status);
        
        cancelAppointment.setDisable(!isActive);
        reschedule.setDisable(!isActive);
        
        // Show the context menu at mouse position
        contextMenu.show(appointmentCard, e.getScreenX(), e.getScreenY());
    });
    
    // Close context menu when clicking elsewhere
    appointmentCard.setOnMouseClicked(e -> {
        if (e.getButton() != javafx.scene.input.MouseButton.SECONDARY) {
            contextMenu.hide();
        }
    });
}

// Helper method to extract appointment status from card
private String getAppointmentStatus(VBox appointmentCard) {
    // Look for status label in the card children
    for (Node node : appointmentCard.getChildren()) {
        if (node instanceof HBox) {
            HBox header = (HBox) node;
            for (Node headerNode : header.getChildren()) {
                if (headerNode instanceof Label) {
                    Label label = (Label) headerNode;
                    String text = label.getText();
                    if (text != null && (text.equals("Confirmed") || text.equals("Pending") || 
                                         text.equals("Cancelled") || text.equals("Completed"))) {
                        return text;
                    }
                }
            }
        }
    }
    return "Unknown";
}

// Extract appointment ID from card
private int extractAppointmentId(VBox appointmentCard) {
    Object userData = appointmentCard.getUserData();
    if (userData instanceof Integer) {
        return (Integer) userData;
    }
    return -1;
}

// Cancel this specific appointment
private void cancelThisAppointment(VBox appointmentCard) {
    int appointmentId = extractAppointmentId(appointmentCard);
    if (appointmentId != -1) {
        // Get appointment details for confirmation
        String sql = "SELECT * FROM Appointments WHERE AppointmentID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, appointmentId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String appointmentDetails = String.format(
                    "Date: %s\nDepartment: %s\nReason: %s",
                    rs.getTimestamp("AppointmentDate").toLocalDateTime().format(
                        DateTimeFormatter.ofPattern("EEE, MMM d, yyyy 'at' h:mm a")),
                    rs.getString("Department"),
                    rs.getString("Reason")
                );
                
                Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
                confirmAlert.setTitle("Confirm Cancellation");
                confirmAlert.setHeaderText("Cancel this appointment?");
                confirmAlert.setContentText("Appointment Details:\n\n" + appointmentDetails + 
                                          "\n\n⚠ This action cannot be undone!");
                
                Optional<ButtonType> result = confirmAlert.showAndWait();
                if (result.isPresent() && result.get() == ButtonType.OK) {
                    cancelSpecificAppointment(appointmentId);
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load appointment details: " + e.getMessage());
        }
    } else {
        showAlert("Error", "Could not identify appointment to cancel.");
    }
}

private void cancelSpecificAppointment(int appointmentId) {
    String sql = "UPDATE Appointments SET Status = 'Cancelled' WHERE AppointmentID = ?";
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setInt(1, appointmentId);
        int rowsAffected = stmt.executeUpdate();
        
        if (rowsAffected > 0) {
            showAlert("Success", "Appointment cancelled successfully!");
            loadAppointments(); // Refresh the list
            sendCancellationNotification(appointmentId);
        } else {
            showAlert("Error", "Failed to cancel appointment.");
        }
        
    } catch (SQLException e) {
        e.printStackTrace();
        showAlert("Error", "Failed to cancel appointment: " + e.getMessage());
    }
}

private void sendCancellationNotification(int appointmentId) {
    String sql = """
        INSERT INTO Notifications (PatientID, DoctorID, Title, Message, NotificationType, IsRead)
        SELECT a.PatientID, a.DoctorID, 'Appointment Cancelled', 
               CONCAT('Patient cancelled appointment: ', a.Department, ' - ', a.Reason),
               'cancellation', 0
        FROM Appointments a
        WHERE a.AppointmentID = ?
        """;
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setInt(1, appointmentId);
        stmt.executeUpdate();
        
    } catch (SQLException e) {
        System.out.println("Failed to send cancellation notification: " + e.getMessage());
    }
}

private void showAppointmentDetails(VBox appointmentCard) {
    int appointmentId = extractAppointmentId(appointmentCard);
    if (appointmentId != -1) {
        showAppointmentDetailsDialog(appointmentId);
    }
}

private void showAppointmentDetailsDialog(int appointmentId) {
    String sql = "SELECT * FROM Appointments WHERE AppointmentID = ?";
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setInt(1, appointmentId);
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            String details = String.format(
                "Appointment Details:\n\n" +
                "Date: %s\n" +
                "Department: %s\n" +
                "Reason: %s\n" +
                "Status: %s\n" +
                "Time Slot: %s",
                rs.getTimestamp("AppointmentDate").toLocalDateTime().format(
                    DateTimeFormatter.ofPattern("EEE, MMM d, yyyy 'at' h:mm a")),
                rs.getString("Department"),
                rs.getString("Reason"),
                rs.getString("Status"),
                rs.getString("TimeSlot")
            );
            
            Alert detailsAlert = new Alert(Alert.AlertType.INFORMATION);
            detailsAlert.setTitle("Appointment Details");
            detailsAlert.setHeaderText("Appointment Information");
            detailsAlert.setContentText(details);
            detailsAlert.showAndWait();
        }
        
    } catch (SQLException e) {
        e.printStackTrace();
    }
}

private void showRescheduleDialog(VBox appointmentCard) {
    showAlert("Reschedule", "Reschedule feature coming soon!\n\nYou'll be able to move this appointment to a different date or time.");
}

private void copyAppointmentDetails(VBox appointmentCard) {
    int appointmentId = extractAppointmentId(appointmentCard);
    if (appointmentId != -1) {
        String sql = "SELECT * FROM Appointments WHERE AppointmentID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, appointmentId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String details = String.format(
                    "Appointment: %s - %s - %s",
                    rs.getTimestamp("AppointmentDate").toLocalDateTime().format(
                        DateTimeFormatter.ofPattern("MMM d, yyyy 'at' h:mm a")),
                    rs.getString("Department"),
                    rs.getString("Status")
                );
                
                // Copy to clipboard
                java.awt.Toolkit.getDefaultToolkit()
                    .getSystemClipboard()
                    .setContents(new java.awt.datatransfer.StringSelection(details), null);
                
                showTemporaryStatus("Appointment details copied to clipboard!");
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
// Helper method to show temporary status

    private VBox createDetailedAppointmentCard(int appointmentId, LocalDateTime dateTime, String department, 
                                         String reason, String status, String timeSlot) {
    VBox card = new VBox(10);
    card.setPadding(new Insets(15));
    card.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 8; -fx-border-radius: 8;");
    
    // Store the appointment ID in the card for context menu
    card.setUserData(appointmentId);
    
    HBox header = new HBox(10);
    header.setAlignment(Pos.CENTER_LEFT);
    
    Label dateLabel = new Label(dateTime.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy 'at' h:mm a")));
    dateLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #2d7bf4; -fx-font-size: 14px;");
    
    Label statusLabel = new Label(status);
    statusLabel.setPadding(new Insets(2, 8, 2, 8));
    statusLabel.setStyle("-fx-background-radius: 10; -fx-font-size: 11px; -fx-font-weight: bold;");
    
    switch (status.toLowerCase()) {
        case "confirmed": 
            statusLabel.setStyle(statusLabel.getStyle() + "-fx-background-color: #28a745; -fx-text-fill: white;");
            break;
        case "pending":
            statusLabel.setStyle(statusLabel.getStyle() + "-fx-background-color: #ffc107; -fx-text-fill: black;");
            break;
        case "cancelled":
            statusLabel.setStyle(statusLabel.getStyle() + "-fx-background-color: #dc3545; -fx-text-fill: white;");
            break;
        default:
            statusLabel.setStyle(statusLabel.getStyle() + "-fx-background-color: #6c757d; -fx-text-fill: white;");
    }
    
    header.getChildren().addAll(dateLabel, statusLabel);
    
    VBox details = new VBox(5);
    
    Label deptLabel = new Label("Department: " + department);
    deptLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 13px;");
    
    Label timeLabel = new Label("Time: " + (timeSlot != null ? timeSlot : "Not specified"));
    timeLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 13px;");
    
    Label reasonLabel = new Label("Reason: " + reason);
    reasonLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 13px;");
    reasonLabel.setWrapText(true);
    
    details.getChildren().addAll(deptLabel, timeLabel, reasonLabel);
    card.getChildren().addAll(header, details);
    
    return card;
}
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // === THEME TOGGLE METHOD ===
    @FXML
    private void toggleTheme() {
        currentThemeIndex = (currentThemeIndex + 1) % themes.length;
        applyTheme(themes[currentThemeIndex]);
        
        // Update button tooltip to show current theme
        String[] themeNames = {"Light Blue", "Pure White", "Light Gray", "Dark Mode"};
        btnThemeToggle.setTooltip(new Tooltip("Current: " + themeNames[currentThemeIndex] + " - Click to change"));
    }

    private void applyTheme(String theme) {
        // Remove all theme classes first
        mainContainer.getStyleClass().removeAll(themes);
        
        // Add the selected theme
        mainContainer.getStyleClass().add(theme);
    }

    private void initializeThemeSystem() {
        // Set initial theme
        applyTheme(themes[currentThemeIndex]);
        
        // Set initial tooltip
        String[] themeNames = {"Blue Medical", "Clean White", "Professional", "Dark Mode"};
        btnThemeToggle.setTooltip(new Tooltip("Current: " + themeNames[currentThemeIndex] + " - Click to change"));
    }
    // === NEW: NOTIFICATIONS IN NAV BAR ===
// === REAL-TIME NOTIFICATIONS ===
private void initializeNotifications() {
    loadRealNotifications();
}

private void loadRealNotifications() {
    // This will load actual unread messages as notifications
    loadUnreadMessageCount();
}

// Update the showNotificationsPopup method to show real messages
@FXML
private void showNotificationsPopup() {
    // Create popup content
    VBox popupContent = new VBox();
    popupContent.setStyle("-fx-background-color: transparent;");
    
    // Header
    HBox header = new HBox(10);
    header.setAlignment(Pos.CENTER_LEFT);
    header.setPadding(new Insets(15, 20, 15, 20));
    header.setStyle("-fx-background-color: #f8fafc; -fx-background-radius: 12 12 0 0;");
    
    Label title = new Label("🔔 Notifications");
    title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
    
    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);
    
    // Get real unread count
    int unreadCount = getUnreadMessageCount();
    Label countLabel = new Label("(" + unreadCount + ")");
    countLabel.setStyle("-fx-text-fill: #64748b; -fx-font-weight: 600;");
    
    header.getChildren().addAll(title, spacer, countLabel);
    
    // Notifications list with REAL messages
    VBox notificationsList = new VBox();
    notificationsList.setStyle("-fx-background-color: transparent;");
    
    List<PatientMessage> unreadMessages = getUnreadMessages();
    
    if (unreadMessages.isEmpty()) {
        Label emptyLabel = new Label("No new notifications");
        emptyLabel.setStyle("-fx-text-fill: #64748b; -fx-font-style: italic; -fx-padding: 30 20; -fx-alignment: center;");
        notificationsList.getChildren().add(emptyLabel);
    } else {
        for (PatientMessage message : unreadMessages) {
            HBox notificationItem = createRealNotificationItem(message);
            notificationsList.getChildren().add(notificationItem);
        }
    }
    
    // Footer
    HBox footer = new HBox(10);
    footer.setAlignment(Pos.CENTER_RIGHT);
    footer.setPadding(new Insets(10, 20, 10, 20));
    footer.setStyle("-fx-background-color: #f8fafc; -fx-background-radius: 0 0 12 12;");
    
    Button markReadBtn = new Button("Mark All Read");
    markReadBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #2563eb; -fx-font-weight: 600; -fx-cursor: hand;");
    markReadBtn.setOnAction(e -> {
        markAllMessagesAsRead();
        // Close the popup by getting the stage from any node
        Stage stage = (Stage) markReadBtn.getScene().getWindow();
        stage.close();
    });
    
    Button viewAllBtn = new Button("View All Messages");
    viewAllBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #2563eb; -fx-font-weight: 600; -fx-cursor: hand;");
    viewAllBtn.setOnAction(e -> {
        // Close the popup by getting the stage from any node
        Stage stage = (Stage) viewAllBtn.getScene().getWindow();
        stage.close();
        showMessagesPanel();
    });
    
    footer.getChildren().addAll(markReadBtn, viewAllBtn);
    
    // Assemble popup
    popupContent.getChildren().addAll(header, notificationsList, footer);
    
    // Create and show popup
    StackPane popupContainer = new StackPane(popupContent);
    popupContainer.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.15), 15, 0, 0, 5);");
    
    Scene popupScene = new Scene(popupContainer, 350, 400);
    Stage popupStage = new Stage(); // Create local variable
    popupStage.initStyle(StageStyle.UTILITY);
    popupStage.initModality(Modality.NONE);
    popupStage.setScene(popupScene);
    
    // Position near notification button
    Point2D location = btnNotifications.localToScreen(0, 0);
    popupStage.setX(location.getX() - 280);
    popupStage.setY(location.getY() + 50);
    
    popupStage.show();
}
// New method to get unread messages for notifications
private List<PatientMessage> getUnreadMessages() {
    List<PatientMessage> unreadMessages = new ArrayList<>();
    try (Connection conn = DatabaseConnection.getConnection()) {
        String sql = """
            SELECT MessageID, PatientID, DoctorID, DoctorName, MessageText, 
                   MessageType, IsRead, CreatedAt 
            FROM PatientMessages 
            WHERE PatientID = ? AND IsRead = 0
            ORDER BY CreatedAt DESC
            """;

        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, patientID);
        ResultSet rs = stmt.executeQuery();

        while (rs.next()) {
            PatientMessage message = new PatientMessage(
                rs.getInt("MessageID"),
                rs.getInt("PatientID"),
                rs.getInt("DoctorID"),
                rs.getString("DoctorName"),
                rs.getString("MessageText"),
                rs.getString("MessageType"),
                rs.getBoolean("IsRead"),
                rs.getTimestamp("CreatedAt").toLocalDateTime()
            );
            unreadMessages.add(message);
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }
    return unreadMessages;
}

// New method to get unread message count
private int getUnreadMessageCount() {
    try (Connection conn = DatabaseConnection.getConnection()) {
        String sql = "SELECT COUNT(*) as unreadCount FROM PatientMessages WHERE PatientID = ? AND IsRead = 0";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, patientID);
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            return rs.getInt("unreadCount");
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return 0;
}

// Update the createRealNotificationItem method
private HBox createRealNotificationItem(PatientMessage message) {
    HBox item = new HBox(10);
    item.setPadding(new Insets(12, 15, 12, 15));
    item.setStyle("-fx-border-color: #e2e8f0; -fx-border-width: 0 0 1 0; -fx-background-color: transparent; -fx-cursor: hand;");
    item.setOnMouseEntered(e -> item.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-width: 0 0 1 0;"));
    item.setOnMouseExited(e -> item.setStyle("-fx-background-color: transparent; -fx-border-color: #e2e8f0; -fx-border-width: 0 0 1 0;"));
    
    // Add appropriate icon based on message type
    String icon = "💬";
    switch (message.getMessageType().toLowerCase()) {
        case "appointment": icon = "📅"; break;
        case "lab": icon = "🧪"; break;
        case "prescription": icon = "💊"; break;
        default: icon = "💬";
    }
    
    Label iconLabel = new Label(icon);
    iconLabel.setStyle("-fx-font-size: 14px;");
    
    VBox messageContent = new VBox(3);
    
    Label doctorLabel = new Label(message.getDoctorName());
    doctorLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #1e293b; -fx-font-size: 13px;");
    
    // Short preview
    String preview = message.getMessageText();
    if (preview.length() > 40) {
        preview = preview.substring(0, 37) + "...";
    }
    Label textLabel = new Label(preview);
    textLabel.setStyle("-fx-text-fill: #475569; -fx-font-size: 12px; -fx-wrap-text: true;");
    
    String timeText = formatMessageTime(message.getCreatedAt());
    Label timeLabel = new Label(timeText);
    timeLabel.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 10px;");
    
    messageContent.getChildren().addAll(doctorLabel, textLabel, timeLabel);
    
    item.getChildren().addAll(iconLabel, messageContent);
    
    // Click handler - open messages and mark as read
    item.setOnMouseClicked(e -> {
        showMessagesPanel();
        markMessageAsRead(message.getMessageID());
        loadUnreadMessageCount();
        ((Stage) item.getScene().getWindow()).close();
    });
    
    return item;
}

// === UPDATED: HORIZONTAL HEALTH GOALS ===
private VBox createHorizontalGoalCard(HealthGoal goal) {
    VBox card = new VBox(6);
    card.setPadding(new Insets(12));
    card.getStyleClass().add("horizontal-goal-card");
    
    // Header
    HBox header = new HBox(6);
    header.setAlignment(Pos.CENTER_LEFT);
    header.getStyleClass().add("horizontal-goal-header");
    
    Label iconLabel = new Label(goal.getIcon());
    iconLabel.setStyle("-fx-font-size: 14px;");
    
    Label titleLabel = new Label(goal.getTitle());
    titleLabel.setStyle("-fx-font-weight: 700; -fx-text-fill: #1e293b; -fx-font-size: 12px;");
    
    header.getChildren().addAll(iconLabel, titleLabel);
    
    // Progress Bar
    double progress = (double) goal.getCurrent() / goal.getTarget();
    ProgressBar progressBar = new ProgressBar(progress);
    progressBar.setPrefHeight(6);
    progressBar.getStyleClass().add("horizontal-goal-progress");
    
    // Progress text
    HBox progressRow = new HBox();
    progressRow.setAlignment(Pos.CENTER_LEFT);
    
    Label progressText = new Label(goal.getCurrent() + "/" + goal.getTarget() + " " + goal.getUnit());
    progressText.setStyle("-fx-text-fill: #64748b; -fx-font-size: 10px; -fx-font-weight: 600;");
    
    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);
    
    Label percentLabel = new Label((int)(progress * 100) + "%");
    percentLabel.setStyle("-fx-text-fill: #475569; -fx-font-size: 10px; -fx-font-weight: 700;");
    
    progressRow.getChildren().addAll(progressText, spacer, percentLabel);
    
    // Action Button
    Button actionButton = new Button(getActionButtonText(goal.getType()));
    actionButton.getStyleClass().add("horizontal-goal-action-btn");
    actionButton.setOnAction(e -> handleGoalAction(goal.getType()));
    
    card.getChildren().addAll(header, progressBar, progressRow, actionButton);
    
    return card;
}

// === MESSAGING SYSTEM METHODS ===

private void initializeMessagingSystem() {
    setupMessageRefreshTimer();
    loadUnreadMessageCount();
    setupMessagesPanel();
}

private void setupMessageRefreshTimer() {
    messageRefreshTimeline = new Timeline(new KeyFrame(Duration.seconds(30), e -> {
        loadUnreadMessageCount();
        if (messagesPanel.isVisible()) {
            loadMessages();
        }
    }));
    messageRefreshTimeline.setCycleCount(Timeline.INDEFINITE);
    messageRefreshTimeline.play();
}

private void loadUnreadMessageCount() {
    try (Connection conn = DatabaseConnection.getConnection()) {
        String sql = "SELECT COUNT(*) as unreadCount FROM PatientMessages WHERE PatientID = ? AND IsRead = 0";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, patientID);
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            int unreadCount = rs.getInt("unreadCount");
            updateNotificationBadge(unreadCount);
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
}

private void setupMessagesPanel() {
    messagesListView.setCellFactory(param -> new ListCell<VBox>() {
        @Override
        protected void updateItem(VBox item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setGraphic(null);
            } else {
                setGraphic(item);
            }
        }
    });
    
    messageDetailPanel.setVisible(false);
}
@FXML
private void showMessagesPanel() {
    System.out.println("💬 NAVIGATION: Showing MESSAGES Panel");
    showPanel("MESSAGES");
}
private void loadMessages() {
    allMessages.clear();
    messagesListView.getItems().clear();

    System.out.println("🔄 Loading messages for patient ID: " + patientID);
    
    try (Connection conn = DatabaseConnection.getConnection()) {
        String sql = """
            SELECT MessageID, PatientID, DoctorID, DoctorName, MessageText, 
                   MessageType, IsRead, CreatedAt 
            FROM PatientMessages 
            WHERE PatientID = ? 
            ORDER BY CreatedAt DESC
            """;

        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, patientID);
        ResultSet rs = stmt.executeQuery();

        int messageCount = 0;
        while (rs.next()) {
            messageCount++;
            PatientMessage message = new PatientMessage(
                rs.getInt("MessageID"),
                rs.getInt("PatientID"),
                rs.getInt("DoctorID"),
                rs.getString("DoctorName"),
                rs.getString("MessageText"),
                rs.getString("MessageType"),
                rs.getBoolean("IsRead"),
                rs.getTimestamp("CreatedAt").toLocalDateTime()
            );
            allMessages.add(message);

            VBox messageItem = createMessageItem(message);
            messagesListView.getItems().add(messageItem);
        }

        System.out.println("📨 Total messages loaded: " + messageCount);
        
        // FORCE UI REFRESH
        Platform.runLater(() -> {
            messagesListView.refresh();
            System.out.println("🔄 ListView refreshed on UI thread");
            
            // Make sure the ListView is visible
            if (messagesListView.getItems().isEmpty()) {
                showEmptyMessagesState();
            } else {
                // Scroll to top to show newest messages
                messagesListView.scrollTo(0);
            }
        });

    } catch (SQLException e) {
        e.printStackTrace();
        System.out.println("❌ Error loading messages: " + e.getMessage());
    }
}

private VBox createMessageItem(PatientMessage message) {
    VBox item = new VBox(8);
    item.setPadding(new Insets(12));
    item.getStyleClass().add("message-item");
    if (!message.isRead()) {
        item.getStyleClass().add("message-item-unread");
    }
    item.setPrefWidth(300);

    // Header with doctor name and time
    HBox header = new HBox(10);
    header.setAlignment(Pos.CENTER_LEFT);

    // Unread indicator
    Circle unreadDot = new Circle(4);
    unreadDot.getStyleClass().add("unread-dot");
    unreadDot.setVisible(!message.isRead());

    Label doctorLabel = new Label(message.getDoctorName());
    doctorLabel.getStyleClass().add("doctor-name");

    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);

    String timeText = formatMessageTime(message.getCreatedAt());
    Label timeLabel = new Label(timeText);
    timeLabel.getStyleClass().add("message-time");

    header.getChildren().addAll(unreadDot, doctorLabel, spacer, timeLabel);

    // Message preview
    String preview = message.getMessageText();
    if (preview.length() > 60) {
        preview = preview.substring(0, 57) + "...";
    }
    Label previewLabel = new Label(preview);
    previewLabel.getStyleClass().add("message-preview");

    // Message type badge
    Label typeBadge = new Label(message.getMessageType());
    typeBadge.getStyleClass().add("badge-" + message.getMessageType().toLowerCase());

    item.getChildren().addAll(header, previewLabel, typeBadge);

    // Click handler
    item.setOnMouseClicked(e -> {
        showMessageDetail(message);
        markMessageAsRead(message.getMessageID());
        unreadDot.setVisible(false);
        message.setRead(true);
        item.getStyleClass().remove("message-item-unread");
        loadUnreadMessageCount(); // Update badge
    });

    return item;
}

private void showMessageDetail(PatientMessage message) {
    messageDetailPanel.setVisible(true);
    
    lblDetailDoctorName.setText(message.getDoctorName());
    lblDetailMessageDate.setText(formatDetailedTime(message.getCreatedAt()));
    lblDetailMessageText.setText(message.getMessageText());

    // Style based on message type
    String style = "-fx-font-weight: bold; -fx-font-size: 18px; ";
    switch (message.getMessageType().toLowerCase()) {
        case "appointment": style += "-fx-text-fill: #059669;"; break;
        case "lab": style += "-fx-text-fill: #dc2626;"; break;
        case "prescription": style += "-fx-text-fill: #7c3aed;"; break;
        default: style += "-fx-text-fill: #0369a1;";
    }
    lblDetailDoctorName.setStyle(style);
}

private String formatMessageTime(LocalDateTime dateTime) {
    LocalDateTime now = LocalDateTime.now();
    if (dateTime.toLocalDate().equals(now.toLocalDate())) {
        return dateTime.format(DateTimeFormatter.ofPattern("h:mm a"));
    } else if (dateTime.toLocalDate().equals(now.minusDays(1).toLocalDate())) {
        return "Yesterday";
    } else {
        return dateTime.format(DateTimeFormatter.ofPattern("MMM d"));
    }
}

private String formatDetailedTime(LocalDateTime dateTime) {
    return dateTime.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy 'at' h:mm a"));
}

private void markMessageAsRead(int messageID) {
    try (Connection conn = DatabaseConnection.getConnection()) {
        String sql = "UPDATE PatientMessages SET IsRead = 1 WHERE MessageID = ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, messageID);
        stmt.executeUpdate();
    } catch (SQLException e) {
        e.printStackTrace();
    }
}

@FXML
private void markAllMessagesAsRead() {
    try (Connection conn = DatabaseConnection.getConnection()) {
        String sql = "UPDATE PatientMessages SET IsRead = 1 WHERE PatientID = ? AND IsRead = 0";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, patientID);
        int updated = stmt.executeUpdate();

        if (updated > 0) {
            // Just show a temporary status, don't use showAlert which might cause issues
            System.out.println("Marked " + updated + " messages as read");
            loadMessages(); // Refresh the list
            loadUnreadMessageCount(); // Update badge
            
            // Optional: Show a temporary status in the UI instead of alert
            showTemporaryStatus("Marked " + updated + " messages as read");
        }
    } catch (SQLException e) {
        e.printStackTrace();
        showTemporaryStatus("Failed to mark messages as read");
    }
}

private void showTemporaryStatus(String message) {
    // Create a temporary status label that disappears after 2 seconds
    Label statusLabel = new Label(message);
    statusLabel.setStyle("-fx-background-color: #10b981; -fx-text-fill: white; -fx-padding: 5 10; -fx-background-radius: 5;");
    
    // Add to your notification popup or main UI temporarily
    // This depends on your UI structure
    PauseTransition pause = new PauseTransition(Duration.seconds(2));
    pause.setOnFinished(e -> {
        // Remove the status label
        // Implementation depends on your UI structure
    });
    pause.play();
}

@FXML
private void refreshMessages() {
    loadMessages();
    showAlert("Refreshed", "Messages updated");
}

@FXML
private void searchMessages() {
    String searchText = messageSearchField.getText().toLowerCase();
    messagesListView.getItems().clear();

    if (searchText.isEmpty()) {
        // Show all messages
        for (PatientMessage message : allMessages) {
            messagesListView.getItems().add(createMessageItem(message));
        }
    } else {
        // Filter messages
        for (PatientMessage message : allMessages) {
            if (message.getMessageText().toLowerCase().contains(searchText) ||
                message.getDoctorName().toLowerCase().contains(searchText) ||
                message.getMessageType().toLowerCase().contains(searchText)) {
                messagesListView.getItems().add(createMessageItem(message));
            }
        }
    }

    if (messagesListView.getItems().isEmpty()) {
        showEmptyMessagesState();
    }
}

private void showEmptyMessagesState() {
    VBox emptyState = new VBox(10);
    emptyState.setAlignment(Pos.CENTER);
    emptyState.setPadding(new Insets(40));
    
    Label emptyLabel = new Label("No messages found");
    emptyLabel.getStyleClass().add("empty-state");
    
    emptyState.getChildren().add(emptyLabel);
    messagesListView.getItems().add(emptyState);
}

// Update the existing notification system to include messages
private void updateNotificationBadge(int count) {
    if (count > 0) {
        lblNotificationBadge.setText(String.valueOf(count));
        lblNotificationBadge.setVisible(true);
    } else {
        lblNotificationBadge.setVisible(false);
    }
}
// === MESSAGING SYSTEM INNER CLASS ===
private static class PatientMessage {
    private int messageID;
    private int patientID;
    private int doctorID;
    private String doctorName;
    private String messageText;
    private String messageType;
    private boolean isRead;
    private LocalDateTime createdAt;

    public PatientMessage(int messageID, int patientID, int doctorID, String doctorName,
                         String messageText, String messageType, boolean isRead, LocalDateTime createdAt) {
        this.messageID = messageID;
        this.patientID = patientID;
        this.doctorID = doctorID;
        this.doctorName = doctorName;
        this.messageText = messageText;
        this.messageType = messageType;
        this.isRead = isRead;
        this.createdAt = createdAt;
    }

    // Getters
    public int getMessageID() { return messageID; }
    public int getPatientID() { return patientID; }
    public int getDoctorID() { return doctorID; }
    public String getDoctorName() { return doctorName; }
    public String getMessageText() { return messageText; }
    public String getMessageType() { return messageType; }
    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
// === SIMPLE LOGOUT: CLOSE APPLICATION ===
@FXML
private void logout() {
    try {
        System.out.println("🚪 LOGOUT: User logging out...");
        
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Logout Confirmation");
        confirmAlert.setHeaderText("Are you sure you want to logout?");
        confirmAlert.setContentText("The application will close. Please restart to login again.");
        
        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            System.out.println("✅ LOGOUT: Closing application...");
            Platform.exit();
        }
        
    } catch (Exception e) {
        e.printStackTrace();
        showAlert("Logout Error", "Failed to logout: " + e.getMessage());
    }
}
// === APPOINTMENT MODEL CLASS FOR CANCELLATION ===
private static class Appointment {
    private int appointmentId;
    private LocalDateTime appointmentDate;
    private String department;
    private String reason;
    private String status;
    private String timeSlot;
    
    public Appointment(int appointmentId, LocalDateTime appointmentDate, String department, 
                      String reason, String status, String timeSlot) {
        this.appointmentId = appointmentId;
        this.appointmentDate = appointmentDate;
        this.department = department;
        this.reason = reason;
        this.status = status;
        this.timeSlot = timeSlot;
    }
    
    // Getters
    public int getAppointmentId() { return appointmentId; }
    public LocalDateTime getAppointmentDate() { return appointmentDate; }
    public String getDepartment() { return department; }
    public String getReason() { return reason; }
    public String getStatus() { return status; }
    public String getTimeSlot() { return timeSlot; }
}
}


