package qtouch;

import java.io.File;
import java.util.Locale;
import java.util.Random;

/**
 * Controller class for the QTouch card game.
 * Manages game logic, turn flow, card validation, and player actions.
 *
 * @author Yassine Amraoui
 * @version 1.0
 */
public class QTouchController {

	/** Reference to the game model. */
	private QTouchModel model;
	/** Tracks whether each player has drawn a card this turn. */
    private boolean[] drewThisTurn;
    /** Tracks whether each player has played a card this turn. */
    private boolean[] playedThisTurn;
    /** Flag indicating whether the game has started. */
    private boolean gameStarted = false;
    /** Flag indicating the player must roll dice to complete a measurement. */
    private boolean awaitingMeasurementRoll = false;

	/**
	 * Creates a new controller for the specified model.
	 * @param model the game model
	 */
	public QTouchController(QTouchModel model) {
        this.model = model;
        int n = model.getPlayers().size();
        this.drewThisTurn = new boolean[n];
        this.playedThisTurn = new boolean[n];
        this.gameStarted = false;
	}

	/**
	 * Prepares controller state for a pre-loaded model (e.g., resumed game).
	 * Resets turn flags and enables game actions without re-dealing.
	 */
	public void resumeLoadedGame() {
		java.util.Arrays.fill(drewThisTurn, false);
		java.util.Arrays.fill(playedThisTurn, false);
		awaitingMeasurementRoll = false;
		gameStarted = true;
		model.setMode(QTouchModel.Mode.GAME);
	}

	/**
	 * Checks if the current player can draw a card now.
	 * @return true if drawing is allowed, false otherwise
	 */
    public boolean canDrawNow() {
        int cur = model.getCurrentPlayer();
        int handSize = model.getPlayers().get(cur).getCards().size();
        return model.getMode() == QTouchModel.Mode.GAME
        		&& gameStarted
        		&& model.getBoardStateIndex() > 0
        		&& !drewThisTurn[cur]
        		&& handSize < 4;
    }

	/**
	 * Checks if the current player can play a card now.
	 * @return true if playing a card is allowed, false otherwise
	 */
    public boolean canPlayNow() {
        // FIXED: Removed needsDiceRoll() check
        // Players must be able to play M card BEFORE rolling dice in measurement states
        return model.getMode() == QTouchModel.Mode.GAME
                && gameStarted
                && model.getBoardStateIndex() > 0
                && !playedThisTurn[model.getCurrentPlayer()];
    }

	/**
	 * Draws a random card for the current player from the draw pile.
	 * @return true if the draw was successful, false otherwise
	 */
    public boolean drawCardForCurrentPlayer() {
        if (!canDrawNow()) return false;

        int cur = model.getCurrentPlayer();
        String code = model.drawOne();
        if (code == null) {
            // no cards left
            return false;
        }
        String path = "images/qtcard" + code + ".jpg";
        model.getPlayers().get(cur).addCard(path);
        drewThisTurn[cur] = true;
        return true;
    }

	/**
	 * Extracts the card code from a card image path.
	 * @param path the path to the card image
	 * @return the card code (e.g., "I", "M", "H")
	 */
    public String cardCodeFromPath(String path) {
        String file = new File(path).getName();
        int dot = file.lastIndexOf('.');
        String base = (dot > 0 ? file.substring(0, dot) : file);
        if (base.startsWith("qtcard")) {
            base = base.substring(6);  // Strip prefix
        }
        return base.toUpperCase(Locale.ROOT);
    }

	/**
	 * Removes a card from the current player's hand.
	 * @param imgPath the path to the card image to remove
	 */
    public void removeCardFromCurrentPlayer(String imgPath) {
        int cur = model.getCurrentPlayer();
        java.util.List<String> hand = model.getPlayers().get(cur).getCards();
        hand.remove(imgPath); // remove first match
    }

	/**
	 * Adds a touchdown to the specified player's score.
	 * @param playerIndex the player index
	 */
	public void addTouchdown(int playerIndex) {
		Player p = model.getPlayers().get(playerIndex);
		p.setTouchdowns(p.getTouchdowns() + 1);
	}

	/**
	 * Sets the name for a player.
	 * @param idx the player index
	 * @param name the new name
	 */
	public void setPlayerName(int idx, String name) {
		model.getPlayers().get(idx).setName(name);
	}

	/**
	 * Sets the locale for the application.
	 * @param loc the new locale
	 */
	public void setLocale(Locale loc) {
		model.setLocale(loc);
	}

	/**
	 * Sets the application mode.
	 * @param m the mode to set (GAME or DESIGN)
	 */
	public void setMode(QTouchModel.Mode m) { model.setMode(m); }

	/**
	 * Gets the current application mode.
	 * @return the current mode
	 */
	public QTouchModel.Mode getMode() { return model.getMode(); }

