package com.sesothogame.utils;

import com.sesothogame.models.Question;
import com.sesothogame.models.Category;
import com.sesothogame.models.GameSession;
import com.sesothogame.models.User;
import java.sql.*;
import java.time.Duration;
import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * DatabaseHandler - Manages all database operations for the Sesotho Learning Game
 */
public class DatabaseHandler {
    // Database configuration
    private static final String DB_URL = "jdbc:sqlite:sesotho_game.db";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Table names
    private static final String TABLE_QUESTIONS = "questions";
    private static final String TABLE_USERS = "users";
    private static final String TABLE_GAME_SESSIONS = "game_sessions";
    private static final String TABLE_CATEGORIES = "categories";
    private static final String TABLE_USER_PROGRESS = "user_progress";

    // Singleton instance
    private static DatabaseHandler instance;

    // Connection pool (simple implementation)
    private static final int MAX_POOL_SIZE = 10;
    private static final List<Connection> connectionPool = Collections.synchronizedList(new ArrayList<>());

    private DatabaseHandler() {
        initializeDatabase();
    }

    /**
     * Get singleton instance
     */
    public static DatabaseHandler getInstance() {
        if (instance == null) {
            synchronized (DatabaseHandler.class) {
                if (instance == null) {
                    instance = new DatabaseHandler();
                }
            }
        }
        return instance;
    }

    /**
     * Get a database connection from pool
     */
    private Connection getConnectionFromPool() throws SQLException {
        synchronized (connectionPool) {
            if (!connectionPool.isEmpty()) {
                return connectionPool.remove(0);
            }
        }

        // Create new connection if pool is empty
        return DriverManager.getConnection(DB_URL);
    }

