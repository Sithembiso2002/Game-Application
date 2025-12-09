package com.sesothogame.models;

import com.sesothogame.utils.DatabaseHandler;

import java.time.LocalDateTime;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

/**
 * GameSession model representing a single play session in the Sesotho Learning Game
 */
public class GameSession {
    // Session identification
    private int id;
    private int userId;
    private String sessionCode; // Unique code for session sharing

    // Game configuration
    private String category;
    private String level;
    private int totalQuestions;
    private List<Question> questions;
    private Map<Integer, Boolean> questionResults; // questionId -> isCorrect
    private Map<Integer, Integer> questionTimes; // questionId -> timeTaken in seconds

    // Game state
    private int currentQuestionIndex;
    private int score;
    private int correctAnswers;
    private int incorrectAnswers;
    private int streakCount;
    private int maxStreak;
    private List<Integer> answeredQuestionIds;

    // Timing
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private Duration totalTimeTaken;
    private Map<Integer, Duration> questionStartTimes;

    // Settings
    private boolean hintsEnabled;
    private boolean skipEnabled;
    private int timePerQuestion; // in seconds, 0 for unlimited
    private boolean shuffleQuestions;
    private boolean shuffleOptions;

    // Results and analysis
    private double accuracy;
    private int timeBonus;
    private int streakBonus;
    private int perfectBonus;
    private boolean isPerfectGame;
    private boolean isCompleted;
    private boolean isAbandoned;

    // Multiplayer support (future enhancement)
    private boolean isMultiplayer;
    private List<Integer> opponentIds;
    private int ranking;

    // Power-ups and special features
    private List<String> usedPowerUps;
    private int lifelinesRemaining;
    private boolean fiftyFiftyUsed;
    private boolean skipUsed;
    private boolean extraTimeUsed;

    // Constructors

    /**
     * Create a new game session
     */
    public GameSession(int userId, String category, String level, int totalQuestions) {
        this.id = 0; // Will be set by database
        this.userId = userId;
        this.sessionCode = generateSessionCode();
        this.category = category;
        this.level = level;
        this.totalQuestions = totalQuestions;
        this.questions = new ArrayList<>();
        this.questionResults = new HashMap<>();
        this.questionTimes = new HashMap<>();

        this.currentQuestionIndex = 0;
        this.score = 0;
        this.correctAnswers = 0;
        this.incorrectAnswers = 0;
        this.streakCount = 0;
        this.maxStreak = 0;
        this.answeredQuestionIds = new ArrayList<>();

        this.startedAt = LocalDateTime.now();
        this.completedAt = null;
        this.totalTimeTaken = Duration.ZERO;
        this.questionStartTimes = new HashMap<>();

        // Default settings
        this.hintsEnabled = true;
        this.skipEnabled = true;
        this.timePerQuestion = 30; // 30 seconds default
        this.shuffleQuestions = true;
        this.shuffleOptions = true;

        this.accuracy = 0.0;
        this.timeBonus = 0;
        this.streakBonus = 0;
        this.perfectBonus = 0;
        this.isPerfectGame = false;
        this.isCompleted = false;
        this.isAbandoned = false;

        this.isMultiplayer = false;
        this.opponentIds = new ArrayList<>();
        this.ranking = 1;

        this.usedPowerUps = new ArrayList<>();
        this.lifelinesRemaining = 3; // Default 3 lifelines
        this.fiftyFiftyUsed = false;
        this.skipUsed = false;
        this.extraTimeUsed = false;
    }

    /**
     * Create a game session from database
     */
    public GameSession(int id, int userId, String category, String level,
                       int totalQuestions, LocalDateTime startedAt) {
        this(userId, category, level, totalQuestions);
        this.id = id;
        this.startedAt = startedAt;
        this.sessionCode = generateSessionCode();
    }

