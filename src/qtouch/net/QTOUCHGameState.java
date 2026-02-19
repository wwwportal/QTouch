package qtouch.net;

/**
 * QTOUCHGameState - Model class representing a saved game state.
 *
 * Corresponds to the 'games' table in the database:
 * CREATE TABLE games (
 *     id INTEGER PRIMARY KEY AUTOINCREMENT,
 *     game_name TEXT NOT NULL,
 *     game_data TEXT NOT NULL
 * );
 *
 * The game_data field contains a serialized QTouchModel in the format:
 * BoardState$CurrentPlayer$Dice$P1Name$P1TD$P1Cards$P2Name$P2TD$P2Cards$DrawPile$DiscardPile
 *
 * @author Yassine Amraoui
 * @version 1.0
 * @since 2025-11-28
 */
public class QTOUCHGameState {

    /**
     * Game's unique ID (database primary key).
     */
    private int id;

    /**
     * User-provided name for the game (e.g., "MyGame", "TestGame").
     */
    private String gameName;

    /**
     * Serialized game state string.
     * Contains the complete QTouchModel state in string format.
     */
    private String gameData;

    /**
     * Default constructor.
     */
    public QTOUCHGameState() {
        this.id = -1;
        this.gameName = "";
        this.gameData = "";
    }

    /**
     * Constructor with game name and data (for new games).
     *
     * @param gameName The name of the game
     * @param gameData The serialized game state
     */
    public QTOUCHGameState(String gameName, String gameData) {
        this.id = -1;  // Will be assigned by database
        this.gameName = gameName;
        this.gameData = gameData;
    }

    /**
     * Constructor with all fields (for existing games from database).
     *
     * @param id The game ID
     * @param gameName The name of the game
     * @param gameData The serialized game state
     */
    public QTOUCHGameState(int id, String gameName, String gameData) {
        this.id = id;
        this.gameName = gameName;
        this.gameData = gameData;
    }

    /**
     * Gets the game ID.
     *
     * @return The game ID
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the game ID.
     *
     * @param id The game ID
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Gets the game name.
     *
     * @return The game name
     */
    public String getGameName() {
        return gameName;
    }

    /**
     * Sets the game name.
     *
     * @param gameName The game name
     */
    public void setGameName(String gameName) {
        this.gameName = gameName;
    }

    /**
     * Gets the serialized game data.
     *
     * @return The game data string
     */
    public String getGameData() {
        return gameData;
    }

    /**
     * Sets the serialized game data.
     *
     * @param gameData The game data string
     */
    public void setGameData(String gameData) {
        this.gameData = gameData;
    }

    /**
     * Validates if the game state has valid data.
     *
     * @return true if gameName and gameData are not empty
     */
    public boolean isValid() {
        return gameName != null && !gameName.trim().isEmpty() &&
               gameData != null && !gameData.isEmpty();
    }

    /**
     * Validates if the game data follows the correct serialization format.
     * Expected format: BoardState$CurrentPlayer$Dice$...$...$...$...$...$...$DrawPile$DiscardPile
     * Minimum 10 fields separated by $.
     *
     * @return true if gameData has correct format
     */
    public boolean isValidFormat() {
        if (gameData == null || gameData.isEmpty()) {
            return false;
        }
        String[] parts = gameData.split("\\$");
        if (parts.length < 10) {
            return false;
        }

        // Validate board state (first field)
        if (!parts[0].matches("[P0I1JM]")) {
            return false;
        }

        // Validate current player (second field)
        if (!parts[1].matches("[01]")) {
            return false;
        }

        // Validate dice (third field)
        if (!parts[2].matches("[01]")) {
            return false;
        }

        // Validate touchdowns are integers (positions 4 and 7)
        try {
            Integer.parseInt(parts[4]);
            Integer.parseInt(parts[7]);
        } catch (NumberFormatException e) {
            return false;
        }

        return true;
    }

    /**
     * Returns a string representation of the game state.
     *
     * @return String in format "GameState[id=X, name=Y, dataLength=Z]"
     */
    @Override
    public String toString() {
        return "GameState[id=" + id + ", name=" + gameName +
               ", dataLength=" + (gameData != null ? gameData.length() : 0) + "]";
    }

    /**
     * Returns a detailed string with partial game data for debugging.
     *
     * @return Detailed string representation
     */
    public String toDetailedString() {
        String dataPreview = gameData != null && gameData.length() > 50 ?
                            gameData.substring(0, 50) + "..." :
                            gameData;
        return "GameState[id=" + id + ", name=" + gameName +
               ", data=" + dataPreview + "]";
    }

    /**
     * Checks equality based on ID.
     *
     * @param obj The object to compare
     * @return true if same game ID
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        QTOUCHGameState game = (QTOUCHGameState) obj;
        return id == game.id;
    }

    /**
     * Generates hash code based on ID.
     *
     * @return Hash code
     */
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
