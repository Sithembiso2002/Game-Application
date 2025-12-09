//src/main/java/com/sesothogame/controllers/ScoreController.java
package com.sesothogame.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.animation.*;
import javafx.util.Duration;
import java.net.URL;
import java.util.*;

public class ScoreController implements Initializable {

    @FXML private BorderPane rootPane;
    @FXML private Text resultTitle;
    @FXML private ImageView resultIcon;
    @FXML private Label scoreLabel;
    @FXML private Label accuracyLabel;
    @FXML private Label timeLabel;
    @FXML private Label streakLabel;
    @FXML private ProgressBar performanceBar;
    @FXML private VBox rewardsContainer;
    @FXML private Button replayButton;
    @FXML private Button nextLevelButton;
    @FXML private Button mainMenuButton;
    @FXML private GridPane achievementsGrid;

    private String category;
    private String level;
    private int score;
    private int totalQuestions;
    private int correctAnswers;
    private long timeTaken;
    private int maxStreak;
    private MediaPlayer victorySound;
    private MediaPlayer buttonClickSound;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupAnimations();
        setupButtonEffects();
        initializeSounds();
    }

    public void setGameResults(String category, String level, int score, int totalQuestions,
                               int correctAnswers, long timeTaken, int maxStreak) {
        this.category = category;
        this.level = level;
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.correctAnswers = correctAnswers;
        this.timeTaken = timeTaken;
        this.maxStreak = maxStreak;

        updateResultsDisplay();
        calculateRewards();
        checkAchievements();
        playVictorySound();
    }

    private void updateResultsDisplay() {
        double accuracy = (double) correctAnswers / totalQuestions * 100;
        double performance = (accuracy / 100) * 0.7 + (score / 1000.0) * 0.3;

        // Set result title based on performance
        if (accuracy >= 80) {
            resultTitle.setText("🎉 Oa Atleha! (Excellent!)");
            resultTitle.setFill(Color.GOLD);
        } else if (accuracy >= 60) {
            resultTitle.setText("👍 O Lokile! (Good Job!)");
            resultTitle.setFill(Color.LIGHTGREEN);
        } else {
            resultTitle.setText("💪 Ithute hape! (Try Again!)");
            resultTitle.setFill(Color.ORANGE);
        }

        scoreLabel.setText("Dintlha: " + score);
        accuracyLabel.setText(String.format("Tlhaiso: %.1f%%", accuracy));
        timeLabel.setText("Nako: " + formatTime(timeTaken));
        streakLabel.setText("Streak e phahameng: " + maxStreak);
        performanceBar.setProgress(performance);

        // Animate score counting
        animateScoreCounting();
    }

    private void setupAnimations() {
        // Result title animation
        ScaleTransition titleScale = new ScaleTransition(Duration.seconds(1), resultTitle);
        titleScale.setFromX(0.5);
        titleScale.setFromY(0.5);
        titleScale.setToX(1);
        titleScale.setToY(1);
        titleScale.play();

        // Result icon animation
        RotateTransition iconRotate = new RotateTransition(Duration.seconds(3), resultIcon);
        iconRotate.setFromAngle(0);
        iconRotate.setToAngle(360);
        iconRotate.setCycleCount(Animation.INDEFINITE);
        iconRotate.play();
    }

    private void setupButtonEffects() {
        Button[] buttons = {replayButton, nextLevelButton, mainMenuButton};
        String[] colors = {"#4CAF50", "#2196F3", "#9C27B0"};

        for (int i = 0; i < buttons.length; i++) {
            Button button = buttons[i];
            String color = colors[i];

            button.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 16px; -fx-background-radius: 5;");

            button.setOnMouseEntered(e -> {
                ScaleTransition st = new ScaleTransition(Duration.millis(100), button);
                st.setToX(1.1);
                st.setToY(1.1);
                st.play();
                button.setStyle("-fx-background-color: " + darkenColor(color) + "; -fx-text-fill: white; -fx-background-radius: 5;");
            });

            button.setOnMouseExited(e -> {
                ScaleTransition st = new ScaleTransition(Duration.millis(100), button);
                st.setToX(1.0);
                st.setToY(1.0);
                st.play();
                button.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-background-radius: 5;");
            });

            button.setOnAction(e -> {
                playButtonClickSound();
                handleButtonAction(button.getText());
            });
        }
    }

    private void initializeSounds() {
        try {
            victorySound = new MediaPlayer(new Media(getClass().getResource("/com/sesothogame/sounds/victory.mp3").toString()));
            victorySound.setVolume(0.5);

            buttonClickSound = new MediaPlayer(new Media(getClass().getResource("/com/sesothogame/sounds/button_click.mp3").toString()));
            buttonClickSound.setVolume(0.5);
        } catch (Exception e) {
            System.out.println("Sound files not found");
        }
    }

    private void playButtonClickSound() {
        if (buttonClickSound != null) {
            buttonClickSound.seek(Duration.ZERO);
            buttonClickSound.play();
        }
    }

    private void playVictorySound() {
        if (victorySound != null) {
            victorySound.seek(Duration.ZERO);
            victorySound.play();
        }
    }

    private void animateScoreCounting() {
        Timeline timeline = new Timeline();
        final int[] currentScore = {0};
        final int increment = Math.max(1, score / 50);

        KeyFrame kf = new KeyFrame(Duration.millis(20), e -> {
            currentScore[0] += increment;
            if (currentScore[0] > score) currentScore[0] = score;
            scoreLabel.setText("Dintlha: " + currentScore[0]);

            // Add coin animation every 100 points
            if (currentScore[0] % 100 == 0) {
                spawnCoinAnimation();
            }
        });

        timeline.getKeyFrames().add(kf);
        timeline.setCycleCount((int) Math.ceil((double) score / increment));
        timeline.play();
    }

    private void spawnCoinAnimation() {
        Circle coin = new Circle(10);
        coin.setFill(Color.GOLD);
        coin.setStroke(Color.ORANGE);
        coin.setStrokeWidth(2);

        // Random position
        coin.setTranslateX(Math.random() * 400 + 100);
        coin.setTranslateY(600);

        rootPane.getChildren().add(coin);

        // Animation
        TranslateTransition move = new TranslateTransition(Duration.seconds(1), coin);
        move.setToY(100);

        FadeTransition fade = new FadeTransition(Duration.seconds(1), coin);
        fade.setFromValue(1);
        fade.setToValue(0);

        ParallelTransition pt = new ParallelTransition(move, fade);
        pt.setOnFinished(e -> rootPane.getChildren().remove(coin));
        pt.play();
    }

    private void calculateRewards() {
        rewardsContainer.getChildren().clear();

        double accuracy = (double) correctAnswers / totalQuestions;
        int baseCoins = (int) (score * 0.1);
        int accuracyBonus = (int) (accuracy * 100);
        int streakBonus = maxStreak * 10;
        int timeBonus = (int) (1000 / (timeTaken / 1000.0));

        int totalCoins = baseCoins + accuracyBonus + streakBonus + timeBonus;

        // Create reward items
        RewardItem[] rewards = {
                new RewardItem("Base Points", "🎯", baseCoins),
                new RewardItem("Accuracy Bonus", "✅", accuracyBonus),
                new RewardItem("Streak Bonus", "🔥", streakBonus),
                new RewardItem("Time Bonus", "⏱️", timeBonus),
                new RewardItem("TOTAL", "💰", totalCoins, true)
        };

        for (RewardItem reward : rewards) {
            HBox rewardBox = createRewardBox(reward);
            rewardsContainer.getChildren().add(rewardBox);

            // Animate each reward appearing
            FadeTransition fade = new FadeTransition(Duration.millis(500), rewardBox);
            fade.setFromValue(0);
            fade.setToValue(1);
            fade.setDelay(Duration.millis(rewardsContainer.getChildren().indexOf(rewardBox) * 200));
            fade.play();
        }

        // Update user's coin total (you would save this to database)
        updateUserCoins(totalCoins);
    }

    private HBox createRewardBox(RewardItem reward) {
        HBox box = new HBox(15);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(10));
        box.setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-background-radius: 10;");

        Label icon = new Label(reward.getIcon());
        icon.setStyle("-fx-font-size: 24px;");

        VBox textBox = new VBox(5);
        Label name = new Label(reward.getName());
        name.setStyle("-fx-font-size: 14px; -fx-text-fill: " + (reward.isTotal() ? "#FFD700" : "white") + ";");

        if (!reward.isTotal()) {
            Label value = new Label("+ " + reward.getAmount() + " coins");
            value.setStyle("-fx-font-size: 12px; -fx-text-fill: #CCCCCC;");
            textBox.getChildren().addAll(name, value);
        } else {
            name.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #FFD700;");
            Label value = new Label(reward.getAmount() + " coins");
            value.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #FFD700;");
            textBox.getChildren().addAll(name, value);
        }

        box.getChildren().addAll(icon, textBox);
        return box;
    }

    private void checkAchievements() {
        achievementsGrid.getChildren().clear();

        Achievement[] possibleAchievements = {
                new Achievement("Perfect Score", "Answer all questions correctly", correctAnswers == totalQuestions, 100),
                new Achievement("Speed Demon", "Complete in under 2 minutes", timeTaken < 120000, 50),
                new Achievement("Streak Master", "Get a 5+ question streak", maxStreak >= 5, 75),
                new Achievement("Category Expert", "Score 90%+ in " + category, ((double)correctAnswers/totalQuestions) >= 0.9, 150)
        };

        int row = 0;
        int col = 0;

        for (Achievement achievement : possibleAchievements) {
            if (achievement.isUnlocked()) {
                VBox achievementBox = createAchievementBox(achievement);
                achievementsGrid.add(achievementBox, col, row);

                col++;
                if (col >= 2) {
                    col = 0;
                    row++;
                }

                // Animate achievement unlock
                ScaleTransition st = new ScaleTransition(Duration.millis(300), achievementBox);
                st.setFromX(0);
                st.setFromY(0);
                st.setToX(1);
                st.setToY(1);
                st.setDelay(Duration.millis(row * 100 + col * 50));
                st.play();
            }
        }
    }

    private VBox createAchievementBox(Achievement achievement) {
        VBox box = new VBox(10);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(15));
        box.setStyle("-fx-background-color: rgba(255,215,0,0.2); -fx-border-color: #FFD700; -fx-border-width: 2; -fx-border-radius: 10; -fx-background-radius: 10;");

        Label icon = new Label("🏆");
        icon.setStyle("-fx-font-size: 32px;");

        Label name = new Label(achievement.getName());
        name.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #FFD700;");
        name.setWrapText(true);
        name.setMaxWidth(120);

        Label reward = new Label("+ " + achievement.getReward() + " coins");
        reward.setStyle("-fx-font-size: 12px; -fx-text-fill: #CCCCCC;");

        box.getChildren().addAll(icon, name, reward);
        return box;
    }

    private void handleButtonAction(String buttonText) {
        try {
            switch (buttonText) {
                case "Play Again":
                    replayLevel();
                    break;
                case "Next Level":
                    goToNextLevel();
                    break;
                case "Main Menu":
                    goToMainMenu();
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert("Navigation Error", e.getMessage());
        }
    }

    private void replayLevel() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/sesothogame/views/GameView.fxml"));
            Parent gameView = loader.load();

            GameController controller = loader.getController();
            controller.startGame(category, level);

            Stage stage = (Stage) rootPane.getScene().getWindow();
            stage.getScene().setRoot(gameView);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void goToNextLevel() {
        String nextLevel = getNextLevel(level);
        if (nextLevel != null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/sesothogame/views/GameView.fxml"));
                Parent gameView = loader.load();

                GameController controller = loader.getController();
                controller.startGame(category, nextLevel);

                Stage stage = (Stage) rootPane.getScene().getWindow();
                stage.getScene().setRoot(gameView);

            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            // No next level, go to category selection
            goToCategory();
        }
    }

    private void goToCategory() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/sesothogame/views/CategoryView.fxml"));
            Parent categoryView = loader.load();

            CategoryController controller = loader.getController();
            controller.setCategoryData(category, true);

            Stage stage = (Stage) rootPane.getScene().getWindow();

            // Create scrollable scene
            ScrollPane scrollPane = new ScrollPane(categoryView);
            scrollPane.setFitToWidth(true);
            scrollPane.setFitToHeight(true);
            scrollPane.setPannable(true);
            scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

            stage.getScene().setRoot(categoryView);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void goToMainMenu() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/sesothogame/views/MainView.fxml"));
            Parent mainView = loader.load();

            Stage stage = (Stage) rootPane.getScene().getWindow();

            // Create scrollable scene
            ScrollPane scrollPane = new ScrollPane(mainView);
            scrollPane.setFitToWidth(true);
            scrollPane.setFitToHeight(true);
            scrollPane.setPannable(true);
            scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

            stage.getScene().setRoot(mainView);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Helper methods
    private String getNextLevel(String currentLevel) {
        return switch (currentLevel) {
            case "Easy" -> "Medium";
            case "Medium" -> "Hard";
            default -> null;
        };
    }

    private String formatTime(long millis) {
        long seconds = millis / 1000;
        long minutes = seconds / 60;
        seconds = seconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    private String darkenColor(String color) {
        return color.replace("#", "#80");
    }

    private void updateUserCoins(int newCoins) {
        // This would update the user's coin balance in your database
        System.out.println("User earned " + newCoins + " coins");
    }

    private void showErrorAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Inner classes for data models
    private static class RewardItem {
        private String name;
        private String icon;
        private int amount;
        private boolean isTotal;

        public RewardItem(String name, String icon, int amount) {
            this(name, icon, amount, false);
        }

        public RewardItem(String name, String icon, int amount, boolean isTotal) {
            this.name = name;
            this.icon = icon;
            this.amount = amount;
            this.isTotal = isTotal;
        }

        public String getName() { return name; }
        public String getIcon() { return icon; }
        public int getAmount() { return amount; }
        public boolean isTotal() { return isTotal; }
    }

    private static class Achievement {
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
}