    // Getters and setters

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getSessionCode() { return sessionCode; }
    public void setSessionCode(String sessionCode) { this.sessionCode = sessionCode; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public int getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(int totalQuestions) { this.totalQuestions = totalQuestions; }

    public List<Question> getQuestions() { return new ArrayList<>(questions); }
    public void setQuestions(List<Question> questions) {
        this.questions = new ArrayList<>(questions);
        if (shuffleQuestions) {
            Collections.shuffle(this.questions);
        }
    }

    public int getCurrentQuestionIndex() { return currentQuestionIndex; }
    public void setCurrentQuestionIndex(int currentQuestionIndex) {
        this.currentQuestionIndex = currentQuestionIndex;
    }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public int getCorrectAnswers() { return correctAnswers; }
    public void setCorrectAnswers(int correctAnswers) { this.correctAnswers = correctAnswers; }

    public int getIncorrectAnswers() { return incorrectAnswers; }
    public void setIncorrectAnswers(int incorrectAnswers) { this.incorrectAnswers = incorrectAnswers; }

    public int getStreakCount() { return streakCount; }
    public void setStreakCount(int streakCount) { this.streakCount = streakCount; }

    public int getMaxStreak() { return maxStreak; }
    public void setMaxStreak(int maxStreak) { this.maxStreak = maxStreak; }

    public List<Integer> getAnsweredQuestionIds() { return new ArrayList<>(answeredQuestionIds); }

    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    public Duration getTotalTimeTaken() { return totalTimeTaken; }
    public void setTotalTimeTaken(Duration totalTimeTaken) { this.totalTimeTaken = totalTimeTaken; }

    public boolean isHintsEnabled() { return hintsEnabled; }
    public void setHintsEnabled(boolean hintsEnabled) { this.hintsEnabled = hintsEnabled; }

    public boolean isSkipEnabled() { return skipEnabled; }
    public void setSkipEnabled(boolean skipEnabled) { this.skipEnabled = skipEnabled; }

    public int getTimePerQuestion() { return timePerQuestion; }
    public void setTimePerQuestion(int timePerQuestion) { this.timePerQuestion = timePerQuestion; }

    public boolean isShuffleQuestions() { return shuffleQuestions; }
    public void setShuffleQuestions(boolean shuffleQuestions) { this.shuffleQuestions = shuffleQuestions; }

    public boolean isShuffleOptions() { return shuffleOptions; }
    public void setShuffleOptions(boolean shuffleOptions) { this.shuffleOptions = shuffleOptions; }

    public double getAccuracy() { return accuracy; }
    public void setAccuracy(double accuracy) { this.accuracy = accuracy; }

    public int getTimeBonus() { return timeBonus; }
    public void setTimeBonus(int timeBonus) { this.timeBonus = timeBonus; }

    public int getStreakBonus() { return streakBonus; }
    public void setStreakBonus(int streakBonus) { this.streakBonus = streakBonus; }

    public int getPerfectBonus() { return perfectBonus; }
    public void setPerfectBonus(int perfectBonus) { this.perfectBonus = perfectBonus; }

    public boolean isPerfectGame() { return isPerfectGame; }
    public void setPerfectGame(boolean perfectGame) { isPerfectGame = perfectGame; }

    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }

    public boolean isAbandoned() { return isAbandoned; }
    public void setAbandoned(boolean abandoned) { isAbandoned = abandoned; }

    public boolean isMultiplayer() { return isMultiplayer; }
    public void setMultiplayer(boolean multiplayer) { isMultiplayer = multiplayer; }

    public List<Integer> getOpponentIds() { return new ArrayList<>(opponentIds); }
    public void setOpponentIds(List<Integer> opponentIds) { this.opponentIds = new ArrayList<>(opponentIds); }

    public int getRanking() { return ranking; }
    public void setRanking(int ranking) { this.ranking = ranking; }

    public List<String> getUsedPowerUps() { return new ArrayList<>(usedPowerUps); }

    public int getLifelinesRemaining() { return lifelinesRemaining; }
    public void setLifelinesRemaining(int lifelinesRemaining) { this.lifelinesRemaining = lifelinesRemaining; }

