package com.sesothogame.models;

import com.sesothogame.utils.DatabaseHandler;
import java.time.LocalDateTime;
import java.util.*;

/**
 * User model representing a player in the Sesotho Learning Game
 */
public class User {
    // User properties
    private int id;
    private String username;
    private String email;
    private String displayName;
    private String passwordHash;
    private String avatarPath;

    // Game statistics
    private int totalScore;
    private int totalGamesPlayed;
    private int gamesWon;
    private int currentStreak;
    private int maxStreak;

    // Progress tracking
    private Map<String, CategoryProgress> categoryProgress;
    private Set<String> unlockedAchievements;
    private List<String> completedLevels;

    // Settings
    private UserSettings settings;

    // Account status
    private boolean isActive;
    private LocalDateTime lastLogin;
    private LocalDateTime createdAt;
    private LocalDateTime lastUpdated;

    // Session data (not persisted)
    private transient String sessionToken;
    private transient LocalDateTime tokenExpiry;
    private transient GameSession currentGameSession;

    /**
     * Inner class for user settings
     */
    public static class UserSettings {
        private boolean soundEnabled = true;
        private boolean musicEnabled = true;
        private boolean voiceEnabled = true;
        private double soundVolume = 1.0;
        private double musicVolume = 0.7;
        private double voiceVolume = 1.0;
        private String language = "st"; // Sesotho language code
        private boolean showHints = true;
        private boolean darkMode = false;
        private int fontSize = 14;
        private boolean autoPlayMedia = true;
        private boolean showTimer = true;
        private boolean confirmExit = true;

        // Getters and setters
        public boolean isSoundEnabled() { return soundEnabled; }
        public void setSoundEnabled(boolean soundEnabled) { this.soundEnabled = soundEnabled; }

        public boolean isMusicEnabled() { return musicEnabled; }
        public void setMusicEnabled(boolean musicEnabled) { this.musicEnabled = musicEnabled; }

        public boolean isVoiceEnabled() { return voiceEnabled; }
        public void setVoiceEnabled(boolean voiceEnabled) { this.voiceEnabled = voiceEnabled; }

        public double getSoundVolume() { return soundVolume; }
        public void setSoundVolume(double soundVolume) { this.soundVolume = soundVolume; }

        public double getMusicVolume() { return musicVolume; }
        public void setMusicVolume(double musicVolume) { this.musicVolume = musicVolume; }

        public double getVoiceVolume() { return voiceVolume; }
        public void setVoiceVolume(double voiceVolume) { this.voiceVolume = voiceVolume; }

        public String getLanguage() { return language; }
        public void setLanguage(String language) { this.language = language; }

        public boolean isShowHints() { return showHints; }
        public void setShowHints(boolean showHints) { this.showHints = showHints; }

        public boolean isDarkMode() { return darkMode; }
        public void setDarkMode(boolean darkMode) { this.darkMode = darkMode; }

        public int getFontSize() { return fontSize; }
        public void setFontSize(int fontSize) { this.fontSize = fontSize; }

        public boolean isAutoPlayMedia() { return autoPlayMedia; }
        public void setAutoPlayMedia(boolean autoPlayMedia) { this.autoPlayMedia = autoPlayMedia; }

        public boolean isShowTimer() { return showTimer; }
        public void setShowTimer(boolean showTimer) { this.showTimer = showTimer; }

        public boolean isConfirmExit() { return confirmExit; }
        public void setConfirmExit(boolean confirmExit) { this.confirmExit = confirmExit; }

        @Override
        public String toString() {
            return String.format(
                    "Settings[sound=%b, music=%b, voice=%b, lang=%s, dark=%b, autoPlay=%b]",
                    soundEnabled, musicEnabled, voiceEnabled, language, darkMode, autoPlayMedia
            );
        }
    }

    /**
     * Inner class for category progress
     */
    public static class CategoryProgress {
        private String categoryName;
        private Map<String, LevelProgress> levelProgress;
        private int totalQuestionsAttempted;
        private int totalQuestionsCorrect;

