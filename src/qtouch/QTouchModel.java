package qtouch;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Model class for the QTouch card game. Manages all game state including
 * the board state machine, card decks, player information, and game rules.
 * <p>
 * The board is represented as a state machine with 6 states (P, 0, I, 1, J, M),
 * and transitions are governed by a matrix that maps card values to allowed state changes.
 * </p>
 *
 * @author Yassine Amraoui
 * @version 1.0
 */
public final class QTouchModel {
	// ===== CARD CONSTANTS =====
	/** Card type I identifier. */
	private static final String CARD_I = "I";
	/** Card type M identifier. */
	private static final String CARD_M = "M";
	/** Card type H identifier. */
	private static final String CARD_H = "H";
	/** Card type S identifier. */
	private static final String CARD_S = "S";
	/** Card type X identifier. */
	private static final String CARD_X = "X";
	/** Card type Y identifier. */
	private static final String CARD_Y = "Y";
	/** Card type Z identifier. */
	private static final String CARD_Z = "Z";
	/** Card type R identifier. */
	private static final String CARD_R = "R";
	/** Composite card type XY identifier. */
	private static final String CARD_XY = "XY";
	/** Composite card type XZH identifier. */
	private static final String CARD_XZH = "XZH";

	/** Numeric value for card I (prime number 2). */
	private static final int CARD_I_VALUE = 2;
	/** Numeric value for card M (prime number 3). */
	private static final int CARD_M_VALUE = 3;
	/** Numeric value for card H (prime number 5). */
	private static final int CARD_H_VALUE = 5;
	/** Numeric value for card S (prime number 7). */
	private static final int CARD_S_VALUE = 7;
	/** Numeric value for card X (prime number 11). */
	private static final int CARD_X_VALUE = 11;
	/** Numeric value for card Y (prime number 13). */
	private static final int CARD_Y_VALUE = 13;
	/** Numeric value for card Z (prime number 17). */
	private static final int CARD_Z_VALUE = 17;
	/** Numeric value for card R (prime number 19). */
	private static final int CARD_R_VALUE = 19;
	/** Numeric value for composite card XY (11 * 13 = 143). */
	private static final int CARD_XY_VALUE = CARD_X_VALUE * CARD_Y_VALUE;
	/** Numeric value for composite card XZH (11 * 17 * 5 = 935). */
	private static final int CARD_XZH_VALUE = CARD_X_VALUE * CARD_Z_VALUE * CARD_H_VALUE;
	/** Sentinel value indicating an invalid card or transition. */
	private static final int INVALIDVALUE = -1;
	/** Array of board state labels in order: P(0), 0(1), I(2), 1(3), J(4), M(5). */
	private static final String[] STATES = { "P", "0", "I", "1", "J", "M" };

	/**
	 * State transition matrix for the game board. Rows represent current states,
	 * columns represent target states. Cell values indicate which card value allows
	 * the transition. INVALIDVALUE means no valid transition exists.
	 * <p>
	 * Row/Column order: P(0), 0(1), I(2), 1(3), J(4), M(5)
	 * </p>
	 */
	private static final int[][] CARD_MATRIX = {
	    {INVALIDVALUE, CARD_H_VALUE, INVALIDVALUE, INVALIDVALUE, INVALIDVALUE, INVALIDVALUE}, // P
	    {CARD_H_VALUE, INVALIDVALUE, INVALIDVALUE, CARD_XY_VALUE, CARD_R_VALUE, INVALIDVALUE}, // 0
	    {INVALIDVALUE, CARD_R_VALUE, INVALIDVALUE, INVALIDVALUE, CARD_XZH_VALUE, CARD_S_VALUE}, // i
	    {INVALIDVALUE, CARD_XY_VALUE, CARD_R_VALUE, INVALIDVALUE, INVALIDVALUE, CARD_H_VALUE}, // 1
	    {CARD_S_VALUE, INVALIDVALUE, CARD_XZH_VALUE, CARD_R_VALUE, INVALIDVALUE, INVALIDVALUE}, // -i
	    {INVALIDVALUE, INVALIDVALUE, INVALIDVALUE, CARD_H_VALUE, INVALIDVALUE, INVALIDVALUE} // M
	};

