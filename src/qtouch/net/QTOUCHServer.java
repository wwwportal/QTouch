package qtouch.net;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import qtouch.GBC;

/**
 * QTOUCHServer - Server GUI and networking for QTouch system.
 *
 * Provides server interface with:
 * - Port configuration
 * - Database management (Create DB, Show DB)
 * - Server control (Start, End)
 * - Status console for monitoring
 * - Client connection handling
 *
 * Layout:
 * - North: QTouchServer.jpg image
 * - Center: Control panel (port, buttons)
 * - South: Status console
 *
 * @author Yassine Amraoui
 * @version 1.0
 * @since 2025-11-28
 */
public class QTOUCHServer extends JFrame {

    // GUI Components
    /** Port input field for server socket. */
    private JTextField portField;
    /** Button to start server. */
    private JButton startButton;
    /** Button to create database tables. */
    private JButton createDBButton;
    /** Button to show database contents. */
    private JButton showDBButton;
    /** Button to end server. */
    private JButton endButton;
    /** Checkbox to finalize/close connections on exit. */
    private JCheckBox finalizeCheckBox;
    /** Console area for server status. */
    private JTextArea statusConsole;
    /** Scroll pane wrapping the status console. */
    private JScrollPane consoleScrollPane;

    // Database
    /** Database configuration helper. */
    private QTOUCHDBConfig dbConfig;

    // Networking
    /** Server socket accepting client connections. */
    private ServerSocket serverSocket;
    /** Flag indicating if server is currently running. */
    private boolean serverRunning = false;
    /** Thread responsible for accepting incoming clients. */
    private Thread acceptThread;
    /** Active client handler list. */
    private List<ClientHandler> clientHandlers;
    /** Next client ID to assign. */
    private int nextClientID = 1;