        public CategoryProgress(String categoryName) {
            this.categoryName = categoryName;
            this.levelProgress = new HashMap<>();
            this.totalQuestionsAttempted = 0;
            this.totalQuestionsCorrect = 0;
            initializeLevels();
        }

        private void initializeLevels() {
            levelProgress.put("easy", new LevelProgress());
            levelProgress.put("medium", new LevelProgress());
            levelProgress.put("hard", new LevelProgress());
        }

        public LevelProgress getLevelProgress(String level) {
            return levelProgress.getOrDefault(level, new LevelProgress());
        }

        public void updateLevelProgress(String level, int score, boolean completed, int questionsCorrect, int questionsTotal) {
            LevelProgress progress = levelProgress.get(level);
            if (progress != null) {
                if (completed) {
                    progress.setCompleted(true);
                    progress.setTimesCompleted(progress.getTimesCompleted() + 1);
                }
                if (score > progress.getHighScore()) {
                    progress.setHighScore(score);
                }
                progress.setTotalAttempts(progress.getTotalAttempts() + 1);
                progress.updateAccuracy(questionsCorrect, questionsTotal);

                // Update category totals
                this.totalQuestionsAttempted += questionsTotal;
                this.totalQuestionsCorrect += questionsCorrect;
            }
        }

        public boolean isLevelUnlocked(String level) {
            LevelProgress progress = levelProgress.get(level);
            if (progress == null) return false;

            // Easy is always unlocked
            if ("easy".equals(level)) return true;

            // Medium requires easy completion or 70%+ accuracy
            if ("medium".equals(level)) {
                LevelProgress easyProgress = levelProgress.get("easy");
                return easyProgress != null && (easyProgress.isCompleted() || easyProgress.getAccuracy() >= 70.0);
            }

            // Hard requires medium completion or 80%+ accuracy
            if ("hard".equals(level)) {
                LevelProgress mediumProgress = levelProgress.get("medium");
                return mediumProgress != null && (mediumProgress.isCompleted() || mediumProgress.getAccuracy() >= 80.0);
            }

            return false;
        }

        public double getCategoryMastery() {
            int completedLevels = 0;
            for (LevelProgress progress : levelProgress.values()) {
                if (progress.isCompleted()) {
                    completedLevels++;
                }
            }
            return (completedLevels / 3.0) * 100.0; // 3 levels per category
        }

        public double getCategoryAccuracy() {
            if (totalQuestionsAttempted == 0) return 0.0;
            return (double) totalQuestionsCorrect / totalQuestionsAttempted * 100.0;
        }

        public int getTotalQuestionsAttempted() { return totalQuestionsAttempted; }
        public int getTotalQuestionsCorrect() { return totalQuestionsCorrect; }

        @Override
        public String toString() {
            return String.format(
                    "CategoryProgress[name=%s, mastery=%.1f%%, accuracy=%.1f%%, levels=%d]",
                    categoryName, getCategoryMastery(), getCategoryAccuracy(), levelProgress.size()
            );
        }
    }

    /**
     * Inner class for level progress
     */
    public static class LevelProgress {
        private int highScore;
        private int totalAttempts;
        private int timesCompleted;
        private int bestTime; // in seconds
        private double accuracy; // percentage
        private boolean isCompleted;
        private LocalDateTime lastPlayed;
        private List<Integer> recentScores;

        public LevelProgress() {
            this.highScore = 0;
            this.totalAttempts = 0;
            this.timesCompleted = 0;
            this.bestTime = Integer.MAX_VALUE;
            this.accuracy = 0.0;
            this.isCompleted = false;
            this.lastPlayed = null;
            this.recentScores = new ArrayList<>();
        }

        // Getters and setters
        public int getHighScore() { return highScore; }
        public void setHighScore(int highScore) { this.highScore = highScore; }

        public int getTotalAttempts() { return totalAttempts; }
        public void setTotalAttempts(int totalAttempts) { this.totalAttempts = totalAttempts; }

        public int getTimesCompleted() { return timesCompleted; }
        public void setTimesCompleted(int timesCompleted) { this.timesCompleted = timesCompleted; }