	/** Current board state index (0-5 corresponding to P, 0, I, 1, J, M). */
	private int boardStateIndex = 0; // start at "P" (index 0). Change if you need another start.

	/** Index of the current player (0 or 1). */
	private int currentPlayer = 0;
	/** Current dice value (0 or 1). */
	private int dice = 0;

	/**
	 * Enumeration representing the application mode.
	 */
	public enum Mode {
		/** Game mode - players can play the game. */
		GAME,
		/** Design mode - players can configure settings. */
		DESIGN
	}

	/** Current application mode (GAME or DESIGN). */
	private Mode mode = Mode.DESIGN; // default; start in Design mode

	/**
	 * Gets the current application mode.
	 * @return the current mode
	 */
	public Mode getMode() { return mode; }

	/**
	 * Sets the application mode.
	 * @param m the mode to set
	 */
	public void setMode(Mode m) { this.mode = m; }

	/** Current locale for internationalization. */
	private Locale locale = Locale.ENGLISH;
	/** Resource bundle for localized strings. */
	private ResourceBundle bundle = ResourceBundle.getBundle("resources.Messages", locale);
	/** List of players in the game. */
	private final List<Player> players = new ArrayList<>(List.of(new Player("Player 1"), new Player("Player 2")));
	/** Tracks whether each player has drawn a card this turn. */
	private final boolean[] drewThisTurn = new boolean[] { false, false };
	/** Discard pile containing played cards. */
	private List<String> discardPile = new ArrayList<>();
	/** Draw pile containing undealt cards. */
	private final Deque<String> drawPile = new ArrayDeque<>();
	/** Flag indicating a touchdown has been scored and needs acknowledgment. */
	private boolean pendingScore = false;
	/** Index of the player who scored the last touchdown. */
	private int lastScorer = -1;

	/**
	 * Constructs a new QTouchModel with default game state.
	 * Initializes the board at state P, sets design mode, and creates two players.
	 */
	public QTouchModel() {
		// All fields are initialized with default values at declaration
	}

	/**
	 * Checks if a touchdown is pending acknowledgment.
	 * @return true if a score is pending, false otherwise
	 */
	public boolean isPendingScore() {
		return pendingScore;
	}

	/**
	 * Sets the pending score flag.
	 * @param b true to mark a score as pending, false to clear it
	 */
	public void setPendingScore(boolean b) {
		pendingScore = b;
	}

	/**
	 * Gets the index of the player who scored the last touchdown.
	 * @return the player index (0 or 1), or -1 if no one has scored
	 */
	public int getLastScorer() {
		return lastScorer;
	}

	/**
	 * Sets the index of the player who scored the last touchdown.
	 * @param idx the player index
	 */
	public void setLastScorer(int idx) {
		lastScorer = idx;
	}

	/**
	 * Gets the number of cards remaining in the draw pile.
	 * @return the draw pile size
	 */
	public int getDrawCount() {
		return drawPile.size();
	}

	/**
	 * Gets the number of cards in the discard pile.
	 * @return the discard pile size
	 */
	public int getDiscardCount() {
		return discardPile.size();
	}

	/**
	 * Gets the discard pile.
	 * @return the list of discarded card paths
	 */
	public List<String> getDiscardPile() {
		return discardPile;
	}

	/**
	 * Adds a card to the discard pile.
	 * @param cardPath the path to the card image
	 */
	public void addToDiscard(String cardPath) {
		discardPile.add(cardPath);
	}

	/**
	 * Returns a copy of the draw pile in order (front to back).
	 * @return list of remaining card codes
	 */
	public List<String> getDrawPile() {
		return new java.util.ArrayList<>(drawPile);
	}

