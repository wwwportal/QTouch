package qtouch.net;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * QTOUCHLogin - Login GUI for QTouch system.
 *
 * Provides user authentication interface with:
 * - Username and password input fields
 * - Sign In, Sign Up, and Sign Out buttons
 * - Database integration for user validation
 *
 * Layout:
 * - North: QTouchSplash.jpg image
 * - Center: Username and password fields
 * - South: Action buttons
 *
 * @author Yassine Amraoui
 * @version 1.0
 * @since 2025-11-28
 */
public class QTOUCHLogin extends JFrame {

    // Components
    /** Username entry field. */
    private JTextField usernameField;
    /** Password entry field. */
    private JPasswordField passwordField;
    /** Sign in button. */
    private JButton signInButton;
    /** Sign up button. */
    private JButton signUpButton;
    /** Sign out button. */
    private JButton signOutButton;

    // Database connection
    /** Database configuration helper. */
    private QTOUCHDBConfig dbConfig;

    // Current logged-in user
    /** Currently authenticated user, or null if none. */
    private QTOUCHUser currentUser;

    // Optional window positioning
    /** Initial X coordinate when provided. */
    private Integer initialX;
    /** Initial Y coordinate when provided. */
    private Integer initialY;

    /**
     * Determines what should launch after a successful login.
     */
    public enum LaunchTarget {
        /** Allow user to choose between server or client after login. */
        BOTH,
        /** Force launch of the server application after login. */
        SERVER,
        /** Force launch of the client application after login. */
        CLIENT
    }

    /** Launch target after login (server, client, or both options). */
    private LaunchTarget launchTarget = LaunchTarget.BOTH;

    /**
     * Constructor - initializes the login GUI (choice between server/client).
     */
    public QTOUCHLogin() {
        this(LaunchTarget.BOTH, null, null);
    }

    /**
     * Constructor - initializes the login GUI with a fixed launch target.
     *
     * @param target Launch target after login
     */
    public QTOUCHLogin(LaunchTarget target) {
        this(target, null, null);
    }

