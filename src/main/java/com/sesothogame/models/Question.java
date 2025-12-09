package com.sesothogame.models;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Objects;

/**
 * Question model representing a quiz question in the Sesotho Learning Game
 */
public class Question {
    private int id;
    private String category;
    private String level;
    private String questionText;  // REMOVED final
    private String[] options;     // REMOVED final
    private String imagePath;

    private int correctAnswer;
    private String videoPath;
    private String explanation;

    // FIXED CONSTRUCTOR 1 - Now properly assigns imagePath
    public Question(int id, String category, String level, String questionText,
                    String[] options, int correctAnswer, String imagePath,
                    String videoPath, String explanation) {
        this.id = id;
        this.category = category;
        this.level = level;
        this.questionText = questionText;
        this.options = options != null ? Arrays.copyOf(options, options.length) : new String[0];
        this.correctAnswer = correctAnswer;
        this.imagePath = imagePath;  // FIXED: Was missing this assignment
        this.videoPath = videoPath;
        this.explanation = explanation;
    }

    // FIXED CONSTRUCTOR 2 - Now properly assigns all fields
    public Question(String questionText, String[] options, int correctAnswer,
                    String imagePath, String videoPath, String explanation) {
        this.questionText = questionText;
        this.options = options != null ? Arrays.copyOf(options, options.length) : new String[0];
        this.correctAnswer = correctAnswer;
        this.imagePath = imagePath;  // Now properly assigned
        this.videoPath = videoPath;
        this.explanation = explanation;
    }

    // FIXED CONSTRUCTOR 3 - with all parameters including category and level
    public Question(String category, String level, String questionText,
                    String[] options, int correctAnswer, String imagePath,
                    String videoPath, String explanation) {
        this.category = category;
        this.level = level;
        this.questionText = questionText;
        this.options = options != null ? Arrays.copyOf(options, options.length) : new String[0];
        this.correctAnswer = correctAnswer;
        this.imagePath = imagePath;
        this.videoPath = videoPath;
        this.explanation = explanation;
    }

    // ADD THIS SIMPLE CONSTRUCTOR FOR TESTING
    public Question(String questionText, String[] options, int correctAnswer) {
        this.questionText = questionText;
        this.options = options != null ? Arrays.copyOf(options, options.length) : new String[0];
        this.correctAnswer = correctAnswer;
        this.imagePath = "";
        this.videoPath = "";
        this.explanation = "";
    }

    // ADD THIS SIMPLE CONSTRUCTOR FOR TESTING WITH CATEGORY
    public Question(String category, String level, String questionText, String[] options, int correctAnswer) {
        this.category = category;
        this.level = level;
        this.questionText = questionText;
        this.options = options != null ? Arrays.copyOf(options, options.length) : new String[0];
        this.correctAnswer = correctAnswer;
        this.imagePath = "";
        this.videoPath = "";
        this.explanation = "";
    }

    // Getters and setters
    // FIXED isCorrect method
    public boolean isCorrect(int selectedAnswer) {
        return selectedAnswer == correctAnswer;
    }

    // FIXED getOptions method
    public String[] getOptions() {
        if (options == null) {
            return new String[]{"Karabo A", "Karabo B", "Karabo C", "Karabo D"};
        }
        return Arrays.copyOf(options, options.length);
    }

    // FIXED getImagePath method
    public String getImagePath() {
        return imagePath != null ? imagePath : "";
    }

    // FIXED getQuestionText method
    public String getQuestionText() {
        return questionText != null ? questionText : "";
    }

    // FIXED getVideoPath method
    public String getVideoPath() {
        return videoPath != null ? videoPath : "";
    }

    // FIXED getCorrectAnswer method
    public int getCorrectAnswer() {
        // Ensure correctAnswer is within bounds
        if (options != null && options.length > 0) {
            return Math.max(0, Math.min(correctAnswer, options.length - 1));
        }
        return Math.max(0, Math.min(correctAnswer, 3));
    }

