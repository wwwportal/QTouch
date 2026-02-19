package qtouch.net;

/**
 * QTOUCHProtocol - Protocol constants for QTouch client/server communication.
 *
 * Defines the protocol codes, separators, and default values used for network
 * communication between QTouch clients and server.
 *
 * Protocol Format: ClientID#ProtocolCode#[AdditionalData]
 *
 * @author Yassine Amraoui
 * @version 1.0
 * @since 2025-11-28
 */
public class QTOUCHProtocol {

    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private QTOUCHProtocol() {
        // Utility class
    }

    // Protocol Codes
    /**
     * P0 - End/Disconnect protocol code.
     * Format: ClientID#P0
     * Direction: Client → Server
     * Meaning: Client is disconnecting from server
     */
    public static final String P0 = "P0";

    /**
     * P1 - Send Game protocol code.
     * Format: ClientID#P1#GameName#GameData
     * Direction: Client → Server
     * Meaning: Client is sending a game to be stored in database
     */
    public static final String P1 = "P1";

    /**
     * P2 - Request Game protocol code.
     * Format: ClientID#P2 (request)
     * Format: ClientID#GameName#GameData (response)
     * Direction: Client → Server (request), Server → Client (response)
     * Meaning: Client requests random game from database
     */
    public static final String P2 = "P2";

    // Separators
    /**
     * Primary separator between protocol fields.
     * Used to separate ClientID, ProtocolCode, and Data fields.
     * Example: "1#P1#MyGame#..."
     */
    public static final String FIELD_SEPARATOR = "#";

    /**
     * Secondary separator within serialized game data.
     * Used to separate individual data elements in QTouchModel serialization.
     * Example: "P$0$1$Player1$0$H,S,X$..."
     */
    public static final String DATA_SEPARATOR = "$";

    /**
     * Separator for card lists within game data.
     * Used to separate individual cards in player hands and piles.
     * Example: "H,S,X" or "Y,Z,XY,XZH"
     */
    public static final String CARD_SEPARATOR = ",";

    // Default Network Configuration
    /**
     * Default server port number.
     */
    public static final int DEFAULT_PORT = 12345;

    /**
     * Default server host address.
     */
    public static final String DEFAULT_HOST = "localhost";

    /**
     * Maximum number of pending connections in server queue.
     */
    public static final int BACKLOG = 50;

    /**
     * Socket timeout in milliseconds (5 minutes).
     */
    public static final int SOCKET_TIMEOUT = 300000;

    // Protocol Message Templates
    /**
     * Creates a P0 (disconnect) protocol message.
     *
     * @param clientID The client ID
     * @return Formatted P0 message: "ClientID#P0"
     */
    public static String createP0Message(int clientID) {
        return clientID + FIELD_SEPARATOR + P0;
    }

    /**
     * Creates a P1 (send game) protocol message.
     *
     * @param clientID The client ID
     * @param gameName The name of the game
     * @param gameData The serialized game data
     * @return Formatted P1 message: "ClientID#P1#GameName#GameData"
     */
    public static String createP1Message(int clientID, String gameName, String gameData) {
        return clientID + FIELD_SEPARATOR + P1 + FIELD_SEPARATOR +
               gameName + FIELD_SEPARATOR + gameData;
    }

    /**
     * Creates a P2 (request game) protocol message.
     *
     * @param clientID The client ID
     * @return Formatted P2 message: "ClientID#P2"
     */
    public static String createP2Message(int clientID) {
        return clientID + FIELD_SEPARATOR + P2;
    }

    /**
     * Creates a P2 response (game data) protocol message.
     *
     * @param clientID The client ID
     * @param gameName The name of the game
     * @param gameData The serialized game data
     * @return Formatted P2 response: "ClientID#GameName#GameData"
     */
    public static String createP2Response(int clientID, String gameName, String gameData) {
        return clientID + FIELD_SEPARATOR + gameName + FIELD_SEPARATOR + gameData;
    }

    /**
     * Validates if a message follows the correct protocol format.
     *
     * @param message The message to validate
     * @return true if message has at least 2 fields separated by #
     */
    public static boolean isValidMessage(String message) {
        if (message == null || message.isEmpty()) {
            return false;
        }
        String[] parts = message.split(FIELD_SEPARATOR);
        return parts.length >= 2;
    }

    /**
     * Extracts the client ID from a protocol message.
     *
     * @param message The protocol message
     * @return The client ID, or -1 if invalid
     */
    public static int extractClientID(String message) {
        try {
            String[] parts = message.split(FIELD_SEPARATOR);
            return Integer.parseInt(parts[0]);
        } catch (Exception e) {
            return -1;
        }
    }

    /**
     * Extracts the protocol code from a protocol message.
     *
     * @param message The protocol message
     * @return The protocol code (P0, P1, P2), or empty string if invalid
     */
    public static String extractProtocolCode(String message) {
        try {
            String[] parts = message.split(FIELD_SEPARATOR);
            return parts[1];
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Splits a protocol message into its component parts.
     *
     * @param message The protocol message
     * @param limit Maximum number of parts (use 0 for unlimited)
     * @return Array of message parts
     */
    public static String[] parseMessage(String message, int limit) {
        if (limit > 0) {
            return message.split(FIELD_SEPARATOR, limit);
        }
        return message.split(FIELD_SEPARATOR);
    }
}