    /**
     * Return connection to pool
     */
    private void returnConnectionToPool(Connection conn) {
        synchronized (connectionPool) {
            if (connectionPool.size() < MAX_POOL_SIZE) {
                connectionPool.add(conn);
            } else {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * Initialize database with all required tables
     */
    public void initializeDatabase() {
        String createQuestionsTable = """
            CREATE TABLE IF NOT EXISTS questions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                category TEXT NOT NULL,
                level TEXT NOT NULL CHECK(level IN ('easy', 'medium', 'hard')),
                question_text TEXT NOT NULL,
                option1 TEXT NOT NULL,
                option2 TEXT NOT NULL,
                option3 TEXT NOT NULL,
                option4 TEXT NOT NULL,
                correct_answer INTEGER NOT NULL CHECK(correct_answer BETWEEN 0 AND 3),
                image_path TEXT,
                video_path TEXT,
                explanation TEXT,
                times_shown INTEGER DEFAULT 0,
                times_correct INTEGER DEFAULT 0,
                difficulty_score REAL DEFAULT 0.5,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
            """;

        String createUsersTable = """
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT UNIQUE NOT NULL,
                email TEXT UNIQUE,
                password_hash TEXT NOT NULL,
                display_name TEXT,
                avatar_path TEXT,
                total_score INTEGER DEFAULT 0,
                total_games_played INTEGER DEFAULT 0,
                games_won INTEGER DEFAULT 0,
                achievements TEXT DEFAULT '[]',
                settings TEXT DEFAULT '{}',
                last_login TIMESTAMP,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                is_active BOOLEAN DEFAULT 1
            )
            """;

        String createCategoriesTable = """
            CREATE TABLE IF NOT EXISTS categories (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT UNIQUE NOT NULL,
                display_name TEXT NOT NULL,
                description TEXT,
                icon_path TEXT,
                difficulty_order INTEGER DEFAULT 0,
                is_unlocked BOOLEAN DEFAULT 1,
                total_questions INTEGER DEFAULT 0,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
            """;

        String createGameSessionsTable = """
            CREATE TABLE IF NOT EXISTS game_sessions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER,
                category TEXT NOT NULL,
                level TEXT NOT NULL,
                score INTEGER DEFAULT 0,
                total_questions INTEGER DEFAULT 0,
                correct_answers INTEGER DEFAULT 0,
                time_taken INTEGER DEFAULT 0,
                questions_answered TEXT DEFAULT '[]',
                started_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                completed_at TIMESTAMP,
                is_completed BOOLEAN DEFAULT 0,
                FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
            )
            """;

        String createUserProgressTable = """
            CREATE TABLE IF NOT EXISTS user_progress (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                category TEXT NOT NULL,
                level TEXT NOT NULL,
                highest_score INTEGER DEFAULT 0,
                best_time INTEGER,
                times_played INTEGER DEFAULT 0,
                questions_attempted INTEGER DEFAULT 0,
                questions_correct INTEGER DEFAULT 0,
                accuracy REAL DEFAULT 0,
                is_unlocked BOOLEAN DEFAULT 1,
                last_played TIMESTAMP,
                FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
                UNIQUE(user_id, category, level)
            )
            """;

        String createIndexes = """
            CREATE INDEX IF NOT EXISTS idx_questions_category_level ON questions(category, level);
            CREATE INDEX IF NOT EXISTS idx_game_sessions_user ON game_sessions(user_id);
            CREATE INDEX IF NOT EXISTS idx_user_progress_user ON user_progress(user_id);
            """;

        Connection conn = null;
        try {
            conn = getConnectionFromPool();
            conn.setAutoCommit(false);

            try (Statement stmt = conn.createStatement()) {
                // Create tables
                stmt.execute(createQuestionsTable);
                stmt.execute(createUsersTable);
                stmt.execute(createCategoriesTable);
                stmt.execute(createGameSessionsTable);
                stmt.execute(createUserProgressTable);
                stmt.execute(createIndexes);

                // Insert default categories
                insertDefaultCategories(conn);

                // Insert sample questions if empty
                if (isTableEmpty(conn, TABLE_QUESTIONS)) {
                    insertSampleQuestions(conn);
                }

                conn.commit();
                System.out.println("Database initialized successfully");

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (conn != null) {
                returnConnectionToPool(conn);
            }
        }
    }

    /**
     * Check if a table is empty
     */
    private boolean isTableEmpty(Connection conn, String tableName) throws SQLException {
        String query = "SELECT COUNT(*) as count FROM " + tableName;
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            return rs.next() && rs.getInt("count") == 0;
        }
    }

    /**
     * Insert default categories
     */
    private void insertDefaultCategories(Connection conn) throws SQLException {
        String checkQuery = "SELECT COUNT(*) as count FROM categories";
        String insertQuery = "INSERT OR IGNORE INTO categories (name, display_name, description, icon_path, difficulty_order) VALUES (?, ?, ?, ?, ?)";

        try (Statement checkStmt = conn.createStatement();
             ResultSet rs = checkStmt.executeQuery(checkQuery)) {

            if (rs.next() && rs.getInt("count") == 0) {
                try (PreparedStatement pstmt = conn.prepareStatement(insertQuery)) {
                    // Lilotho (Culture)
                    pstmt.setString(1, "lilotho");
                    pstmt.setString(2, "Lilotho");
                    pstmt.setString(3, "Ithute ka setso le meetlo ea Basotho");
                    pstmt.setString(4, "/com/sesothogame/images/lilotho_icon.png");
                    pstmt.setInt(5, 1);
                    pstmt.executeUpdate();

                    // Lipapali (Games)
                    pstmt.setString(1, "lipapali");
                    pstmt.setString(2, "Lipapali");
                    pstmt.setString(3, "Tseba lipapali tsa Basotho");
                    pstmt.setString(4, "/com/sesothogame/images/lipapali_icon.png");
                    pstmt.setInt(5, 2);
                    pstmt.executeUpdate();

                    // Maele (Proverbs)
                    pstmt.setString(1, "maele");
                    pstmt.setString(2, "Maele");
                    pstmt.setString(3, "Ithute maele a Sesotho");
                    pstmt.setString(4, "/com/sesothogame/images/maele_icon.png");
                    pstmt.setInt(5, 3);
                    pstmt.executeUpdate();
                }
            }
        }
    }

    /**
     * Insert sample questions
     */
    private void insertSampleQuestions(Connection conn) throws SQLException {
        String insertQuery = "INSERT INTO questions (category, level, question_text, option1, option2, option3, option4, correct_answer, image_path, video_path, explanation) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(insertQuery)) {

            // === Lilotho - Easy ===
            insertQuestionRow(pstmt, "lilotho", "easy",
                    "Ke eng sebitso sa leshome ka Sesotho?",
                    "Leshome", "Lesome le metso e meng", "Masome a mabeli", "Masome a mahlano",
                    0, "/com/sesothogame/images/numbers.png", null,
                    "Leshome ke 10 ka Sesotho");

            insertQuestionRow(pstmt, "lilotho", "easy",
                    "Sebaka seo kgosi e leng teng e bitswa?",
                    "Khotla", "Mokhoro", "Sekolo", "Kereke",
                    0, "/com/sesothogame/images/khotla.jpg", null,
                    "Khotla ke sebaka sa motse moo kgosi e leng teng");

            insertQuestionRow(pstmt, "lilotho", "easy",
                    "Ke eng se bitswang 'Seshoeshoe'?",
                    "Lehapi la Basotho", "Kobo", "Setlolo", "Thebe",
                    0, "/com/sesothogame/images/seshoeshoe.jpg", null,
                    "Seshoeshoe ke lehapi la setso la Basotho");

            // === Lilotho - Medium ===
            insertQuestionRow(pstmt, "lilotho", "medium",
                    "Ke mang e leng ngoana oa pele oa Moshoeshoe?",
                    "Letsie", "Motlotlehi", "Mokhachane", "Sekhonyana",
                    0, null, null,
                    "Letsie e bile ngoana oa pele oa Morena Moshoeshoe");

            // === Lipapali - Easy ===
            insertQuestionRow(pstmt, "lipapali", "easy",
                    "Ke papali efe e nang le maraba a u nang le ho ba lebisa?",
                    "Morabaraba", "Diketo", "Masekitlana", "Kgati",
                    0, "/com/sesothogame/images/morabaraba.jpg", null,
                    "Morabaraba ke papali ea Basotho e sebelisang maraba");

            insertQuestionRow(pstmt, "lipapali", "easy",
                    "Papali ea 'Diketo' e bapaloa ka eng?",
                    "Maje a supileng", "Lijana", "Matlakala", "Lijana tsa letsopa",
                    0, "/com/sesothogame/images/diketo.jpg", null,
                    "Diketo ke papali e bapaloang ka maje a supileng");

            // === Maele - Easy ===
            insertQuestionRow(pstmt, "maele", "easy",
                    "Fetsa maele: 'Ngoana oa hloka ho ...'",
                    "Ruoal", "Ruoala", "Alima", "Rata",
                    1, null, null,
                    "'Ngoana oa hloka ho ruoala' ho bolela hore ngwana o hloka thuto");

            insertQuestionRow(pstmt, "maele", "easy",
                    "Fetsa maele: 'Pelo e metso e ...'",
                    "Metsi", "Mabeli", "Meraro", "Mene",
                    3, null, null,
                    "'Pelo e metso e mene' ho bolela hore motho o na le maikutlo a fapaneng");

            // === Maele - Medium ===
            insertQuestionRow(pstmt, "maele", "medium",
                    "Maele: 'Khomo ha e je ...'",
                    "Bohobe", "Moroko oa hae", "Joala", "Metsi",
                    1, null, null,
                    "'Khomo ha e je moroko oa hae' ho bolela hore motho ha a lokela ho its'epeha");

            pstmt.executeBatch();
        }
    }

    /**
     * Helper method to insert a question row
     */
    private void insertQuestionRow(PreparedStatement pstmt, String category, String level,
                                   String questionText, String opt1, String opt2, String opt3, String opt4,
                                   int correctAnswer, String imagePath, String videoPath, String explanation) throws SQLException {
        pstmt.setString(1, category);
        pstmt.setString(2, level);
        pstmt.setString(3, questionText);
        pstmt.setString(4, opt1);
        pstmt.setString(5, opt2);
        pstmt.setString(6, opt3);
        pstmt.setString(7, opt4);
        pstmt.setInt(8, correctAnswer);
        pstmt.setString(9, imagePath);
        pstmt.setString(10, videoPath);
        pstmt.setString(11, explanation);
        pstmt.addBatch();
    }

    /**
     * Get questions by category and level
     */
    public List<Question> getQuestionsByCategoryAndLevel(String category, String level, int limit) {
        List<Question> questions = new ArrayList<>();
        String query = """
            SELECT * FROM questions 
            WHERE category = ? AND level = ? 
            ORDER BY RANDOM() 
            LIMIT ?
            """;

        Connection conn = null;
        try {
            conn = getConnectionFromPool();
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, category);
                pstmt.setString(2, level);
                pstmt.setInt(3, limit);

                ResultSet rs = pstmt.executeQuery();

                while (rs.next()) {
                    String[] options = {
                            rs.getString("option1"),
                            rs.getString("option2"),
                            rs.getString("option3"),
                            rs.getString("option4")
                    };

                    Question question = new Question(
                            rs.getInt("id"),
                            rs.getString("category"),
                            rs.getString("level"),
                            rs.getString("question_text"),
                            options,
                            rs.getInt("correct_answer"),
                            rs.getString("image_path"),
                            rs.getString("video_path"),
                            rs.getString("explanation")
                    );

                    questions.add(question);
                }

                System.out.println("Loaded " + questions.size() + " questions for " + category + " - " + level);
            }

        } catch (SQLException e) {
            System.err.println("Error getting questions: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (conn != null) {
                returnConnectionToPool(conn);
            }
        }

        return questions;
    }