    // FIXED getExplanation method
    public String getExplanation() {
        return explanation != null ? explanation : "";
    }

    // FIXED setExplanation method
    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    // ADD THESE SETTERS SINCE FIELDS ARE NO LONGER FINAL
    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public void setOptions(String[] options) {
        this.options = options != null ? Arrays.copyOf(options, options.length) : new String[0];
    }

    // NEW FIELDS ADDED FOR ENHANCED FUNCTIONALITY
    private int timesShown = 0;
    private int timesCorrect = 0;
    private double difficultyScore = 0.5;
    private double averageTimeTaken = 0.0;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();
    private boolean isActive = true;
    private String tags = "";
    private String audioPath = "";
    private String phoneticTranscription = "";

    // NEW GETTERS AND SETTERS
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCategory() {
        return category != null ? category : "";
    }

    public void setCategory(String category) {
        this.category = category != null ? category : "";
        this.updatedAt = LocalDateTime.now();
    }

    public String getLevel() {
        return level != null ? level : "";
    }

    public void setLevel(String level) {
        this.level = level != null ? level : "";
        this.updatedAt = LocalDateTime.now();
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath != null ? imagePath : "";
        this.updatedAt = LocalDateTime.now();
    }

    public void setVideoPath(String videoPath) {
        this.videoPath = videoPath != null ? videoPath : "";
        this.updatedAt = LocalDateTime.now();
    }

    public void setCorrectAnswer(int correctAnswer) {
        this.correctAnswer = correctAnswer;
        this.updatedAt = LocalDateTime.now();
    }

    public int getTimesShown() { return timesShown; }
    public void setTimesShown(int timesShown) {
        this.timesShown = Math.max(0, timesShown);
        this.updatedAt = LocalDateTime.now();
    }

    public int getTimesCorrect() { return timesCorrect; }
    public void setTimesCorrect(int timesCorrect) {
        this.timesCorrect = Math.max(0, timesCorrect);
        this.updatedAt = LocalDateTime.now();
    }

    public double getDifficultyScore() { return difficultyScore; }
    public void setDifficultyScore(double difficultyScore) {
        this.difficultyScore = Math.max(0.0, Math.min(1.0, difficultyScore));
        this.updatedAt = LocalDateTime.now();
    }

    public double getAverageTimeTaken() { return averageTimeTaken; }
    public void setAverageTimeTaken(double averageTimeTaken) {
        this.averageTimeTaken = Math.max(0.0, averageTimeTaken);
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) {
        this.isActive = active;
        this.updatedAt = LocalDateTime.now();
    }

    public String getTags() { return tags != null ? tags : ""; }
    public void setTags(String tags) {
        this.tags = tags != null ? tags : "";
        this.updatedAt = LocalDateTime.now();
    }

    public String getAudioPath() { return audioPath != null ? audioPath : ""; }
    public void setAudioPath(String audioPath) {
        this.audioPath = audioPath != null ? audioPath : "";
        this.updatedAt = LocalDateTime.now();
    }

    public String getPhoneticTranscription() { return phoneticTranscription != null ? phoneticTranscription : ""; }
    public void setPhoneticTranscription(String phoneticTranscription) {
        this.phoneticTranscription = phoneticTranscription != null ? phoneticTranscription : "";
        this.updatedAt = LocalDateTime.now();
    }

    // NEW BUSINESS LOGIC METHODS

    /**
     * Record that this question was shown to a user
     */
    public void recordShown() {
        timesShown++;
        updatedAt = LocalDateTime.now();
    }

    /**
     * Record that a user answered this question correctly
     */
    public void recordCorrect() {
        timesCorrect++;
        updateDifficultyScore();
        updatedAt = LocalDateTime.now();
    }

    /**
     * Record that a user answered this question incorrectly
     */
    public void recordIncorrect() {
        updateDifficultyScore();
        updatedAt = LocalDateTime.now();
    }