        public int getBestTime() { return bestTime == Integer.MAX_VALUE ? 0 : bestTime; }
        public void setBestTime(int bestTime) {
            if (bestTime < this.bestTime) {
                this.bestTime = bestTime;
            }
        }

        public double getAccuracy() { return accuracy; }
        public void setAccuracy(double accuracy) { this.accuracy = accuracy; }

        public boolean isCompleted() { return isCompleted; }
        public void setCompleted(boolean completed) { isCompleted = completed; }

        public LocalDateTime getLastPlayed() { return lastPlayed; }
        public void setLastPlayed(LocalDateTime lastPlayed) { this.lastPlayed = lastPlayed; }

        public List<Integer> getRecentScores() { return new ArrayList<>(recentScores); }
        public void addRecentScore(int score) {
            recentScores.add(score);
            // Keep only last 10 scores
            if (recentScores.size() > 10) {
                recentScores.remove(0);
            }
        }

        public double getAverageRecentScore() {
            if (recentScores.isEmpty()) return 0.0;
            return recentScores.stream().mapToInt(Integer::intValue).average().orElse(0.0);
        }

        public void updateAccuracy(int correct, int total) {
            if (total > 0) {
                this.accuracy = (double) correct / total * 100.0;
            }
        }

        @Override
        public String toString() {
            return String.format(
                    "LevelProgress[score=%d, attempts=%d, completed=%b, accuracy=%.1f%%, bestTime=%d]",
                    highScore, totalAttempts, isCompleted, accuracy, getBestTime()
            );
        }
    }

    /**
     * Achievement system
     */
    public enum Achievement {
        FIRST_GAME("Game ea Pele", "Play your first game", 10, "🎮"),
        PERFECT_SCORE("Dintlha tsohle", "Get a perfect score in any level", 50, "⭐"),
        STREAK_5("Nala ea 5", "Win 5 games in a row", 25, "🔥"),
        CATEGORY_MASTER("Mong'a Sebōpeho", "Complete all levels in a category", 100, "👑"),
        SPEED_DEMON("Motsamaisi ka Potlako", "Complete a game in under 2 minutes", 30, "⚡"),
        DILIGENT_LEARNER("Motho ea ithutang", "Play 50 games total", 75, "📚"),
        SESOTHO_EXPERT("Sesotho Expert", "Achieve 90%+ accuracy in all categories", 200, "🏆"),
        DAILY_PLAYER("Mosebeletsi oa Letsatsi", "Play for 7 consecutive days", 50, "📅"),
        QUESTION_MASTER("Setsibi sa Lipotso", "Answer 100 questions correctly", 100, "💡"),
        FAST_THINKER("Monaheng", "Answer 10 questions in under 5 seconds each", 40, "⏱️");

        private final String name;
        private final String description;
        private final int points;
        private final String emoji;

        Achievement(String name, String description, int points, String emoji) {
            this.name = name;
            this.description = description;
            this.points = points;
            this.emoji = emoji;
        }

        public String getName() { return name; }
        public String getDescription() { return description; }
        public int getPoints() { return points; }
        public String getEmoji() { return emoji; }

        public String getDisplayText() {
            return String.format("%s %s - %s", emoji, name, description);
        }
    }

    // Constructors
    public User() {
        this.categoryProgress = new HashMap<>();
        this.unlockedAchievements = new HashSet<>();
        this.completedLevels = new ArrayList<>();
        this.settings = new UserSettings();
        this.isActive = true;
        this.createdAt = LocalDateTime.now();
        this.lastUpdated = LocalDateTime.now();
        initializeDefaultProgress();
    }

    public User(String username, String email, String displayName) {
        this();
        this.username = username;
        this.email = email;
        this.displayName = displayName;
        this.avatarPath = generateDefaultAvatar(username);
    }

    public User(int id, String username, String email, String displayName,
                String passwordHash, String avatarPath, int totalScore,
                int totalGamesPlayed, int gamesWon, LocalDateTime createdAt) {
        this();
        this.id = id;
        this.username = username;
        this.email = email;
        this.displayName = displayName;
        this.passwordHash = passwordHash;
        this.avatarPath = avatarPath;
        this.totalScore = totalScore;
        this.totalGamesPlayed = totalGamesPlayed;
        this.gamesWon = gamesWon;
        this.createdAt = createdAt;
    }

