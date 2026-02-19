package qtouch.net;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * QTOUCHDBConfig - Database configuration and operations for QTouch system.
 *
 * Handles all database operations including:
 * - Creating and managing SQLite database connection
 * - Creating tables (users, games)
 * - User operations (insert, validate, retrieve)
 * - Game operations (insert, retrieve random, retrieve all)
 *
 * Database Schema:
 * - users(id, name, password)
 * - games(id, game_name, game_data)
 *
 * @author Yassine Amraoui
 * @version 1.0
 * @since 2025-11-28
 */
public class QTOUCHDBConfig {

    /**
     * Database directory.
     */
    private static final String DB_DIR = "data";

    /**
     * Database file path (file-based database).
     */
    private static final String DB_FILE = DB_DIR + File.separator + "QTouch.db";

    /**
     * Database connection URL.
     * Use "jdbc:sqlite:QTouch.db" for file-based
     * Use "jdbc:sqlite::memory:" for in-memory
     */
    private static final String DB_URL = "jdbc:sqlite:" + DB_FILE;

    /**
     * Database connection instance.
     */
    private Connection connection;

    /**
     * Constructor - initializes database connection.
     *
     * @throws SQLException if connection fails
     */
    public QTOUCHDBConfig() throws SQLException {
        connect();
    }

    /**
     * Establishes connection to SQLite database.
     *
     * @throws SQLException if connection fails
     */
    private void connect() throws SQLException {
        try {
            ensureDataDirectory();
            // Load SQLite JDBC driver
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(DB_URL);
            System.out.println("Database connection established: " + DB_URL);
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite JDBC driver not found", e);
        }
    }

    /**
     * Ensures the data directory exists for the database file.
     */
    private void ensureDataDirectory() {
        File dir = new File(DB_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    /**
     * Creates the users and games tables if they don't exist.
     *
     * @throws SQLException if table creation fails
     */
    public void createTables() throws SQLException {
        String createUsersTable = """
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL UNIQUE,
                password TEXT NOT NULL
            );
        """;

        String createGamesTable = """
            CREATE TABLE IF NOT EXISTS games (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                game_name TEXT NOT NULL,
                game_data TEXT NOT NULL
            );
        """;

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createUsersTable);
            stmt.execute(createGamesTable);
            System.out.println("Tables created successfully");
        }
    }