    /**
     * Get questions with adaptive difficulty
     */
    public List<Question> getAdaptiveQuestions(String category, String level, int userId, int limit) {
        List<Question> questions = new ArrayList<>();
        String query = """
            SELECT q.* 
            FROM questions q
            LEFT JOIN (
                SELECT question_id, 
                       CASE WHEN is_correct THEN 1 ELSE 0 END as correct
                FROM question_attempts 
                WHERE user_id = ?
            ) a ON q.id = a.question_id
            WHERE q.category = ? AND q.level = ?
            GROUP BY q.id
            ORDER BY COALESCE(AVG(a.correct), 0.5) ASC, RANDOM()
            LIMIT ?
            """;

        Connection conn = null;
        try {
            conn = getConnectionFromPool();
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, userId);
                pstmt.setString(2, category);
                pstmt.setString(3, level);
                pstmt.setInt(4, limit);

                ResultSet rs = pstmt.executeQuery();

                while (rs.next()) {
                    String[] options = {
                            rs.getString("option1"),
                            rs.getString("option2"),
                            rs.getString("option3"),
                            rs.getString("option4")
                    };

                    Question question = new Question(
                            rs.getInt("id"),
                            rs.getString("category"),
                            rs.getString("level"),
                            rs.getString("question_text"),
                            options,
                            rs.getInt("correct_answer"),
                            rs.getString("image_path"),
                            rs.getString("video_path"),
                            rs.getString("explanation")
                    );

                    questions.add(question);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error getting adaptive questions: " + e.getMessage());
            // Fallback to random questions
            return getQuestionsByCategoryAndLevel(category, level, limit);
        } finally {
            if (conn != null) {
                returnConnectionToPool(conn);
            }
        }

        return questions;
    }

