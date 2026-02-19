package qtouch.net;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import qtouch.GBC;
import qtouch.Player;
import qtouch.QTouchController;
import qtouch.QTouchModel;
import qtouch.QTouchView;

/**
 * QTOUCHClient - Client GUI and networking for QTouch system.
 *
 * Provides client interface with:
 * - Server connection configuration
 * - Game state management and serialization
 * - Send/Receive game to/from server
 * - Integration with A4 MVC (QTouchGUI)
 *
 * Layout:
 * - North: QTouchClient.jpg image
 * - Center: Connection controls and game buttons
 * - South: Status console
 *
 * @author Yassine Amraoui
 * @version 1.0
 * @since 2025-11-28
 */
public class QTOUCHClient extends JFrame {

    // GUI Components
    /** Username text field (read-only once connected). */
    private JTextField userField;
    /** Server host input field. */
    private JTextField serverField;
    /** Server port input field. */
    private JTextField portField;
    /** Connect button to initiate server connection. */
    private JButton connectButton;
    /** End button to disconnect from server. */
    private JButton endButton;
    /** Create new game button. */
    private JButton newGameButton;
    /** Send current game to server. */
    private JButton sendGameButton;
    /** Request a game from server. */
    private JButton receiveGameButton;
    /** Launch MVC to play current game. */
    private JButton runGameButton;
    /** Console area for status messages. */
    private JTextArea statusConsole;
    /** Scroll pane wrapping the status console. */
    private JScrollPane consoleScrollPane;

    // Networking
    /** Active socket connection to server. */
    private Socket socket;
    /** Incoming message reader. */
    private BufferedReader in;
    /** Outgoing message writer. */
    private PrintWriter out;
    /** Flag indicating connection state. */
    private boolean connected = false;
    /** Server-issued client identifier. */
    private int clientID = -1;

    // Game state
    /** Current QTouch model instance. */
    private QTouchModel model;
    /** Username for display and tagging messages. */
    private String username;

    /**
     * Constructor - initializes the client GUI.
     *
     * @param username The logged-in username
     */
    public QTOUCHClient(String username) {
        super("QTouch Client - " + username);
        this.username = username;

        initComponents();
        Dimension fixed = new Dimension(650, 520);
        pack();
        setSize(fixed);
        setMinimumSize(fixed);
        setMaximumSize(fixed);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    /**
     * Initializes all GUI components.
     */
    private void initComponents() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        int row = 0;

        // Row 0: Image
        JPanel imagePanel = createImagePanel();
        if (imagePanel != null) {
            mainPanel.add(imagePanel,
                GBC.at(0, row++)
                   .w(1, 0.0)
                   .fill(GridBagConstraints.HORIZONTAL)
                   .insets(0, 0, 8, 0));
        }

        // Row 1: Controls (connection + game buttons stacked)
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.add(createConnectionPanel(),
            GBC.at(0, 0).w(1, 0.0).fill(GridBagConstraints.HORIZONTAL));
        centerPanel.add(createGameButtonsPanel(),
            GBC.at(0, 1).w(1, 0.0).fill(GridBagConstraints.HORIZONTAL).insets(8, 0, 0, 0));
        mainPanel.add(centerPanel,
            GBC.at(0, row++)
               .w(1, 0.0)
               .fill(GridBagConstraints.HORIZONTAL)
               .insets(0, 0, 8, 0));

        // Row 2: Status Console (grows with window)
        JPanel consolePanel = createConsolePanel();
        mainPanel.add(consolePanel,
            GBC.at(0, row)
               .w(1, 1.0)
               .fill(GridBagConstraints.BOTH));

        add(mainPanel);
    }

    /**
     * Creates the image panel with QTouchClient.jpg.
     *
     * @return JPanel with image, or null if not found
     */
    private JPanel createImagePanel() {
        try {
            ImageIcon clientImage = new ImageIcon("images/QTouchClient.jpg");
            Image scaled = clientImage.getImage().getScaledInstance(520, 140, Image.SCALE_SMOOTH);
            JLabel imageLabel = new JLabel(new ImageIcon(scaled));
            imageLabel.setHorizontalAlignment(JLabel.CENTER);

            JPanel panel = new JPanel(new BorderLayout());
            panel.add(imageLabel, BorderLayout.CENTER);
            return panel;
        } catch (Exception e) {
            System.err.println("Client image not found: " + e.getMessage());
            return null;
        }
    }

