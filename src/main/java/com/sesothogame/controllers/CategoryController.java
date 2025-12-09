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
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.net.URL;
import java.util.*;

public class CategoryController implements Initializable {

    @FXML private BorderPane rootPane;
    @FXML private Label categoryTitle;  // CHANGED: Text → Label
    @FXML private HBox levelsContainer;
    @FXML private Button backButton;
    @FXML private ProgressBar overallProgress;
    @FXML private Label questionsCompletedLabel;
    @FXML private Label bestScoreLabel;
    @FXML private Text categoryDescription;
    @FXML private Label userWelcomeLabel;
    @FXML private Circle userAvatarCircle;
    @FXML private VBox userStatsBox;
    @FXML private Label userRankLabel;
    @FXML private Label userScoreLabel;

    // New UI components for enhanced features
    @FXML private HBox achievementContainer;
    @FXML private VBox leaderboardContainer;
    @FXML private Button practiceButton;
    @FXML private Button challengeButton;
    @FXML private Button statisticsButton;

    private String currentCategory;
    private boolean isUnlocked;
    private User currentUser;
    private SoundManager soundManager;

    // Category metadata
    private Map<String, String[]> categoryMetadata = new HashMap<>();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        soundManager = SoundManager.getInstance();
        setupBackButton();
        setupAdditionalButtons();
        initializeCategoryMetadata();
        setupUserDisplay();
    }

    private void initializeCategoryMetadata() {
        categoryMetadata.put("Lilotho", new String[]{
                "#3498db", // Color
                "🌍",      // Icon
                "Basotho culture, traditions, and history",
                "/images/i1.jpg"
        });

        categoryMetadata.put("Lipapali", new String[]{
                "#2ecc71",
                "🎮",
                "Traditional Basotho games and activities",
                "/images/i1.jpg"
        });

        categoryMetadata.put("Maele", new String[]{
                "#9b59b6",
                "💬",
                "Sesotho proverbs, sayings, and wisdom",
                "/images/i1.jpg"
        });

        categoryMetadata.put("Dijo tsa Sesotho", new String[]{
                "#e74c3c",
                "🍲",
                "Traditional Sesotho foods and cuisine",
                "/images/i1.jpg"
        });

        categoryMetadata.put("Mekete", new String[]{
                "#f39c12",
                "💃",
                "Cultural dances and music of Basotho",
                "/images/i1.jpg"
        });
    }

    private void setupUserDisplay() {
        if (currentUser != null) {
            if (userWelcomeLabel != null) {
                userWelcomeLabel.setText("Ho Amuhela, " + currentUser.getDisplayName() + "!");
            }

            if (userRankLabel != null) {
                userRankLabel.setText("Boemo: " + currentUser.getRank());
                userRankLabel.setStyle("-fx-text-fill: " + currentUser.getRankColor() + ";");
            }

            if (userScoreLabel != null) {
                userScoreLabel.setText("Dintlha: " + currentUser.getTotalScore());
            }

            // Set user avatar if available
            if (userAvatarCircle != null && currentUser.getAvatarPath() != null) {
                // In a real implementation, you would load the avatar image
                userAvatarCircle.setFill(Color.web("#3498db")); // Default blue
            }
        }
    }

    public void setCategoryData(String category, boolean unlocked) {
        this.currentCategory = category;
        this.isUnlocked = unlocked;
        updateCategoryDisplay();
        setupLevelCards();
        updateProgressInfo();
        updateUserStats();
        setupAchievements();
        setupLeaderboard();
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
        setupUserDisplay();
    }

    private void updateCategoryDisplay() {
        if (categoryTitle != null) {
            categoryTitle.setText(currentCategory);

            // Set category-specific color
            String[] metadata = categoryMetadata.get(currentCategory);
            if (metadata != null) {
                categoryTitle.setStyle("-fx-text-fill: " + metadata[0] + "; -fx-font-size: 36px; -fx-font-weight: bold;");
            }
        }

        // Set category-specific description
        if (categoryDescription != null) {
            String description = "";
            switch (currentCategory) {
                case "Lilotho":
                    description = "Ditswa le metso ea Basotho\nLearn about Basotho history, traditions, and origins";
                    break;
                case "Lipapali":
                    description = "Dipapali tsa setso\nTraditional Basotho games and their cultural significance";
                    break;
                case "Maele":
                    description = "Maele le ditlhahiso\nSesotho proverbs, sayings, and their meanings";
                    break;
                case "Dijo tsa Sesotho":
                    description = "Lijo le mekhoa ea ho ja\nTraditional Sesotho foods and eating customs";
                    break;
                case "Mekete":
                    description = "Mekete le mmino\nCultural dances and music of Basotho";
                    break;
                default:
                    description = "Learn about Sesotho culture";
            }
            categoryDescription.setText(description);

            // Style the description
            String[] metadata = categoryMetadata.get(currentCategory);
            if (metadata != null) {
                categoryDescription.setStyle("-fx-font-size: 16px; -fx-fill: " + metadata[0] + "; -fx-text-alignment: center;");
            }
        }
    }

    private void updateUserStats() {
        if (currentUser != null) {
            Map<String, Object> stats = currentUser.getStatistics();

            if (userStatsBox != null) {
                userStatsBox.getChildren().clear();

                // Add user statistics
                Label masteryLabel = new Label("Boithuto: " + String.format("%.1f", stats.get("overallMastery")) + "%");
                masteryLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

                Label accuracyLabel = new Label("Tlhokomelo: " + String.format("%.1f", stats.get("overallAccuracy")) + "%");
                accuracyLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

                Label gamesLabel = new Label("Lipapali: " + stats.get("totalGamesPlayed"));
                gamesLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

                Label achievementsLabel = new Label("Dihlohlollo: " + stats.get("achievementsUnlocked") + "/" + stats.get("achievementsTotal"));
                achievementsLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

                userStatsBox.getChildren().addAll(masteryLabel, accuracyLabel, gamesLabel, achievementsLabel);
            }
        }
    }

    private void updateProgressInfo() {
        // Get real progress from database or user object
        double totalProgress = 0.0;
        int totalCompleted = 0;
        int totalQuestions = 0;
        int bestScore = 0;

        if (currentUser != null) {
            // Get user's progress for this category
            User.CategoryProgress categoryProgress = currentUser.getCategoryProgress(currentCategory.toLowerCase());
            if (categoryProgress != null) {
                totalProgress = categoryProgress.getCategoryMastery() / 100.0;

                // Calculate completed questions
                totalCompleted = categoryProgress.getTotalQuestionsCorrect();
                totalQuestions = categoryProgress.getTotalQuestionsAttempted();

                // Get best score from level progress
                bestScore = Math.max(
                        categoryProgress.getLevelProgress("easy").getHighScore(),
                        Math.max(
                                categoryProgress.getLevelProgress("medium").getHighScore(),
                                categoryProgress.getLevelProgress("hard").getHighScore()
                        )
                );
            }
        } else {
            // Mock data for guest users
            totalProgress = (getLevelProgress("Easy") + getLevelProgress("Medium") + getLevelProgress("Hard")) / 3.0;
            totalCompleted = 4 + 2 + 0;
            totalQuestions = 5 + 7 + 10;
            bestScore = Math.max(450, Math.max(320, 0));
        }

        if (overallProgress != null) {
            overallProgress.setProgress(totalProgress);
            // Style based on category color
            String[] metadata = categoryMetadata.get(currentCategory);
            if (metadata != null) {
                overallProgress.setStyle("-fx-accent: " + metadata[0] + ";");
            }
        }

        if (questionsCompletedLabel != null) {
            questionsCompletedLabel.setText("Completed: " + totalCompleted + "/" + totalQuestions);
        }

        if (bestScoreLabel != null) {
            bestScoreLabel.setText("Best Score: " + bestScore);
        }
    }

    private void setupLevelCards() {
        if (levelsContainer == null) return;

        levelsContainer.getChildren().clear();

        String[] levelNames = {"Easy", "Medium", "Hard"};
        String[] levelDescriptions = {
                "Basic concepts\nPerfect for beginners\n5 questions",
                "Intermediate level\nSome challenge\n7 questions",
                "Advanced concepts\nFor experts only\n10 questions"
        };

        String[] levelColors = {"#4CAF50", "#FF9800", "#F44336"};
        String[] levelIcons = {"🎯", "⚡", "🔥"};

        for (int i = 0; i < 3; i++) {
            VBox levelCard = createLevelCard(
                    levelNames[i],
                    levelDescriptions[i],
                    levelColors[i],
                    levelIcons[i],
                    i
            );
            levelsContainer.getChildren().add(levelCard);
        }

        // Add spacing between cards
        levelsContainer.setSpacing(30);
    }

    private VBox createLevelCard(String levelName, String description, String color, String icon, int index) {
        VBox card = new VBox(15);
        card.setStyle("-fx-background-color: " + color + "20; -fx-border-color: " + color + "; " +
                "-fx-border-width: 2; -fx-border-radius: 10; -fx-background-radius: 10; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0.5, 0, 2);");
        card.setPrefSize(320, 360);
        card.setPadding(new Insets(20));
        card.setAlignment(Pos.CENTER);

        // Add hover effect
        card.setOnMouseEntered(e -> {
            card.setStyle("-fx-background-color: " + color + "30; -fx-border-color: " + color + "; " +
                    "-fx-border-width: 3; -fx-border-radius: 10; -fx-background-radius: 10; " +
                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 15, 0.7, 0, 4);");
        });

        card.setOnMouseExited(e -> {
            card.setStyle("-fx-background-color: " + color + "20; -fx-border-color: " + color + "; " +
                    "-fx-border-width: 2; -fx-border-radius: 10; -fx-background-radius: 10; " +
                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0.5, 0, 2);");
        });

        // Level icon
        Text iconText = new Text(icon);
        iconText.setStyle("-fx-font-size: 48px;");

        // Level title
        Label titleLabel = new Label(levelName);
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");

        // Description
        Text descriptionText = new Text(description);
        descriptionText.setStyle("-fx-font-size: 14px; -fx-fill: #666; -fx-text-alignment: center;");
        descriptionText.setWrappingWidth(280);

        // Difficulty indicator
        HBox difficultyBox = new HBox(5);
        difficultyBox.setAlignment(Pos.CENTER);
        for (int i = 0; i <= index; i++) {
            Circle dot = new Circle(6);
            dot.setFill(Color.web(color));
            difficultyBox.getChildren().add(dot);
        }

        // Progress indicator with real data
        double progress = getLevelProgress(levelName);
        ProgressBar levelProgressBar = new ProgressBar(progress);
        levelProgressBar.setPrefWidth(240);
        levelProgressBar.setStyle("-fx-accent: " + color + ";");

        // Progress label
        Label progressLabel = new Label(String.format("%.0f%% e phethiloe", progress * 100));
        progressLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: " + color + ";");

        // Best score with real data
        int bestScore = getBestScoreForLevel(levelName);
        Label bestScoreLabel = new Label("Boemo bo holimo: " + bestScore);
        bestScoreLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: " + color + ";");

        // Level status (locked/unlocked)
        boolean isLevelUnlocked = isLevelUnlocked(levelName);
        Label statusLabel = new Label(isLevelUnlocked ? "✅ E lokolohile" : "🔒 E tswetse");
        statusLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: " + (isLevelUnlocked ? color : "#999999") + ";");

        // Play button
        Button playButton = new Button(isLevelUnlocked ? "🎮 Bapala" : "🔒 E tswetse");
        playButton.setStyle("-fx-background-color: " + (isLevelUnlocked ? color : "#999999") + "; " +
                "-fx-text-fill: white; -fx-font-size: 16px; " +
                "-fx-background-radius: 5; -fx-padding: 10 20;");
        playButton.setPrefWidth(180);
        playButton.setPrefHeight(45);

        // Add hover effect to button
        playButton.setOnMouseEntered(e -> {
            if (isLevelUnlocked) {
                playButton.setStyle("-fx-background-color: " + darkenColor(color) + "; " +
                        "-fx-text-fill: white; -fx-font-size: 16px; " +
                        "-fx-background-radius: 5; -fx-padding: 10 20;");
            }
        });

        playButton.setOnMouseExited(e -> {
            if (isLevelUnlocked) {
                playButton.setStyle("-fx-background-color: " + color + "; " +
                        "-fx-text-fill: white; -fx-font-size: 16px; " +
                        "-fx-background-radius: 5; -fx-padding: 10 20;");
            }
        });

        if (!isLevelUnlocked) {
            playButton.setDisable(true);
            // Add unlock requirement tooltip
            String requirement = getUnlockRequirement(levelName);
            Tooltip tooltip = new Tooltip(requirement);
            playButton.setTooltip(tooltip);
        } else {
            playButton.setOnAction(e -> startGameLevel(levelName));
        }

        card.getChildren().addAll(iconText, titleLabel, descriptionText,
                difficultyBox, levelProgressBar, progressLabel, bestScoreLabel, statusLabel, playButton);

        return card;
    }

    private String darkenColor(String hexColor) {
        // Simple color darkening for hover effects
        return hexColor; // In real implementation, darken the color
    }

    private String getUnlockRequirement(String levelName) {
        switch (levelName) {
            case "Medium":
                return "E lokolohile ha u phethisa 70%+ bothong bo bobebe";
            case "Hard":
                return "E lokolohile ha u phethisa 70%+ bothong bo bohareng";
            default:
                return "E lokolohile ka mahala";
        }
    }

    private void setupBackButton() {
        if (backButton != null) {
            backButton.setOnAction(e -> goBackToMain());

            // Style back button
            backButton.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; " +
                    "-fx-font-size: 14px; -fx-background-radius: 5; -fx-padding: 10 20;");

            // Add hover effect
            backButton.setOnMouseEntered(e -> {
                backButton.setStyle("-fx-background-color: #2c3e50; -fx-text-fill: white; " +
                        "-fx-font-size: 14px; -fx-background-radius: 5; -fx-padding: 10 20;");
            });

            backButton.setOnMouseExited(e -> {
                backButton.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; " +
                        "-fx-font-size: 14px; -fx-background-radius: 5; -fx-padding: 10 20;");
            });
        }
    }

    private void setupAdditionalButtons() {
        if (practiceButton != null) {
            practiceButton.setOnAction(e -> startPracticeMode());
            practiceButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; " +
                    "-fx-font-size: 14px; -fx-background-radius: 5;");
        }

        if (challengeButton != null) {
            challengeButton.setOnAction(e -> startChallengeMode());
            challengeButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; " +
                    "-fx-font-size: 14px; -fx-background-radius: 5;");
        }

        if (statisticsButton != null) {
            statisticsButton.setOnAction(e -> showCategoryStatistics());
            statisticsButton.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; " +
                    "-fx-font-size: 14px; -fx-background-radius: 5;");
        }
    }

    private void startPracticeMode() {
        soundManager.playSound(SoundManager.SoundType.BUTTON_CLICK);
        // Start practice mode (unlimited time, hints enabled)
        startGameLevel("Practice");
    }

    private void startChallengeMode() {
        soundManager.playSound(SoundManager.SoundType.BUTTON_CLICK);
        // Start timed challenge mode
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Kgetso");
        alert.setHeaderText("Kgetso ea Nako");
        alert.setContentText("Na u batla ho bapala kgetso ea nako? U tla ba le metsotso e 10 feela ho araba lipotso tsohle!");

        ButtonType yesButton = new ButtonType("E, Kea lokela!");
        ButtonType noButton = new ButtonType("Che, Khutlela morao");

        alert.getButtonTypes().setAll(yesButton, noButton);

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == yesButton) {
            startGameLevel("Challenge");
        }
    }

    private void showCategoryStatistics() {
        soundManager.playSound(SoundManager.SoundType.BUTTON_CLICK);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Dipalo-palo tsa Sebōpeho");
        alert.setHeaderText("Dipalo-palo tsa " + currentCategory);

        StringBuilder stats = new StringBuilder();

        if (currentUser != null) {
            User.CategoryProgress progress = currentUser.getCategoryProgress(currentCategory.toLowerCase());
            if (progress != null) {
                stats.append("Boithuto ba Sebōpeho: ").append(String.format("%.1f", progress.getCategoryMastery())).append("%\n");
                stats.append("Tlhokomelo: ").append(String.format("%.1f", progress.getCategoryAccuracy())).append("%\n");
                stats.append("Lipotso tse neng li lekoa: ").append(progress.getTotalQuestionsAttempted()).append("\n");
                stats.append("Lipotso tse nepahetseng: ").append(progress.getTotalQuestionsCorrect()).append("\n");

                // Level-specific stats
                stats.append("\n--- Bothong bo Bobebe ---\n");
                User.LevelProgress easy = progress.getLevelProgress("easy");
                stats.append("Boemo bo holimo: ").append(easy.getHighScore()).append("\n");
                stats.append("Metsotso e mekae: ").append(easy.getTimesCompleted()).append("\n");
                stats.append("Nako e potlakileng: ").append(easy.getBestTime()).append(" metsotso\n");

                stats.append("\n--- Bothong bo Bohareng ---\n");
                User.LevelProgress medium = progress.getLevelProgress("medium");
                stats.append("Boemo bo holimo: ").append(medium.getHighScore()).append("\n");
                stats.append("Metsotso e mekae: ").append(medium.getTimesCompleted()).append("\n");
                stats.append("Nako e potlakileng: ").append(medium.getBestTime()).append(" metsotso\n");

                stats.append("\n--- Bothong bo Boima ---\n");
                User.LevelProgress hard = progress.getLevelProgress("hard");
                stats.append("Boemo bo holimo: ").append(hard.getHighScore()).append("\n");
                stats.append("Metsotso e mekae: ").append(hard.getTimesCompleted()).append("\n");
                stats.append("Nako e potlakileng: ").append(hard.getBestTime()).append(" metsotso\n");
            }
        } else {
            stats.append("Hlohela ho kenngoa ho bona dipalo-palo tsa hau!\n");
            stats.append("Hlohela ho theha ak'haonto kapa kenngoa ho boloka dipalo-palo.");
        }

        alert.setContentText(stats.toString());
        alert.showAndWait();
    }

    private void setupAchievements() {
        if (achievementContainer != null && currentUser != null) {
            achievementContainer.getChildren().clear();

            Set<String> unlocked = currentUser.getUnlockedAchievements();
            User.Achievement[] allAchievements = User.Achievement.values();

            int displayed = 0;
            for (User.Achievement achievement : allAchievements) {
                if (unlocked.contains(achievement.name())) {
                    Label achievementLabel = new Label(achievement.getEmoji() + " " + achievement.getName());
                    achievementLabel.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; " +
                            "-fx-padding: 5 10; -fx-background-radius: 15; " +
                            "-fx-font-size: 12px;");
                    achievementContainer.getChildren().add(achievementLabel);
                    displayed++;

                    if (displayed >= 5) break; // Limit display to 5 achievements
                }
            }

            if (displayed == 0) {
                Label noAchievements = new Label("Ha ho dihlohlollo hajoale");
                noAchievements.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 14px;");
                achievementContainer.getChildren().add(noAchievements);
            }
        }
    }

    private void setupLeaderboard() {
        if (leaderboardContainer != null) {
            leaderboardContainer.getChildren().clear();

            // Get leaderboard from database
            DatabaseHandler db = DatabaseHandler.getInstance();
            List<Map<String, Object>> leaderboard = db.getLeaderboard(currentCategory.toLowerCase(), "easy", 5);

            if (leaderboard.isEmpty()) {
                Label noData = new Label("Ha ho dintlha tsa ba bapalang hajoale");
                noData.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 14px;");
                leaderboardContainer.getChildren().add(noData);
            } else {
                int rank = 1;
                for (Map<String, Object> entry : leaderboard) {
                    HBox entryBox = new HBox(10);
                    entryBox.setAlignment(Pos.CENTER_LEFT);

                    // Rank badge
                    Label rankLabel = new Label("#" + rank);
                    rankLabel.setStyle("-fx-background-color: " + getRankColor(rank) + "; " +
                            "-fx-text-fill: white; -fx-font-weight: bold; " +
                            "-fx-min-width: 30px; -fx-min-height: 30px; " +
                            "-fx-alignment: center; -fx-background-radius: 15;");

                    // User name
                    Label nameLabel = new Label((String) entry.get("display_name"));
                    nameLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: white;");

                    // Score
                    Label scoreLabel = new Label(entry.get("highest_score") + " pts");
                    scoreLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #f39c12; -fx-font-weight: bold;");

                    entryBox.getChildren().addAll(rankLabel, nameLabel, scoreLabel);
                    leaderboardContainer.getChildren().add(entryBox);

                    rank++;
                }
            }
        }
    }

    private String getRankColor(int rank) {
        switch (rank) {
            case 1: return "#FFD700"; // Gold
            case 2: return "#C0C0C0"; // Silver
            case 3: return "#CD7F32"; // Bronze
            default: return "#3498db"; // Blue
        }
    }

    private void startGameLevel(String levelName) {
        soundManager.playSound(SoundManager.SoundType.GAME_START);

        try {
            System.out.println("Starting game: " + currentCategory + " - " + levelName);

            // Load game view
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/sesothogame/views/GameView.fxml"));
            Parent gameView = loader.load();

            GameController controller = loader.getController();

            // Pass current user to game controller
            if (currentUser != null) {
                controller.setCurrentUser(currentUser);
            }

            // Start game with appropriate mode
            if (levelName.equals("Practice")) {
                // Practice mode - unlimited time
                controller.startGame(currentCategory, "easy"); // Default to easy for practice
            } else if (levelName.equals("Challenge")) {
                // Challenge mode - timed
                controller.startGame(currentCategory, "hard"); // Default to hard for challenge
            } else {
                // Normal game mode
                controller.startGame(currentCategory, levelName.toLowerCase());
            }

            Stage stage = (Stage) rootPane.getScene().getWindow();

            // WRAP IN SCROLLPANE FOR SCROLLING
            ScrollPane scrollPane = new ScrollPane(gameView);
            scrollPane.setFitToWidth(true);
            scrollPane.setFitToHeight(true);
            scrollPane.setPannable(true);
            scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            scrollPane.setStyle("-fx-background: dark-blue; -fx-background-color: dark-blue;");

            Scene scene = new Scene(scrollPane, 1300, 700);

            // Load CSS if exists
            try {
                scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
                scrollPane.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            } catch (Exception e) {
                System.out.println("CSS file not found for game view");
            }

            stage.setScene(scene);

        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert("Game Error", "Could not start the game: " + e.getMessage());
        }
    }

    private void goBackToMain() {
        soundManager.playSound(SoundManager.SoundType.BUTTON_CLICK);

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/sesothogame/views/MainView.fxml"));
            Parent mainView = loader.load();

            Stage stage = (Stage) rootPane.getScene().getWindow();

            // WRAP IN SCROLLPANE FOR SCROLLING
            ScrollPane scrollPane = new ScrollPane(mainView);
            scrollPane.setFitToWidth(true);
            scrollPane.setFitToHeight(true);
            scrollPane.setPannable(true);
            scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            scrollPane.setStyle("-fx-background:blue; -fx-background-color: gray;");

            // Add CSS to ScrollPane
            try {
                scrollPane.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            } catch (Exception e) {
                System.out.println("CSS file not found for main view");
            }

            Scene scene = new Scene(scrollPane, 1200, 700);

            stage.setScene(scene);

        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert("Navigation Error", "Could not return to main menu: " + e.getMessage());
        }
    }

    // Helper methods with real data integration
    private double getLevelProgress(String levelName) {
        if (currentUser != null) {
            User.CategoryProgress categoryProgress = currentUser.getCategoryProgress(currentCategory.toLowerCase());
            if (categoryProgress != null) {
                User.LevelProgress levelProgress = categoryProgress.getLevelProgress(levelName.toLowerCase());
                if (levelProgress != null && levelProgress.getTotalAttempts() > 0) {
                    return levelProgress.getAccuracy() / 100.0;
                }
            }
        }

        // Default progress for guest users
        return switch (levelName) {
            case "Easy" -> 0.8;
            case "Medium" -> 0.5;
            case "Hard" -> 0.2;
            default -> 0.0;
        };
    }

    private int getBestScoreForLevel(String levelName) {
        if (currentUser != null) {
            User.CategoryProgress categoryProgress = currentUser.getCategoryProgress(currentCategory.toLowerCase());
            if (categoryProgress != null) {
                User.LevelProgress levelProgress = categoryProgress.getLevelProgress(levelName.toLowerCase());
                if (levelProgress != null) {
                    return levelProgress.getHighScore();
                }
            }
        }

        // Default scores for guest users
        return switch (levelName) {
            case "Easy" -> 450;
            case "Medium" -> 320;
            case "Hard" -> 180;
            default -> 0;
        };
    }

    private boolean isLevelUnlocked(String levelName) {
        if (currentUser != null) {
            User.CategoryProgress progress = currentUser.getCategoryProgress(currentCategory.toLowerCase());
            if (progress != null) {
                return progress.isLevelUnlocked(levelName.toLowerCase());
            }
        }

        // Default unlocking logic for guest users
        if (levelName.equals("Easy")) return true;
        if (levelName.equals("Medium")) return getLevelProgress("Easy") > 0.7;
        if (levelName.equals("Hard")) return getLevelProgress("Medium") > 0.7;
        return false;
    }

    private void showErrorAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}