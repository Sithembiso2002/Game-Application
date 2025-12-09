package com.sesothogame.models;

import com.sesothogame.utils.DatabaseHandler;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Category model representing a learning category in the Sesotho Learning Game
 */
public class Category {
    private String id;
    private String name;
    private String displayName;
    private String description;
    private String longDescription;
    private String iconPath;
    private String bannerPath;
    private String colorCode;
    private int difficultyOrder;
    private boolean isUnlocked;
    private boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Questions by difficulty
    private List<Question> easyQuestions;
    private List<Question> mediumQuestions;
    private List<Question> hardQuestions;

    // Category statistics
    private int totalQuestions;
    private int totalPlayers;
    private double averageScore;
    private double completionRate;

    // Progress tracking (for current user)
    private User.CategoryProgress userProgress;

    // Requirements for unlocking
    private String unlockRequirement;
    private int requiredLevel;
    private int requiredScore;

    // Constructors
    public Category(String name, String description, String iconPath) {
        this.id = generateId(name);
        this.name = name;
        this.displayName = name;
        this.description = description;
        this.iconPath = iconPath;
        this.bannerPath = "";
        this.colorCode = generateColorCode(name);
        this.difficultyOrder = 0;
        this.isUnlocked = true;
        this.isActive = true;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();

        this.easyQuestions = new ArrayList<>();
        this.mediumQuestions = new ArrayList<>();
        this.hardQuestions = new ArrayList<>();

        this.totalQuestions = 0;
        this.totalPlayers = 0;
        this.averageScore = 0.0;
        this.completionRate = 0.0;

        this.unlockRequirement = "";
        this.requiredLevel = 1;
        this.requiredScore = 0;
    }

    public Category(String id, String name, String displayName, String description,
                    String iconPath, String bannerPath, String colorCode,
                    int difficultyOrder, boolean isUnlocked) {
        this.id = id;
        this.name = name;
        this.displayName = displayName;
        this.description = description;
        this.iconPath = iconPath;
        this.bannerPath = bannerPath;
        this.colorCode = colorCode;
        this.difficultyOrder = difficultyOrder;
        this.isUnlocked = isUnlocked;
        this.isActive = true;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();

        this.easyQuestions = new ArrayList<>();
        this.mediumQuestions = new ArrayList<>();
        this.hardQuestions = new ArrayList<>();

        this.totalQuestions = 0;
        this.totalPlayers = 0;
        this.averageScore = 0.0;
        this.completionRate = 0.0;

        this.unlockRequirement = "";
        this.requiredLevel = 1;
        this.requiredScore = 0;
    }