    /**
     * Update difficulty score based on performance
     */
    private void updateDifficultyScore() {
        if (timesShown > 0) {
            double accuracy = (double) timesCorrect / timesShown;
            // Lower accuracy = higher difficulty
            this.difficultyScore = 1.0 - accuracy;
        }
    }

    /**
     * Record time taken to answer this question
     */
    public void recordTimeTaken(double timeTaken) {
        if (averageTimeTaken == 0.0) {
            averageTimeTaken = timeTaken;
        } else {
            // Moving average
            averageTimeTaken = (averageTimeTaken * 0.7) + (timeTaken * 0.3);
        }
        updatedAt = LocalDateTime.now();
    }

    /**
     * Get the correct answer text
     */
    public String getCorrectAnswerText() {
        if (correctAnswer >= 0 && correctAnswer < getOptions().length) {
            return getOptions()[correctAnswer];
        }
        return "";
    }

    /**
     * Get all incorrect options
     */
    public String[] getIncorrectOptions() {
        String[] opts = getOptions();
        if (opts.length <= 1) return new String[0];

        String[] incorrect = new String[opts.length - 1];
        int index = 0;
        for (int i = 0; i < opts.length; i++) {
            if (i != correctAnswer) {
                incorrect[index++] = opts[i];
            }
        }
        return incorrect;
    }

    /**
     * Shuffle the options (useful for displaying questions)
     */
    public void shuffleOptions() {
        String[] opts = getOptions();
        if (opts.length <= 1) return;

        String[] shuffled = Arrays.copyOf(opts, opts.length);
        java.util.Collections.shuffle(Arrays.asList(shuffled));

        // Find where the correct answer moved to
        String correctText = opts[correctAnswer];
        for (int i = 0; i < shuffled.length; i++) {
            if (shuffled[i].equals(correctText)) {
                correctAnswer = i;
                break;
            }
        }

        // Update options
        this.options = shuffled;
    }

    /**
     * Get accuracy percentage
     */
    public double getAccuracyPercentage() {
        if (timesShown == 0) return 0.0;
        return (double) timesCorrect / timesShown * 100.0;
    }

    /**
     * Check if question has media (image or video)
     */
    public boolean hasMedia() {
        return (imagePath != null && !imagePath.trim().isEmpty()) ||
                (videoPath != null && !videoPath.trim().isEmpty());
    }

    /**
     * Check if question has audio
     */
    public boolean hasAudio() {
        return audioPath != null && !audioPath.trim().isEmpty();
    }

