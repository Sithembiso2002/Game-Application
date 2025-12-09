package com.sesothogame.controllers;

import com.sesothogame.models.User;
import com.sesothogame.utils.DatabaseHandler;
import com.sesothogame.utils.SoundManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.animation.*;
import javafx.stage.Window;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class MainController implements Initializable {

    @FXML private Label userStatusLabel;


    private Stage stage;
    private boolean isGuestMode = true;
    private String username = null;

    @FXML private BorderPane rootPane;
    @FXML private VBox mainContainer;
    @FXML private ImageView logoImage;
    @FXML private Text gameTitle;
    @FXML private Text subtitleText;
    @FXML private GridPane categoriesGrid;
    @FXML private HBox userProfileBox;
    @FXML private Label userNameLabel;
    @FXML private Label coinsLabel;
    @FXML private Label levelLabel;
    @FXML private HBox bottomControls;
    @FXML private Button settingsButton;
    @FXML private Button leaderboardButton;
    @FXML private Button achievementsButton;
    @FXML private Button shopButton;
    @FXML private Button helpButton;
    @FXML private Button exitButton;
    @FXML private Button infoButton;

    // New UI components for enhanced features
    @FXML private Label welcomeMessage;
    @FXML private Label currentTimeLabel;
    @FXML private Label dailyChallengeLabel;
    @FXML private ProgressBar dailyProgressBar;
    @FXML private VBox quickStatsBox;
    @FXML private HBox notificationContainer;
    @FXML private Button playAsGuestButton;
    @FXML private Button loginButton;
    @FXML private Button registerButton;
    @FXML private VBox featuredCategoryBox;

    private MediaPlayer backgroundMusic;
    private MediaPlayer buttonClickSound;
    private List<String> unlockedCategories = new ArrayList<>();
    private int userCoins = 1250;
    private int userLevel = 3;
    private User currentUser;
    private SoundManager soundManager;
    private DatabaseHandler databaseHandler;

    // Daily challenge tracking
    private boolean dailyChallengeCompleted = false;
    private LocalDateTime lastLoginDate;

    // Category metadata
    private Map<String, CategoryData> categoryMetadata = new HashMap<>();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        soundManager = SoundManager.getInstance();
        databaseHandler = DatabaseHandler.getInstance();

        initializeAnimations();
        initializeSounds();
        setupUIComponents();
        loadUserData();
        createParticleEffects();
        startWelcomeAnimation();
        setupButtonHandlers();
        setupRealTimeUpdates();
        checkDailyChallenge();
        initializeCategoryMetadata();
    }

    private void initializeCategoryMetadata() {
        categoryMetadata.put("Lilotho", new CategoryData(
                "#3498db", "🌍", "Ditswa le meetlo ea Basotho",
                "Explore Basotho culture, traditions, and history",
                "/images/i1.jpg", true
        ));

        categoryMetadata.put("Lipapali", new CategoryData(
                "#2ecc71", "🎮", "Dipapali tsa setso",
                "Traditional Basotho games and activities",
                "/images/i1.jpg", true
        ));

        categoryMetadata.put("Maele", new CategoryData(
                "#9b59b6", "💬", "Maele le ditlhahiso",
                "Sesotho proverbs, sayings, and wisdom",
                "/images/i1.jpg", true
        ));

        categoryMetadata.put("Sechaba", new CategoryData(
                "#e74c3c", "👥", "Mekhoa le melao",
                "Social customs and community practices",
                "/images/i1.jpg", false
        ));

        categoryMetadata.put("Setso", new CategoryData(
                "#f39c12", "🎭", "Setso le mekete",
                "Cultural heritage and traditional ceremonies",
                "/images/i1.jpg", false
        ));

        categoryMetadata.put("Diketsahalo", new CategoryData(
                "#1abc9c", "🌟", "Diketsahalo tsa hisetori",
                "Historical events and milestones",
                "/images/i1.jpg", false
        ));

        // Additional categories
        categoryMetadata.put("Dijo tsa Sesotho", new CategoryData(
                "#e74c3c", "🍲", "Lijo le mekhoa ea ho ja",
                "Traditional Sesotho foods and cuisine",
                "/images/i1.jpg", true
        ));

        categoryMetadata.put("Mekete", new CategoryData(
                "#f39c12", "💃", "Mekete le mmino",
                "Cultural dances and music of Basotho",
                "/images/i1.jpg", true
        ));
    }

    private void setupRealTimeUpdates() {
        // Update time every second
        Timeline timeUpdater = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> updateCurrentTime())
        );
        timeUpdater.setCycleCount(Animation.INDEFINITE);
        timeUpdater.play();

        // Update welcome message based on time of day
        updateWelcomeMessage();
    }

    private void updateCurrentTime() {
        if (currentTimeLabel != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
            String time = LocalDateTime.now().format(formatter);
            currentTimeLabel.setText("⏰ " + time);
        }
    }

    private void updateWelcomeMessage() {
        if (welcomeMessage != null) {
            int hour = LocalDateTime.now().getHour();
            String timeGreeting;

            if (hour < 12) timeGreeting = "Khotso! Good Morning";
            else if (hour < 18) timeGreeting = "Khotso! Good Afternoon";
            else timeGreeting = "Khotso! Good Evening";

            String userName = currentUser != null ? currentUser.getDisplayName() : "Mosebeletsi";
            welcomeMessage.setText(timeGreeting + ", " + userName + "!");
        }
    }

    private void checkDailyChallenge() {
        LocalDateTime today = LocalDateTime.now().toLocalDate().atStartOfDay();

        if (lastLoginDate == null || lastLoginDate.isBefore(today)) {
            dailyChallengeCompleted = false;
            if (dailyChallengeLabel != null) {
                dailyChallengeLabel.setText("🎯 Kgetso ea Letsatsi: E sa phethoe");
                dailyChallengeLabel.setStyle("-fx-text-fill: #f39c12;");
            }

            if (dailyProgressBar != null) {
                dailyProgressBar.setProgress(0.0);
            }

            // Show notification for new daily challenge
            showNotification("🎯 Kgetso e ncha ea letsatsi e fumaneha!");
        } else {
            if (dailyChallengeLabel != null) {
                dailyChallengeLabel.setText("🎯 Kgetso ea Letsatsi: E phethiloe");
                dailyChallengeLabel.setStyle("-fx-text-fill: #2ecc71;");
            }

            if (dailyProgressBar != null) {
                dailyProgressBar.setProgress(1.0);
            }
        }
    }

    private void setupButtonHandlers() {
        // Setup button event handlers that are referenced in FXML
        if (infoButton != null) {
            infoButton.setOnAction(e -> showInfo());
        }

        if (exitButton != null) {
            exitButton.setOnAction(e -> handleExit());
        }

        if (playAsGuestButton != null) {
            playAsGuestButton.setOnAction(e -> playAsGuest());
        }

        if (loginButton != null) {
            loginButton.setOnAction(e -> showLoginDialog());
        }

        if (registerButton != null) {
            registerButton.setOnAction(e -> showRegisterDialog());
        }
    }

    private void playAsGuest() {
        soundManager.playSound(SoundManager.SoundType.BUTTON_CLICK);

        // Create guest user
        currentUser = User.createGuestUser();

        // Update UI
        updateUserDisplay();

        // Show notification
        showNotification("👋 Rea u amohela, Mosebeletsi! U ka bapala ak'haonteng.");
    }

    private void showLoginDialog() {
        soundManager.playSound(SoundManager.SoundType.BUTTON_CLICK);

        Dialog<User> loginDialog = new Dialog<>();
        loginDialog.setTitle("Kena Ak'haonteng");
        loginDialog.setHeaderText("Kenya mabitso le phasewete");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField usernameField = new TextField();
        usernameField.setPromptText("Mabitso");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Phasewete");

        grid.add(new Label("Mabitso:"), 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(new Label("Phasewete:"), 0, 1);
        grid.add(passwordField, 1, 1);

        loginDialog.getDialogPane().setContent(grid);

        ButtonType loginButtonType = new ButtonType("Kena", ButtonBar.ButtonData.OK_DONE);
        loginDialog.getDialogPane().getButtonTypes().addAll(loginButtonType, ButtonType.CANCEL);

        loginDialog.setResultConverter(dialogButton -> {
            if (dialogButton == loginButtonType) {
                String username = usernameField.getText();
                String password = passwordField.getText();

                // Authenticate user
                User user = databaseHandler.getUserByUsername(username);
                if (user != null && user.validatePassword(password)) {
                    user.setLastLogin(LocalDateTime.now());
                    return user;
                } else {
                    showErrorAlert("Phoso ea ho kena", "Mabitso kapa phasewete e fosahetseng!");
                    return null;
                }
            }
            return null;
        });

        Optional<User> result = loginDialog.showAndWait();
        result.ifPresent(user -> {
            currentUser = user;
            updateUserDisplay();
            showNotification("👋 Re u amohela hape, " + user.getDisplayName() + "!");
        });
    }

    private void showRegisterDialog() {
        soundManager.playSound(SoundManager.SoundType.BUTTON_CLICK);

        Dialog<User> registerDialog = new Dialog<>();
        registerDialog.setTitle("Ngolisa Ak'haonte e Ncha");
        registerDialog.setHeaderText("Tlatsa lintlha tse ka tlase");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField usernameField = new TextField();
        usernameField.setPromptText("Mabitso");
        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        TextField displayNameField = new TextField();
        displayNameField.setPromptText("Lebitso la ho bonts'a");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Phasewete");
        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Netefatsa Phasewete");

        grid.add(new Label("Mabitso:"), 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(new Label("Email:"), 0, 1);
        grid.add(emailField, 1, 1);
        grid.add(new Label("Lebitso la ho bonts'a:"), 0, 2);
        grid.add(displayNameField, 1, 2);
        grid.add(new Label("Phasewete:"), 0, 3);
        grid.add(passwordField, 1, 3);
        grid.add(new Label("Netefatsa Phasewete:"), 0, 4);
        grid.add(confirmPasswordField, 1, 4);

        registerDialog.getDialogPane().setContent(grid);

        ButtonType registerButtonType = new ButtonType("Ngolisa", ButtonBar.ButtonData.OK_DONE);
        registerDialog.getDialogPane().getButtonTypes().addAll(registerButtonType, ButtonType.CANCEL);

        registerDialog.setResultConverter(dialogButton -> {
            if (dialogButton == registerButtonType) {
                if (!passwordField.getText().equals(confirmPasswordField.getText())) {
                    showErrorAlert("Phoso", "Lipasewete ha li tshwane!");
                    return null;
                }

                // Create new user
                User newUser = new User(
                        usernameField.getText(),
                        emailField.getText(),
                        displayNameField.getText()
                );
                newUser.setPasswordHash(newUser.hashPassword(passwordField.getText()));

                // Save to database
                boolean success = databaseHandler.createUser(
                        usernameField.getText(),
                        passwordField.getText(),
                        emailField.getText()
                );

                if (success) {
                    return newUser;
                } else {
                    showErrorAlert("Phoso", "Ho na le bothata ha ho ngolisa. Ka kopo leka hape.");
                    return null;
                }
            }
            return null;
        });

        Optional<User> result = registerDialog.showAndWait();
        result.ifPresent(user -> {
            currentUser = user;
            updateUserDisplay();
            showNotification("🎉 Ak'haonte e ncha e entsoe! Rea u amohela, " + user.getDisplayName() + "!");
        });
    }

    // Add these event handler methods that are referenced in your FXML
    @FXML
    private void onLilothoClicked() {
        navigateToCategory("Lilotho");
    }


    @FXML
    private void onLipapaliClicked() {
        navigateToCategory("Lipapali");
    }

    @FXML
    private void onMaeleClicked() {
        navigateToCategory("Maele");
    }

    @FXML
    private void onSechabaClicked() {
        navigateToCategory("Sechaba");
    }

    @FXML
    private void onSetsoClicked() {
        navigateToCategory("Setso");
    }

    @FXML
    private void onDiketsahaloClicked() {
        navigateToCategory("Diketsahalo");
    }

    @FXML
    private void onScoreClicked() {
        showLeaderboard();
    }

    @FXML
    private void onDijoClicked() {
        navigateToCategory("Dijo tsa Sesotho");
    }

    @FXML
    private void onMeketeClicked() {
        navigateToCategory("Mekete");
    }

    @FXML
    private void onInfoClicked() {
        showHelp();
    }

    @FXML
    private void onExitClicked() {
        handleExit();
    }

    private void initializeAnimations() {

        // Load logo image into the FXML ImageView
        if (logoImage != null) {
            try {
                logoImage.setImage(new Image(
                        getClass().getResource("/images/i1.jpg").toExternalForm()
                ));

                // Logo animation
                RotateTransition logoRotate = new RotateTransition(Duration.seconds(10), logoImage);
                logoRotate.setFromAngle(-5);
                logoRotate.setToAngle(5);
                logoRotate.setAutoReverse(true);
                logoRotate.setCycleCount(Animation.INDEFINITE);
                logoRotate.play();

                // Logo pulse animation
                ScaleTransition logoPulse = new ScaleTransition(Duration.seconds(2), logoImage);
                logoPulse.setFromX(1.0);
                logoPulse.setFromY(1.0);
                logoPulse.setToX(1.05);
                logoPulse.setToY(1.05);
                logoPulse.setAutoReverse(true);
                logoPulse.setCycleCount(Animation.INDEFINITE);
                logoPulse.play();
            } catch (Exception e) {
                System.out.println("Logo image not found, using default styling");
            }
        }

        // Title glow effect
        if (gameTitle != null) {
            Timeline titleGlow = new Timeline(
                    new KeyFrame(Duration.seconds(0), e -> gameTitle.setOpacity(0.8)),
                    new KeyFrame(Duration.seconds(1), e -> gameTitle.setOpacity(1)),
                    new KeyFrame(Duration.seconds(2), e -> gameTitle.setOpacity(0.8))
            );
            titleGlow.setCycleCount(Animation.INDEFINITE);
            titleGlow.play();

            // Add gradient effect to title
            gameTitle.setStyle("-fx-fill: linear-gradient(from 0% 0% to 100% 100%, #FFD700, #FFA500); " +
                    "-fx-font-size: 48px; -fx-font-weight: bold;");
        }

        // Subtitle typing animation
        if (subtitleText != null) {
            String fullText = "Re ithute Sesotho ka monate le nyakallo!";
            subtitleText.setText("");

            Timeline typing = new Timeline();
            for (int i = 0; i < fullText.length(); i++) {
                final int index = i;
                typing.getKeyFrames().add(
                        new KeyFrame(Duration.millis(100 * i),
                                e -> subtitleText.setText(fullText.substring(0, index + 1)))
                );
            }
            typing.play();
        }
    }


    private void initializeSounds() {
        soundManager.setMusicEnabled(true);
        soundManager.setSoundEnabled(true);

        // Play background music
        soundManager.playMusic(SoundManager.MusicTrack.MAIN_MENU);
    }

    private void setupUIComponents() {
        // Initialize category buttons
        String[] categories = {
                "Lilotho", "Lipapali", "Maele",
                "Sechaba", "Setso", "Diketsahalo"
        };

        if (categoriesGrid != null) {
            categoriesGrid.getChildren().clear();

            for (int i = 0; i < categories.length; i++) {
                StackPane categoryCard = createCategoryCard(
                        categories[i],
                        i
                );
                categoriesGrid.add(categoryCard, i % 3, i / 2);
            }
        }

        // Setup bottom control buttons
        setupControlButtons();

        // Setup profile section
        updateProfileDisplay();

        // Setup featured category
        setupFeaturedCategory();

        // Setup quick stats
        setupQuickStats();
    }

    private StackPane createCategoryCard(String category, int index) {
        CategoryData data = categoryMetadata.get(category);
        if (data == null) {
            data = new CategoryData("#666666", "❓", "Category", "Description", "", false);
        }

        StackPane card = new StackPane();
        card.getStyleClass().add("category-card");
        card.setPrefSize(320, 200);
        card.setOnMouseClicked(e -> {
            soundManager.playSound(SoundManager.SoundType.BUTTON_CLICK);
            navigateToCategory(category);
        });

        // Create card content
        VBox content = new VBox(10);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(20));
        content.setStyle("-fx-background-color: " + data.getColor() + "20; " +
                "-fx-background-radius: 15; " +
                "-fx-border-color: " + data.getColor() + "; " +
                "-fx-border-width: 2; " +
                "-fx-border-radius: 15;");

        Text iconText = new Text(data.getIcon());
        iconText.setStyle("-fx-font-size: 36px;");

        Label titleLabel = new Label(category);
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + data.getColor() + ";");

        Text descText = new Text(data.getShortDescription());
        descText.setStyle("-fx-font-size: 12px; -fx-fill: #CCCCCC; -fx-text-alignment: center;");
        descText.setWrappingWidth(200);

        // Status indicator
        HBox statusBox = new HBox(5);
        statusBox.setAlignment(Pos.CENTER);

        Circle statusDot = new Circle(5);
        statusDot.setFill(data.isUnlocked() ? Color.web("#2ecc71") : Color.web("#e74c3c"));

        Label statusLabel = new Label(data.isUnlocked() ? "✅ E lokolohile" : "🔒 E tswetse");
        statusLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: " + (data.isUnlocked() ? "#2ecc71" : "#e74c3c") + ";");

        statusBox.getChildren().addAll(statusDot, statusLabel);

        // Progress bar with real data
        double progress = getCategoryProgress(category);
        ProgressBar progressBar = new ProgressBar(progress);
        progressBar.setPrefWidth(200);
        progressBar.setStyle("-fx-accent: " + data.getColor() + ";");

        Label progressLabel = new Label(String.format("%.0f%%", progress * 100));
        progressLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: " + data.getColor() + ";");

        content.getChildren().addAll(iconText, titleLabel, descText, statusBox, progressBar, progressLabel);
        card.getChildren().add(content);

        // Add hover effects
        setupCardHoverEffects(card, index, data.getColor());

        return card;
    }

    private double getCategoryProgress(String category) {
        if (currentUser != null) {
            User.CategoryProgress progress = currentUser.getCategoryProgress(category.toLowerCase());
            if (progress != null) {
                return progress.getCategoryMastery() / 100.0;
            }
        }
        return Math.random() * 0.7 + 0.3; // Random progress for demo
    }

    private void setupCardHoverEffects(StackPane card, int index, String color) {
        card.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(200), card);
            st.setToX(1.05);
            st.setToY(1.05);
            st.play();

            RotateTransition rt = new RotateTransition(Duration.millis(200), card);
            rt.setByAngle(5);
            rt.play();

            card.setEffect(new DropShadow(20, Color.web(color)));
            soundManager.playSound(SoundManager.SoundType.BUTTON_CLICK);
        });

        card.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(200), card);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();

            RotateTransition rt = new RotateTransition(Duration.millis(200), card);
            rt.setByAngle(-5);
            rt.play();

            card.setEffect(new DropShadow(10, Color.BLACK));
        });
    }

    private void setupFeaturedCategory() {
        if (featuredCategoryBox != null) {
            featuredCategoryBox.getChildren().clear();

            // Select random featured category
            String[] featuredOptions = {"Lilotho", "Lipapali", "Maele"};
            String featured = featuredOptions[(int)(Math.random() * featuredOptions.length)];
            CategoryData data = categoryMetadata.get(featured);

            VBox featuredCard = new VBox(10);
            featuredCard.setAlignment(Pos.CENTER);
            featuredCard.setPadding(new Insets(15));
            featuredCard.setStyle("-fx-background-color: " + data.getColor() + "40; " +
                    "-fx-background-radius: 10; " +
                    "-fx-border-color: " + data.getColor() + "; " +
                    "-fx-border-width: 2; " +
                    "-fx-border-radius: 10;");

            Label featuredLabel = new Label("⭐ SEBŌPEHO SE SEHLOOHONG");
            featuredLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + data.getColor() + ";");

            Label categoryLabel = new Label(featured);
            categoryLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + data.getColor() + ";");

            Text descText = new Text(data.getLongDescription());
            descText.setStyle("-fx-font-size: 12px; -fx-fill: white; -fx-text-alignment: center;");
            descText.setWrappingWidth(200);

            Button playButton = new Button("🎮 Bapala hona joale");
            playButton.setStyle("-fx-background-color: " + data.getColor() + "; " +
                    "-fx-text-fill: white; -fx-font-size: 14px; " +
                    "-fx-background-radius: 5; -fx-padding: 8 16;");
            playButton.setOnAction(e -> navigateToCategory(featured));

            featuredCard.getChildren().addAll(featuredLabel, categoryLabel, descText, playButton);
            featuredCategoryBox.getChildren().add(featuredCard);
        }
    }

    private void setupQuickStats() {
        if (quickStatsBox != null && currentUser != null) {
            quickStatsBox.getChildren().clear();

            Map<String, Object> stats = currentUser.getStatistics();

            String[] statLabels = {
                    "Boithuto: " + String.format("%.1f", stats.get("overallMastery")) + "%",
                    "Tlhokomelo: " + String.format("%.1f", stats.get("overallAccuracy")) + "%",
                    "Lipapali: " + stats.get("totalGamesPlayed"),
                    "Boemo: " + stats.get("rank"),
                    "Dihlohlollo: " + stats.get("achievementsUnlocked") + "/" + stats.get("achievementsTotal")
            };

            for (String label : statLabels) {
                Label statLabel = new Label(label);
                statLabel.setStyle("-fx-text-fill: white; -fx-font-size: 12px; -fx-padding: 5 0;");
                quickStatsBox.getChildren().add(statLabel);
            }
        }
    }

    private void setupControlButtons() {
        // Add hover and click effects to all control buttons
        Button[] buttons = {settingsButton, leaderboardButton, achievementsButton, shopButton, helpButton};

        for (Button button : buttons) {
            if (button != null) {
                button.setOnMouseEntered(e -> {
                    ScaleTransition st = new ScaleTransition(Duration.millis(100), button);
                    st.setToX(1.1);
                    st.setToY(1.1);
                    st.play();
                    soundManager.playSound(SoundManager.SoundType.BUTTON_CLICK);
                });

                button.setOnMouseExited(e -> {
                    ScaleTransition st = new ScaleTransition(Duration.millis(100), button);
                    st.setToX(1.0);
                    st.setToY(1.0);
                    st.play();
                });

                button.setOnAction(e -> {
                    soundManager.playSound(SoundManager.SoundType.BUTTON_CLICK);
                    handleControlButtonClick(button.getText());
                });
            }
        }
    }

    private void handleControlButtonClick(String buttonText) {
        switch (buttonText) {
            case "⚙️ Settings":
                showSettingsDialog();
                break;
            case "🏆 Leaderboard":
                showLeaderboard();
                break;
            case "🎯 Achievements":
                showAchievements();
                break;
            case "🛒 Shop":
                showShop();
                break;
            case "❓ Help":
                showHelp();
                break;
        }
    }

    private void navigateToCategory(String category) {
        soundManager.playSound(SoundManager.SoundType.GAME_START);

        try {
            System.out.println("Loading category: " + category);

            Stage stage = null;

            // Get current stage
            if (rootPane != null && rootPane.getScene() != null) {
                stage = (Stage) rootPane.getScene().getWindow();
                System.out.println("Got stage from rootPane");
            }
            else {
                stage = getCurrentStage();
                if (stage != null) {
                    System.out.println("Got stage from window list");
                }
            }

            if (stage == null) {
                System.err.println("ERROR: Could not get stage!");
                System.out.println("Creating new stage...");
                stage = createNewStage();
            }

            System.out.println("Stage obtained successfully: " + stage);

            // Load category view
            URL fxmlUrl = getClass().getResource("/com/sesothogame/views/CategoryView.fxml");
            System.out.println("CategoryView.fxml URL: " + fxmlUrl);

            if (fxmlUrl == null) {
                showErrorAlert("Navigation Error", "CategoryView.fxml not found!\n" +
                        "Please check if the file exists at: /com/sesothogame/views/CategoryView.fxml");
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent categoryView = loader.load();

            CategoryController controller = loader.getController();
            if (controller != null) {
                controller.setCategoryData(category, unlockedCategories.contains(category));
                if (currentUser != null) {
                    controller.setCurrentUser(currentUser);
                }
            }

            // WRAP IN SCROLLPANE FOR SCROLLING
            ScrollPane scrollPane = new ScrollPane(categoryView);
            scrollPane.setFitToWidth(true);
            scrollPane.setFitToHeight(true);
            scrollPane.setPannable(true);
            scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

            // Add CSS to ScrollPane
            scrollPane.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());

            Scene scene = new Scene(scrollPane, 1300, 700);

            // Also load CSS in scene for child components
            loadCSS(scene);

            stage.setScene(scene);
            System.out.println("Category view loaded with scrolling!");

        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert("Navigation Error",
                    "Could not load category: " + category +
                            "\n\nError details: " + e.getMessage());
        }
    }

    private Stage createNewStage() {
        Stage newStage = new Stage();
        newStage.setTitle("Sesotho Learning Game");
        return newStage;
    }

    private Stage getCurrentStage() {
        // Get all open windows
        for (Window window : Window.getWindows()) {
            if (window instanceof Stage && window.isShowing()) {
                return (Stage) window;
            }
        }
        return null;
    }

    private void loadCSS(Scene scene) {
        String[] cssPaths = {
                "/css/styles.css",
                "styles.css"
        };

        for (String cssPath : cssPaths) {
            try {
                URL cssUrl = getClass().getResource(cssPath);
                if (cssUrl != null) {
                    scene.getStylesheets().add(cssUrl.toExternalForm());
                    System.out.println("CSS loaded from: " + cssPath);
                    return;
                }
            } catch (Exception e) {
                System.out.println("CSS not found at: " + cssPath);
            }
        }
        System.out.println("No CSS file found, using default styling.");
    }

    private void createParticleEffects() {
        // Create some simple particle effects
        if (rootPane != null) {
            for (int i = 0; i < 15; i++) {
                Circle particle = new Circle(2 + Math.random() * 4);
                particle.setFill(Color.rgb(255, 215, 0, 0.3));
                particle.setTranslateX(Math.random() * 1200);
                particle.setTranslateY(Math.random() * 800);

                rootPane.getChildren().add(particle);

                // Simple animation
                TranslateTransition move = new TranslateTransition(Duration.seconds(3 + Math.random() * 2), particle);
                move.setByY(-900);
                move.setCycleCount(Animation.INDEFINITE);
                move.setDelay(Duration.seconds(Math.random() * 2));
                move.play();
            }
        }
    }

    private void startWelcomeAnimation() {
        if (rootPane == null) return;

        Text welcomeText = new Text("Kamoo! Welcome!");
        welcomeText.setStyle("-fx-font-size: 42px; -fx-font-weight: bold; -fx-fill: linear-gradient(from 0% 0% to 100% 100%, #FFD700, #FFA500);");

        rootPane.getChildren().add(welcomeText);
        StackPane.setAlignment(welcomeText, Pos.CENTER);

        // Animation sequence
        ScaleTransition scale = new ScaleTransition(Duration.seconds(1), welcomeText);
        scale.setFromX(0);
        scale.setFromY(0);
        scale.setToX(1);
        scale.setToY(1);

        FadeTransition fade = new FadeTransition(Duration.seconds(2), welcomeText);
        fade.setFromValue(0);
        fade.setToValue(1);

        ParallelTransition entrance = new ParallelTransition(scale, fade);

        PauseTransition pause = new PauseTransition(Duration.seconds(1.5));

        FadeTransition exit = new FadeTransition(Duration.seconds(1), welcomeText);
        exit.setFromValue(1);
        exit.setToValue(0);

        SequentialTransition sequence = new SequentialTransition(entrance, pause, exit);
        sequence.setOnFinished(e -> rootPane.getChildren().remove(welcomeText));
        sequence.play();
    }

    private void loadUserData() {
        // Load user data from database or create guest
        if (currentUser == null) {
            currentUser = User.createGuestUser();
        }

        // Update unlocked categories based on user progress
        updateUnlockedCategories();

        // Update UI
        updateUserDisplay();
    }

    private void updateUnlockedCategories() {
        if (currentUser != null) {
            unlockedCategories.clear();
            for (String category : categoryMetadata.keySet()) {
                User.CategoryProgress progress = currentUser.getCategoryProgress(category.toLowerCase());
                if (progress != null && progress.getCategoryMastery() > 0) {
                    unlockedCategories.add(category);
                } else if (categoryMetadata.get(category).isUnlocked()) {
                    unlockedCategories.add(category); // Default unlocked
                }
            }
        }
    }

    private void updateUserDisplay() {
        if (userNameLabel != null) {
            userNameLabel.setText(currentUser.getDisplayName() + " (Boemo: " + currentUser.getRank() + ")");
            userNameLabel.setStyle("-fx-text-fill: " + currentUser.getRankColor() + ";");
        }

        if (coinsLabel != null) {
            coinsLabel.setText("💎 " + currentUser.getTotalScore() + " dintlha");
        }

        if (levelLabel != null) {
            levelLabel.setText("⭐ Boithuto: " + String.format("%.1f", currentUser.getOverallMastery()) + "%");
        }

        // Update quick stats
        setupQuickStats();

        // Update welcome message
        updateWelcomeMessage();
    }

    private void updateProfileDisplay() {
        if (coinsLabel != null) {
            coinsLabel.setText("💎 " + userCoins);
        }

        if (levelLabel != null) {
            levelLabel.setText("⭐ Level " + userLevel);
        }

        // Add coin animation
        if (coinsLabel != null) {
            RotateTransition coinSpin = new RotateTransition(Duration.millis(1000), coinsLabel);
            coinSpin.setByAngle(360);
            coinSpin.setCycleCount(1);
            coinSpin.setAutoReverse(false);
            coinSpin.play();
        }
    }

    // Dialog methods
    private void showSettingsDialog() {
        soundManager.playSound(SoundManager.SoundType.BUTTON_CLICK);

        Dialog<Void> settingsDialog = new Dialog<>();
        settingsDialog.setTitle("Litlhophiso tsa Papali");
        settingsDialog.setHeaderText("Fetola maemo a hau");

        VBox content = new VBox(10);
        content.setPadding(new Insets(20));

        // Volume controls
        Label volumeLabel = new Label("Boemo ba modumo");
        Slider volumeSlider = new Slider(0, 100, soundManager.getSoundEffectsVolume() * 100);
        volumeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            soundManager.setSoundEffectsVolume(newVal.doubleValue() / 100);
        });

        Label musicVolumeLabel = new Label("Boemo ba mmino");
        Slider musicSlider = new Slider(0, 100, soundManager.getMusicVolume() * 100);
        musicSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            soundManager.setMusicVolume(newVal.doubleValue() / 100);
        });

        // Music toggle
        CheckBox musicCheckbox = new CheckBox("Mmino ka morao");
        musicCheckbox.setSelected(soundManager.isMusicEnabled());
        musicCheckbox.setOnAction(e -> {
            soundManager.setMusicEnabled(musicCheckbox.isSelected());
        });

        // Effects toggle
        CheckBox effectsCheckbox = new CheckBox("Medumo ea liphatsa");
        effectsCheckbox.setSelected(soundManager.isSoundEnabled());
        effectsCheckbox.setOnAction(e -> {
            soundManager.setSoundEnabled(effectsCheckbox.isSelected());
        });

        // Voice toggle
        CheckBox voiceCheckbox = new CheckBox("Medumo ea lentsoe");
        voiceCheckbox.setSelected(soundManager.isVoiceEnabled());
        voiceCheckbox.setOnAction(e -> {
            soundManager.setVoiceEnabled(voiceCheckbox.isSelected());
        });

        // Language selection
        Label languageLabel = new Label("Puo");
        ComboBox<String> languageCombo = new ComboBox<>();
        languageCombo.getItems().addAll("Sesotho", "English", "Afrikaans");
        languageCombo.setValue("Sesotho");

        content.getChildren().addAll(volumeLabel, volumeSlider, musicVolumeLabel, musicSlider,
                musicCheckbox, effectsCheckbox, voiceCheckbox,
                languageLabel, languageCombo);
        settingsDialog.getDialogPane().setContent(content);
        settingsDialog.getDialogPane().getButtonTypes().add(ButtonType.OK);
        settingsDialog.showAndWait();
    }

    private void showLeaderboard() {
        soundManager.playSound(SoundManager.SoundType.BUTTON_CLICK);

        Dialog<Void> leaderboardDialog = new Dialog<>();
        leaderboardDialog.setTitle("Boto ya Ba Bapalang");
        leaderboardDialog.setHeaderText("Ba Bapalang ba Holimo");

        TableView<PlayerScore> tableView = new TableView<>();

        TableColumn<PlayerScore, String> nameCol = new TableColumn<>("Mo Bapalang");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<PlayerScore, Integer> scoreCol = new TableColumn<>("Dintlha");
        scoreCol.setCellValueFactory(new PropertyValueFactory<>("score"));

        TableColumn<PlayerScore, Integer> levelCol = new TableColumn<>("Boemo");
        levelCol.setCellValueFactory(new PropertyValueFactory<>("level"));

        TableColumn<PlayerScore, Integer> gamesCol = new TableColumn<>("Lipapali");
        gamesCol.setCellValueFactory(new PropertyValueFactory<>("gamesPlayed"));

        tableView.getColumns().addAll(nameCol, scoreCol, levelCol, gamesCol);

        // Get leaderboard from database
        List<Map<String, Object>> leaderboardData = databaseHandler.getLeaderboard("lilotho", "easy", 10);

        if (leaderboardData.isEmpty()) {
            // Sample data if no database data
            tableView.getItems().addAll(
                    new PlayerScore("Mosa", 1250, 3, 25),
                    new PlayerScore("Thabo", 980, 2, 18),
                    new PlayerScore("Lerato", 750, 1, 12),
                    new PlayerScore("Kgotso", 620, 1, 8)
            );
        } else {
            for (Map<String, Object> entry : leaderboardData) {
                tableView.getItems().add(new PlayerScore(
                        (String) entry.get("display_name"),
                        (Integer) entry.get("highest_score"),
                        getLevelFromScore((Integer) entry.get("highest_score")),
                        0 // Games played would come from database
                ));
            }
        }

        leaderboardDialog.getDialogPane().setContent(tableView);
        leaderboardDialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        leaderboardDialog.showAndWait();
    }

    private int getLevelFromScore(int score) {
        if (score < 100) return 1;
        if (score < 500) return 2;
        if (score < 1000) return 3;
        if (score < 2000) return 4;
        return 5;
    }

    private void showAchievements() {
        soundManager.playSound(SoundManager.SoundType.BUTTON_CLICK);

        Dialog<Void> achievementsDialog = new Dialog<>();
        achievementsDialog.setTitle("Dihlohlollo");
        achievementsDialog.setHeaderText("Dihlohlollo tsa Hau");

        VBox content = new VBox(10);
        content.setPadding(new Insets(20));

        User.Achievement[] allAchievements = User.Achievement.values();
        Set<String> userAchievements = currentUser != null ?
                currentUser.getUnlockedAchievements() :
                new HashSet<>();

        for (User.Achievement achievement : allAchievements) {
            HBox achievementBox = new HBox(10);
            achievementBox.setAlignment(Pos.CENTER_LEFT);

            boolean isUnlocked = userAchievements.contains(achievement.name());

            Label status = new Label(isUnlocked ? "✅" : "🔒");
            status.setStyle("-fx-font-size: 24px;");

            VBox details = new VBox(2);
            Label name = new Label(achievement.getEmoji() + " " + achievement.getName());
            name.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

            Label desc = new Label(achievement.getDescription());
            desc.setStyle("-fx-font-size: 12px; -fx-text-fill: #666;");

            Label reward = new Label("+ " + achievement.getPoints() + " dintlha");
            reward.setStyle("-fx-font-size: 11px; -fx-text-fill: #f39c12;");

            details.getChildren().addAll(name, desc, reward);

            // Progress indicator for certain achievements
            if (!isUnlocked) {
                ProgressBar progressBar = new ProgressBar(getAchievementProgress(achievement));
                progressBar.setPrefWidth(150);
                achievementBox.getChildren().addAll(status, details, progressBar);
            } else {
                achievementBox.getChildren().addAll(status, details);
            }

            content.getChildren().add(achievementBox);
        }

        achievementsDialog.getDialogPane().setContent(content);
        achievementsDialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        achievementsDialog.showAndWait();
    }

    private double getAchievementProgress(User.Achievement achievement) {
        if (currentUser == null) return 0.0;

        switch (achievement) {
            case FIRST_GAME:
                return currentUser.getTotalGamesPlayed() > 0 ? 1.0 : 0.0;
            case DILIGENT_LEARNER:
                return Math.min(currentUser.getTotalGamesPlayed() / 50.0, 1.0);
            case QUESTION_MASTER:
                int totalCorrect = 0;
                for (User.CategoryProgress catProgress : currentUser.getCategoryProgress().values()) {
                    totalCorrect += catProgress.getTotalQuestionsCorrect();
                }
                return Math.min(totalCorrect / 100.0, 1.0);
            default:
                return currentUser.hasAchievement(achievement) ? 1.0 : 0.0;
        }
    }

    private void showShop() {
        soundManager.playSound(SoundManager.SoundType.BUTTON_CLICK);

        Dialog<Void> shopDialog = new Dialog<>();
        shopDialog.setTitle("Lebenkele la Papali");
        shopDialog.setHeaderText("Reka Liphatsa le Lintho");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        // Shop items
        ShopItem[] items = {
                new ShopItem("Sekheo", "Fumana lisekheo tse 5 tse eketsehileng", 100, "💡", "HINT_PACK"),
                new ShopItem("Sefate", "Sefate sa lipotso tse 3", 150, "⏭️", "SKIP_PACK"),
                new ShopItem("Nako e Potlako", "+30 metsotso ka potso", 200, "⏱️", "TIME_BOOSTER"),
                new ShopItem("Freime ea Khauta", "Freime e ikhethang ea likarete", 500, "🖼️", "GOLDEN_FRAME"),
                new ShopItem("Thepa ea Setso", "Thepa e ikhethang ea setso", 300, "👑", "CULTURE_ITEM"),
                new ShopItem("Sebaka sa Mmino", "Sebaka sa mmino sa setso", 400, "🎵", "MUSIC_PACK")
        };

        for (int i = 0; i < items.length; i++) {
            ShopItem item = items[i];
            VBox itemBox = new VBox(5);
            itemBox.setStyle("-fx-border-color: #666; -fx-border-radius: 5; -fx-padding: 10;");
            itemBox.setAlignment(Pos.CENTER);

            Label iconLabel = new Label(item.getIcon());
            iconLabel.setStyle("-fx-font-size: 24px;");

            Label nameLabel = new Label(item.getName());
            nameLabel.setStyle("-fx-font-weight: bold;");

            Text descText = new Text(item.getDescription());
            descText.setStyle("-fx-font-size: 11px; -fx-fill: #666; -fx-text-alignment: center;");
            descText.setWrappingWidth(120);

            Label priceLabel = new Label(item.getPrice() + " dintlha");
            priceLabel.setStyle("-fx-text-fill: #FFD700; -fx-font-weight: bold;");

            Button buyButton = new Button("Reka");
            buyButton.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-background-radius: 3;");

            if (currentUser != null && currentUser.getTotalScore() >= item.getPrice()) {
                buyButton.setOnAction(e -> {
                    if (currentUser.getTotalScore() >= item.getPrice()) {
                        currentUser.setTotalScore(currentUser.getTotalScore() - item.getPrice());
                        updateUserDisplay();
                        showNotification("O rekiloe: " + item.getName() + "!");
                        buyButton.setDisable(true);
                        buyButton.setText("O rekiloe");
                    }
                });
            } else {
                buyButton.setDisable(true);
                buyButton.setText("Ha o na dintlha");
            }

            itemBox.getChildren().addAll(iconLabel, nameLabel, descText, priceLabel, buyButton);
            grid.add(itemBox, i % 3, i / 3);
        }

        shopDialog.getDialogPane().setContent(grid);
        shopDialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        shopDialog.showAndWait();
    }

    private void showHelp() {
        soundManager.playSound(SoundManager.SoundType.BUTTON_CLICK);

        Alert helpAlert = new Alert(Alert.AlertType.INFORMATION);
        helpAlert.setTitle("Thuso ea Papali");
        helpAlert.setHeaderText("Mokhoa oa ho Bapala Papali ea ho Ithuta Sesotho");

        String helpText = """
            🎮 Kakaretso ea Papali:
            • Ithute setso sa Sesotho ka lipotso tse nang le litšoantšo le libonase
            • Libaka tse 6 tse nang le maemo a 3 a thata a e mong le e mong
            • Fumana dintlha le ho lokolla dihlohlollo
            
            📝 Mokhoa oa ho Bapala:
            1. Khetha sebaka (Lilotho, Lipapali, jj.)
            2. Khetha botho (Bonolo, Bohareng, Boima)
            3. Araba lipotso tse nang le litšoantšo/libonase
            4. Fumana dintlha bakeng sa likarabo tse nepahetseng
            
            ⭐ Likarolo:
            • Libonase le litšoantšo
            • Ho latela tšebelisano
            • Meboto ea ba bapalang
            • Liphatsa lebenkeleng
            
            🎯 Maano:
            • Sheba libonase ka hloko
            • Sebelisa lisekheo ka bohlale
            • Phethahatso dihlohlollo bakeng sa dintlha tse eketsehileng
            """;

        TextArea textArea = new TextArea(helpText);
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setPrefSize(400, 300);

        helpAlert.getDialogPane().setContent(textArea);
        helpAlert.showAndWait();
    }

    private void showInfo() {
        showHelp();
    }

    private void showNotification(String message) {
        if (rootPane == null) return;

        Label notification = new Label("🔔 " + message);
        notification.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; " +
                "-fx-padding: 10; -fx-background-radius: 5; " +
                "-fx-font-size: 14px;");

        rootPane.getChildren().add(notification);
        StackPane.setAlignment(notification, Pos.TOP_RIGHT);
        StackPane.setMargin(notification, new Insets(20, 20, 0, 0));

        FadeTransition fadeIn = new FadeTransition(Duration.millis(300), notification);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);

        PauseTransition pause = new PauseTransition(Duration.seconds(3));

        FadeTransition fadeOut = new FadeTransition(Duration.millis(300), notification);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);
        fadeOut.setOnFinished(e -> rootPane.getChildren().remove(notification));

        SequentialTransition sequence = new SequentialTransition(fadeIn, pause, fadeOut);
        sequence.play();
    }

    private void showErrorAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleExit() {
        soundManager.playSound(SoundManager.SoundType.BUTTON_CLICK);

        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Tsoa Papaling");
        confirmDialog.setHeaderText("Na u na le bonnete ba hore u batla ho tsoa?");
        confirmDialog.setContentText("Tšebelisano ea hau e tla bolokoa ka bohona.");

        Optional<ButtonType> result = confirmDialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            // Save progress
            saveUserProgress();

            // Stop music
            soundManager.stopMusic();

            // Close application
            Stage stage = (Stage) (rootPane != null ? rootPane.getScene().getWindow() : null);
            if (stage != null) {
                stage.close();
            }
        }
    }

    private void saveUserProgress() {
        if (currentUser != null && currentUser.getId() > 0) {
            currentUser.saveToDatabase();
            System.out.println("User progress saved for: " + currentUser.getUsername());
        }
    }


    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public void setGuestMode(boolean isGuest) {
        this.isGuestMode = isGuest;
        updateUserStatus();
    }

    private void updateUserStatus() {
        if (isGuestMode) {
            userStatusLabel.setText("🎮 O kenile ka Mosebeletsi");
            userStatusLabel.setStyle("-fx-text-fill: #9b59b6; -fx-font-weight: bold;");
            loginButton.setText("🔐 Kena / Ngolisa");
        } else {
            userStatusLabel.setText("👤 O kentse: " + username);
            userStatusLabel.setStyle("-fx-text-fill: #2ecc71; -fx-font-weight: bold;");
            loginButton.setText("🚪 Tlosa");
        }
    }

    public void setUsername(String username) {
        this.username = username;
        this.isGuestMode = (username == null);
        updateUserStatus();
    }

    @FXML
    private void handleLoginButton() {
        if (isGuestMode) {
            // Go to login screen
            goToLoginScreen();
        } else {
            // Logout and go to guest mode
            isGuestMode = true;
            username = null;
            updateUserStatus();
            // Show confirmation
            showLogoutMessage();
        }
    }

    private void goToLoginScreen() {
        try {
            // Load login screen
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/sesothogame/views/login.fxml"));
            Parent loginRoot = loader.load();

            // Get login controller
            LoginController loginController = loader.getController();
            loginController.setPrimaryStage(stage);

            // Create scene
            Scene loginScene = new Scene(loginRoot, 800, 600);
            loginScene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());

            stage.setScene(loginScene);
            stage.setTitle("Sesotho Learning Game - Login");
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public void setCurrentUser(User user, boolean isGuest) {
        this.currentUser = user;
        loadUserData();
    }

    private void showLogoutMessage() {
        // You can show an alert or notification here
        System.out.println("User logged out, now in guest mode");
    }

    @FXML
    public void initialize() {
        // Set initial state
        updateUserStatus();
    }






    // Inner classes for data models
    public static class PlayerScore {
        private String name;
        private int score;
        private int level;
        private int gamesPlayed;

        public PlayerScore(String name, int score, int level, int gamesPlayed) {
            this.name = name;
            this.score = score;
            this.level = level;
            this.gamesPlayed = gamesPlayed;
        }

        public String getName() { return name; }
        public int getScore() { return score; }
        public int getLevel() { return level; }
        public int getGamesPlayed() { return gamesPlayed; }
    }

    public static class Achievement {
        private String name;
        private String description;
        private boolean unlocked;
        private int reward;

        public Achievement(String name, String description, boolean unlocked, int reward) {
            this.name = name;
            this.description = description;
            this.unlocked = unlocked;
            this.reward = reward;
        }

        public String getName() { return name; }
        public String getDescription() { return description; }
        public boolean isUnlocked() { return unlocked; }
        public int getReward() { return reward; }
    }

    public static class ShopItem {
        private String name;
        private String description;
        private int price;
        private String icon;
        private String type;

        public ShopItem(String name, String description, int price, String icon, String type) {
            this.name = name;
            this.description = description;
            this.price = price;
            this.icon = icon;
            this.type = type;
        }

        public String getName() { return name; }
        public String getDescription() { return description; }
        public int getPrice() { return price; }
        public String getIcon() { return icon; }
        public String getType() { return type; }
    }

    public static class CategoryData {
        private String color;
        private String icon;
        private String shortDescription;
        private String longDescription;
        private String bannerImage;
        private boolean unlocked;

        public CategoryData(String color, String icon, String shortDescription,
                            String longDescription, String bannerImage, boolean unlocked) {
            this.color = color;
            this.icon = icon;
            this.shortDescription = shortDescription;
            this.longDescription = longDescription;
            this.bannerImage = bannerImage;
            this.unlocked = unlocked;
        }

        public String getColor() { return color; }
        public String getIcon() { return icon; }
        public String getShortDescription() { return shortDescription; }
        public String getLongDescription() { return longDescription; }
        public String getBannerImage() { return bannerImage; }
        public boolean isUnlocked() { return unlocked; }
    }


}