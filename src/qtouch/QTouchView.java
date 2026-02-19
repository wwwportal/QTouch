package qtouch;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Toolkit;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import qtouch.QTouchModel.Mode;

/**
 * View class for the QTouch card game GUI.
 * Manages all visual components including menus, game board, player panels,
 * and status displays. Implements the View component of the MVC pattern.
 *
 * @author Yassine Amraoui
 * @version 1.0
 */
public class QTouchView {

	/** Reference to the game model. */
    private QTouchModel model;
    /** Reference to the game controller. */
    private QTouchController controller;

    /** The main application window. */
    private JFrame frame;
    /** The menu bar containing all menus. */
    private JMenuBar menuBar;
    /** Game, settings, help, language, and appearance menus. */
    private JMenu gameMenu, settingsMenu, helpMenu, languageMenu, appearanceMenu;
    /** Menu items for game actions, language selection, and appearance themes. */
    private JMenuItem newGame, exitItem, enItem, frItem, jaItem, motif, metal, nimbus;
    /** Top panel (play area) and bottom panel (status area). */
    private JPanel tPanel, bPanel;
    /** Label displaying the current turn. */
    private JLabel turn;
    /** Font used for displaying dice values. */
    private static final Font DICE_FONT = UIManager.getFont("Label.font").deriveFont(30f);
    /** View component for player 1. */
    private PlayerView p1View;
    /** The game board button displaying current state. */
    private ImageButton board;
    /** View component for player 2. */
    private PlayerView p2View;
    /** View component for game status and controls. */
    private StatusView status;

	/**
	 * Record representing the status view components.
	 */
    private record StatusView(
    	JPanel root,
    	ImageButton drawButton,
  		JLabel turnLabel,
  		JLabel diceValue,
  		JButton rollButton,
  		JLabel discardLabel,
  		ImageButton discardButton,
  		JLabel drawLabel
  		) {}

	/**
	 * Record representing a player's view components.
	 */
    private record PlayerView(
    	JPanel root,
    	JLabel name,
    	JPanel cards,
    	JLabel touchdowns,
    	ImageButton avatar
    	) {}

	/**
	 * Creates a new view for the QTouch game.
	 * @param model the game model
	 * @param controller the game controller
	 */
    public QTouchView(QTouchModel model, QTouchController controller) {
        this.model = model;
        this.controller = controller;
    }