    private void initializeDefaultProgress() {
        // Initialize progress for all categories
        String[] categories = {"lilotho", "lipapali", "maele"};
        for (String category : categories) {
            categoryProgress.put(category, new CategoryProgress(category));
        }
    }

    private String generateDefaultAvatar(String username) {
        // Generate a simple color-based avatar
        int hash = username.hashCode();
        String[] colors = {"#3498db", "#2ecc71", "#e74c3c", "#f39c12", "#9b59b6", "#1abc9c"};
        String color = colors[Math.abs(hash) % colors.length];
        return String.format("/com/sesothogame/avatars/default/%s.png", color.substring(1));
    }

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; this.lastUpdated = LocalDateTime.now(); }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; this.lastUpdated = LocalDateTime.now(); }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; this.lastUpdated = LocalDateTime.now(); }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; this.lastUpdated = LocalDateTime.now(); }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; this.lastUpdated = LocalDateTime.now(); }

    public String getAvatarPath() { return avatarPath != null ? avatarPath : "/resources/images/i1.jpg"; }
    public void setAvatarPath(String avatarPath) { this.avatarPath = avatarPath; this.lastUpdated = LocalDateTime.now(); }

    public int getTotalScore() { return totalScore; }
    public void setTotalScore(int totalScore) { this.totalScore = totalScore; this.lastUpdated = LocalDateTime.now(); }

    public int getTotalGamesPlayed() { return totalGamesPlayed; }
    public void setTotalGamesPlayed(int totalGamesPlayed) { this.totalGamesPlayed = totalGamesPlayed; this.lastUpdated = LocalDateTime.now(); }

    public int getGamesWon() { return gamesWon; }
    public void setGamesWon(int gamesWon) { this.gamesWon = gamesWon; this.lastUpdated = LocalDateTime.now(); }

    public int getCurrentStreak() { return currentStreak; }
    public void setCurrentStreak(int currentStreak) { this.currentStreak = currentStreak; this.lastUpdated = LocalDateTime.now(); }

    public int getMaxStreak() { return maxStreak; }
    public void setMaxStreak(int maxStreak) { this.maxStreak = maxStreak; this.lastUpdated = LocalDateTime.now(); }

    public Map<String, CategoryProgress> getCategoryProgress() { return new HashMap<>(categoryProgress); }
    public void setCategoryProgress(Map<String, CategoryProgress> categoryProgress) {
        this.categoryProgress = new HashMap<>(categoryProgress);
        this.lastUpdated = LocalDateTime.now();
    }

    public Set<String> getUnlockedAchievements() { return new HashSet<>(unlockedAchievements); }
    public void setUnlockedAchievements(Set<String> unlockedAchievements) {
        this.unlockedAchievements = new HashSet<>(unlockedAchievements);
        this.lastUpdated = LocalDateTime.now();
    }

    public List<String> getCompletedLevels() { return new ArrayList<>(completedLevels); }
    public void setCompletedLevels(List<String> completedLevels) {
        this.completedLevels = new ArrayList<>(completedLevels);
        this.lastUpdated = LocalDateTime.now();
    }

    public UserSettings getSettings() { return settings; }
    public void setSettings(UserSettings settings) { this.settings = settings; this.lastUpdated = LocalDateTime.now(); }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; this.lastUpdated = LocalDateTime.now(); }

    public LocalDateTime getLastLogin() { return lastLogin; }
    public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; this.lastUpdated = LocalDateTime.now(); }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; this.lastUpdated = LocalDateTime.now(); }

    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }

    public String getSessionToken() { return sessionToken; }
    public void setSessionToken(String sessionToken) { this.sessionToken = sessionToken; }

    public LocalDateTime getTokenExpiry() { return tokenExpiry; }
    public void setTokenExpiry(LocalDateTime tokenExpiry) { this.tokenExpiry = tokenExpiry; }

    public GameSession getCurrentGameSession() { return currentGameSession; }
    public void setCurrentGameSession(GameSession currentGameSession) { this.currentGameSession = currentGameSession; }

    // Business logic methods

    /**
     * Update user progress after a game
     */
    public void updateProgress(GameSession session) {
        if (session == null || !session.isCompleted()) return;

        String category = session.getCategory();
        String level = session.getLevel();
        int score = session.getScore();
        int correct = session.getCorrectAnswers();
        int total = session.getTotalQuestions();
        int timeTaken = (int) session.getTotalTimeTaken().getSeconds();

        // Update category progress
        CategoryProgress catProgress = categoryProgress.get(category);
        if (catProgress != null) {
            boolean completed = score >= 70; // Assuming 70% is passing
            catProgress.updateLevelProgress(level, score, completed, correct, total);

            // Update level progress
            LevelProgress levelProgress = catProgress.getLevelProgress(level);
            levelProgress.setBestTime(timeTaken);
            levelProgress.setLastPlayed(LocalDateTime.now());
            levelProgress.addRecentScore(score);

            if (completed && !completedLevels.contains(category + "_" + level)) {
                completedLevels.add(category + "_" + level);
            }
        }

        // Update overall statistics
        totalGamesPlayed++;
        totalScore += score;

        if (score >= 70) { // Game won
            gamesWon++;
            currentStreak++;
            if (currentStreak > maxStreak) {
                maxStreak = currentStreak;
            }
        } else {
            currentStreak = 0;
        }

        // Check for achievements
        checkAchievements(session);

        // Update last updated timestamp
        lastUpdated = LocalDateTime.now();

        // Save to database
        saveToDatabase();
    }

    /**
     * Check and unlock achievements based on session
     */
    private void checkAchievements(GameSession session) {
        // First game achievement
        if (totalGamesPlayed == 1 && !hasAchievement(Achievement.FIRST_GAME)) {
            unlockAchievement(Achievement.FIRST_GAME);
        }

        // Streak achievement
        if (currentStreak >= 5 && !hasAchievement(Achievement.STREAK_5)) {
            unlockAchievement(Achievement.STREAK_5);
        }

        // Diligent learner
        if (totalGamesPlayed >= 50 && !hasAchievement(Achievement.DILIGENT_LEARNER)) {
            unlockAchievement(Achievement.DILIGENT_LEARNER);
        }

        // Perfect score achievement
        if (session.isPerfectGame() && !hasAchievement(Achievement.PERFECT_SCORE)) {
            unlockAchievement(Achievement.PERFECT_SCORE);
        }

        // Speed demon achievement
        if (session.getTotalTimeTaken().getSeconds() < 120 && !hasAchievement(Achievement.SPEED_DEMON)) {
            unlockAchievement(Achievement.SPEED_DEMON);
        }

        // Fast thinker achievement (check session for quick answers)
        if (session.getAverageTimePerQuestion() < 5.0 && !hasAchievement(Achievement.FAST_THINKER)) {
            unlockAchievement(Achievement.FAST_THINKER);
        }

        // Check for category mastery
        for (Map.Entry<String, CategoryProgress> entry : categoryProgress.entrySet()) {
            if (entry.getValue().getCategoryMastery() == 100.0) {
                if (!hasAchievement(Achievement.CATEGORY_MASTER)) {
                    unlockAchievement(Achievement.CATEGORY_MASTER);
                }
            }
        }

        // Check for Sesotho Expert (90%+ accuracy in all categories)
        boolean allCategoriesExpert = true;
        for (CategoryProgress progress : categoryProgress.values()) {
            if (progress.getCategoryAccuracy() < 90.0) {
                allCategoriesExpert = false;
                break;
            }
        }
        if (allCategoriesExpert && !hasAchievement(Achievement.SESOTHO_EXPERT)) {
            unlockAchievement(Achievement.SESOTHO_EXPERT);
        }

        // Question Master achievement
        int totalQuestionsCorrect = categoryProgress.values().stream()
                .mapToInt(CategoryProgress::getTotalQuestionsCorrect)
                .sum();
        if (totalQuestionsCorrect >= 100 && !hasAchievement(Achievement.QUESTION_MASTER)) {
            unlockAchievement(Achievement.QUESTION_MASTER);
        }
    }

    /**
     * Check if user has an achievement
     */
    public boolean hasAchievement(Achievement achievement) {
        return unlockedAchievements.contains(achievement.name());
    }

    /**
     * Unlock an achievement
     */
    public void unlockAchievement(Achievement achievement) {
        if (!hasAchievement(achievement)) {
            unlockedAchievements.add(achievement.name());
            totalScore += achievement.getPoints();
            System.out.println("🎉 Achievement unlocked: " + achievement.getDisplayText());

            // You could trigger a notification here
            showAchievementNotification(achievement);
        }
    }

    private void showAchievementNotification(Achievement achievement) {
        // In a real application, this would show a popup notification
        System.out.println("=== ACHIEVEMENT UNLOCKED ===");
        System.out.println(achievement.getDisplayText());
        System.out.println("+ " + achievement.getPoints() + " points!");
        System.out.println("===========================");
    }

    /**
     * Get user's overall mastery percentage
     */
    public double getOverallMastery() {
        if (categoryProgress.isEmpty()) return 0.0;

        double totalMastery = 0.0;
        for (CategoryProgress progress : categoryProgress.values()) {
            totalMastery += progress.getCategoryMastery();
        }

        return totalMastery / categoryProgress.size();
    }

    /**
     * Get user's overall accuracy
     */
    public double getOverallAccuracy() {
        int totalAttempted = categoryProgress.values().stream()
                .mapToInt(CategoryProgress::getTotalQuestionsAttempted)
                .sum();
        int totalCorrect = categoryProgress.values().stream()
                .mapToInt(CategoryProgress::getTotalQuestionsCorrect)
                .sum();

        if (totalAttempted == 0) return 0.0;
        return (double) totalCorrect / totalAttempted * 100.0;
    }

    /**
     * Get user's rank based on total score
     */
    public String getRank() {
        if (totalScore < 100) return "Moithuti o Mofsa"; // New Learner
        if (totalScore < 500) return "Moithuti"; // Learner
        if (totalScore < 1000) return "Moithuti o Matla"; // Strong Learner
        if (totalScore < 2000) return "Setsibi"; // Expert
        if (totalScore < 5000) return "Rapelang"; // Master
        return "Kgabane"; // Champion
    }

    /**
     * Get rank color for UI
     */
    public String getRankColor() {
        if (totalScore < 100) return "#95a5a6"; // Gray
        if (totalScore < 500) return "#2ecc71"; // Green
        if (totalScore < 1000) return "#3498db"; // Blue
        if (totalScore < 2000) return "#9b59b6"; // Purple
        if (totalScore < 5000) return "#f39c12"; // Orange
        return "#e74c3c"; // Red for Champion
    }

    /**
     * Get formatted last login time
     */
    public String getLastLoginFormatted() {
        if (lastLogin == null) return "Ha e sa kise e be";

        LocalDateTime now = LocalDateTime.now();
        long days = java.time.Duration.between(lastLogin, now).toDays();

        if (days == 0) return "Kajeno";
        if (days == 1) return "Maobane";
        if (days < 7) return days + " matsatsi a fetileng";
        if (days < 30) return (days / 7) + " beke tse fetileng";
        return (days / 30) + " kgwedi tse fetileng";
    }

    /**
     * Get account age
     */
    public String getAccountAgeFormatted() {
        LocalDateTime now = LocalDateTime.now();
        long days = java.time.Duration.between(createdAt, now).toDays();

        if (days == 0) return "Letsatsi le le leng";
        if (days < 30) return days + " matsatsi";
        if (days < 365) return (days / 30) + " kgwedi";
        return (days / 365) + " lilemo";
    }

    /**
     * Validate user password
     */
    public boolean validatePassword(String password) {
        String hashed = hashPassword(password);
        return hashed.equals(passwordHash);
    }

    /**
     * Hash password
     */
    public String hashPassword(String password) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                hexString.append(String.format("%02x", b));
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }

    /**
     * Get user statistics as a map
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalScore", totalScore);
        stats.put("totalGamesPlayed", totalGamesPlayed);
        stats.put("gamesWon", gamesWon);
        stats.put("winRate", totalGamesPlayed > 0 ? (gamesWon * 100.0 / totalGamesPlayed) : 0.0);
        stats.put("currentStreak", currentStreak);
        stats.put("maxStreak", maxStreak);
        stats.put("overallMastery", getOverallMastery());
        stats.put("overallAccuracy", getOverallAccuracy());
        stats.put("rank", getRank());
        stats.put("rankColor", getRankColor());
        stats.put("achievementsUnlocked", unlockedAchievements.size());
        stats.put("achievementsTotal", Achievement.values().length);
        stats.put("levelsCompleted", completedLevels.size());
        stats.put("accountAge", getAccountAgeFormatted());

        // Category-specific stats
        for (Map.Entry<String, CategoryProgress> entry : categoryProgress.entrySet()) {
            Map<String, Object> catStats = new HashMap<>();
            catStats.put("mastery", entry.getValue().getCategoryMastery());
            catStats.put("accuracy", entry.getValue().getCategoryAccuracy());
            catStats.put("questionsAttempted", entry.getValue().getTotalQuestionsAttempted());
            catStats.put("questionsCorrect", entry.getValue().getTotalQuestionsCorrect());

            stats.put("category_" + entry.getKey(), catStats);
        }

        return stats;
    }

    /**
     * Get progress for a specific category
     */
    public CategoryProgress getCategoryProgress(String category) {
        return categoryProgress.get(category);
    }

    /**
     * Check if a level is unlocked
     */
    public boolean isLevelUnlocked(String category, String level) {
        CategoryProgress progress = categoryProgress.get(category);
        return progress != null && progress.isLevelUnlocked(level);
    }

    /**
     * Get all unlocked levels for a category
     */
    public List<String> getUnlockedLevels(String category) {
        List<String> unlocked = new ArrayList<>();
        CategoryProgress progress = categoryProgress.get(category);
        if (progress != null) {
            if (progress.isLevelUnlocked("easy")) unlocked.add("easy");
            if (progress.isLevelUnlocked("medium")) unlocked.add("medium");
            if (progress.isLevelUnlocked("hard")) unlocked.add("hard");
        }
        return unlocked;
    }

    /**
     * Reset user progress (for testing or account reset)
     */
    public void resetProgress() {
        totalScore = 0;
        totalGamesPlayed = 0;
        gamesWon = 0;
        currentStreak = 0;
        maxStreak = 0;
        unlockedAchievements.clear();
        completedLevels.clear();

        // Reset category progress
        for (CategoryProgress progress : categoryProgress.values()) {
            progress = new CategoryProgress(progress.categoryName);
        }

        lastUpdated = LocalDateTime.now();
        saveToDatabase();
    }

    /**
     * Generate a session token
     */
    public String generateSessionToken() {
        String token = UUID.randomUUID().toString().replace("-", "");
        sessionToken = token;
        tokenExpiry = LocalDateTime.now().plusHours(24); // 24-hour session
        return token;
    }

    /**
     * Validate session token
     */
    public boolean validateSessionToken(String token) {
        if (sessionToken == null || tokenExpiry == null) {
            return false;
        }
        return sessionToken.equals(token) && LocalDateTime.now().isBefore(tokenExpiry);
    }

    /**
     * Invalidate session token
     */
    public void invalidateSession() {
        sessionToken = null;
        tokenExpiry = null;
        currentGameSession = null;
    }

    /**
     * Save user to database
     */
    public void saveToDatabase() {
        try {
            DatabaseHandler db = DatabaseHandler.getInstance();
            // Save user data to database
            // This would call db.saveUser(this);
        } catch (Exception e) {
            System.err.println("Error saving user to database: " + e.getMessage());
        }
    }

    /**
     * Start a new game session
     */
    public GameSession startGameSession(String category, String level, int totalQuestions) {
        currentGameSession = new GameSession(this.id, category, level, totalQuestions);
        currentGameSession.setUserId(this.id);
        return currentGameSession;
    }

    /**
     * Complete current game session
     */
    public void completeCurrentGameSession() {
        if (currentGameSession != null && !currentGameSession.isCompleted()) {
            currentGameSession.completeGame();
            updateProgress(currentGameSession);
            currentGameSession = null;
        }
    }

    /**
     * Get recent game sessions
     */
    public List<GameSession> getRecentSessions(int limit) {
        try {
            DatabaseHandler db = DatabaseHandler.getInstance();
            // return db.getUserSessions(this.id, limit);
            return new ArrayList<>(); // Placeholder
        } catch (Exception e) {
            System.err.println("Error loading recent sessions: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Get user's game session statistics
     */
    public Map<String, Object> getSessionStatistics() {
        Map<String, Object> stats = new HashMap<>();

        List<GameSession> sessions = getRecentSessions(50); // Last 50 sessions

        if (!sessions.isEmpty()) {
            double avgScore = sessions.stream()
                    .mapToInt(GameSession::getScore)
                    .average()
                    .orElse(0.0);

            double avgAccuracy = sessions.stream()
                    .mapToDouble(GameSession::getAccuracy)
                    .average()
                    .orElse(0.0);

            double avgTime = sessions.stream()
                    .mapToDouble(s -> s.getTotalTimeTaken().getSeconds())
                    .average()
                    .orElse(0.0);

            stats.put("totalSessions", sessions.size());
            stats.put("averageScore", avgScore);
            stats.put("averageAccuracy", avgAccuracy);
            stats.put("averageTime", avgTime);
            stats.put("bestScore", sessions.stream()
                    .mapToInt(GameSession::getScore)
                    .max()
                    .orElse(0));
            stats.put("perfectGames", sessions.stream()
                    .filter(GameSession::isPerfectGame)
                    .count());
            stats.put("totalPlayTime", sessions.stream()
                    .mapToLong(s -> s.getTotalTimeTaken().getSeconds())
                    .sum());
        }

        return stats;
    }

    @Override
    public String toString() {
        return String.format(
                "User[id=%d, username='%s', displayName='%s', score=%d, games=%d, rank='%s', mastery=%.1f%%]",
                id, username, displayName, totalScore, totalGamesPlayed, getRank(), getOverallMastery()
        );
    }

    /**
     * Convert to JSON string
     */
    public String toJson() {
        return String.format(
                "{\"id\":%d,\"username\":\"%s\",\"displayName\":\"%s\",\"totalScore\":%d," +
                        "\"totalGamesPlayed\":%d,\"gamesWon\":%d,\"rank\":\"%s\",\"overallMastery\":%.1f," +
                        "\"overallAccuracy\":%.1f,\"achievements\":%d,\"lastLogin\":\"%s\"}",
                id, username, displayName, totalScore, totalGamesPlayed, gamesWon,
                getRank(), getOverallMastery(), getOverallAccuracy(),
                unlockedAchievements.size(), getLastLoginFormatted()
        );
    }

    /**
     * Create a guest user
     */
    public static User createGuestUser() {
        User guest = new User();
        guest.setId(-1);
        guest.setUsername("mosebeletsi"); // Guest in Sesotho
        guest.setDisplayName("Mosebeletsi");
        guest.setAvatarPath("/resources/images/i1.jpg");
        guest.setSettings(new UserSettings());
        return guest;
    }

    /**
     * Create a test user for development
     */
    public static User createTestUser() {
        User testUser = new User("test_user", "test@sesotho.com", "Test User");
        testUser.setPasswordHash(testUser.hashPassword("test123"));
        testUser.setTotalScore(1500);
        testUser.setTotalGamesPlayed(25);
        testUser.setGamesWon(18);
        testUser.setMaxStreak(7);

        // Add some achievements
        testUser.unlockAchievement(Achievement.FIRST_GAME);
        testUser.unlockAchievement(Achievement.PERFECT_SCORE);
        testUser.unlockAchievement(Achievement.STREAK_5);

        return testUser;
    }
}