    public Category(String maele, String maele1, String s, String s1) {
    }

    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; this.updatedAt = LocalDateTime.now(); }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; this.updatedAt = LocalDateTime.now(); }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; this.updatedAt = LocalDateTime.now(); }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; this.updatedAt = LocalDateTime.now(); }

    public String getLongDescription() { return longDescription != null ? longDescription : description; }
    public void setLongDescription(String longDescription) { this.longDescription = longDescription; this.updatedAt = LocalDateTime.now(); }

    public String getIconPath() { return iconPath; }
    public void setIconPath(String iconPath) { this.iconPath = iconPath; this.updatedAt = LocalDateTime.now(); }

    public String getBannerPath() { return bannerPath; }
    public void setBannerPath(String bannerPath) { this.bannerPath = bannerPath; this.updatedAt = LocalDateTime.now(); }

    public String getColorCode() { return colorCode; }
    public void setColorCode(String colorCode) { this.colorCode = colorCode; this.updatedAt = LocalDateTime.now(); }

    public int getDifficultyOrder() { return difficultyOrder; }
    public void setDifficultyOrder(int difficultyOrder) { this.difficultyOrder = difficultyOrder; this.updatedAt = LocalDateTime.now(); }

    public boolean isUnlocked() { return isUnlocked; }
    public void setUnlocked(boolean unlocked) { isUnlocked = unlocked; this.updatedAt = LocalDateTime.now(); }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; this.updatedAt = LocalDateTime.now(); }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public List<Question> getEasyQuestions() { return new ArrayList<>(easyQuestions); }
    public void setEasyQuestions(List<Question> easyQuestions) {
        this.easyQuestions = new ArrayList<>(easyQuestions);
        updateTotalQuestions();
        this.updatedAt = LocalDateTime.now();
    }

    public List<Question> getMediumQuestions() { return new ArrayList<>(mediumQuestions); }
    public void setMediumQuestions(List<Question> mediumQuestions) {
        this.mediumQuestions = new ArrayList<>(mediumQuestions);
        updateTotalQuestions();
        this.updatedAt = LocalDateTime.now();
    }

    public List<Question> getHardQuestions() { return new ArrayList<>(hardQuestions); }
    public void setHardQuestions(List<Question> hardQuestions) {
        this.hardQuestions = new ArrayList<>(hardQuestions);
        updateTotalQuestions();
        this.updatedAt = LocalDateTime.now();
    }

    public int getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(int totalQuestions) { this.totalQuestions = totalQuestions; this.updatedAt = LocalDateTime.now(); }

    public int getTotalPlayers() { return totalPlayers; }
    public void setTotalPlayers(int totalPlayers) { this.totalPlayers = totalPlayers; this.updatedAt = LocalDateTime.now(); }

    public double getAverageScore() { return averageScore; }
    public void setAverageScore(double averageScore) { this.averageScore = averageScore; this.updatedAt = LocalDateTime.now(); }

    public double getCompletionRate() { return completionRate; }
    public void setCompletionRate(double completionRate) { this.completionRate = completionRate; this.updatedAt = LocalDateTime.now(); }

    public User.CategoryProgress getUserProgress() { return userProgress; }
    public void setUserProgress(User.CategoryProgress userProgress) { this.userProgress = userProgress; }

    public String getUnlockRequirement() { return unlockRequirement; }
    public void setUnlockRequirement(String unlockRequirement) { this.unlockRequirement = unlockRequirement; this.updatedAt = LocalDateTime.now(); }

    public int getRequiredLevel() { return requiredLevel; }
    public void setRequiredLevel(int requiredLevel) { this.requiredLevel = requiredLevel; this.updatedAt = LocalDateTime.now(); }

    public int getRequiredScore() { return requiredScore; }
    public void setRequiredScore(int requiredScore) { this.requiredScore = requiredScore; this.updatedAt = LocalDateTime.now(); }

    // Business logic methods

    /**
     * Get all questions for the category
     */
    public List<Question> getAllQuestions() {
        List<Question> allQuestions = new ArrayList<>();
        allQuestions.addAll(easyQuestions);
        allQuestions.addAll(mediumQuestions);
        allQuestions.addAll(hardQuestions);
        return allQuestions;
    }

    /**
     * Get questions by difficulty level
     */
    public List<Question> getQuestionsByLevel(String level) {
        switch (level.toLowerCase()) {
            case "easy":
                return getEasyQuestions();
            case "medium":
                return getMediumQuestions();
            case "hard":
                return getHardQuestions();
            default:
                return getAllQuestions();
        }
    }

    /**
     * Add a question to the category
     */
    public void addQuestion(Question question) {
        if (question == null) return;

        String level = question.getLevel().toLowerCase();
        switch (level) {
            case "easy":
                easyQuestions.add(question);
                break;
            case "medium":
                mediumQuestions.add(question);
                break;
            case "hard":
                hardQuestions.add(question);
                break;
            default:
                easyQuestions.add(question);
        }

        updateTotalQuestions();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Remove a question from the category
     */
    public boolean removeQuestion(Question question) {
        boolean removed = false;

        if (easyQuestions.remove(question)) {
            removed = true;
        } else if (mediumQuestions.remove(question)) {
            removed = true;
        } else if (hardQuestions.remove(question)) {
            removed = true;
        }

        if (removed) {
            updateTotalQuestions();
            this.updatedAt = LocalDateTime.now();
        }

        return removed;
    }

    /**
     * Get random questions for a game
     */
    public List<Question> getRandomQuestions(String level, int count) {
        List<Question> sourceQuestions = getQuestionsByLevel(level);

        if (sourceQuestions.size() <= count) {
            // Shuffle and return all if we don't have enough
            List<Question> shuffled = new ArrayList<>(sourceQuestions);
            Collections.shuffle(shuffled);
            return shuffled;
        }

        // Get random subset
        List<Question> randomQuestions = new ArrayList<>();
        List<Question> tempList = new ArrayList<>(sourceQuestions);
        Collections.shuffle(tempList);

        for (int i = 0; i < count && i < tempList.size(); i++) {
            randomQuestions.add(tempList.get(i));
        }

        return randomQuestions;
    }

    /**
     * Update total question count
     */
    private void updateTotalQuestions() {
        this.totalQuestions = easyQuestions.size() + mediumQuestions.size() + hardQuestions.size();
    }

    /**
     * Check if category has enough questions for a game
     */
    public boolean hasEnoughQuestions(String level, int required) {
        return getQuestionsByLevel(level).size() >= required;
    }

    /**
     * Get category statistics
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("id", id);
        stats.put("name", name);
        stats.put("totalQuestions", totalQuestions);
        stats.put("easyQuestions", easyQuestions.size());
        stats.put("mediumQuestions", mediumQuestions.size());
        stats.put("hardQuestions", hardQuestions.size());
        stats.put("totalPlayers", totalPlayers);
        stats.put("averageScore", averageScore);
        stats.put("completionRate", completionRate);
        stats.put("isUnlocked", isUnlocked);
        stats.put("isActive", isActive);
        stats.put("createdAt", createdAt);
        stats.put("updatedAt", updatedAt);

        // Add user progress if available
        if (userProgress != null) {
            Map<String, Object> progress = new HashMap<>();
            progress.put("mastery", userProgress.getCategoryMastery());
            progress.put("accuracy", userProgress.getCategoryAccuracy());
            progress.put("questionsAttempted", userProgress.getTotalQuestionsAttempted());
            progress.put("questionsCorrect", userProgress.getTotalQuestionsCorrect());
            stats.put("userProgress", progress);
        }

        return stats;
    }

    /**
     * Check if user can unlock this category
     */
    public boolean canUnlock(User user) {
        if (user == null) return isUnlocked;

        return user.getTotalScore() >= requiredScore &&
                (user.getTotalGamesPlayed() >= requiredLevel || requiredLevel <= 1);
    }

    /**
     * Get category difficulty levels that are available
     */
    public List<String> getAvailableLevels() {
        List<String> levels = new ArrayList<>();

        if (!easyQuestions.isEmpty()) {
            levels.add("easy");
        }
        if (!mediumQuestions.isEmpty()) {
            levels.add("medium");
        }
        if (!hardQuestions.isEmpty()) {
            levels.add("hard");
        }

        return levels;
    }

    /**
     * Load questions from database
     */
    public void loadQuestionsFromDatabase() {
        DatabaseHandler db = DatabaseHandler.getInstance();

        // Load questions for each difficulty
        this.easyQuestions = db.getQuestionsByCategoryAndLevel(name, "easy", 50);
        this.mediumQuestions = db.getQuestionsByCategoryAndLevel(name, "medium", 50);
        this.hardQuestions = db.getQuestionsByCategoryAndLevel(name, "hard", 50);

        updateTotalQuestions();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Get question count by difficulty
     */
    public int getQuestionCount(String level) {
        switch (level.toLowerCase()) {
            case "easy":
                return easyQuestions.size();
            case "medium":
                return mediumQuestions.size();
            case "hard":
                return hardQuestions.size();
            default:
                return totalQuestions;
        }
    }

    /**
     * Get category icon as Text (for display)
     */
    public String getIconDisplay() {
        // Map category names to appropriate icons
        Map<String, String> iconMap = new HashMap<>();
        iconMap.put("lilotho", "🌍");
        iconMap.put("lipapali", "🎮");
        iconMap.put("maele", "💬");
        iconMap.put("dijo tsa sesotho", "🍲");
        iconMap.put("mekete", "💃");
        iconMap.put("sechaba", "👥");
        iconMap.put("setso", "🎭");
        iconMap.put("diketsahalo", "🌟");

        String key = name.toLowerCase();
        return iconMap.getOrDefault(key, "📚");
    }

    /**
     * Generate a unique ID for the category
     */
    private String generateId(String name) {
        String normalized = name.toLowerCase()
                .replaceAll("[^a-z0-9]", "_")
                .replaceAll("_{2,}", "_")
                .replaceAll("^_|_$", "");

        return normalized + "_" + System.currentTimeMillis();
    }

    /**
     * Generate a consistent color code based on category name
     */
    private String generateColorCode(String name) {
        int hash = name.hashCode();
        String[] colors = {
                "#3498db", "#2ecc71", "#9b59b6", "#e74c3c",
                "#f39c12", "#1abc9c", "#34495e", "#d35400"
        };

        return colors[Math.abs(hash) % colors.length];
    }

    /**
     * Validate the category data
     */
    public boolean isValid() {
        return name != null && !name.trim().isEmpty() &&
                description != null && !description.trim().isEmpty() &&
                iconPath != null && !iconPath.trim().isEmpty();
    }

    /**
     * Create a copy of this category
     */
    public Category copy() {
        Category copy = new Category(
                this.id,
                this.name,
                this.displayName,
                this.description,
                this.iconPath,
                this.bannerPath,
                this.colorCode,
                this.difficultyOrder,
                this.isUnlocked
        );

        copy.setLongDescription(this.longDescription);
        copy.setActive(this.isActive);
        copy.setCreatedAt(this.createdAt);
        copy.setUpdatedAt(this.updatedAt);

        // Deep copy questions
        copy.setEasyQuestions(new ArrayList<>(this.easyQuestions));
        copy.setMediumQuestions(new ArrayList<>(this.mediumQuestions));
        copy.setHardQuestions(new ArrayList<>(this.hardQuestions));

        copy.setTotalQuestions(this.totalQuestions);
        copy.setTotalPlayers(this.totalPlayers);
        copy.setAverageScore(this.averageScore);
        copy.setCompletionRate(this.completionRate);
        copy.setUserProgress(this.userProgress);
        copy.setUnlockRequirement(this.unlockRequirement);
        copy.setRequiredLevel(this.requiredLevel);
        copy.setRequiredScore(this.requiredScore);

        return copy;
    }

    /**
     * Factory method to create default categories
     */
    public static List<Category> createDefaultCategories() {
        List<Category> categories = new ArrayList<>();

        categories.add(new Category(
                "lilotho",
                "Lilotho",
                "Basotho culture, traditions, and history",
                "/com/sesothogame/images/lilotho_icon.png"
        ));

        categories.add(new Category(
                "lipapali",
                "Lipapali",
                "Traditional Basotho games and activities",
                "/com/sesothogame/images/lipapali_icon.png"
        ));

        categories.add(new Category(
                "maele",
                "Maele",
                "Sesotho proverbs, sayings, and wisdom",
                "/com/sesothogame/images/maele_icon.png"
        ));

        categories.add(new Category(
                "dijo_tsa_sesotho",
                "Dijo tsa Sesotho",
                "Traditional Sesotho foods and cuisine",
                "/com/sesothogame/images/dijo_icon.png"
        ));

        categories.add(new Category(
                "mekete",
                "Mekete",
                "Cultural dances and music of Basotho",
                "/com/sesothogame/images/mekete_icon.png"
        ));

        // Set additional properties for each category
        for (int i = 0; i < categories.size(); i++) {
            Category cat = categories.get(i);
            cat.setDifficultyOrder(i + 1);
            cat.setBannerPath("/com/sesothogame/images/" + cat.getName().toLowerCase() + "_banner.jpg");
            cat.setLongDescription(getLongDescriptionForCategory(cat.getName()));

            // Set unlock requirements
            if (i > 0) {
                cat.setUnlocked(false);
                cat.setUnlockRequirement("Complete previous category to unlock");
                cat.setRequiredLevel(i);
                cat.setRequiredScore(i * 100);
            }
        }

        return categories;
    }

    private static String getLongDescriptionForCategory(String name) {
        switch (name.toLowerCase()) {
            case "lilotho":
                return "Explore the rich cultural heritage of Basotho people, " +
                        "including history, traditions, ceremonies, and social structures.";
            case "lipapali":
                return "Discover traditional Basotho games that have been played for generations, " +
                        "including rules, strategies, and cultural significance.";
            case "maele":
                return "Learn Sesotho proverbs and sayings that contain deep wisdom " +
                        "and insights into Basotho philosophy and way of life.";
            case "dijo tsa sesotho":
                return "Explore traditional Sesotho cuisine, cooking methods, " +
                        "and the cultural significance of different foods and meals.";
            case "mekete":
                return "Experience traditional Basotho dances, music, instruments, " +
                        "and their roles in celebrations and ceremonies.";
            default:
                return "Learn about Sesotho culture through interactive questions and activities.";
        }
    }

    /**
     * Convert to JSON string
     */
    public String toJson() {
        return String.format(
                "{\"id\":\"%s\",\"name\":\"%s\",\"displayName\":\"%s\",\"description\":\"%s\"," +
                        "\"totalQuestions\":%d,\"isUnlocked\":%b,\"difficultyOrder\":%d,\"color\":\"%s\"}",
                id, name, displayName, description, totalQuestions, isUnlocked, difficultyOrder, colorCode
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Category category = (Category) o;
        return id.equals(category.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return String.format(
                "Category[id=%s, name='%s', questions=%d, unlocked=%b, order=%d]",
                id, name, totalQuestions, isUnlocked, difficultyOrder
        );
    }
}