	/**
	 * Creates and configures the main application frame with GridBagLayout.
	 */
    public void createFrame() {
        frame = new JFrame("QTouch - Yassine Amraoui");
        frame.setLayout(new GridBagLayout());
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

	/**
	 * Creates the menu bar with game, settings, and help menus.
	 */
    public void createMenu() {
        menuBar = new JMenuBar();
        frame.setJMenuBar(menuBar);

        // Game
        gameMenu = new JMenu();              // text set in refreshTexts()
        menuBar.add(gameMenu);

        newGame = new JMenuItem();
        newGame.addActionListener(e -> { controller.newGame(); updateFromModel(); });
        gameMenu.add(newGame);

        gameMenu.addSeparator();

        exitItem = new JMenuItem();
        exitItem.addActionListener(e -> frame.dispose());
        gameMenu.add(exitItem);

        // Settings
        settingsMenu = new JMenu();
        menuBar.add(settingsMenu);
        
        // Mode
        JMenu modeMenu = new JMenu("Mode");
        JMenuItem gameModeItem = new JMenuItem("Game Mode");
        JMenuItem designModeItem = new JMenuItem("Design Mode");
        gameModeItem.addActionListener(e -> { controller.setMode(Mode.GAME); updateFromModel(); });
        designModeItem.addActionListener(e -> { controller.setMode(Mode.DESIGN); updateFromModel(); });
        menuBar.add(modeMenu);
        modeMenu.add(gameModeItem);
        modeMenu.add(designModeItem);

        // Language
        languageMenu = new JMenu();
        settingsMenu.add(languageMenu);

        enItem = new JMenuItem("English");
        enItem.addActionListener(e -> { controller.setLocale(Locale.ENGLISH); refreshTexts(); updateFromModel(); });
        languageMenu.add(enItem);

        frItem = new JMenuItem("French");
        frItem.addActionListener(e -> { controller.setLocale(Locale.FRENCH); refreshTexts(); updateFromModel(); });
        languageMenu.add(frItem);

        jaItem = new JMenuItem("Japanese");
        jaItem.addActionListener(e -> { controller.setLocale(Locale.JAPANESE); refreshTexts(); updateFromModel(); });
        languageMenu.add(jaItem);

        // Appearance
        appearanceMenu = new JMenu();
        settingsMenu.add(appearanceMenu);

        motif = new JMenuItem("Motif");
        motif.addActionListener(e -> changeLookAndFeel("com.sun.java.swing.plaf.motif.MotifLookAndFeel"));
        appearanceMenu.add(motif);

        metal = new JMenuItem("Metal");
        metal.addActionListener(e -> changeLookAndFeel("javax.swing.plaf.metal.MetalLookAndFeel"));
        appearanceMenu.add(metal);

        nimbus = new JMenuItem("Nimbus");
        nimbus.addActionListener(e -> changeLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel"));
        appearanceMenu.add(nimbus);

        // Help
        helpMenu = new JMenu();
        menuBar.add(helpMenu);
    }

	/**
	 * Changes the application's look and feel theme.
	 * @param lookNfeel the fully qualified class name of the look and feel
	 */
    private void changeLookAndFeel(String lookNfeel) {
        try {
            UIManager.setLookAndFeel(lookNfeel);
            SwingUtilities.updateComponentTreeUI(frame);
        } catch (ClassNotFoundException | InstantiationException | 
                 IllegalAccessException | UnsupportedLookAndFeelException e1) {
            e1.printStackTrace();
        }
    }

	/**
	 * Creates the central game board display.
	 */
    public void createBoard() {
        board = new ImageButton("images/qtboard.jpg");
        tPanel.add(board, GBC.at(1, 0).w(1, 1).fill(GridBagConstraints.BOTH).insets(4, 8, 4, 8));
    }

	/**
	 * Creates a player view panel with avatar, name, cards, and touchdown counter.
	 * @param playerIndex the index of the player (0 or 1)
	 * @param numCards the maximum number of cards to display
	 * @return a PlayerView record containing all player UI components
	 */
    private PlayerView createPlayerView(int playerIndex, int numCards) {
    	Player player = model.getPlayers().get(playerIndex);
    	String pName = player.getName();
        JPanel root = new JPanel(new GridBagLayout());

        // Player name at top (row 0)
        JLabel name = new JLabel(pName, SwingConstants.CENTER);
        name.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                // only editable in Design mode
                if (model.getMode() != qtouch.QTouchModel.Mode.DESIGN) return;

                String newName = javax.swing.JOptionPane.showInputDialog(
                    frame,
                    "Enter new player name:",
                    player.getName()
                );
                if (newName != null) {
                    newName = newName.trim();
                    if (!newName.isEmpty()) {
                        player.setName(newName);
                        updateFromModel(); // refresh labels immediately
                    }
                }
            }
        });
        root.add(name, GBC.at(0,0).w(1,0).insets(4,4,4,4));

        // Avatar in the middle (row 1)
        String avatarPath = player.getAvatarPath();
        if (avatarPath == null || avatarPath.isBlank()) {
            avatarPath = "images/avatars/profile.jpg";
        }
        ImageButton avatar = new ImageButton(avatarPath);

        // make avatar clickable in DESIGN mode to change image
        avatar.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (model.getMode() != qtouch.QTouchModel.Mode.DESIGN) return;

                javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();
                chooser.setDialogTitle("Choose profile image");
                chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                    "Images (PNG, JPG, JPEG)", "png", "jpg", "jpeg"
                ));
                int res = chooser.showOpenDialog(frame);
                if (res == javax.swing.JFileChooser.APPROVE_OPTION) {
                    java.io.File picked = chooser.getSelectedFile();
                    // Optional: copy into your app’s images directory for portability
                    String storedPath = copyImageIntoGameAssets(picked); // helper below
                    if (storedPath != null) {
                        player.setAvatarPath(storedPath);
                        updateFromModel(); // refresh UI immediately
                    } else {
                        // fallback to absolute if copy failed
                        player.setAvatarPath(picked.getAbsolutePath());
                        updateFromModel();
                    }
                }
            }
        });
        root.add(avatar, GBC.at(0,1).w(1,0.3).fill(GridBagConstraints.BOTH).insets(4,4,4,4));

        // Cards panel BELOW avatar (row 2) - 2 cards per row
        JPanel cards = new JPanel(new GridBagLayout());
        root.add(cards, GBC.at(0,2).w(1,0.7).fill(GridBagConstraints.BOTH).insets(4,4,4,4));

        // Touchdown label at bottom (row 3)
        JLabel td = new JLabel("Touchdown: 0", SwingConstants.CENTER);
        root.add(td, GBC.at(0,3).w(1,0).insets(4,4,4,4));

        return new PlayerView(root, name, cards, td, avatar);
    }

	/**
	 * Copies a selected image file into the application's avatar directory.
	 * @param src the source image file
	 * @return the relative path to the copied image, or null if the operation failed
	 */
    private String copyImageIntoGameAssets(java.io.File src) {
        try {
            java.nio.file.Path imagesDir = java.nio.file.Paths.get("images", "avatars");
            java.nio.file.Files.createDirectories(imagesDir);

            String ext = "";
            String name = src.getName();
            int dot = name.lastIndexOf('.');
            if (dot > 0) ext = name.substring(dot).toLowerCase(); // includes the dot

            String base = "avatar_" + System.currentTimeMillis();
            java.nio.file.Path dest = imagesDir.resolve(base + ext);

            java.nio.file.Files.copy(src.toPath(), dest, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            return dest.toString().replace("\\", "/"); // normalize for ImageButton
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

	/**
	 * Creates the status view with dice roller, draw pile, discard pile, and turn indicator.
	 * @return a StatusView record containing all status UI components
	 */
	private StatusView createStatusView() {
		  bPanel = new JPanel(new GridBagLayout());
		  
		  ImageButton drawButton = new ImageButton("images/qtcard0.jpg");
		  drawButton.setHoverEnabled(false);
		  drawButton.addActionListener(e -> {
		      if (!controller.hasGameStarted()) {
		          Toolkit.getDefaultToolkit().beep();
		          JOptionPane.showMessageDialog(
		              bPanel,
		              "You must roll the dice first!",
		              "Invalid Action",
		              JOptionPane.WARNING_MESSAGE
		          );
		      }
		      if (controller.drawCardForCurrentPlayer()) {
		          updateFromModel();
		      } else {
		          java.awt.Toolkit.getDefaultToolkit().beep();
		      }
		  });
		
		  // left spacer
		  JLabel diceVal = new JLabel("0", SwingConstants.CENTER);
		  diceVal.setFont(DICE_FONT);
		  
		  JButton roll = new JButton("Roll Dice");
		  roll.addActionListener(e -> {
		      boolean wasInitialRoll = !controller.hasGameStarted();
		      
		      controller.rollDice();
		      
		      if (wasInitialRoll) {
		          // This was the initial game start roll
		          JOptionPane.showMessageDialog(
		              bPanel,
		              "Game starts at position " + model.getBoardStateLabel(),
		              "Game Start",
		              JOptionPane.INFORMATION_MESSAGE
		          );
		      }
		      
		      updateFromModel();
		  });
		  
		  JPanel dicePanel = new JPanel(new GridBagLayout());
		  dicePanel.add(diceVal, GBC.at(0,0).insets(0,0,6,0));
		  dicePanel.add(roll,    GBC.at(0,1).fill(GridBagConstraints.HORIZONTAL));
		  
		  JPanel turnDice = new JPanel(new GridBagLayout());
		  turn = new JLabel("Current Player: 1", SwingConstants.CENTER);
		  turnDice.add(turn,     GBC.at(0,0).insets(2,2,6,2));
		  turnDice.add(dicePanel, GBC.at(0,1).fill(GridBagConstraints.BOTH));
		  
		  
		  JPanel content = new JPanel(new GridBagLayout());
		  content.add(turnDice, GBC.at(1,0).fill(GridBagConstraints.BOTH));
		  
		  bPanel.add(new JPanel(), GBC.at(0,0));
		  bPanel.add(content, GBC.at(1,0).fill(GridBagConstraints.BOTH));
		
		  // right spacer
		  bPanel.add(new JPanel(), GBC.at(2,0));
		
		  // draw pile
		  JPanel draw = new JPanel(new BorderLayout());
		  JLabel drawLabel = new JLabel("Draw Pile", SwingConstants.CENTER);
		  draw.add(drawButton, BorderLayout.CENTER);
		  draw.add(drawLabel, BorderLayout.SOUTH);
		  content.add(draw, GBC.at(0,0).fill(GridBagConstraints.BOTH));
		  	
		  // discard pile
		  JPanel discard = new JPanel(new BorderLayout());
		  JLabel discardLabel = new JLabel("Discard Pile", SwingConstants.CENTER);
		  discard.add(discardLabel, BorderLayout.SOUTH);
		  content.add(discard, GBC.at(2,0).fill(GridBagConstraints.BOTH));
		  ImageButton discardButton = new ImageButton("images/qtcard0.jpg"); 
		  discard.add(discardButton, BorderLayout.CENTER);
		
		  return new StatusView(bPanel, drawButton, turn, diceVal, roll, discardLabel, discardButton, drawLabel);
	}

	/**
	 * Creates the top panel containing player 1, the board, and player 2.
	 */
	public void createTopPanel() {
	    tPanel = new JPanel(new GridBagLayout());
	    tPanel.setBorder(BorderFactory.createTitledBorder("Play"));
	    frame.add(tPanel, GBC.at(0,0).w(1,0.8).fill(GridBagConstraints.BOTH).insets(6,6,6,6));

	    p1View = createPlayerView(0, 4);
	    JPanel boardPanel = new JPanel(new BorderLayout());
	    // REMOVE LABEL WHEN DONE DEBUGGING
	    board  = new ImageButton("images/qtboard.jpg");
	    boardPanel.add(board, BorderLayout.CENTER);
	    p2View = createPlayerView(1, 4);

	    tPanel.add(p1View.root(), GBC.at(0,0).w(0.20,1).fill(GridBagConstraints.BOTH));
	    tPanel.add(boardPanel,    GBC.at(1,0).w(0.60,1).fill(GridBagConstraints.BOTH).insets(4,8,4,8));
	    tPanel.add(p2View.root(), GBC.at(2,0).w(0.20,1).fill(GridBagConstraints.BOTH));
	}

	/**
	 * Creates the bottom panel containing game status and controls.
	 */
	public void createBottomPanel() {
	    status = createStatusView();
	    status.root().setBorder(BorderFactory.createTitledBorder("Status"));
	    frame.add(status.root(), GBC.at(0,1).w(1,0.2).fill(GridBagConstraints.BOTH).insets(6,6,6,6));
	}

	/**
	 * Orchestrates the creation of all GUI components and displays the window.
	 */
	public void createGUI() {
        createFrame();
        createMenu();
        createTopPanel();
        createBottomPanel();
        updateFromModel();
        frame.pack();
        frame.setMinimumSize(new Dimension(600, 500));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        refreshTexts();
    }

	/**
	 * Updates all UI components to reflect the current model state.
	 * Handles board state changes, touchdown scoring, player hands, and control enablement.
	 */
	public void updateFromModel() {
		String state = model.getBoardStateLabel();
		
		if (model.isPendingScore()) {
		    int who = model.getLastScorer();
		    String name = model.getName(who);
		    javax.swing.JOptionPane.showMessageDialog(
		        frame,
		        name + " scored a touchdown! Board will reset to P.",
		        "Touchdown",
		        javax.swing.JOptionPane.INFORMATION_MESSAGE
		    );
		    model.resetBoard();              // show M first (dialog), then reset to P
		    controller.newPlayer();          // advance turn exactly once after scoring
		    model.setPendingScore(false);    // clear handshake
		    state = model.getBoardStateLabel();
		}
		
	    // javax.swing.JOptionPane.showMessageDialog(frame, model.getBoardStateLabel() + " " + model.getBoardStateIndex());
        String boardPath = "images/qtboard" + state + ".jpg";
        board.setImage(boardPath);
        board.revalidate();
        board.repaint();
        
        status.drawLabel().setText("Draw Pile (" + model.getDrawCount() + ")");
        status.discardLabel().setText("Discard Pile (" + model.getDiscardCount() + ")");

		
        ResourceBundle b = model.getBundle();
        List<Player> players = model.getPlayers();
        Player p1 = players.get(0);
        Player p2 = players.get(1);
        
        p1View.name().setText(p1.getName());
        p2View.name().setText(p2.getName());
        String a1 = p1.getAvatarPath();
        String a2 = p2.getAvatarPath();
        p1View.avatar().setImage( (a1 == null || a1.isBlank()) ? "images/avatars/profile.jpg" : a1 );
        p2View.avatar().setImage( (a2 == null || a2.isBlank()) ? "images/avatars/profile.jpg" : a2 );
        
        p1View.touchdowns().setText(b.getString("touchdown") + ": " + p1.getTouchdowns());
        p2View.touchdowns().setText(b.getString("touchdown") + ": " + p2.getTouchdowns());
        
        String currentPlayerPrefix = b.getString("currentPlayer");
        status.turnLabel().setText(currentPlayerPrefix + " " + (model.getCurrentPlayer() + 1));
        status.diceValue().setText(String.valueOf(model.getDice()));

        
        // Enable/disable draw
        status.drawButton().setEnabled(controller.canDrawNow());
        String topCard = model.getTopDiscard();
        if (topCard != null) {
        	status.discardButton().setImage(topCard);
        }
        status.discardButton().repaint();
        
        // Roll button enabling: allow when at P (index 0) or in measurement needing roll
        boolean allowRoll = model.getBoardStateIndex() == 0 || controller.needsDiceRoll();
        status.rollButton().setEnabled(allowRoll);
        
        // Update P1 cards
        updatePlayerCards(p1, p1View);
        
        // Update P2 cards
        updatePlayerCards(p2, p2View);
        
        boolean inGame = (model.getMode() == Mode.GAME);

	     // Menus: settings allowed only in DESIGN mode
	     languageMenu.setEnabled(!inGame);
	     appearanceMenu.setEnabled(!inGame);
	
	     // Game menu item to start/reset
	     newGame.setEnabled(inGame);
	
	     // Status controls
	     status.drawButton().setEnabled(inGame && controller.canDrawNow());
	     status.rollButton().setEnabled(inGame && (model.getBoardStateIndex() == 0 || controller.needsDiceRoll()));	
	     // Card buttons: enable only in GAME mode
	     enablePlayerCardButtons(p1View.cards(), inGame);
	     enablePlayerCardButtons(p2View.cards(), inGame);

	     // avatar enabled only in DESIGN mode
	     p1View.avatar().setEnabled(!inGame);
	     p2View.avatar().setEnabled(!inGame);
    }

	/**
	 * Enables or disables all card buttons in a player's hand panel.
	 * @param cardsPanel the panel containing card buttons
	 * @param enable true to enable, false to disable
	 */
	private void enablePlayerCardButtons(JPanel cardsPanel, boolean enable) {
	    for (java.awt.Component c : cardsPanel.getComponents()) {
	        if (c instanceof ImageButton b) { b.setEnabled(enable); }
	        if (c instanceof JButton jb)     { jb.setEnabled(enable); }
	    }
	}

	/**
	 * Updates the card display for a specific player.
	 * @param player the player whose cards to update
	 * @param playerView the view components for this player
	 */
	private void updatePlayerCards(Player player, PlayerView playerView) {
	    playerView.cards().removeAll();
	    
	    // Display all cards
	    List<String> cards = player.getCards();
	    for (int i = 0; i < cards.size(); i++) {
	        int x = i % 2;  
	        int y = i / 2;

	        final String cardPath = cards.get(i); // The original path
	        ImageButton cardButton = new ImageButton(cardPath);
	        final String cardCode = controller.cardCodeFromPath(cardPath);
	        final int playerIndex = model.getPlayers().indexOf(player);
	        
	        boolean inGame = (model.getMode() == qtouch.QTouchModel.Mode.GAME);
	        int current = model.getCurrentPlayer();
	        boolean isOwnersTurn = (player == model.getPlayers().get(current));
	        boolean clickable = inGame && isOwnersTurn && controller.canPlayNow() && cardButton.isEnabled();

	        cardButton.setHoverEnabled(clickable);
	        
	        cardButton.addActionListener(e -> {
	        	if (model.getBoardStateIndex() == 0) {
	                Toolkit.getDefaultToolkit().beep();
	                JOptionPane.showMessageDialog(
	                    playerView.cards(),
	                    "You must roll the dice to start!",
	                    "Invalid Action",
	                    JOptionPane.WARNING_MESSAGE
	                );
	        	} else if (controller.needsDiceRoll()) { // <-- ADD THIS BLOCK
	                Toolkit.getDefaultToolkit().beep();
	                JOptionPane.showMessageDialog(
	                    playerView.cards(),
	                    "You must roll the dice to complete the measurement!",
	                    "Roll Dice Required",
	                    JOptionPane.INFORMATION_MESSAGE
	                );
	        	} else if (playerIndex != model.getCurrentPlayer()) {
	                Toolkit.getDefaultToolkit().beep();
	                JOptionPane.showMessageDialog(
	                    playerView.cards(),
	                    "It's not your turn!",
	                    "Invalid Action",
	                    JOptionPane.WARNING_MESSAGE
	                );
	            } else if (!controller.canPlayNow()) {
	                Toolkit.getDefaultToolkit().beep();
	                JOptionPane.showMessageDialog(
	                    playerView.cards(),
	                    "You've already played a card this turn!",
	                    "Invalid Action",
	                    JOptionPane.WARNING_MESSAGE
	                );
	            } else {
	                boolean success = controller.playCard(cardCode, cardPath);
	                updateFromModel();
	                if (!success) {
	                	// instead of showing a dialog message
	                	// show something more subtle, 
	                	// like flashing red on the invalid card or something like that
	                }
	            }
	        });
	        
	        playerView.cards().add(cardButton, GBC.at(x, y).fill(GridBagConstraints.BOTH).insets(2,2,2,2));
	    }
	    
	    playerView.cards().revalidate();
	    playerView.cards().repaint();
	}

	/**
	 * Refreshes all UI text labels based on the current locale.
	 */
    private void refreshTexts() {
    	ResourceBundle b = model.getBundle();
		gameMenu.setText(b.getString("game"));
		newGame.setText(b.getString("newgame"));
		exitItem.setText(b.getString("exit"));
		settingsMenu.setText(b.getString("settings"));
		languageMenu.setText(b.getString("language"));
		enItem.setText(b.getString("english"));
		frItem.setText(b.getString("french"));
		jaItem.setText(b.getString("japanese"));
		helpMenu.setText(b.getString("help"));
		appearanceMenu.setText(b.getString("appearance"));

		if (status != null) {
			status.drawButton().setText(b.getString("draw"));  // Changed to button
			status.discardLabel().setText(b.getString("discard"));
			status.rollButton().setText(b.getString("roll"));
		}
		
		if (p1View != null) {
			p1View.name().setText(model.getPlayers().get(0).getName());
		}
		
		if (p2View != null) {
			p2View.name().setText(model.getPlayers().get(1).getName());
		}
		
		// Update borders
        bPanel.setBorder(BorderFactory.createTitledBorder(b.getString("status")));
        tPanel.setBorder(BorderFactory.createTitledBorder(b.getString("play")));
		
		// Update player labels if needed
		updateFromModel();
    }
    
	/**
	 * Registers a Look and Feel switch action for a given menu item.
	 * Applies the {@code lookNfeel} class name via {@link javax.swing.UIManager#setLookAndFeel(String)}
	 * and refreshes the component tree on {@code frame}.
	 *
	 * @param item      the menu item to attach the handler to
	 * @param lookNfeel the fully qualified Look and Feel class name
	 */
	public void appearanceHandler(JMenuItem item, String lookNfeel) {
		item.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				try {
					UIManager.setLookAndFeel(lookNfeel);
					SwingUtilities.updateComponentTreeUI(frame);
				} catch (ClassNotFoundException e1) {
					e1.printStackTrace();
				} catch (InstantiationException e1) {
					e1.printStackTrace();
				} catch (IllegalAccessException e1) {
					e1.printStackTrace();
				} catch (UnsupportedLookAndFeelException e1) {
					e1.printStackTrace();
				}
			}
		});
	}
}
