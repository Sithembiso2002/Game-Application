package com.sesothogame.controllers;

import com.sesothogame.models.GameSession;
import com.sesothogame.models.Question;
import com.sesothogame.models.User;
import com.sesothogame.utils.DatabaseHandler;
import com.sesothogame.utils.MediaLoader;
import com.sesothogame.utils.SoundManager;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import javafx.scene.media.MediaView;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.InputStream;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;

public class GameController implements Initializable {

    // UI Components - Added @FXML annotations for all buttons
    @FXML
    private Text questionText;
    @FXML
    private ImageView questionImage;
    /*@FXML
    private MediaView mediaView;*/
    @FXML
    private VBox mediaContainer;
    @FXML
    private Button optionButton1;
    @FXML
    private Button optionButton2;
    @FXML
    private Button optionButton3;
    @FXML
    private Button optionButton4;
    private Button[] optionButtons; // Will be initialized in initialize()
    @FXML
    private ProgressBar progressBar;
    @FXML
    private Label scoreLabel;
    @FXML
    private Label progressLabel;
    @FXML
    private Label timerLabel;
    @FXML
    private Button replayButton;
    @FXML
    private Button nextButton;
    @FXML
    private Button hintButton;
    @FXML
    private Label streakLabel;
    @FXML
    private Label bonusLabel;
    @FXML
    private VBox powerUpContainer;

    private GameSession currentSession;
    private User currentUser;

    // Game state variables
    private List<Question> currentQuestions;
    private int currentQuestionIndex = 0;
    private int score = 0;
    private int correctAnswers = 0;
    private int totalQuestions = 5;
    private int currentStreak = 0;
    private int maxStreak = 0;
    /* private MediaPlayer mediaPlayer;*/
    private String currentCategory;
    private String currentLevel;
    private LocalDateTime gameStartTime;
    private Map<Integer, Integer> questionTimes; // questionIndex -> timeTaken

    // Timer
    private Timeline questionTimer;
    private int timeRemaining = 30;
    private LocalDateTime questionStartTime;

    // Sound and Media Managers
    private SoundManager soundManager;
    private MediaLoader mediaLoader;

    // Constants
    private static final int TOTAL_QUESTIONS_PER_GAME = 5;
    private static final int PASSING_PERCENTAGE = 70;
    private static final int QUESTION_TIME_LIMIT = 30;
    private static final String DEFAULT_IMAGE_PATH = "/images/i1.jpg";
    private static final String DEFAULT_VIDEO_PATH = "/videos/v1.mp4";
    private static final int TIME_BONUS_THRESHOLD = 20;
    private static final int TIME_BONUS_POINTS = 1;
    private static final int STREAK_BONUS_START = 3;
    private static final int PERFECT_GAME_BONUS = 50;
    private static final int COMPLETION_BONUS = 20;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize optionButtons array
        optionButtons = new Button[]{optionButton1, optionButton2, optionButton3, optionButton4};

        // Initialize managers
        soundManager = SoundManager.getInstance();
        mediaLoader = MediaLoader.getInstance();

        setupOptionButtons();
        replayButton.setOnAction(e -> replayMedia());
        nextButton.setOnAction(e -> loadNextQuestion());
        nextButton.setDisable(true);

        // Setup hint button
        if (hintButton != null) {
            hintButton.setOnAction(e -> showHint());
            hintButton.setDisable(true);
        }

        // Setup keyboard shortcuts
        setupKeyboardShortcuts();

        // Initialize timer label style
        timerLabel.getStyleClass().add("timer-label");

        // Initialize question times map
        questionTimes = new HashMap<>();

        // Initialize streak label
        if (streakLabel != null) {
            streakLabel.setText("Nala: 0");
            streakLabel.setVisible(false);
        }