    /**
     * Get a formatted string of all options
     */
    public String getOptionsFormatted() {
        String[] opts = getOptions();
        if (opts.length == 0) return "";

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < opts.length; i++) {
            sb.append(i + 1).append(". ").append(opts[i]);
            if (i < opts.length - 1) {
                sb.append("\n");
            }
        }
        return sb.toString();
    }

    /**
     * Validate the question is complete and ready for use
     */
    public boolean isValid() {
        if (getQuestionText() == null || getQuestionText().trim().isEmpty()) {
            return false;
        }

        String[] opts = getOptions();
        if (opts.length < 4) {
            return false;
        }

        for (String option : opts) {
            if (option == null || option.trim().isEmpty()) {
                return false;
            }
        }

        int correct = getCorrectAnswer();
        if (correct < 0 || correct >= opts.length) {
            return false;
        }

        return true;
    }

    /**
     * Create a copy of this question
     */
    public Question copy() {
        String[] optionsCopy = getOptions();

        Question copy = new Question(
                this.id,
                this.category,
                this.level,
                this.questionText,
                optionsCopy,
                this.correctAnswer,
                this.imagePath,
                this.videoPath,
                this.explanation
        );

        copy.timesShown = this.timesShown;
        copy.timesCorrect = this.timesCorrect;
        copy.difficultyScore = this.difficultyScore;
        copy.averageTimeTaken = this.averageTimeTaken;
        copy.createdAt = this.createdAt;
        copy.updatedAt = this.updatedAt;
        copy.isActive = this.isActive;
        copy.tags = this.tags;
        copy.audioPath = this.audioPath;
        copy.phoneticTranscription = this.phoneticTranscription;

        return copy;
    }

    /**
     * Create a question from CSV or other formatted string
     */
    public static Question fromCsv(String csvLine) {
        try {
            String[] parts = csvLine.split("\\|");
            if (parts.length < 9) {
                throw new IllegalArgumentException("Invalid CSV format");
            }

            String category = parts[0].trim();
            String level = parts[1].trim();
            String questionText = parts[2].trim();

            String[] options = new String[4];
            for (int i = 0; i < 4; i++) {
                options[i] = parts[3 + i].trim();
            }

            int correctAnswer = Integer.parseInt(parts[7].trim()) - 1; // Convert from 1-based to 0-based
            String imagePath = parts[8].trim();
            String videoPath = parts.length > 9 ? parts[9].trim() : "";
            String explanation = parts.length > 10 ? parts[10].trim() : "";

            // Use the new constructor
            return new Question(category, level, questionText, options,
                    correctAnswer, imagePath, videoPath, explanation);

        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to parse question from CSV: " + e.getMessage(), e);
        }
    }

    /**
     * Convert question to CSV format
     */
    public String toCsv() {
        String[] opts = getOptions();
        return String.join("|",
                getCategory(),
                getLevel(),
                getQuestionText(),
                opts.length > 0 ? opts[0] : "",
                opts.length > 1 ? opts[1] : "",
                opts.length > 2 ? opts[2] : "",
                opts.length > 3 ? opts[3] : "",
                String.valueOf(getCorrectAnswer() + 1), // Convert to 1-based for CSV
                getImagePath(),
                getVideoPath(),
                getExplanation()
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Question question = (Question) o;
        return id == question.id &&
                Objects.equals(questionText, question.questionText) &&
                Objects.equals(category, question.category) &&
                Objects.equals(level, question.level);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, questionText, category, level);
    }

    @Override
    public String toString() {
        return String.format(
                "Question[id=%d, category='%s', level='%s', text='%s...', options=%d, correct=%d]",
                id, getCategory(), getLevel(),
                getQuestionText().length() > 50 ? getQuestionText().substring(0, 50) + "..." :
                        getQuestionText(),
                getOptions().length,
                getCorrectAnswer()
        );
    }

    /**
     * Get detailed string representation
     */
    public String toDetailedString() {
        String[] opts = getOptions();
        return String.format(
                "Question Details:\n" +
                        "  ID: %d\n" +
                        "  Category: %s\n" +
                        "  Level: %s\n" +
                        "  Text: %s\n" +
                        "  Options:\n" +
                        "    1. %s\n" +
                        "    2. %s\n" +
                        "    3. %s\n" +
                        "    4. %s\n" +
                        "  Correct Answer: %d (%s)\n" +
                        "  Image: %s\n" +
                        "  Video: %s\n" +
                        "  Explanation: %s\n" +
                        "  Stats: Shown %d times, Correct %d times (%.1f%%)\n" +
                        "  Difficulty: %.2f, Avg Time: %.1fs\n" +
                        "  Created: %s, Updated: %s\n" +
                        "  Active: %b, Tags: %s\n" +
                        "  Audio: %s, Phonetic: %s",
                id,
                getCategory(),
                getLevel(),
                getQuestionText(),
                opts.length > 0 ? opts[0] : "N/A",
                opts.length > 1 ? opts[1] : "N/A",
                opts.length > 2 ? opts[2] : "N/A",
                opts.length > 3 ? opts[3] : "N/A",
                getCorrectAnswer(), getCorrectAnswerText(),
                !getImagePath().isEmpty() ? getImagePath() : "None",
                !getVideoPath().isEmpty() ? getVideoPath() : "None",
                !getExplanation().isEmpty() ? getExplanation() : "None",
                timesShown, timesCorrect, getAccuracyPercentage(),
                difficultyScore, averageTimeTaken,
                createdAt != null ? createdAt.toString() : "N/A",
                updatedAt != null ? updatedAt.toString() : "N/A",
                isActive,
                !getTags().isEmpty() ? getTags() : "None",
                !getAudioPath().isEmpty() ? getAudioPath() : "None",
                !getPhoneticTranscription().isEmpty() ? getPhoneticTranscription() : "None"
        );
    }

    // NEW CONSTRUCTORS FOR ADDITIONAL FUNCTIONALITY

    /**
     * Create a simple question with minimal parameters
     */
    public static Question createSimpleQuestion(String questionText, String[] options, int correctAnswer) {
        return new Question(questionText, options, correctAnswer, "", "", "");
    }

    /**
     * Create a question with image
     */
    public static Question createQuestionWithImage(String questionText, String[] options,
                                                   int correctAnswer, String imagePath, String explanation) {
        return new Question(questionText, options, correctAnswer, imagePath, "", explanation);
    }

    /**
     * Create a question with video
     */
    public static Question createQuestionWithVideo(String questionText, String[] options,
                                                   int correctAnswer, String videoPath, String explanation) {
        return new Question(questionText, options, correctAnswer, "", videoPath, explanation);
    }

    /**
     * Create a question with audio pronunciation
     */
    public static Question createQuestionWithAudio(String questionText, String[] options,
                                                   int correctAnswer, String audioPath,
                                                   String phoneticTranscription, String explanation) {
        Question q = new Question(questionText, options, correctAnswer, "", "", explanation);
        q.setAudioPath(audioPath);
        q.setPhoneticTranscription(phoneticTranscription);
        return q;
    }

    // UTILITY METHODS FOR GAMEPLAY

    /**
     * Get option at specific index with safety check
     */
    public String getOption(int index) {
        String[] opts = getOptions();
        if (index < 0 || index >= opts.length) {
            return "";
        }
        return opts[index];
    }

    /**
     * Get question type based on media
     */
    public String getQuestionType() {
        if (hasMedia()) {
            if (!getImagePath().isEmpty()) {
                return "IMAGE_QUESTION";
            }
            if (!getVideoPath().isEmpty()) {
                return "VIDEO_QUESTION";
            }
        }
        if (hasAudio()) {
            return "AUDIO_QUESTION";
        }
        return "TEXT_QUESTION";
    }

    /**
     * Get question difficulty category
     */
    public String getDifficultyCategory() {
        if (difficultyScore < 0.3) return "EASY";
        if (difficultyScore < 0.7) return "MEDIUM";
        return "HARD";
    }

    /**
     * Check if question should be retired (too easy or too hard)
     */
    public boolean shouldRetire() {
        if (timesShown < 10) return false;

        double accuracy = getAccuracyPercentage();
        // Retire if accuracy is too low (<20%) or too high (>95%)
        return accuracy < 20.0 || accuracy > 95.0;
    }

    /**
     * Get question weight for adaptive learning
     */
    public double getAdaptiveWeight() {
        if (timesShown == 0) return 1.0;

        double accuracy = getAccuracyPercentage();
        // Questions with 50% accuracy get the highest weight
        double deviation = Math.abs(accuracy - 50.0);
        return 1.0 - (deviation / 100.0);
    }

    /**
     * Validate question for game use - simpler validation
     */
    public boolean isValidForGame() {
        // Basic validation for game use
        if (getQuestionText() == null || getQuestionText().trim().isEmpty()) {
            return false;
        }

        String[] opts = getOptions();
        if (opts == null || opts.length < 2) { // Need at least 2 options
            return false;
        }

        // Check if we have at least 2 non-empty options
        int validOptions = 0;
        for (String option : opts) {
            if (option != null && !option.trim().isEmpty()) {
                validOptions++;
            }
        }

        return validOptions >= 2;
    }
}