    public boolean isFiftyFiftyUsed() { return fiftyFiftyUsed; }
    public void setFiftyFiftyUsed(boolean fiftyFiftyUsed) { this.fiftyFiftyUsed = fiftyFiftyUsed; }

    public boolean isSkipUsed() { return skipUsed; }
    public void setSkipUsed(boolean skipUsed) { this.skipUsed = skipUsed; }

    public boolean isExtraTimeUsed() { return extraTimeUsed; }
    public void setExtraTimeUsed(boolean extraTimeUsed) { this.extraTimeUsed = extraTimeUsed; }

    // Business logic methods

    /**
     * Start timing for a question
     */
    public void startQuestionTimer(int questionId) {
        questionStartTimes.put(questionId, Duration.between(startedAt, LocalDateTime.now()));
    }

    /**
     * Record answer for a question
     */
    public void recordAnswer(int questionId, boolean isCorrect, int timeTaken) {
        questionResults.put(questionId, isCorrect);
        questionTimes.put(questionId, timeTaken);
        answeredQuestionIds.add(questionId);

        if (isCorrect) {
            correctAnswers++;
            streakCount++;
            if (streakCount > maxStreak) {
                maxStreak = streakCount;
            }
            // Base score for correct answer
            score += 10;
            // Time bonus for quick answers
            if (timeTaken < 10) {
                score += 5;
                timeBonus += 5;
            } else if (timeTaken < 20) {
                score += 3;
                timeBonus += 3;
            }
            // Streak bonus
            if (streakCount >= 3) {
                int streakPoints = (streakCount - 2) * 2; // 2 points for 3rd, 4 for 4th, etc.
                score += streakPoints;
                streakBonus += streakPoints;
            }
        } else {
            incorrectAnswers++;
            streakCount = 0;
        }

        // Update accuracy
        updateAccuracy();

        // Move to next question
        currentQuestionIndex++;
    }

    /**
     * Skip current question
     */
    public boolean skipQuestion() {
        if (!skipEnabled || skipUsed || lifelinesRemaining <= 0) {
            return false;
        }

        skipUsed = true;
        lifelinesRemaining--;
        usedPowerUps.add("skip");
        currentQuestionIndex++;

        return true;
    }

    /**
     * Use 50/50 lifeline
     */
    public boolean useFiftyFifty() {
        if (fiftyFiftyUsed || lifelinesRemaining <= 0) {
            return false;
        }

        fiftyFiftyUsed = true;
        lifelinesRemaining--;
        usedPowerUps.add("50/50");

        return true;
    }

    /**
     * Use extra time lifeline
     */
    public boolean useExtraTime() {
        if (extraTimeUsed || lifelinesRemaining <= 0) {
            return false;
        }

        extraTimeUsed = true;
        lifelinesRemaining--;
        timePerQuestion += 15; // Add 15 seconds
        usedPowerUps.add("extra_time");

        return true;
    }

    /**
     * Get incorrect options for 50/50
     */
    public String[] getFiftyFiftyOptions(Question question) {
        if (!fiftyFiftyUsed) {
            return null;
        }

        List<String> allOptions = Arrays.asList(question.getOptions());
        List<String> incorrectOptions = Arrays.asList(question.getIncorrectOptions());

        // Randomly select 2 incorrect options to remove
        Collections.shuffle(incorrectOptions);
        List<String> remainingOptions = new ArrayList<>();

        // Always keep the correct answer
        remainingOptions.add(question.getCorrectAnswerText());

        // Keep one incorrect option (for 50/50 effect)
        if (!incorrectOptions.isEmpty()) {
            remainingOptions.add(incorrectOptions.get(0));
        }

        return remainingOptions.toArray(new String[0]);
    }

    /**
     * Complete the game session
     */
    public void completeGame() {
        this.completedAt = LocalDateTime.now();
        this.totalTimeTaken = Duration.between(startedAt, completedAt);
        this.isCompleted = true;

        // Calculate final statistics
        updateAccuracy();

        // Perfect game bonus
        if (correctAnswers == totalQuestions && totalQuestions > 0) {
            isPerfectGame = true;
            perfectBonus = 50;
            score += perfectBonus;
        }

        // Completion bonus
        if (correctAnswers >= totalQuestions * 0.7) { // 70% or higher
            score += 20;
        }

        // Record session in database
        saveToDatabase();
    }