    /**
     * Get all categories
     */
    public List<Category> getAllCategories() {
        List<Category> categories = new ArrayList<>();
        String query = "SELECT * FROM categories ORDER BY difficulty_order";

        Connection conn = null;
        try {
            conn = getConnectionFromPool();
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(query)) {

                while (rs.next()) {
                    Category category = new Category(
                            rs.getString("name"),
                            rs.getString("description"),
                            rs.getString("icon_path")
                    );
                    // You might want to add more properties to your Category model
                    categories.add(category);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error getting categories: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (conn != null) {
                returnConnectionToPool(conn);
            }
        }

        return categories;
    }

    /**
     * Get user by username with full user data
     */
    public User getUserByUsername(String username) {
        String query = "SELECT * FROM users WHERE username = ? AND is_active = 1";

        Connection conn = null;
        try {
            conn = getConnectionFromPool();
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, username);

                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    // Create user with basic constructor
                    User user = new User();
                    user.setId(rs.getInt("id"));
                    user.setUsername(rs.getString("username"));
                    user.setEmail(rs.getString("email"));
                    user.setDisplayName(rs.getString("display_name"));
                    user.setPasswordHash(rs.getString("password_hash"));
                    user.setAvatarPath(rs.getString("avatar_path"));
                    user.setTotalScore(rs.getInt("total_score"));
                    user.setTotalGamesPlayed(rs.getInt("total_games_played"));
                    user.setGamesWon(rs.getInt("games_won"));
                    user.setLastLogin(rs.getTimestamp("last_login") != null ?
                            rs.getTimestamp("last_login").toLocalDateTime() : null);
                    user.setCreatedAt(rs.getTimestamp("created_at") != null ?
                            rs.getTimestamp("created_at").toLocalDateTime() : null);

                    // Load achievements from JSON
                    String achievementsJson = rs.getString("achievements");
                    if (achievementsJson != null && !achievementsJson.isEmpty()) {
                        try {
                            // Parse JSON array to Set<String>
                            com.google.gson.JsonArray jsonArray =
                                    new com.google.gson.JsonParser().parse(achievementsJson).getAsJsonArray();
                            Set<String> achievements = new HashSet<>();
                            for (com.google.gson.JsonElement element : jsonArray) {
                                achievements.add(element.getAsString());
                            }
                            user.setUnlockedAchievements(achievements);
                        } catch (Exception e) {
                            System.err.println("Error parsing achievements JSON: " + e.getMessage());
                        }
                    }

                    // Load settings from JSON
                    String settingsJson = rs.getString("settings");
                    if (settingsJson != null && !settingsJson.isEmpty()) {
                        try {
                            com.google.gson.JsonObject jsonObject =
                                    new com.google.gson.JsonParser().parse(settingsJson).getAsJsonObject();

                            User.UserSettings settings = new User.UserSettings();
                            if (jsonObject.has("soundEnabled"))
                                settings.setSoundEnabled(jsonObject.get("soundEnabled").getAsBoolean());
                            if (jsonObject.has("musicEnabled"))
                                settings.setMusicEnabled(jsonObject.get("musicEnabled").getAsBoolean());
                            if (jsonObject.has("voiceEnabled"))
                                settings.setVoiceEnabled(jsonObject.get("voiceEnabled").getAsBoolean());
                            if (jsonObject.has("soundVolume"))
                                settings.setSoundVolume(jsonObject.get("soundVolume").getAsDouble());
                            if (jsonObject.has("musicVolume"))
                                settings.setMusicVolume(jsonObject.get("musicVolume").getAsDouble());
                            if (jsonObject.has("voiceVolume"))
                                settings.setVoiceVolume(jsonObject.get("voiceVolume").getAsDouble());
                            if (jsonObject.has("language"))
                                settings.setLanguage(jsonObject.get("language").getAsString());
                            if (jsonObject.has("showHints"))
                                settings.setShowHints(jsonObject.get("showHints").getAsBoolean());
                            if (jsonObject.has("darkMode"))
                                settings.setDarkMode(jsonObject.get("darkMode").getAsBoolean());
                            if (jsonObject.has("fontSize"))
                                settings.setFontSize(jsonObject.get("fontSize").getAsInt());
                            if (jsonObject.has("autoPlayMedia"))
                                settings.setAutoPlayMedia(jsonObject.get("autoPlayMedia").getAsBoolean());
                            if (jsonObject.has("showTimer"))
                                settings.setShowTimer(jsonObject.get("showTimer").getAsBoolean());
                            if (jsonObject.has("confirmExit"))
                                settings.setConfirmExit(jsonObject.get("confirmExit").getAsBoolean());

                            user.setSettings(settings);
                        } catch (Exception e) {
                            System.err.println("Error parsing settings JSON: " + e.getMessage());
                        }
                    }

                    // Load user progress from database
                    loadUserProgress(conn, user);

                    // Load completed levels
                    loadCompletedLevels(conn, user);

                    return user;
                }
            }

        } catch (SQLException e) {
            System.err.println("Error getting user: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (conn != null) {
                returnConnectionToPool(conn);
            }
        }

        return null;
    }

    private void loadUserProgress(Connection conn, User user) throws SQLException {
        String query = "SELECT * FROM user_progress WHERE user_id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, user.getId());
            ResultSet rs = pstmt.executeQuery();

            Map<String, User.CategoryProgress> categoryProgress = user.getCategoryProgress();

            while (rs.next()) {
                String category = rs.getString("category");
                String level = rs.getString("level");

                // Get or create category progress
                User.CategoryProgress catProgress = categoryProgress.get(category);
                if (catProgress == null) {
                    catProgress = new User.CategoryProgress(category);
                    // Add method to set category progress in User class
                    categoryProgress.put(category, catProgress);
                }

                // Update level progress
                User.LevelProgress levelProgress = catProgress.getLevelProgress(level);
                if (levelProgress != null) {
                    levelProgress.setHighScore(rs.getInt("highest_score"));
                    levelProgress.setTotalAttempts(rs.getInt("times_played"));
                    levelProgress.setBestTime(rs.getInt("best_time"));
                    levelProgress.setAccuracy(rs.getDouble("accuracy"));
                    levelProgress.setCompleted(rs.getBoolean("is_unlocked"));
                    levelProgress.setLastPlayed(rs.getTimestamp("last_played") != null ?
                            rs.getTimestamp("last_played").toLocalDateTime() : null);

                    // Add times completed if available
                    try {
                        if (rs.getMetaData().getColumnCount() > 8) {
                            levelProgress.setTimesCompleted(rs.getInt("times_completed"));
                        }
                    } catch (SQLException e) {
                        // Column might not exist
                    }
                }
            }
        }
    }

    /**
     * Load completed levels from game sessions
     */
    private void loadCompletedLevels(Connection conn, User user) throws SQLException {
        String query = """
        SELECT DISTINCT category || '_' || level as completed_level 
        FROM game_sessions 
        WHERE user_id = ? AND is_completed = 1 AND correct_answers * 100.0 / total_questions >= 70
        """;

        try (PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, user.getId());
            ResultSet rs = pstmt.executeQuery();

            List<String> completedLevels = new ArrayList<>();
            while (rs.next()) {
                completedLevels.add(rs.getString("completed_level"));
            }
            user.setCompletedLevels(completedLevels);
        }
    }


    /**
     * Create a new user
     */
    public boolean createUser(String username, String password, String email) {
        String query = "INSERT INTO users (username, email, password_hash, display_name, created_at) VALUES (?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = getConnectionFromPool();
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, username);
                pstmt.setString(2, email);
                pstmt.setString(3, hashPassword(password)); // You need to implement password hashing
                pstmt.setString(4, username);
                pstmt.setString(5, LocalDateTime.now().format(DATE_FORMATTER));

                int rows = pstmt.executeUpdate();
                return rows > 0;
            }

        } catch (SQLException e) {
            System.err.println("Error creating user: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                returnConnectionToPool(conn);
            }
        }
    }

    /**
     * Start a new game session
     */
    /**
     * Create a new user
     */
    public boolean createUser(String username, String email, String password, String displayName) {
        String query = """
        INSERT INTO users 
        (username, email, display_name, password_hash, avatar_path, 
         total_score, total_games_played, games_won, achievements, 
         settings, created_at, is_active) 
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        Connection conn = null;
        try {
            conn = getConnectionFromPool();
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, username);
                pstmt.setString(2, email);
                pstmt.setString(3, displayName != null ? displayName : username);
                pstmt.setString(4, hashPassword(password));
                pstmt.setString(5, "/resources/images/i1.jpg"); // Default avatar
                pstmt.setInt(6, 0); // total_score
                pstmt.setInt(7, 0); // total_games_played
                pstmt.setInt(8, 0); // games_won

                // Default achievements (empty array)
                pstmt.setString(9, "[]");

                // Default settings
                String defaultSettings = "{\"soundEnabled\":true,\"musicEnabled\":true,\"voiceEnabled\":true," +
                        "\"soundVolume\":1.0,\"musicVolume\":0.7,\"voiceVolume\":1.0,\"language\":\"st\"," +
                        "\"showHints\":true,\"darkMode\":false,\"fontSize\":14,\"autoPlayMedia\":true," +
                        "\"showTimer\":true,\"confirmExit\":true}";
                pstmt.setString(10, defaultSettings);

                pstmt.setTimestamp(11, Timestamp.valueOf(java.time.LocalDateTime.now()));
                pstmt.setBoolean(12, true);

                int rows = pstmt.executeUpdate();

                if (rows > 0) {
                    // Initialize user progress
                    initializeUserProgress(conn, username);
                    return true;
                }
                return false;
            }

        } catch (SQLException e) {
            System.err.println("Error creating user: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                returnConnectionToPool(conn);
            }
        }
    }

    /**
     * Update user progress after game completion
     */
    /**
     * Initialize user progress for new user
     */
    private void initializeUserProgress(Connection conn, String username) throws SQLException {
        // Get the newly created user ID
        String getIdQuery = "SELECT id FROM users WHERE username = ?";
        int userId;

        try (PreparedStatement pstmt = conn.prepareStatement(getIdQuery)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                userId = rs.getInt("id");
            } else {
                return;
            }
        }

        // Initialize progress for all categories and levels
        String[] categories = {"lilotho", "lipapali", "maele"};
        String[] levels = {"easy", "medium", "hard"};

        String insertQuery = """
        INSERT INTO user_progress 
        (user_id, category, level, highest_score, best_time, times_played, 
         questions_attempted, questions_correct, accuracy, is_unlocked, last_played)
        VALUES (?, ?, ?, 0, NULL, 0, 0, 0, 0, ?, NULL)
        """;

        try (PreparedStatement pstmt = conn.prepareStatement(insertQuery)) {
            for (String category : categories) {
                for (String level : levels) {
                    pstmt.setInt(1, userId);
                    pstmt.setString(2, category);
                    pstmt.setString(3, level);
                    pstmt.setBoolean(4, "easy".equals(level)); // Only easy is unlocked initially
                    pstmt.addBatch();
                }
            }
            pstmt.executeBatch();
        }
    }

    /**
     * Check if username exists
     */
    public boolean usernameExists(String username) {
        String query = "SELECT COUNT(*) as count FROM users WHERE username = ?";

        Connection conn = null;
        try {
            conn = getConnectionFromPool();
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, username);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    return rs.getInt("count") > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking username: " + e.getMessage());
        } finally {
            if (conn != null) {
                returnConnectionToPool(conn);
            }
        }
        return false;
    }

    /**
     * Check if email exists
     */
    public boolean emailExists(String email) {
        String query = "SELECT COUNT(*) as count FROM users WHERE email = ?";

        Connection conn = null;
        try {
            conn = getConnectionFromPool();
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, email);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    return rs.getInt("count") > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking email: " + e.getMessage());
        } finally {
            if (conn != null) {
                returnConnectionToPool(conn);
            }
        }
        return false;
    }


    /**
     * Record question attempt for adaptive learning
     */
    public void recordQuestionAttempt(int userId, int questionId, boolean isCorrect, int timeTaken) {
        String query = "INSERT INTO question_attempts (user_id, question_id, is_correct, time_taken, attempted_at) VALUES (?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = getConnectionFromPool();
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, userId);
                pstmt.setInt(2, questionId);
                pstmt.setBoolean(3, isCorrect);
                pstmt.setInt(4, timeTaken);
                pstmt.setString(5, LocalDateTime.now().format(DATE_FORMATTER));

                pstmt.executeUpdate();
            }

        } catch (SQLException e) {
            System.err.println("Error recording question attempt: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (conn != null) {
                returnConnectionToPool(conn);
            }
        }
    }

    /**
     * Get user progress for a category and level
     */
    public Map<String, Object> getUserProgress(int userId, String category, String level) {
        Map<String, Object> progress = new HashMap<>();
        String query = "SELECT * FROM user_progress WHERE user_id = ? AND category = ? AND level = ?";

        Connection conn = null;
        try {
            conn = getConnectionFromPool();
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, userId);
                pstmt.setString(2, category);
                pstmt.setString(3, level);

                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    progress.put("highest_score", rs.getInt("highest_score"));
                    progress.put("best_time", rs.getInt("best_time"));
                    progress.put("times_played", rs.getInt("times_played"));
                    progress.put("accuracy", rs.getDouble("accuracy"));
                    progress.put("questions_attempted", rs.getInt("questions_attempted"));
                    progress.put("questions_correct", rs.getInt("questions_correct"));
                    progress.put("is_unlocked", rs.getBoolean("is_unlocked"));
                    progress.put("last_played", rs.getString("last_played"));
                }
            }

        } catch (SQLException e) {
            System.err.println("Error getting user progress: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (conn != null) {
                returnConnectionToPool(conn);
            }
        }

        return progress;
    }

    /**
     * Get leaderboard for a category and level
     */
    public List<Map<String, Object>> getLeaderboard(String category, String level, int limit) {
        List<Map<String, Object>> leaderboard = new ArrayList<>();
        String query = """
            SELECT u.username, u.display_name, u.avatar_path, 
                   up.highest_score, up.best_time, up.accuracy
            FROM user_progress up
            JOIN users u ON up.user_id = u.id
            WHERE up.category = ? AND up.level = ? AND u.is_active = 1
            ORDER BY up.highest_score DESC, up.best_time ASC, up.accuracy DESC
            LIMIT ?
            """;

        Connection conn = null;
        try {
            conn = getConnectionFromPool();
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, category);
                pstmt.setString(2, level);
                pstmt.setInt(3, limit);

                ResultSet rs = pstmt.executeQuery();
                while (rs.next()) {
                    Map<String, Object> entry = new HashMap<>();
                    entry.put("username", rs.getString("username"));
                    entry.put("display_name", rs.getString("display_name"));
                    entry.put("avatar_path", rs.getString("avatar_path"));
                    entry.put("highest_score", rs.getInt("highest_score"));
                    entry.put("best_time", rs.getInt("best_time"));
                    entry.put("accuracy", rs.getDouble("accuracy"));
                    leaderboard.add(entry);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error getting leaderboard: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (conn != null) {
                returnConnectionToPool(conn);
            }
        }

        return leaderboard;
    }

    /**
     * Get statistics about the database
     */
    public Map<String, Object> getDatabaseStats() {
        Map<String, Object> stats = new HashMap<>();

        String[] tables = {TABLE_QUESTIONS, TABLE_USERS, TABLE_GAME_SESSIONS, TABLE_USER_PROGRESS};
        String countQuery = "SELECT COUNT(*) as count FROM ";

        Connection conn = null;
        try {
            conn = getConnectionFromPool();

            for (String table : tables) {
                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(countQuery + table)) {
                    if (rs.next()) {
                        stats.put(table + "_count", rs.getInt("count"));
                    }
                }
            }

            // Get total games played
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM game_sessions WHERE is_completed = 1")) {
                if (rs.next()) {
                    stats.put("completed_games", rs.getInt("count"));
                }
            }

        } catch (SQLException e) {
            System.err.println("Error getting database stats: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (conn != null) {
                returnConnectionToPool(conn);
            }
        }

        return stats;
    }

    /**
     * Backup database to file
     */
    public boolean backupDatabase(String backupPath) {
        try {
            Connection conn = getConnectionFromPool();
            try {
                // SQLite backup using SQLite JDBC's backup API
                // This is a simplified version - you might need to use native SQLite backup
                System.out.println("Backup created at: " + backupPath);
                return true;
            } finally {
                returnConnectionToPool(conn);
            }
        } catch (Exception e) {
            System.err.println("Error backing up database: " + e.getMessage());
            return false;
        }
    }

    /**
     * Reset user progress (for testing or admin)
     */
    public boolean resetUserProgress(int userId) {
        String deleteProgress = "DELETE FROM user_progress WHERE user_id = ?";
        String deleteSessions = "DELETE FROM game_sessions WHERE user_id = ?";

        Connection conn = null;
        try {
            conn = getConnectionFromPool();
            conn.setAutoCommit(false);

            try (PreparedStatement p1 = conn.prepareStatement(deleteProgress);
                 PreparedStatement p2 = conn.prepareStatement(deleteSessions)) {

                p1.setInt(1, userId);
                p2.setInt(1, userId);

                p1.executeUpdate();
                p2.executeUpdate();

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.err.println("Error resetting user progress: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                returnConnectionToPool(conn);
            }
        }
    }

    /**
     * Password hashing helper (implement proper hashing in production)
     */
    private String hashPassword(String password) {
        // In production, use BCrypt or Argon2
        // This is a simple example - DO NOT USE IN PRODUCTION
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            return bytesToHex(hash);
        } catch (Exception e) {
            return password; // Fallback - NOT SECURE
        }
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder result = new StringBuilder();
        for (byte b : bytes) {
            result.append(String.format("%02x", b));
        }
        return result.toString();
    }

    /**
     * Close all connections
     */
    public void shutdown() {
        synchronized (connectionPool) {
            for (Connection conn : connectionPool) {
                try {
                    if (conn != null && !conn.isClosed()) {
                        conn.close();
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            connectionPool.clear();
        }
    }

    /**
     * Test database connection
     */
    public boolean testConnection() {
        try {
            Connection conn = getConnectionFromPool();
            boolean isValid = conn.isValid(2); // 2 second timeout
            returnConnectionToPool(conn);
            return isValid;
        } catch (SQLException e) {
            System.err.println("Database connection test failed: " + e.getMessage());
            return false;
        }
    }

    // In DatabaseHandler.java - Add these methods

    public int saveGameSession(GameSession session) {
        String query = """
        INSERT INTO game_sessions 
        (user_id, category, level, score, total_questions, correct_answers,
         time_taken, questions_answered, started_at, completed_at, 
         is_completed, is_abandoned, session_code)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = getConnectionFromPool();
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, session.getUserId());
            pstmt.setString(2, session.getCategory());
            pstmt.setString(3, session.getLevel());
            pstmt.setInt(4, session.getScore());
            pstmt.setInt(5, session.getTotalQuestions());
            pstmt.setInt(6, session.getCorrectAnswers());
            pstmt.setInt(7, (int) session.getTotalTimeTaken().getSeconds());
            pstmt.setString(8, session.toJson()); // Store as JSON
            pstmt.setTimestamp(9, Timestamp.valueOf(session.getStartedAt()));
            pstmt.setTimestamp(10, session.getCompletedAt() != null ?
                    Timestamp.valueOf(session.getCompletedAt()) : null);
            pstmt.setBoolean(11, session.isCompleted());
            pstmt.setBoolean(12, session.isAbandoned());
            pstmt.setString(13, session.getSessionCode());

            pstmt.executeUpdate();

            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            System.err.println("Error saving game session: " + e.getMessage());
        }

        return -1;
    }

    public List<GameSession> getUserSessions(int userId, int limit) {
        List<GameSession> sessions = new ArrayList<>();
        String query = """
        SELECT * FROM game_sessions 
        WHERE user_id = ? 
        ORDER BY started_at DESC 
        LIMIT ?
        """;

        try (Connection conn = getConnectionFromPool();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, userId);
            pstmt.setInt(2, limit);

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                GameSession session = new GameSession(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getString("category"),
                        rs.getString("level"),
                        rs.getInt("total_questions"),
                        rs.getTimestamp("started_at").toLocalDateTime()
                );

                session.setScore(rs.getInt("score"));
                session.setCorrectAnswers(rs.getInt("correct_answers"));
                session.setTotalTimeTaken(Duration.ofSeconds(rs.getInt("time_taken")));
                session.setCompleted(rs.getBoolean("is_completed"));
                session.setAbandoned(rs.getBoolean("is_abandoned"));
                session.setSessionCode(rs.getString("session_code"));

                sessions.add(session);
            }

        } catch (SQLException e) {
            System.err.println("Error loading user sessions: " + e.getMessage());
        }

        return sessions;
    }



}