    /**
     * Constructor with launch target and initial position.
     *
     * @param target Launch target after login
     * @param x initial X position (nullable)
     * @param y initial Y position (nullable)
     */
    public QTOUCHLogin(LaunchTarget target, Integer x, Integer y) {
        super(target == LaunchTarget.SERVER ? "QTouch Login – Server"
              : target == LaunchTarget.CLIENT ? "QTouch Login – Client"
              : "QTouch Login System");
        this.launchTarget = target;
        this.initialX = x;
        this.initialY = y;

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
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 340);
        if (initialX != null && initialY != null) {
            setLocation(initialX, initialY);
        } else {
            setLocationRelativeTo(null);
        }
        setResizable(false);
    }

    /**
     * Initializes all GUI components.
     */
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());

        // North: Image
        JPanel imagePanel = createImagePanel();
        if (imagePanel != null) {
            mainPanel.add(imagePanel, BorderLayout.NORTH);
        }

        // Center: Subtitle + Form fields
        JPanel centerWrapper = new JPanel(new BorderLayout());
        JLabel subtitle = new JLabel(getSubtitleText(), SwingConstants.CENTER);
        subtitle.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        subtitle.setFont(subtitle.getFont().deriveFont(Font.BOLD));
        centerWrapper.add(subtitle, BorderLayout.NORTH);

        JPanel formPanel = createFormPanel();
        centerWrapper.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(centerWrapper, BorderLayout.CENTER);

        // South: Buttons
        JPanel buttonPanel = createButtonPanel();
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    /**
     * Creates the image panel with QTouchSplash.jpg.
     *
     * @return JPanel with image, or null if image not found
     */
    private JPanel createImagePanel() {
        try {
            ImageIcon splashImage = new ImageIcon("images/qtouchSplash.jpg");
            JLabel imageLabel = new JLabel(splashImage);
            imageLabel.setHorizontalAlignment(JLabel.CENTER);

            JPanel panel = new JPanel(new BorderLayout());
            panel.add(imageLabel, BorderLayout.CENTER);
            return panel;
        } catch (Exception e) {
            System.err.println("Splash image not found: " + e.getMessage());
            return null;
        }
    }

    /**
     * Subtitle text based on launch target.
     *
     * @return descriptive subtitle
     */
    private String getSubtitleText() {
        switch (launchTarget) {
            case SERVER: return "Login required to launch SERVER";
            case CLIENT: return "Login required to launch CLIENT";
            default: return "Login required to launch Server or Client";
        }
    }

    /**
     * Creates the form panel with username and password fields.
     *
     * @return JPanel with input fields
     */
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Username label and field
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0.3;
        panel.add(new JLabel("Username:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        usernameField = new JTextField(20);
        panel.add(usernameField, gbc);

        // Password label and field
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.3;
        panel.add(new JLabel("Password:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        passwordField = new JPasswordField(20);
        panel.add(passwordField, gbc);

        // Add Enter key listener to password field
        passwordField.addActionListener(e -> signIn());

        return panel;
    }

    /**
     * Creates the button panel with Sign In, Sign Up, Sign Out buttons.
     *
     * @return JPanel with buttons
     */
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        // Sign In button
        signInButton = new JButton("Sign In");
        signInButton.addActionListener(e -> signIn());
        panel.add(signInButton);

        // Sign Up button
        signUpButton = new JButton("Sign Up");
        signUpButton.addActionListener(e -> signUp());
        panel.add(signUpButton);

        // Sign Out button (initially disabled)
        signOutButton = new JButton("Sign Out");
        signOutButton.setEnabled(false);
        signOutButton.addActionListener(e -> signOut());
        panel.add(signOutButton);

        return panel;
    }

    /**
     * Handles Sign In action.
     * Validates credentials against database.
     */
    private void signIn() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter both username and password",
                "Input Required",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            currentUser = dbConfig.validateUser(username, password);

            if (currentUser != null) {
                // Successful login
                updateButtonStates(true);
                JOptionPane.showMessageDialog(this,
                    "Welcome, " + username + "!",
                    "Login Successful",
                    JOptionPane.INFORMATION_MESSAGE);

                // Launch server/client selection
                launchApplication();
            } else {
                // Invalid credentials
                JOptionPane.showMessageDialog(this,
                    "Invalid username or password",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE);
                passwordField.setText("");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Database error: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Handles Sign Up action.
     * Creates new user account in database.
     */
    private void signUp() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter both username and password",
                "Input Required",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            QTOUCHUser newUser = new QTOUCHUser(username, password);
            boolean success = dbConfig.insertUser(newUser);

            if (success) {
                // Auto-login after successful sign up
                currentUser = dbConfig.validateUser(username, password);
                updateButtonStates(true);
                JOptionPane.showMessageDialog(this,
                    "Account created successfully!\nWelcome, " + username + "!",
                    "Sign Up Successful",
                    JOptionPane.INFORMATION_MESSAGE);

                // Launch server/client selection
                launchApplication();
            } else {
                JOptionPane.showMessageDialog(this,
                    "Username already exists. Please choose a different username.",
                    "Sign Up Failed",
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Database error: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Handles Sign Out action.
     * Resets login state and clears fields.
     */
    private void signOut() {
        currentUser = null;
        usernameField.setText("");
        passwordField.setText("");
        updateButtonStates(false);

        JOptionPane.showMessageDialog(this,
            "You have been signed out",
            "Sign Out",
            JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Updates button states based on login status.
     *
     * @param loggedIn true if user is logged in
     */
    private void updateButtonStates(boolean loggedIn) {
        signInButton.setEnabled(!loggedIn);
        signUpButton.setEnabled(!loggedIn);
        signOutButton.setEnabled(loggedIn);
        usernameField.setEnabled(!loggedIn);
        passwordField.setEnabled(!loggedIn);
    }

    /**
     * Launches the application (Server or Client selection).
     * Called after successful login.
     */
    private void launchApplication() {
        if (launchTarget == LaunchTarget.SERVER) {
            launchServer();
            return;
        }
        if (launchTarget == LaunchTarget.CLIENT) {
            launchClient();
            return;
        }

        String[] options = {"Server", "Client", "Cancel"};
        int choice = JOptionPane.showOptionDialog(this,
            "Choose application to launch:",
            "Application Selection",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[1]);  // Default to Client

        if (choice == 0) {
            launchServer();
        } else if (choice == 1) {
            launchClient();
        }
    }

    /**
     * Launches the QTOUCHServer window.
     */
    private void launchServer() {
        SwingUtilities.invokeLater(() -> {
            setVisible(false);
            QTOUCHServer server = new QTOUCHServer();
            server.setVisible(true);
        });
    }

    /**
     * Launches the QTOUCHClient window.
     */
    private void launchClient() {
        final String user = currentUser != null ? currentUser.getName() : usernameField.getText().trim();
        SwingUtilities.invokeLater(() -> {
            setVisible(false);
            QTOUCHClient client = new QTOUCHClient(user.isEmpty() ? "User" : user);
            client.setVisible(true);
        });
    }

    /**
     * Gets the current logged-in user.
     *
     * @return The current user, or null if not logged in
     */
    public QTOUCHUser getCurrentUser() {
        return currentUser;
    }

    /**
     * Gets the database configuration.
     *
     * @return The database configuration
     */
    public QTOUCHDBConfig getDBConfig() {
        return dbConfig;
    }

    /**
     * Cleanup on window close.
     */
    @Override
    public void dispose() {
        if (dbConfig != null) {
            dbConfig.close();
        }
        super.dispose();
    }

    /**
     * Main method for testing the login GUI.
     *
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LaunchTarget target = LaunchTarget.BOTH;
            Integer x = null;
            Integer y = null;
            if (args != null && args.length > 0) {
                String t = args[0] == null ? "" : args[0].toUpperCase();
                if ("SERVER".equals(t)) target = LaunchTarget.SERVER;
                else if ("CLIENT".equals(t)) target = LaunchTarget.CLIENT;
            }
            if (args != null && args.length >= 3) {
                try {
                    x = Integer.parseInt(args[1]);
                    y = Integer.parseInt(args[2]);
                } catch (NumberFormatException ignored) {}
            }

            QTOUCHLogin login = new QTOUCHLogin(target, x, y);
            login.setVisible(true);
        });
    }
}