	/**
	 * Replaces the draw pile with the provided card order.
	 * @param cards list of card codes (front to back)
	 */
	public void setDrawPile(List<String> cards) {
		drawPile.clear();
		if (cards == null) {
			return;
		}
		for (String card : cards) {
			if (card != null && !card.isEmpty()) {
				drawPile.addLast(card);
			}
		}
	}

	/**
	 * Replaces the discard pile with the provided list.
	 * @param cards list of discarded card codes
	 */
	public void setDiscardPile(List<String> cards) {
		discardPile = new ArrayList<>();
		if (cards == null) {
			return;
		}
		for (String card : cards) {
			if (card != null && !card.isEmpty()) {
				discardPile.add(card);
			}
		}
	}

	/**
	 * Gets the top card from the discard pile without removing it.
	 * @return the path to the top card, or null if the pile is empty
	 */
	public String getTopDiscard() {
		if (discardPile.isEmpty()) {
			return null;
		} else {
			return discardPile.getLast();
		}
	}

	/**
	 * Gets the current board state label.
	 * @return the state label (P, 0, I, 1, J, or M), or empty string if invalid
	 */
	public String getBoardStateLabel() {
	    return boardStateIndex < 0 ? "" : STATES[boardStateIndex];
	}

	/**
	 * Gets the current board state index.
	 * @return the board state index (0-5)
	 */
	public int getBoardStateIndex() {return boardStateIndex;}

	/**
	 * Sets the board state index.
	 * @param i the new board state index
	 */
	public void setBoardStateIndex(int i) {this.boardStateIndex = i;}

	/**
	 * Resets the board to the initial state (P).
	 */
	public void resetBoard() {
	    boardStateIndex = 0;
	}

	/**
	 * Maps a card code to its numeric value for matrix lookup.
	 * @param code the card code (e.g., "I", "M", "H", etc.)
	 * @return the numeric value, or INVALIDVALUE if the code is not recognized
	 */
	private static int cardValueOf(String code) {
	    switch (code) {
	        case CARD_I:   return CARD_I_VALUE;
	        case CARD_M:   return CARD_M_VALUE;
	        case CARD_H:   return CARD_H_VALUE;
	        case CARD_S:   return CARD_S_VALUE;
	        case CARD_X:   return CARD_X_VALUE;
	        case CARD_Y:   return CARD_Y_VALUE;
	        case CARD_Z:   return CARD_Z_VALUE;
	        case CARD_R:   return CARD_R_VALUE;
	        case CARD_XY:  return CARD_XY_VALUE;
	        case CARD_XZH: return CARD_XZH_VALUE;
	        default:       return INVALIDVALUE;
	    }
	}

	/**
	 * Checks if a played card value matches a cell value in the transition matrix.
	 * Special case: X or Y cards can match cells that require XY.
	 * @param cellValue the value in the matrix cell
	 * @param playedValue the value of the card being played
	 * @return true if the values match, false otherwise
	 */
	private boolean matchesCell(int cellValue, int playedValue) {
	    if (cellValue == playedValue) return true;
	    // Allow X or Y where matrix encodes XY
	    if (cellValue == CARD_XY_VALUE && (playedValue == CARD_X_VALUE || playedValue == CARD_Y_VALUE)) {
	        return true;
	    }
	    return false;
	}

	/**
	 * Apply a played card to the board using the CARD_MATRIX.
	 * We search the current row for a column whose cell equals the card value.
	 * If found, we transition the board state to that column.
	 * @param cardCode the code of the card being played
	 * @return true if a transition happened; false if the card is invalid in this state.
	 */
	public boolean applyCardToBoard(String cardCode) {
	    int v = cardValueOf(cardCode);
	    if (v == INVALIDVALUE) {
	    	System.out.println("invalid card for current state");
	    	return false;
	    }
	    if ((boardStateIndex == 2 || boardStateIndex == 4) && CARD_M.equals(cardCode)) {
	        return true; // Valid play, but no state change *yet*.
	    }

	    int row = boardStateIndex;
	    for (int col = 0; col < CARD_MATRIX[row].length; col++) {
	        if (matchesCell(CARD_MATRIX[row][col], v)) {
	            boardStateIndex = col;
	            return true;
	        }
	    }
	    return false;
	}