    /**
     * Drops all tables (for reset/testing).
     * WARNING: This deletes all data!
     *
     * @throws SQLException if drop fails
     */
    public void dropTables() throws SQLException {
        String dropUsers = "DROP TABLE IF EXISTS users;";
        String dropGames = "DROP TABLE IF EXISTS games;";

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(dropUsers);
            stmt.execute(dropGames);
            System.out.println("Tables dropped successfully");
        }
    }

    /**
     * Resets database by dropping and recreating all tables.
     *
     * @throws SQLException if reset fails
     */
    public void resetDatabase() throws SQLException {
        dropTables();
        createTables();
        System.out.println("Database reset successfully");
    }

    // ==================== USER OPERATIONS ====================

    /**
     * Inserts a new user into the database.
     *
     * @param user The QTOUCHUser to insert (name and password)
     * @return true if insert successful, false if username already exists
     * @throws SQLException if database error occurs
     */
    public boolean insertUser(QTOUCHUser user) throws SQLException {
        String sql = "INSERT INTO users (name, password) VALUES (?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, user.getName());
            pstmt.setString(2, user.getPassword());
            pstmt.executeUpdate();
            System.out.println("User inserted: " + user.getName());
            return true;
        } catch (SQLException e) {
            // Check if error is due to UNIQUE constraint
            if (e.getMessage().contains("UNIQUE")) {
                System.out.println("User already exists: " + user.getName());
                return false;
            }
            throw e;
        }
    }

    /**
     * Validates user credentials against database.
     *
     * @param name The username
     * @param password The password
     * @return QTOUCHUser if valid, null if invalid
     * @throws SQLException if database error occurs
     */
    public QTOUCHUser validateUser(String name, String password) throws SQLException {
        String sql = "SELECT id, name, password FROM users WHERE name = ? AND password = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, password);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("id");
                    String userName = rs.getString("name");
                    String userPass = rs.getString("password");
                    System.out.println("User validated: " + userName);
                    return new QTOUCHUser(id, userName, userPass);
                }
            }
        }
        System.out.println("Invalid credentials for: " + name);
        return null;
    }

    /**
     * Checks if a username exists in database.
     *
     * @param name The username to check
     * @return true if username exists
     * @throws SQLException if database error occurs
     */
    public boolean userExists(String name) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE name = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, name);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    /**
     * Retrieves all users from database.
     *
     * @return List of all QTOUCHUser objects
     * @throws SQLException if database error occurs
     */
    public List<QTOUCHUser> getAllUsers() throws SQLException {
        List<QTOUCHUser> users = new ArrayList<>();
        String sql = "SELECT id, name, password FROM users";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String password = rs.getString("password");
                users.add(new QTOUCHUser(id, name, password));
            }
        }
        return users;
    }

    // ==================== GAME OPERATIONS ====================

    /**
     * Inserts a game state into the database.
     *
     * @param gameState The QTOUCHGameState to insert
     * @return true if insert successful
     * @throws SQLException if database error occurs
     */
    public boolean insertGame(QTOUCHGameState gameState) throws SQLException {
        String sql = "INSERT INTO games (game_name, game_data) VALUES (?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, gameState.getGameName());
            pstmt.setString(2, gameState.getGameData());
            pstmt.executeUpdate();
            System.out.println("Game inserted: " + gameState.getGameName());
            return true;
        }
    }

    /**
     * Inserts a game with separate name and data parameters.
     *
     * @param gameName The name of the game
     * @param gameData The serialized game data
     * @return true if insert successful
     * @throws SQLException if database error occurs
     */
    public boolean insertGame(String gameName, String gameData) throws SQLException {
        return insertGame(new QTOUCHGameState(gameName, gameData));
    }

    /**
     * Retrieves a random game from the database.
     *
     * @return Random QTOUCHGameState, or null if no games exist
     * @throws SQLException if database error occurs
     */
    public QTOUCHGameState getRandomGame() throws SQLException {
        String sql = "SELECT id, game_name, game_data FROM games ORDER BY RANDOM() LIMIT 1";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                int id = rs.getInt("id");
                String gameName = rs.getString("game_name");
                String gameData = rs.getString("game_data");
                System.out.println("Random game retrieved: " + gameName);
                return new QTOUCHGameState(id, gameName, gameData);
            }
        }
        System.out.println("No games available in database");
        return null;
    }

    /**
     * Retrieves all games from database.
     *
     * @return List of all QTOUCHGameState objects
     * @throws SQLException if database error occurs
     */
    public List<QTOUCHGameState> getAllGames() throws SQLException {
        List<QTOUCHGameState> games = new ArrayList<>();
        String sql = "SELECT id, game_name, game_data FROM games";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String gameName = rs.getString("game_name");
                String gameData = rs.getString("game_data");
                games.add(new QTOUCHGameState(id, gameName, gameData));
            }
        }
        return games;
    }

    /**
     * Gets count of games in database.
     *
     * @return Number of games
     * @throws SQLException if database error occurs
     */
    public int getGameCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM games";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    /**
     * Gets count of users in database.
     *
     * @return Number of users
     * @throws SQLException if database error occurs
     */
    public int getUserCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM users";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    // ==================== DATABASE INFO ====================

    /**
     * Generates a formatted string showing all database contents.
     * Used for "Show DB" button on server.
     *
     * @return Formatted string with users and games
     * @throws SQLException if database error occurs
     */
    public String getDatabaseInfo() throws SQLException {
        StringBuilder sb = new StringBuilder();

        // Users section
        sb.append("=== USERS ===\n");
        List<QTOUCHUser> users = getAllUsers();
        if (users.isEmpty()) {
            sb.append("(No users)\n");
        } else {
            for (QTOUCHUser user : users) {
                sb.append(String.format("ID: %d, Name: %s, Pass: %s\n",
                        user.getId(), user.getName(), user.getPassword()));
            }
        }

        sb.append("\n=== GAMES ===\n");
        List<QTOUCHGameState> games = getAllGames();
        if (games.isEmpty()) {
            sb.append("(No games)\n");
        } else {
            for (QTOUCHGameState game : games) {
                String dataPreview = game.getGameData().length() > 50 ?
                        game.getGameData().substring(0, 50) + "..." :
                        game.getGameData();
                sb.append(String.format("ID: %d, Name: %s, Data: %s\n",
                        game.getId(), game.getGameName(), dataPreview));
            }
        }

        return sb.toString();
    }

    /**
     * Closes the database connection.
     */
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed");
            }
        } catch (SQLException e) {
            System.err.println("Error closing database: " + e.getMessage());
        }
    }

    /**
     * Gets the database connection (for advanced operations).
     *
     * @return The Connection object
     */
    public Connection getConnection() {
        return connection;
    }

    /**
     * Checks if database connection is open.
     *
     * @return true if connection is open
     */
    public boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}