    /**
     * Creates the connection panel with user, server, port fields and buttons.
     *
     * @return JPanel with connection controls
     */
    private JPanel createConnectionPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Connection"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 1: User, Server, Port
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.1;
        panel.add(new JLabel("User:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.2;
        userField = new JTextField(username, 10);
        userField.setEditable(false);
        panel.add(userField, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.1;
        panel.add(new JLabel("Server:"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.3;
        serverField = new JTextField(QTOUCHProtocol.DEFAULT_HOST, 15);
        panel.add(serverField, gbc);

        gbc.gridx = 4;
        gbc.weightx = 0.1;
        panel.add(new JLabel("Port:"), gbc);

        gbc.gridx = 5;
        gbc.weightx = 0.2;
        portField = new JTextField(String.valueOf(QTOUCHProtocol.DEFAULT_PORT), 6);
        panel.add(portField, gbc);

        // Row 2: Connect and End buttons
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 3;
        gbc.weightx = 0.5;
        connectButton = new JButton("Connect");
        connectButton.addActionListener(e -> connect());
        panel.add(connectButton, gbc);

        gbc.gridx = 3;
        gbc.gridwidth = 3;
        gbc.weightx = 0.5;
        endButton = new JButton("End");
        endButton.setEnabled(false);
        endButton.addActionListener(e -> disconnect());
        panel.add(endButton, gbc);

        return panel;
    }

    /**
     * Creates the game buttons panel.
     *
     * @return JPanel with game action buttons
     */
    private JPanel createGameButtonsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Game Actions"));

        newGameButton = new JButton("New Game");
        newGameButton.setEnabled(false);
        newGameButton.addActionListener(e -> createNewGame());
        panel.add(newGameButton);

        sendGameButton = new JButton("Send Game");
        sendGameButton.setEnabled(false);
        sendGameButton.addActionListener(e -> sendGame());
        panel.add(sendGameButton);

        receiveGameButton = new JButton("Receive Game");
        receiveGameButton.setEnabled(false);
        receiveGameButton.addActionListener(e -> receiveGame());
        panel.add(receiveGameButton);

        runGameButton = new JButton("Run Game");
        runGameButton.setEnabled(false);
        runGameButton.addActionListener(e -> runGame());
        panel.add(runGameButton);

        return panel;
    }

    /**
     * Creates the status console panel.
     *
     * @return JPanel with status console
     */
    private JPanel createConsolePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Status Console"));

        statusConsole = new JTextArea(10, 50);
        statusConsole.setEditable(false);
        statusConsole.setFont(new Font("Courier New", Font.PLAIN, 11));
        statusConsole.setBackground(new Color(240, 240, 240));

        consoleScrollPane = new JScrollPane(statusConsole);
        consoleScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        panel.add(consoleScrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Appends a message to the status console.
     *
     * @param message The message to append
     */
    private void updateStatus(String message) {
        SwingUtilities.invokeLater(() -> {
            statusConsole.append("> " + message + "\n");
            statusConsole.setCaretPosition(statusConsole.getDocument().getLength());
        });
    }

    /**
     * Connects to the server.
     */
    private void connect() {
        String server = serverField.getText().trim();
        String portStr = portField.getText().trim();

        try {
            int port = Integer.parseInt(portStr);
            if (port < 1 || port > 65535) {
                throw new NumberFormatException("Port out of range");
            }
            socket = new Socket(server, port);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            // Receive client ID from server
            String idStr = in.readLine();
            clientID = Integer.parseInt(idStr);

            connected = true;
            updateStatus("Connected as Client #" + clientID);

            // Update button states
            updateButtonStates(true);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Invalid port number",
                "Error",
                JOptionPane.ERROR_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                "Cannot connect to server: " + e.getMessage(),
                "Connection Error",
                JOptionPane.ERROR_MESSAGE);
            updateStatus("Error: Cannot connect to " + server + ":" + portStr);
        }
    }

    /**
     * Disconnects from the server.
     */
    private void disconnect() {
        if (connected && out != null) {
            // Send P0 disconnect protocol
            String message = QTOUCHProtocol.createP0Message(clientID);
            out.println(message);
        }

        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            updateStatus("Error closing connection: " + e.getMessage());
        }

        connected = false;
        updateStatus("Disconnected from server");

        // Update button states
        updateButtonStates(false);
    }

    /**
     * Updates button states based on connection status.
     *
     * @param isConnected true if connected to server
     */
    private void updateButtonStates(boolean isConnected) {
        serverField.setEnabled(!isConnected);
        portField.setEnabled(!isConnected);
        connectButton.setEnabled(!isConnected);
        endButton.setEnabled(isConnected);
        newGameButton.setEnabled(isConnected);
        receiveGameButton.setEnabled(isConnected);

        // Send/Run buttons depend on having a model
        if (isConnected && model != null) {
            sendGameButton.setEnabled(true);
            runGameButton.setEnabled(true);
        } else {
            sendGameButton.setEnabled(false);
            runGameButton.setEnabled(false);
        }
    }

    /**
     * Creates a new game instance.
     */
    private void createNewGame() {
        model = new QTouchModel();
        QTouchController controller = new QTouchController(model);
        controller.newGame();
        updateStatus("New game created");
        sendGameButton.setEnabled(true);
        runGameButton.setEnabled(true);
    }

    /**
     * Sends the current game to the server.
     */
    private void sendGame() {
        if (model == null) {
            JOptionPane.showMessageDialog(this,
                "No game to send. Create or receive a game first.",
                "No Game",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        String gameName = JOptionPane.showInputDialog(this,
            "Enter game name:",
            "Send Game",
            JOptionPane.QUESTION_MESSAGE);

        if (gameName == null || gameName.trim().isEmpty()) {
            return;  // User cancelled
        }

        try {
            String gameData = serializeGameState(model);
            String message = QTOUCHProtocol.createP1Message(clientID, gameName, gameData);
            out.println(message);

            updateStatus("Game '" + gameName + "' sent successfully");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Failed to send game: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            updateStatus("Failed to send game: " + e.getMessage());
        }
    }

    /**
     * Receives a random game from the server.
     */
    private void receiveGame() {
        try {
            // Send P2 request
            String message = QTOUCHProtocol.createP2Message(clientID);
            out.println(message);

            // Wait for response
            String response = in.readLine();

            if (response == null) {
                updateStatus("Connection lost");
                disconnect();
                return;
            }

            String[] parts = QTOUCHProtocol.parseMessage(response, 3);

            if (parts.length >= 3) {
                String gameName = parts[1];

                if (gameName.equals("ERROR")) {
                    String error = parts[2];
                    JOptionPane.showMessageDialog(this,
                        error,
                        "No Games Available",
                        JOptionPane.WARNING_MESSAGE);
                    updateStatus("Error: " + error);
                } else {
                    String gameData = parts[2];

                    // Create new model and deserialize
                    model = new QTouchModel();
                    deserializeGameState(gameData, model);

                    updateStatus("Game '" + gameName + "' received");
                    sendGameButton.setEnabled(true);
                    runGameButton.setEnabled(true);
                }
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                "Failed to receive game: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            updateStatus("Failed to receive game: " + e.getMessage());
        }
    }

    /**
     * Launches the QTouchGUI with the current model.
     */
    private void runGame() {
        if (model == null) {
            JOptionPane.showMessageDialog(this,
                "No game to run. Create or receive a game first.",
                "No Game",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        updateStatus("Launching MVC...");

        SwingUtilities.invokeLater(() -> {
            QTouchController controller = new QTouchController(model);
            controller.resumeLoadedGame();
            QTouchView view = new QTouchView(model, controller);
            view.createGUI();
            view.updateFromModel();
        });
    }

    /**
     * Serializes a QTouchModel to string format.
     * Format: BoardState$CurrentPlayer$Dice$P1Name$P1TD$P1Cards$P2Name$P2TD$P2Cards$DrawPile$DiscardPile
     *
     * @param model The model to serialize
     * @return Serialized string
     */
    private String serializeGameState(QTouchModel model) {
        StringBuilder sb = new StringBuilder();
        String sep = QTOUCHProtocol.DATA_SEPARATOR;
        String cardSep = QTOUCHProtocol.CARD_SEPARATOR;

        // Board state, current player, dice
        sb.append(model.getBoardStateLabel()).append(sep);
        sb.append(model.getCurrentPlayer()).append(sep);
        sb.append(model.getDice()).append(sep);

        // Player 1
        List<Player> players = model.getPlayers();
        Player p1 = players.get(0);
        sb.append(p1.getName()).append(sep);
        sb.append(p1.getTouchdowns()).append(sep);
        List<String> p1Cards = p1.getCards();
        sb.append(p1Cards == null || p1Cards.isEmpty() ? "" : String.join(cardSep, p1Cards))
            .append(sep);

        // Player 2
        Player p2 = players.get(1);
        sb.append(p2.getName()).append(sep);
        sb.append(p2.getTouchdowns()).append(sep);
        List<String> p2Cards = p2.getCards();
        sb.append(p2Cards == null || p2Cards.isEmpty() ? "" : String.join(cardSep, p2Cards))
            .append(sep);

        // Draw pile
        List<String> drawPile = model.getDrawPile();
        sb.append(drawPile.isEmpty() ? "" : String.join(cardSep, drawPile)).append(sep);

        // Discard pile
        List<String> discardPile = model.getDiscardPile();
        sb.append(discardPile.isEmpty() ? "" : String.join(cardSep, discardPile));

        return sb.toString();
    }

    /**
     * Deserializes a string into a QTouchModel.
     * Format: BoardState$CurrentPlayer$Dice$P1Name$P1TD$P1Cards$P2Name$P2TD$P2Cards$DrawPile$DiscardPile
     *
     * @param data Serialized string
     * @param model The model to populate
     */
    private void deserializeGameState(String data, QTouchModel model) {
        String[] parts = data.split("\\Q" + QTOUCHProtocol.DATA_SEPARATOR + "\\E", -1);

        if (parts.length < 11) {
            throw new IllegalArgumentException("Invalid game data format");
        }

        // Board state
        model.setBoardStateIndex(stateIndexFromLabel(parts[0]));

        // Current player and dice
        model.setCurrentPlayer(Integer.parseInt(parts[1]));
        model.setDice(Integer.parseInt(parts[2]));

        // Players
        List<Player> players = model.getPlayers();

        // Player 1
        Player p1 = players.get(0);
        p1.setName(parts[3]);
        p1.setTouchdowns(Integer.parseInt(parts[4]));
        p1.setCards(parseCardList(parts[5]));

        // Player 2
        Player p2 = players.get(1);
        p2.setName(parts[6]);
        p2.setTouchdowns(Integer.parseInt(parts[7]));
        p2.setCards(parseCardList(parts[8]));

        // Draw and discard piles
        model.setDrawPile(parseCardList(parts[9]));
        model.setDiscardPile(parseCardList(parts[10]));
    }

    /**
     * Converts board state label to index.
     *
     * @param label Board state label (P, 0, I, 1, J, M)
     * @return Index (0-5)
     */
    private int stateIndexFromLabel(String label) {
        switch(label) {
            case "P": return 0;  // Punt
            case "0": return 1;  // 0 yards
            case "I": return 2;  // Interception
            case "1": return 3;  // 1st down
            case "J": return 4;  // Juke
            case "M": return 5;  // Miss
            default: return 0;
        }
    }

    /**
     * Parses a comma-separated card list into a mutable list.
     *
     * @param cards String of card codes separated by CARD_SEPARATOR
     * @return List of card codes (empty if input blank)
     */
    private List<String> parseCardList(String cards) {
        if (cards == null || cards.isEmpty()) {
            return new ArrayList<>();
        }
        String[] cardArray = cards.split("\\Q" + QTOUCHProtocol.CARD_SEPARATOR + "\\E");
        List<String> result = new ArrayList<>();
        for (String card : cardArray) {
            if (card != null && !card.isEmpty()) {
                result.add(card);
            }
        }
        return result;
    }

    /**
     * Cleanup on dispose.
     */
    @Override
    public void dispose() {
        if (connected) {
            disconnect();
        }
        super.dispose();
    }

    /**
     * Main method for testing the client GUI.
     *
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            QTOUCHLogin login = new QTOUCHLogin(QTOUCHLogin.LaunchTarget.CLIENT);
            login.setVisible(true);
        });
    }
}