        // Initialize bonus label
        if (bonusLabel != null) {
            bonusLabel.setText("");
            bonusLabel.setVisible(false);
        }
    }

    /**
     * Sets up the game with initial data
     */
    public void startGame(String category, String level) {
        this.currentCategory = category;
        this.currentLevel = level;

        // Record game start time
        gameStartTime = LocalDateTime.now();

        // Get questions from database
        DatabaseHandler db = DatabaseHandler.getInstance();
        this.currentQuestions = db.getQuestionsByCategoryAndLevel(category.toLowerCase(), level, TOTAL_QUESTIONS_PER_GAME);

        // If no questions in database, use sample questions
        if (currentQuestions == null || currentQuestions.isEmpty()) {
            System.out.println("No questions found in database, using sample questions");
            this.currentQuestions = createSampleQuestions(category, level);
        }

        this.totalQuestions = Math.min(currentQuestions.size(), TOTAL_QUESTIONS_PER_GAME);

        // Debug
        debugCurrentQuestions();

        // Reset game state
        resetGameState();

        // Start game session (if user is logged in)
        startGameSession();

        // Load first question
        loadQuestion(0);
    }

    /**
     * Starts a new game session
     */
    private void startGameSession() {
        int userId = currentUser != null ? currentUser.getId() : -1;
        currentSession = new GameSession(userId, currentCategory, currentLevel, totalQuestions);

        // Set session settings based on user preferences
        if (currentUser != null) {
            currentSession.setHintsEnabled(currentUser.getSettings().isShowHints());
            currentSession.setTimePerQuestion(QUESTION_TIME_LIMIT);
        }

        // Set questions in session
        currentSession.setQuestions(new ArrayList<>(currentQuestions));

        // Play game start sound
        soundManager.playSound(SoundManager.SoundType.GAME_START);
    }

    /**
     * Resets all game state variables
     */
    private void resetGameState() {
        score = 0;
        correctAnswers = 0;
        currentQuestionIndex = 0;
        currentStreak = 0;
        maxStreak = 0;
        timeRemaining = QUESTION_TIME_LIMIT;
        questionTimes.clear();

        // Update UI
        updateScoreDisplay();
        updateStreakDisplay();
    }

    /**
     * Creates sample questions for testing
     */
    private List<Question> createSampleQuestions(String category, String level) {
        List<Question> questions = new ArrayList<>();

        // Sample questions for different categories
        if (category.equalsIgnoreCase("Lilotho")) {
            questions.add(new Question(
                    "Ke eng sebaka se ikhethang seo Basotho ba se bitsang 'Khotla'?",
                    new String[]{
                            "Sebaka sa ho kopana le ho rera",
                            "Sebaka sa ho rapela",
                            "Sebaka sa ho bapala",
                            "Sebaka sa ho pheha"
                    },
                    0,
                    "/images/i1.jpg",
                    null,
                    "Khotla ke sebaka sa motse moo batho ba kopanang ho rera lipuisano."
            ));

            questions.add(new Question(
                    "Ke eng se bitswang 'Seshoeshoe' ka Sesotho?",
                    new String[]{
                            "Lehapi la setso",
                            "Sejana sa ho ja",
                            "Sebaka sa ho loma",
                            "Seaparo sa banna"
                    },
                    0,
                    "/images/seshoeshoe.jpg",
                    null,
                    "Seshoeshoe ke lehapi la setso la Basotho."
            ));

            questions.add(new Question(
                    "Mokete oa Morena o bitswa?",
                    new String[]{
                            "Mokete oa Morena",
                            "Letsema",
                            "Khabo",
                            "Mokete oa selemo"
                    },
                    0,
                    "/images/mokete.jpg",
                    null,
                    "Mokete oa Morena ke mokete oa setso oa Basotho."
            ));
        }
        else if (category.equalsIgnoreCase("Lipapali")) {
            questions.add(new Question(
                    "Papali ea 'Morabaraba' e bapaloa ka eng?",
                    new String[]{
                            "Maraba a 24 le litjhoboro tse 12",
                            "Boto ea dikhoutu tse 64",
                            "Lijana tsa letsopa",
                            "Matlakala a mabeli"
                    },
                    0,
                    "/com/sesothogame/images/morabaraba.jpg",
                    null,
                    "Morabaraba ke papali ea Basotho e sebelisang maraba a 24 le litjhoboro tse 12."
            ));

            questions.add(new Question(
                    "Papali ea 'Diketo' e bapaloa ka eng?",
                    new String[]{
                            "Maje a supileng",
                            "Lijana tsa letsopa",
                            "Matlakala a mararo",
                            "Lijana tsa sefate"
                    },
                    0,
                    "/images/diketo.jpg",
                    null,
                    "Diketo ke papali e bapaloang ka maje a supileng."
            ));
        }
        else if (category.equalsIgnoreCase("Maele")) {
            questions.add(new Question(
                    "Fetsa maele: 'Ngoana oa hloka ho ...'",
                    new String[]{
                            "Ruoal",
                            "Ruoala",
                            "Alima",
                            "Rata"
                    },
                    1,
                    null,
                    null,
                    "'Ngoana oa hloka ho ruoala' ho bolela hore ngwana o hloka thuto."
            ));

            questions.add(new Question(
                    "Fetsa maele: 'Pelo e metso e ...'",
                    new String[]{
                            "Metsi",
                            "Mabeli",
                            "Meraro",
                            "Mene"
                    },
                    3,
                    null,
                    null,
                    "'Pelo e metso e mene' ho bolela hore motho o na le maikutlo a fapaneng."
            ));
        }

        // Add more sample questions if needed
        while (questions.size() < TOTAL_QUESTIONS_PER_GAME) {
            int i = questions.size();
            questions.add(new Question(
                    "Sample question " + (i + 1) + " for " + category + " - " + level + "?",
                    new String[]{"Answer A", "Answer B", "Answer C", "Answer D"},
                    i % 4,
                    null,
                    null,
                    "Sample explanation"
            ));
        }

        return questions;
    }

    /**
     * Sets up the game with initial data
     */
    public void setGameData(String category, String level, List<Question> questions) {
        this.currentCategory = category;
        this.currentLevel = level;
        this.currentQuestions = questions;
        this.totalQuestions = Math.min(questions.size(), TOTAL_QUESTIONS_PER_GAME);

        // Start game session
        startGameSession();

        // Load first question
        loadQuestion(0);
    }

    /**
     * Sets the current user
     */
    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    /**
     * Loads a question at the specified index
     */
    private void loadQuestion(int index) {
        // Clean up previous media player
        /*cleanupMediaPlayer();*/

        // Stop any running timer
        stopQuestionTimer();

        if (index >= totalQuestions) {
            endGame();
            return;
        }

        // Record time for previous question
        if (currentQuestionIndex > 0) {
            recordQuestionTime();
        }

        currentQuestionIndex = index;
        Question question = currentQuestions.get(index);

        // Validate the question
        if (!validateQuestion(question)) {
            // Skip invalid question
            System.err.println("Invalid question at index " + index + ", skipping...");
            loadQuestion(index + 1);
            return;
        }

        // Record question shown
        question.recordShown();

        // Set question text
        questionText.setText(question.getQuestionText());

        // Load image or video using MediaLoader
        loadMedia(question);

        // Set options
        setOptions(question.getOptions());

        // Update progress display
        updateProgress(index);

        // Start timer for this question
        startQuestionTimer();

        // Reset button states
        nextButton.setDisable(true);

        // Enable hint button if available
        if (hintButton != null) {
            hintButton.setDisable(false);
        }

        // Reset button styles
        resetButtonStyles();

        // Record question start time
        questionStartTime = LocalDateTime.now();

        // Record question start in session
        if (currentSession != null) {
            currentSession.startQuestionTimer(question.getId());
        }

        // Play question sound if available
        if (question.hasAudio()) {
            // In a real implementation, play the audio
            soundManager.playSound(SoundManager.SoundType.QUESTION_READ);
        }
    }

    /**
     * Records time taken for current question
     */
    private void recordQuestionTime() {
        if (questionStartTime != null) {
            LocalDateTime now = LocalDateTime.now();
            long seconds = java.time.Duration.between(questionStartTime, now).getSeconds();
            questionTimes.put(currentQuestionIndex - 1, (int) seconds);
        }
    }

    /**
     * Resets button styles to default
     */
    private void resetButtonStyles() {
        for (Button btn : optionButtons) {
            btn.getStyleClass().removeAll("correct-answer", "wrong-answer", "selected-answer");
            btn.getStyleClass().add("option-button");
            btn.setStyle("");
            btn.setDisable(false);
        }
    }

    /**
     * Loads media (image or video) for the question
     */
    private void loadMedia(Question question) {
        try {
            // Clear previous media
            mediaContainer.getChildren().clear();

            // Show loading indicator
            ProgressIndicator loadingIndicator = new ProgressIndicator();
            loadingIndicator.setVisible(true);
            mediaContainer.getChildren().add(loadingIndicator);

            // Use MediaLoader for async loading
            mediaLoader.loadQuestionMedia(
                    question.getImagePath(),
                    question.getVideoPath()
            ).thenAccept(loadedContainer -> {
                // Update on JavaFX Application Thread
                Platform.runLater(() -> {
                    mediaContainer.getChildren().setAll(loadedContainer);
                });
            }).exceptionally(e -> {
                Platform.runLater(() -> {
                    // Show error or default image
                    showDefaultImage();
                });
                return null;
            });

        } catch (Exception e) {
            System.err.println("Error loading media: " + e.getMessage());
            showDefaultImage();
        }
    }

    /**
     * Shows default image when media cannot be loaded
     */
    private void showDefaultImage() {
        try {
            InputStream is = getClass().getResourceAsStream(DEFAULT_IMAGE_PATH);
            if (is != null) {
                questionImage.setImage(new Image(is));
                mediaContainer.getChildren().add(questionImage);
            } else {
                // Create a placeholder if default image doesn't exist
                Label placeholder = new Label("🚀 Ho Lokile! Ready to Play!");
                placeholder.getStyleClass().add("placeholder-label");
                placeholder.setStyle("-fx-text-fill: white; -fx-font-size: 18px;");
                mediaContainer.getChildren().add(placeholder);
            }
        } catch (Exception e) {
            Label placeholder = new Label("🚀 Ho Lokile! Ready to Play!");
            placeholder.getStyleClass().add("placeholder-label");
            placeholder.setStyle("-fx-text-fill: white; -fx-font-size: 18px;");
            mediaContainer.getChildren().add(placeholder);
        }
    }

    /**
     * Sets up the option buttons with text and event handlers
     */
    private void setOptions(String[] options) {
        for (int i = 0; i < Math.min(4, options.length); i++) {
            // Clear previous styling
            optionButtons[i].getStyleClass().removeAll("correct-answer", "wrong-answer", "selected-answer");
            optionButtons[i].getStyleClass().add("option-button");

            // Set button text with number
            optionButtons[i].setText((i + 1) + ". " + options[i]);
            optionButtons[i].setDisable(false);

            // Add tooltip for accessibility
            optionButtons[i].setTooltip(new Tooltip("Press " + (i + 1) + " or click to select this option"));

            // Set button ID for CSS styling
            optionButtons[i].setId("option-" + (i + 1));
        }
    }

    /**
     * Initializes option button event handlers
     */
    private void setupOptionButtons() {
        for (int i = 0; i < 4; i++) {
            final int answerIndex = i;
            optionButtons[i].setOnAction(e -> {
                // Play button click sound
                soundManager.playSound(SoundManager.SoundType.BUTTON_CLICK);
                // Add visual feedback
                optionButtons[answerIndex].getStyleClass().add("selected-answer");
                // Check answer
                checkAnswer(answerIndex);
            });
        }
    }

    /**
     * Sets up keyboard shortcuts for the game
     */
    private void setupKeyboardShortcuts() {
        // Get the scene and set up key listeners
        questionText.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.setOnKeyPressed(event -> {
                    if (event.getCode() == KeyCode.R || event.getCode() == KeyCode.F5) {
                        replayMedia();
                    } else if (event.getCode() == KeyCode.N || event.getCode() == KeyCode.RIGHT) {
                        if (!nextButton.isDisabled()) {
                            loadNextQuestion();
                        }
                    } else if (event.getCode() == KeyCode.H) {
                        showHint();
                    } else if (event.getCode().isDigitKey()) {
                        String codeStr = event.getCode().toString();
                        if (codeStr.startsWith("DIGIT")) {
                            try {
                                int digit = Integer.parseInt(codeStr.substring(5));
                                if (digit >= 1 && digit <= 4) {
                                    optionButtons[digit - 1].fire();
                                }
                            } catch (NumberFormatException e) {
                                // Ignore
                            }
                        }
                    } else if (event.getCode().isKeypadKey()) {
                        String codeStr = event.getCode().toString();
                        if (codeStr.startsWith("NUMPAD")) {
                            try {
                                int digit = Integer.parseInt(codeStr.substring(6));
                                if (digit >= 1 && digit <= 4) {
                                    optionButtons[digit - 1].fire();
                                }
                            } catch (NumberFormatException e) {
                                // Ignore
                            }
                        }
                    } else if (event.getCode() == KeyCode.ESCAPE) {
                        showPauseMenu();
                    } else if (event.getCode() == KeyCode.SPACE) {
                        replayMedia();
                    }
                });
            }
        });
    }

    /**
     * Shows a hint for the current question
     */
    private void showHint() {
        if (currentQuestionIndex >= currentQuestions.size()) return;

        Question currentQuestion = currentQuestions.get(currentQuestionIndex);
        String explanation = currentQuestion.getExplanation();

        if (explanation != null && !explanation.isEmpty()) {
            Alert hintAlert = new Alert(Alert.AlertType.INFORMATION);
            hintAlert.setTitle("Tlhahisoleseding");
            hintAlert.setHeaderText("Tlhahisoleseding ea Potso");
            hintAlert.setContentText(explanation);
            hintAlert.showAndWait();

            // Disable hint button after use
            if (hintButton != null) {
                hintButton.setDisable(true);
            }
        }
    }

    private void replayMedia() {
        // Implement media replay functionality
        soundManager.playSound(SoundManager.SoundType.BUTTON_CLICK);

        // In a real implementation, this would replay audio/video
        // For now, just show a message
        showTemporaryMessage("🔊 Media e bapaloa hape...", 1);
    }

    /**
     * Shows pause menu
     */
    @FXML
    private void showPauseMenu() {
        soundManager.playSound(SoundManager.SoundType.BUTTON_CLICK);

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Pause Game");
        alert.setHeaderText("Game Paused");
        alert.setContentText("What would you like to do?");

        ButtonType resumeButton = new ButtonType("Resume Game");
        ButtonType restartButton = new ButtonType("Restart Game");
        ButtonType menuButton = new ButtonType("Return to Menu");

        alert.getButtonTypes().setAll(resumeButton, restartButton, menuButton);

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent()) {
            if (result.get() == resumeButton) {
                // Resume game - do nothing
                soundManager.playSound(SoundManager.SoundType.BUTTON_CLICK);
            } else if (result.get() == restartButton) {
                soundManager.playSound(SoundManager.SoundType.BUTTON_CLICK);
                restartGame();
            } else if (result.get() == menuButton) {
                soundManager.playSound(SoundManager.SoundType.BUTTON_CLICK);
                returnToMenu();
            }
        }
    }

    /**
     * Checks the selected answer and updates the game state
     */
    private void checkAnswer(int selectedIndex) {
        // Stop the timer
        stopQuestionTimer();

        // Record time taken for this question
        recordQuestionTime();

        // Disable all buttons
        for (Button btn : optionButtons) {
            btn.setDisable(true);
        }

        Question currentQuestion = currentQuestions.get(currentQuestionIndex);

        // Check if answer is correct
        boolean isCorrect = currentQuestion.isCorrect(selectedIndex);

        // Update question statistics
        if (isCorrect) {
            currentQuestion.recordCorrect();
            soundManager.playPositiveFeedback();
        } else {
            currentQuestion.recordIncorrect();
            soundManager.playNegativeFeedback();
        }

        // Highlight correct and wrong answers
        int correctIndex = currentQuestion.getCorrectAnswer();
        for (int i = 0; i < 4; i++) {
            if (i == correctIndex) {
                optionButtons[i].getStyleClass().add("correct-answer");
                optionButtons[i].setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
            } else if (i == selectedIndex && i != correctIndex) {
                optionButtons[i].getStyleClass().add("wrong-answer");
                optionButtons[i].setStyle("-fx-background-color: #F44336; -fx-text-fill: white;");
            }
        }

        // Calculate points for this question
        int questionPoints = calculateQuestionPoints(isCorrect, selectedIndex, correctIndex);

        // Update game state
        if (isCorrect) {
            correctAnswers++;
            currentStreak++;
            if (currentStreak > maxStreak) {
                maxStreak = currentStreak;
            }

            // Add to score
            score += questionPoints;

            // Show streak if applicable
            if (currentStreak >= STREAK_BONUS_START) {
                showStreakBonus(currentStreak);
            }

            // Record correct answer in session
            if (currentSession != null) {
                int timeTaken = questionTimes.getOrDefault(currentQuestionIndex, 0);
                currentSession.recordAnswer(currentQuestion.getId(), true, timeTaken);
            }
        } else {
            currentStreak = 0;

            // Record incorrect answer in session
            if (currentSession != null) {
                int timeTaken = questionTimes.getOrDefault(currentQuestionIndex, 0);
                currentSession.recordAnswer(currentQuestion.getId(), false, timeTaken);
            }
        }

        // Update displays
        updateScoreDisplay();
        updateStreakDisplay();

        // Enable next button
        nextButton.setDisable(false);

        // Disable hint button
        if (hintButton != null) {
            hintButton.setDisable(true);
        }
    }

    /**
     * Calculates points for a question
     */
    private int calculateQuestionPoints(boolean isCorrect, int selectedIndex, int correctIndex) {
        if (!isCorrect) return 0;

        int points = 10; // Base points for correct answer

        // Time bonus
        Integer timeTaken = questionTimes.get(currentQuestionIndex);
        if (timeTaken != null && timeTaken < TIME_BONUS_THRESHOLD) {
            points += TIME_BONUS_POINTS;
            showTimeBonus();
        }

        // Streak bonus
        if (currentStreak >= STREAK_BONUS_START) {
            int streakBonus = (currentStreak - 2) * 2; // 2 points for 3rd, 4 for 4th, etc.
            points += streakBonus;
        }

        return points;
    }

    /**
     * Shows a bonus message
     */
    private void showBonusMessage(String message) {
        Platform.runLater(() -> {
            // Create a temporary label for the bonus message
            Label bonusLabel = new Label("✨ " + message + " ✨");
            bonusLabel.getStyleClass().add("bonus-message");
            bonusLabel.setStyle("-fx-text-fill: #FFD700; -fx-font-weight: bold; -fx-font-size: 14px;");

            // Add to media container temporarily
            mediaContainer.getChildren().add(bonusLabel);

            // Remove after 2 seconds
            Timeline removeTimer = new Timeline(
                    new KeyFrame(Duration.seconds(2), e -> {
                        mediaContainer.getChildren().remove(bonusLabel);
                    })
            );
            removeTimer.play();
        });
    }

    /**
     * Shows time bonus message
     */
    private void showTimeBonus() {
        showTemporaryMessage("⏱️ +" + TIME_BONUS_POINTS + " bakeng sa potlako!", 2);
    }

    /**
     * Shows streak bonus message
     */
    private void showStreakBonus(int streak) {
        showTemporaryMessage("🔥 Nala ea " + streak + "! +" + ((streak - 2) * 2) + " dintlha!", 2);
    }

    /**
     * Shows temporary message
     */
    private void showTemporaryMessage(String message, int seconds) {
        Platform.runLater(() -> {
            if (bonusLabel != null) {
                bonusLabel.setText(message);
                bonusLabel.setVisible(true);

                Timeline hideTimer = new Timeline(
                        new KeyFrame(Duration.seconds(seconds), e -> {
                            bonusLabel.setVisible(false);
                            bonusLabel.setText("");
                        })
                );
                hideTimer.play();
            }
        });
    }

    /**
     * Updates the score display
     */
    private void updateScoreDisplay() {
        scoreLabel.setText("Dintlha: " + score);
    }

    /**
     * Updates the streak display
     */
    private void updateStreakDisplay() {
        if (streakLabel != null) {
            if (currentStreak > 0) {
                streakLabel.setText("Nala: " + currentStreak);
                streakLabel.setVisible(true);

                // Change color based on streak length
                if (currentStreak >= 5) {
                    streakLabel.setStyle("-fx-text-fill: #FF0000; -fx-font-weight: bold;");
                } else if (currentStreak >= 3) {
                    streakLabel.setStyle("-fx-text-fill: #FF9900; -fx-font-weight: bold;");
                } else {
                    streakLabel.setStyle("-fx-text-fill: #FFFFFF; -fx-font-weight: bold;");
                }
            } else {
                streakLabel.setVisible(false);
            }
        }
    }

    /**
     * Updates the progress display
     */
    private void updateProgress(int index) {
        double progress = (double) (index) / totalQuestions;
        progressBar.setProgress(progress);
        progressLabel.setText(String.format("Potso %d ea %d", index + 1, totalQuestions));
        scoreLabel.setText("Dintlha: " + score);
    }

    /**
     * Loads the next question
     */
    private void loadNextQuestion() {
        soundManager.playSound(SoundManager.SoundType.BUTTON_CLICK);
        loadQuestion(currentQuestionIndex + 1);
    }

    /**
     * Starts the timer for the current question
     */
    private void startQuestionTimer() {
        timeRemaining = QUESTION_TIME_LIMIT;
        timerLabel.setText("Nako: " + timeRemaining + "s");
        timerLabel.getStyleClass().remove("time-warning");

        if (questionTimer != null) {
            questionTimer.stop();
        }

        questionTimer = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> {
                    timeRemaining--;
                    timerLabel.setText("Nako: " + timeRemaining + "s");

                    // Play timer sounds
                    soundManager.playTimerSound(timeRemaining);

                    if (timeRemaining <= 0) {
                        timeUp();
                    } else if (timeRemaining <= 5) {
                        timerLabel.getStyleClass().add("time-warning");
                        timerLabel.setStyle("-fx-text-fill: #FF0000; -fx-font-weight: bold;");
                    }
                })
        );
        questionTimer.setCycleCount(Timeline.INDEFINITE);
        questionTimer.play();
    }

    /**
     * Stops the question timer
     */
    private void stopQuestionTimer() {
        if (questionTimer != null) {
            questionTimer.stop();
        }
        timerLabel.getStyleClass().remove("time-warning");
        timerLabel.setStyle("");
    }

    /**
     * Handles when time runs out
     */
    private void timeUp() {
        stopQuestionTimer();

        // Play time up sound
        soundManager.playSound(SoundManager.SoundType.TIME_WARNING);

        // Disable all buttons
        for (Button btn : optionButtons) {
            btn.setDisable(true);
        }

        // Show time up message
        timerLabel.setText("Nako e felile!");
        timerLabel.setStyle("-fx-text-fill: #FF0000; -fx-font-weight: bold;");

        // Automatically check answer (none selected = -1)
        checkAnswer(-1);
    }

    /**
     * Ends the game and shows results
     */
    private void endGame() {
        /*cleanupMediaPlayer();*/
        stopQuestionTimer();

        // Record time for last question
        recordQuestionTime();

        // Complete the game session
        if (currentSession != null) {
            // Calculate total time taken
            LocalDateTime now = LocalDateTime.now();
            long totalSeconds = java.time.Duration.between(gameStartTime, now).getSeconds();

            // Complete session
            currentSession.completeGame();

            // Update user progress
            if (currentUser != null) {
                currentUser.updateProgress(currentSession);
            }
        }

        // Calculate percentage
        double percentage = (double) correctAnswers / totalQuestions * 100;

        // Add bonuses
        int finalScore = score;

        // Perfect game bonus
        if (correctAnswers == totalQuestions) {
            finalScore += PERFECT_GAME_BONUS;
            showBonusMessage("⭐ Botho bo phethahetseng! +" + PERFECT_GAME_BONUS + " dintlha!");
        }

        // Completion bonus (70% or higher)
        if (percentage >= PASSING_PERCENTAGE) {
            finalScore += COMPLETION_BONUS;
            showBonusMessage("🎯 O fihlile sephetho! +" + COMPLETION_BONUS + " dintlha!");
        }

        // Play appropriate sound
        if (percentage >= PASSING_PERCENTAGE) {
            soundManager.playSound(SoundManager.SoundType.LEVEL_COMPLETE);
        } else {
            soundManager.playSound(SoundManager.SoundType.GAME_OVER);
        }

        // Create result message
        String message = String.format(
                "O fumane dintlha tse %d ho tse %d.\n" +
                        "Phesente: %.1f%%\n" +
                        "Lipotso tse nepahetseng: %d/%d\n" +
                        "Nala e phahameng: %d\n\n" +
                        "%s",
                finalScore, totalQuestions * 10, percentage,
                correctAnswers, totalQuestions, maxStreak,
                percentage >= PASSING_PERCENTAGE ?
                        "Kea u lebohela! U loketse botho bo bohloko! 🎉" :
                        "Ha u a lokela. Ithute hape le hona ho leka hape! 💪"
        );

        // Create custom alert
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Phetho ea Botho");
        alert.setHeaderText("O fetsile botho!");
        alert.setContentText(message);

        // Add custom buttons based on performance
        ButtonType replayButton = new ButtonType("Bapala hape");
        ButtonType menuButton = new ButtonType("Khetha Sebōpeho");

        if (percentage >= PASSING_PERCENTAGE) {
            ButtonType nextButton = new ButtonType("Eya Bothong bo Latelang");
            alert.getButtonTypes().setAll(replayButton, nextButton, menuButton);
        } else {
            alert.getButtonTypes().setAll(replayButton, menuButton);
        }

        // Show alert and handle response
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent()) {
            if (result.get() == replayButton) {
                restartGame();
            } else if (result.get().getText().equals("Eya Bothong bo Latelang")) {
                unlockNextLevel();
            } else if (result.get() == menuButton) {
                returnToMenu();
            }
        }
    }

    /**
     * Restarts the game with the same settings
     */
    private void restartGame() {
        soundManager.playSound(SoundManager.SoundType.BUTTON_CLICK);

        // Reset game state
        resetGameState();

        // Start new session
        startGameSession();

        // Load first question
        loadQuestion(0);
    }

    /**
     * Returns to the main menu
     */
    private void returnToMenu() {
        soundManager.playSound(SoundManager.SoundType.BUTTON_CLICK);

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/sesothogame/views/MainView.fxml"));
            Parent mainView = loader.load();

            Stage stage = (Stage) questionText.getScene().getWindow();

            // Create new scene with CSS
            Scene scene = new Scene(mainView, 1200, 700);
            try {
                scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            } catch (Exception e) {
                System.out.println("CSS file not found for main view");
            }

            stage.setScene(scene);

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error returning to menu: " + e.getMessage());
        }
    }

    /**
     * Unlocks the next level
     */
    private void unlockNextLevel() {
        soundManager.playSound(SoundManager.SoundType.BUTTON_CLICK);

        // Implement your level unlocking logic here
        System.out.println("Unlocking next level for category: " + currentCategory + ", level: " + currentLevel);

        // Update user progress
        if (currentUser != null) {
            // Mark level as completed
            currentUser.updateProgress(currentSession);

            // Save user progress
            currentUser.saveToDatabase();
        }

        // For now, just return to category selection
        returnToCategory();
    }

    // In GameController.java
    private void debugCurrentQuestions() {
        System.out.println("=== DEBUG: Current Questions ===");
        System.out.println("Total questions: " + currentQuestions.size());
        System.out.println("Category: " + currentCategory + ", Level: " + currentLevel);

        for (int i = 0; i < currentQuestions.size(); i++) {
            Question q = currentQuestions.get(i);
            System.out.println("Question " + i + ":");
            System.out.println("  Text: " + q.getQuestionText());
            System.out.println("  Options: " + Arrays.toString(q.getOptions()));
            System.out.println("  Correct: " + q.getCorrectAnswer());
            System.out.println("  Valid: " + validateQuestion(q));
            System.out.println("-------------------");
        }
    }

    /**
     * Returns to category selection
     */
    private void returnToCategory() {
        soundManager.playSound(SoundManager.SoundType.BUTTON_CLICK);

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/sesothogame/views/CategoryView.fxml"));
            Parent categoryView = loader.load();

            // Get controller and pass data
            CategoryController controller = loader.getController();
            if (currentUser != null) {
                controller.setCurrentUser(currentUser);
            }
            controller.setCategoryData(currentCategory, true);

            Stage stage = (Stage) questionText.getScene().getWindow();

            // Create new scene with CSS
            Scene scene = new Scene(categoryView, 1200, 700);
            try {
                scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            } catch (Exception e) {
                System.out.println("CSS file not found for category view");
            }

            stage.setScene(scene);

        } catch (Exception e) {
            e.printStackTrace();
            returnToMenu(); // Fallback to main menu
        }
    }

    /**
     * Validates that a question has all necessary data
     */
    private boolean validateQuestion(Question question) {
        if (question == null) {
            return false;
        }

        String[] options = question.getOptions();
        if (options == null || options.length < 4) {
            return false;
        }

        int correctAnswer = question.getCorrectAnswer();
        if (correctAnswer < 0 || correctAnswer >= options.length) {
            return false;
        }

        if (question.getQuestionText() == null || question.getQuestionText().isEmpty()) {
            return false;
        }

        return true;
    }

    /**
     * Called when the controller is being cleaned up
     */
    public void cleanup() {
        /*cleanupMediaPlayer();*/
        stopQuestionTimer();

        // Clean up managers
        if (mediaLoader != null) {
            mediaLoader.clearCache();
        }

        // Save user progress if game was in progress
        if (currentSession != null && !currentSession.isCompleted() && !currentSession.isAbandoned()) {
            currentSession.abandonGame();
        }
    }

    /**
     * Get current game session
     */
    public GameSession getCurrentSession() {
        return currentSession;
    }

    /**
     * Get current user
     */
    public User getCurrentUser() {
        return currentUser;
    }
}