	/**
	 * Initializes a new game: resets scores, clears hands, shuffles deck, and deals cards.
	 */
	public void newGame() {
	    model.setCurrentPlayer(0);
	    model.getPlayers().forEach(p -> {
	        p.setTouchdowns(0);
	        p.getCards().clear();
	    });
	    java.util.Arrays.fill(drewThisTurn, false);
	    
	    java.util.Map<String,Integer> counts = new java.util.LinkedHashMap<>();
	    // 7-copy cards:
	    counts.put("X", 7);
	    counts.put("Y", 7);
	    counts.put("H", 7);
	    counts.put("S", 7);
	    // 6-copy cards:
	    counts.put("I", 6);
	    counts.put("M", 6);
	    counts.put("R", 6);
	    counts.put("Z", 6);
	    model.initDeck(counts);

	    // Replace the DEAL loop body:
	    for (int p = 0; p < model.getPlayers().size(); p++) {
	        model.setCurrentPlayer(p);
	        for (int i = 0; i < 4; i++) {
	            String code = model.drawOne();                      // draw from finite deck
	            // deck exhausted (shouldn’t happen at init)
	            if (code == null) break;                            
	            String path = "images/qtcard" + code + ".jpg";
	            model.getPlayers().get(p).addCard(path);
	        }
	    }
	    
	    model.setCurrentPlayer(0);  // Reset to player 0 after dealing
	    // create a constant NOT_STARTED for this board index value
	    model.setBoardStateIndex(0);
	    gameStarted = false;
	    awaitingMeasurementRoll = false;
	}

	/**
	 * Rolls the dice (generates 0 or 1) and handles state transitions.
	 * Manages both initial game start roll and measurement completion rolls.
	 */
	public void rollDice() {
	    int dice = new Random().nextInt(2);
	    model.setDice(dice);
	    
	    boolean wasInitialRoll = !hasGameStarted() || model.getBoardStateIndex() == 0;
	    // This check now correctly uses our new flag via needsDiceRoll()
	    boolean wasMeasurementRoll = isMeasurementState() && needsDiceRoll(); 

	    if (wasInitialRoll) {
	        // This is the roll from 'P' to start the game
	        model.setBoardStateIndex(dice == 0 ? 1 : 3); // Go to "0" or "1"
	    } 
	    else if (wasMeasurementRoll) {
	        // This is the roll *after* playing 'M' in 'I'/'J'
	        model.setBoardStateIndex(dice == 0 ? 1 : 3); // Transition to "0" or "1"
	        awaitingMeasurementRoll = false; // CRUCIAL: Reset the flag
	        newPlayer(); // Turn is over
	    }
	    
	    gameStarted = true;
	}

	/**
	 * Checks if the game has started.
	 * @return true if the game has started, false otherwise
	 */
	public boolean hasGameStarted() {
		return gameStarted;
	}

	/**
	 * Checks if the current board state is a measurement state (I or J).
	 * @return true if in a measurement state, false otherwise
	 */
	public boolean isMeasurementState() {
	    int idx = model.getBoardStateIndex();
	    return idx == 2 || idx == 4;  // "J" (i) or "I" (-i)
	}

	/**
	 * Checks if a dice roll is required to complete a measurement.
	 * @return true if awaiting a measurement roll, false otherwise
	 */
	public boolean needsDiceRoll() {
	    return awaitingMeasurementRoll;
	}

	/**
	 * Advances to the next player and resets their turn flags.
	 */
    public void newPlayer() {
        model.setCurrentPlayer(
            (model.getCurrentPlayer() + 1) % model.getPlayers().size()
        );
        // reset "has drawn" for the new current player
        drewThisTurn[model.getCurrentPlayer()] = false;
        playedThisTurn[model.getCurrentPlayer()] = false;
        awaitingMeasurementRoll = false;
    }

	/**
	 * Plays a card for the current player.
	 * Handles state transitions, scoring, and turn advancement.
	 * @param cardCode the code of the card being played
	 * @param originalCardPath the path to the card image
	 * @return true if the card play was valid, false otherwise
	 */
    public boolean playCard(String cardCode, String originalCardPath) {
        if (!canPlayNow()) { return false; }
        System.out.println("Attempting to play card: " + cardCode + " from state: " + model.getBoardStateLabel());
        boolean wasInMeasurementState = isMeasurementState();
        boolean ok = model.applyCardToBoard(cardCode);
        int currentPlayer = model.getCurrentPlayer();
        int p1 = 0;
        int p2 = 1;
        playedThisTurn[currentPlayer] = true;
        model.addToDiscard(originalCardPath);
        removeCardFromCurrentPlayer(originalCardPath);
        drawCardForCurrentPlayer();
        drewThisTurn[currentPlayer] = true;
        if (ok) {
        	
        	// Check for the specific M-card-in-measurement-state scenario
        	if (wasInMeasurementState && "M".equals(cardCode)) {
                awaitingMeasurementRoll = true; // SET THE FLAG
                // DO NOT advance the player. It's still their turn to roll.
                return true; // The play was successful.
            }
        	
            // entering NEW measurement requires a fresh dice roll
            if (isMeasurementState() && !wasInMeasurementState) {
                awaitingMeasurementRoll = false;
            }
            // scoring check
            String newState = model.getBoardStateLabel();
            if ("M".equals(newState)) {
            	// touchdown for player 1
                addTouchdown(p1);
                playedThisTurn[currentPlayer] = false;
                model.setLastScorer(p1);
                model.setPendingScore(true);
            } else if ("P".equals(newState)) {
            	// touchdown for player 2
                addTouchdown(p2);
                playedThisTurn[currentPlayer] = false;
                model.setLastScorer(p2);
                model.setPendingScore(true);
            } else {
                // Non-scoring SUCCESS: advance turn now and ensure flags are clean
                newPlayer();
                int next = model.getCurrentPlayer(); // now points to the other player
                playedThisTurn[next] = false;  // defensive clear
                drewThisTurn[next]   = false;  // defensive clear
            }
        } else {
            // Invalid play: advance turn
            newPlayer();
            int next = model.getCurrentPlayer();
            playedThisTurn[next] = false;
            drewThisTurn[next]   = false;
        }
        return ok;
    }

}