    /**
     * Constructor - initializes the server GUI.
     */
    public QTOUCHServer() {
        super("QTouch Server");

        clientHandlers = new ArrayList<>();

        // Initialize database
        try {
            dbConfig = new QTOUCHDBConfig();
            dbConfig.createTables();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Database initialization failed: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
        }

        initComponents();
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleWindowClose();
            }
        });
        Dimension fixed = new Dimension(700, 520);
        setSize(fixed);
        setMinimumSize(fixed);
        setMaximumSize(fixed);
        setResizable(false);
        setLocationRelativeTo(null);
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

        // Row 1: Controls
        JPanel controlPanel = createControlPanel();
        mainPanel.add(controlPanel,
            GBC.at(0, row++)
               .w(1, 0.0)
               .fill(GridBagConstraints.HORIZONTAL)
               .insets(0, 0, 8, 0));

        // Row 2: Status Console (expands)
        JPanel consolePanel = createConsolePanel();
        mainPanel.add(consolePanel,
            GBC.at(0, row)
               .w(1, 1.0)
               .fill(GridBagConstraints.BOTH));

        add(mainPanel);
    }

    /**
     * Creates the image panel with QTouchServer.jpg.
     *
     * @return JPanel with image, or null if not found
     */
    private JPanel createImagePanel() {
        try {
            ImageIcon serverImage = new ImageIcon("images/QTouchServer.jpg");
            JLabel imageLabel = new JLabel(serverImage);
            imageLabel.setHorizontalAlignment(JLabel.CENTER);

            JPanel panel = new JPanel(new BorderLayout());
            panel.add(imageLabel, BorderLayout.CENTER);
            return panel;
        } catch (Exception e) {
            System.err.println("Server image not found: " + e.getMessage());
            return null;
        }
    }

    /**
     * Creates the control panel with port field and buttons.
     *
     * @return JPanel with controls
     */
    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int col = 0;
        gbc.gridy = 0;

        gbc.gridx = col++;
        gbc.weightx = 0.0;
        panel.add(new JLabel("Port:"), gbc);

        gbc.gridx = col++;
        gbc.weightx = 0.2;
        portField = new JTextField(String.valueOf(QTOUCHProtocol.DEFAULT_PORT), 6);
        panel.add(portField, gbc);

        gbc.gridx = col++;
        gbc.weightx = 0.1;
        startButton = new JButton("Start");
        startButton.addActionListener(e -> startServer());
        panel.add(startButton, gbc);

        gbc.gridx = col++;
        gbc.weightx = 0.1;
        createDBButton = new JButton("Create DB");
        createDBButton.addActionListener(e -> createDatabase());
        panel.add(createDBButton, gbc);

        gbc.gridx = col++;
        gbc.weightx = 0.1;
        showDBButton = new JButton("Show DB");
        showDBButton.setEnabled(false);
        showDBButton.addActionListener(e -> showDatabase());
        panel.add(showDBButton, gbc);

        gbc.gridx = col++;
        gbc.weightx = 0.1;
        endButton = new JButton("End");
        endButton.setEnabled(false);
        endButton.addActionListener(e -> endServer());
        panel.add(endButton, gbc);

        gbc.gridx = col++;
        gbc.weightx = 0.2;
        finalizeCheckBox = new JCheckBox("Finalize");
        finalizeCheckBox.setEnabled(false);
        finalizeCheckBox.setToolTipText("Close all client connections when ending server");
        panel.add(finalizeCheckBox, gbc);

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

        statusConsole = new JTextArea(12, 50);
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
     * Starts the server on the specified port.
     */
    private void startServer() {
        try {
            int port = Integer.parseInt(portField.getText().trim());

            serverSocket = new ServerSocket(port);
            serverRunning = true;

            updateStatus("Server started on port " + port);
            updateStatus("Waiting for clients to connect...");

            // Update button states
            portField.setEnabled(false);
            startButton.setEnabled(false);
            showDBButton.setEnabled(true);
            endButton.setEnabled(true);
            finalizeCheckBox.setEnabled(true);

            // Start accept thread
            acceptThread = new Thread(this::acceptClients);
            acceptThread.start();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Invalid port number",
                "Error",
                JOptionPane.ERROR_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                "Failed to start server: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            updateStatus("Error: " + e.getMessage());
        }
    }

    /**
     * Accept loop - runs in background thread.
     * Accepts incoming client connections.
     */
    private void acceptClients() {
        while (serverRunning) {
            try {
                Socket clientSocket = serverSocket.accept();
                int clientID = nextClientID++;

                updateStatus("Client #" + clientID + " connected");

                // Create and start client handler thread
                ClientHandler handler = new ClientHandler(clientSocket, clientID);
                clientHandlers.add(handler);
                new Thread(handler).start();

            } catch (IOException e) {
                if (serverRunning) {
                    updateStatus("Error accepting client: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Creates/resets the database.
     */
    private void createDatabase() {
        int result = JOptionPane.showConfirmDialog(this,
            "This will delete all existing data. Continue?",
            "Create Database",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            try {
                dbConfig.resetDatabase();
                updateStatus("Database created/reset successfully");
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this,
                    "Failed to create database: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                updateStatus("Error: Failed to create database");
            }
        }
    }

    /**
     * Shows all database contents in status console.
     */
    private void showDatabase() {
        try {
            String dbInfo = dbConfig.getDatabaseInfo();
            updateStatus("=== DATABASE CONTENTS ===");
            String[] lines = dbInfo.split("\n");
            for (String line : lines) {
                statusConsole.append(line + "\n");
            }
            updateStatus("=== END DATABASE ===");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Failed to retrieve database: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            updateStatus("Error: Failed to retrieve database");
        }
    }

    /**
     * Ends the server.
     */
    private void endServer() {
        serverRunning = false;

        if (finalizeCheckBox.isSelected()) {
            // Close all client connections
            updateStatus("Closing all client connections...");
            for (ClientHandler handler : clientHandlers) {
                handler.close();
            }
            clientHandlers.clear();

            // Close server socket
            try {
                if (serverSocket != null && !serverSocket.isClosed()) {
                    serverSocket.close();
                }
            } catch (IOException e) {
                updateStatus("Error closing server socket: " + e.getMessage());
            }

            updateStatus("Server shutting down...");

            // Exit application
            SwingUtilities.invokeLater(() -> {
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                System.exit(0);
            });

        } else {
            // Just stop accepting new clients
            try {
                if (serverSocket != null && !serverSocket.isClosed()) {
                    serverSocket.close();
                }
            } catch (IOException e) {
                updateStatus("Error closing server socket: " + e.getMessage());
            }

            updateStatus("Server stopped accepting new clients");
            updateStatus("Existing connections remain active");

            // Update button states
            startButton.setEnabled(true);
            portField.setEnabled(true);
            endButton.setEnabled(false);
            finalizeCheckBox.setEnabled(false);
        }
    }

    /**
     * Handles window close event.
     */
    private void handleWindowClose() {
        int result = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to close the server?",
            "Confirm Close",
            JOptionPane.YES_NO_OPTION);

        if (result == JOptionPane.YES_OPTION) {
            if (serverRunning) {
                finalizeCheckBox.setSelected(true);
                endServer();
            } else {
                dispose();
                System.exit(0);
            }
        }
    }

    /**
     * Cleanup on dispose.
     */
    @Override
    public void dispose() {
        if (dbConfig != null) {
            dbConfig.close();
        }
        super.dispose();
    }

    /**
     * Inner class - Client handler thread.
     * Handles communication with a single client.
     */
    private class ClientHandler implements Runnable {
        private Socket socket;
        private int clientID;
        private BufferedReader in;
        private PrintWriter out;
        private boolean running;

        public ClientHandler(Socket socket, int clientID) {
            this.socket = socket;
            this.clientID = clientID;
            this.running = true;
        }

        @Override
        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                // Send client ID
                out.println(clientID);

                // Message loop
                String message;
                while (running && (message = in.readLine()) != null) {
                    handleMessage(message);
                }

            } catch (IOException e) {
                if (running) {
                    updateStatus("Client #" + clientID + " error: " + e.getMessage());
                }
            } finally {
                close();
            }
        }

        /**
         * Handles a message from the client.
         *
         * @param message The message string
         */
        private void handleMessage(String message) {
            String[] parts = QTOUCHProtocol.parseMessage(message, 4);
            String protocolCode = QTOUCHProtocol.extractProtocolCode(message);

            switch (protocolCode) {
                case QTOUCHProtocol.P0: // Disconnect
                    updateStatus("Client #" + clientID + " disconnected");
                    running = false;
                    break;

                case QTOUCHProtocol.P1: // Send game
                    handleSendGame(parts);
                    break;

                case QTOUCHProtocol.P2: // Request game
                    handleRequestGame();
                    break;

                default:
                    updateStatus("Client #" + clientID + " sent unknown protocol: " + protocolCode);
            }
        }

        /**
         * Handles P1 (send game) protocol.
         *
         * @param parts Message parts [clientID, P1, gameName, gameData]
         */
        private void handleSendGame(String[] parts) {
            if (parts.length < 4) {
                updateStatus("Client #" + clientID + " sent invalid P1 message");
                return;
            }

            String gameName = parts[2];
            String gameData = parts[3];

            try {
                dbConfig.insertGame(gameName, gameData);
                updateStatus("Game '" + gameName + "' saved from Client #" + clientID);
            } catch (SQLException e) {
                updateStatus("Error saving game from Client #" + clientID + ": " + e.getMessage());
            }
        }

        /**
         * Handles P2 (request game) protocol.
         */
        private void handleRequestGame() {
            try {
                QTOUCHGameState game = dbConfig.getRandomGame();

                if (game != null) {
                    String response = QTOUCHProtocol.createP2Response(
                        clientID, game.getGameName(), game.getGameData());
                    out.println(response);
                    updateStatus("Sent game '" + game.getGameName() + "' to Client #" + clientID);
                } else {
                    out.println(clientID + "#ERROR#No games available");
                    updateStatus("No games available for Client #" + clientID);
                }
            } catch (SQLException e) {
                updateStatus("Error retrieving game for Client #" + clientID + ": " + e.getMessage());
                out.println(clientID + "#ERROR#Database error");
            }
        }

        /**
         * Closes the client connection.
         */
        public void close() {
            running = false;
            try {
                if (socket != null && !socket.isClosed()) {
                    socket.close();
                }
            } catch (IOException e) {
                // Ignore
            }
        }
    }

    /**
     * Main method for testing the server GUI.
     *
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            QTOUCHLogin login = new QTOUCHLogin(QTOUCHLogin.LaunchTarget.SERVER);
            login.setVisible(true);
        });
    }
}