    /**
     * Abandon the game session
     */
    public void abandonGame() {
        this.completedAt = LocalDateTime.now();
        this.totalTimeTaken = Duration.between(startedAt, completedAt);
        this.isAbandoned = true;
        saveToDatabase();
    }

    /**
     * Get current question
     */
    public Question getCurrentQuestion() {
        if (currentQuestionIndex >= 0 && currentQuestionIndex < questions.size()) {
            return questions.get(currentQuestionIndex);
        }
        return null;
    }

    /**
     * Check if game is finished
     */
    public boolean isFinished() {
        return currentQuestionIndex >= totalQuestions || isCompleted || isAbandoned;
    }

    /**
     * Get progress percentage
     */
    public double getProgressPercentage() {
        if (totalQuestions == 0) return 0.0;
        return (double) currentQuestionIndex / totalQuestions * 100.0;
    }

    /**
     * Get average time per question
     */
    public double getAverageTimePerQuestion() {
        if (questionTimes.isEmpty()) return 0.0;
        return questionTimes.values().stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0.0);
    }

    /**
     * Get question accuracy
     */
    public double getQuestionAccuracy(int questionId) {
        Boolean result = questionResults.get(questionId);
        return result != null && result ? 100.0 : 0.0;
    }

    /**
     * Get detailed session statistics
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("score", score);
        stats.put("correctAnswers", correctAnswers);
        stats.put("incorrectAnswers", incorrectAnswers);
        stats.put("accuracy", accuracy);
        stats.put("maxStreak", maxStreak);
        stats.put("timeBonus", timeBonus);
        stats.put("streakBonus", streakBonus);
        stats.put("perfectBonus", perfectBonus);
        stats.put("totalTimeTaken", totalTimeTaken.getSeconds());
        stats.put("averageTimePerQuestion", getAverageTimePerQuestion());
        stats.put("isPerfectGame", isPerfectGame);
        stats.put("lifelinesRemaining", lifelinesRemaining);
        stats.put("powerUpsUsed", usedPowerUps.size());

        return stats;
    }

    /**
     * Get session summary for display
     */
    public String getSummary() {
        return String.format(
                "Game Session Summary:\n" +
                        "Category: %s\n" +
                        "Level: %s\n" +
                        "Score: %d\n" +
                        "Correct: %d/%d (%.1f%%)\n" +
                        "Time: %d seconds\n" +
                        "Streak: %d\n" +
                        "Bonuses: Time=%d, Streak=%d, Perfect=%d\n" +
                        "Status: %s",
                category, level, score, correctAnswers, totalQuestions, accuracy,
                totalTimeTaken.getSeconds(), maxStreak,
                timeBonus, streakBonus, perfectBonus,
                isPerfectGame ? "Perfect Game! 🎉" : isCompleted ? "Completed" : "In Progress"
        );
    }

    /**
     * Convert session to JSON for saving
     */
    public String toJson() {
        // Simple JSON representation
        return String.format(
                "{\"id\":%d,\"userId\":%d,\"category\":\"%s\",\"level\":\"%s\"," +
                        "\"score\":%d,\"correct\":%d,\"total\":%d,\"accuracy\":%.1f," +
                        "\"timeTaken\":%d,\"completed\":%b,\"perfect\":%b}",
                id, userId, category, level, score, correctAnswers, totalQuestions,
                accuracy, totalTimeTaken.getSeconds(), isCompleted, isPerfectGame
        );
    }

    /**
     * Generate a unique session code
     */
    private String generateSessionCode() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /**
     * Update accuracy calculation
     */
    private void updateAccuracy() {
        int totalAnswered = correctAnswers + incorrectAnswers;
        if (totalAnswered > 0) {
            accuracy = (double) correctAnswers / totalAnswered * 100.0;
        }
    }

    /**
     * Save session to database
     */
    private void saveToDatabase() {
        try {
            // Use DatabaseHandler to save session
            DatabaseHandler db = DatabaseHandler.getInstance();
            Map<String, Object> sessionData = new HashMap<>();

            sessionData.put("user_id", userId);
            sessionData.put("category", category);
            sessionData.put("level", level);
            sessionData.put("score", score);
            sessionData.put("total_questions", totalQuestions);
            sessionData.put("correct_answers", correctAnswers);
            sessionData.put("time_taken", totalTimeTaken.getSeconds());
            sessionData.put("started_at", startedAt.toString());
            sessionData.put("completed_at", completedAt != null ? completedAt.toString() : null);
            sessionData.put("is_completed", isCompleted);
            sessionData.put("is_abandoned", isAbandoned);
            sessionData.put("session_code", sessionCode);

            // Convert questions and answers to JSON
            String questionsJson = convertQuestionsToJson();
            sessionData.put("questions_answered", questionsJson);

            // Save to database
            if (id == 0) {
                // Insert new session
                // int newId = db.insertGameSession(sessionData);
                // this.id = newId;
            } else {
                // Update existing session
                // db.updateGameSession(id, sessionData);
            }

            // Update user progress
            updateUserProgress();

        } catch (Exception e) {
            System.err.println("Error saving game session: " + e.getMessage());
        }
    }

    /**
     * Convert questions and answers to JSON
     */
    private String convertQuestionsToJson() {
        List<Map<String, Object>> questionData = new ArrayList<>();

        for (Question question : questions) {
            Map<String, Object> qData = new HashMap<>();
            qData.put("id", question.getId());
            qData.put("question", question.getQuestionText());
            qData.put("correct", question.getCorrectAnswer());
            qData.put("user_answer", questionResults.getOrDefault(question.getId(), false));
            qData.put("time_taken", questionTimes.getOrDefault(question.getId(), 0));
            questionData.add(qData);
        }

        // Simple JSON conversion
        return questionData.toString();
    }

    /**
     * Update user progress based on session results
     */
    private void updateUserProgress() {
        if (userId > 0 && isCompleted && !isAbandoned) {
            try {
                // Get user from database
                // User user = DatabaseHandler.getInstance().getUserById(userId);
                // if (user != null) {
                //     user.updateProgress(category, level, score, correctAnswers, totalQuestions,
                //                        (int) totalTimeTaken.getSeconds());
                //     // Save user progress
                //     DatabaseHandler.getInstance().updateUser(user);
                // }
            } catch (Exception e) {
                System.err.println("Error updating user progress: " + e.getMessage());
            }
        }
    }

    // Factory methods

    /**
     * Create a quick practice session
     */
    public static GameSession createPracticeSession(int userId, String category) {
        GameSession session = new GameSession(userId, category, "easy", 5);
        session.setHintsEnabled(true);
        session.setSkipEnabled(true);
        session.setTimePerQuestion(0); // No time limit for practice
        return session;
    }

    /**
     * Create a timed challenge session
     */
    public static GameSession createTimedChallenge(int userId, String category, String level) {
        GameSession session = new GameSession(userId, category, level, 10);
        session.setHintsEnabled(false);
        session.setSkipEnabled(false);
        session.setTimePerQuestion(15); // 15 seconds per question
        return session;
    }

    /**
     * Create a marathon session
     */
    public static GameSession createMarathonSession(int userId) {
        GameSession session = new GameSession(userId, "mixed", "mixed", 20);
        session.setHintsEnabled(true);
        session.setSkipEnabled(true);
        session.setTimePerQuestion(30);
        session.setShuffleQuestions(true);
        session.setShuffleOptions(true);
        return session;
    }

    @Override
    public String toString() {
        return String.format(
                "GameSession[code=%s, category=%s, level=%s, score=%d, progress=%d/%d, status=%s]",
                sessionCode, category, level, score, currentQuestionIndex, totalQuestions,
                isCompleted ? "Completed" : isAbandoned ? "Abandoned" : "In Progress"
        );
    }
}