	/**
	 * Initializes the deck with the specified card counts and shuffles it.
	 * Clears both draw and discard piles before initialization.
	 * @param counts a map of card codes to their quantities
	 */
	public void initDeck(java.util.Map<String,Integer> counts) {
	    drawPile.clear();
	    discardPile.clear();
	    java.util.List<String> bag = new java.util.ArrayList<>();
	    for (var e : counts.entrySet()) {
	        for (int i = 0; i < e.getValue(); i++) {
	            bag.add(e.getKey());
	        }
	    }
	    java.util.Collections.shuffle(bag, new java.util.Random());
	    for (String c : bag) drawPile.addLast(c);
	}

	/**
	 * Draws one card from the shuffled draw pile.
	 * @return the card code, or null if the draw pile is empty
	 */
	public String drawOne() {
	    return drawPile.isEmpty() ? null : drawPile.removeFirst();
	}

	/**
	 * Gets the current player index with bounds checking.
	 * @return the validated current player index
	 */
	public int currentIndex() {
	    int idx = getCurrentPlayer();
	    if (idx < 0) idx = 0;
	    if (idx >= players.size()) idx = players.size() - 1;
	    return idx;
	}

	/**
	 * Advances to the next player and resets their draw flag.
	 */
	public void nextPlayer() {
	    // flip 0 <-> 1 (extend if more players later)
	    int idx = currentIndex();
	    idx = (idx + 1) % players.size();
	    setCurrentPlayer(idx);
	    // reset the *next* player's draw flag for their new turn
	    drewThisTurn[currentIndex()] = false;
	}

	/**
	 * Gets the index of the current player.
	 * @return the current player index (0 or 1)
	 */
	public int getCurrentPlayer() {
		return currentPlayer;
	}

	/**
	 * Sets the current player.
	 * @param p the player index
	 */
	public void setCurrentPlayer(int p) {
		currentPlayer = p;
	}

	/**
	 * Gets the current dice value.
	 * @return the dice value (0 or 1)
	 */
	public int getDice() {
		return dice;
	}

	/**
	 * Sets the dice value.
	 * @param d the new dice value
	 */
	public void setDice(int d) {
		dice = d;
	}

	/**
	 * Gets the touchdown count for a specific player.
	 * @param i the player index
	 * @return the number of touchdowns
	 */
	public int getTouchdowns(int i) {
		return players.get(i).getTouchdowns();
	}

	/**
	 * Increments the touchdown count for a specific player.
	 * @param i the player index
	 */
	public void incTouchdowns(int i) {
		Player p = players.get(i);
		p.setTouchdowns(p.getTouchdowns() + 1);
	}

	/**
	 * Gets the name of a specific player.
	 * @param i the player index
	 * @return the player's name
	 */
	public String getName(int i) {
		return players.get(i).getName();
	}

	/**
	 * Sets the name for a specific player.
	 * @param i the player index
	 * @param n the new name
	 */
	public void setName(int i, String n) {
		players.get(i).setName(n);
	}

	/**
	 * Gets the current locale.
	 * @return the current locale
	 */
	public Locale getLocale() {
		return locale;
	}

	/**
	 * Sets the locale and reloads the resource bundle.
	 * @param loc the new locale
	 */
	public void setLocale(Locale loc) {
		this.locale = loc;
		this.bundle = ResourceBundle.getBundle("resources.Messages", loc);
	}

	/**
	 * Gets the resource bundle for localized strings.
	 * @return the current resource bundle
	 */
	public ResourceBundle getBundle() {
		return bundle;
	}

	/**
	 * Gets the list of players.
	 * @return the player list
	 */
	public List<Player> getPlayers() {
		return players;
	}
	
}
