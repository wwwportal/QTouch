package qtouch;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a player in the QTouch card game.
 * Each player has a name, avatar, hand of cards, and touchdown score.
 *
 * @author Yassine Amraoui
 * @version 1.0
 */
public class Player {
	/** The number of touchdowns scored by this player. */
	private int touchdowns;
	/** The player's display name. */
	private String name;
	/** The file path to the player's avatar image. */
	private String avatarpath;
	/** The player's current hand of cards (image paths). */
	private List<String> cards;

	/**
	 * Creates a new player with default settings.
	 * Initializes with empty card hand and default avatar.
	 */
	public Player() {
		this.cards = new ArrayList<String>();
		this.avatarpath = "images/avatars/profile.jpg";
	}

	/**
	 * Creates a new player with the specified name.
	 * @param name the player's name
	 */
	public Player(String name) {
		this.name = name;
		this.cards = new ArrayList<String>();
	}

	/**
	 * Sets the touchdown count for this player.
	 * @param td the number of touchdowns
	 */
	public void setTouchdowns(int td) {
		this.touchdowns = td;
	}

	/**
	 * Gets the touchdown count for this player.
	 * @return the number of touchdowns scored
	 */
	public int getTouchdowns() {
		return touchdowns;
	}

	/**
	 * Sets the player's name.
	 * @param name the new name
	 */
	public void setName(String name) {
		this.name = name;
	}

	/**
	 * Sets the avatar image path for this player.
	 * If the path is null or empty, defaults to "images/default-avatar.jpg".
	 * @param path the path to the avatar image
	 */
	public void setAvatarPath(String path) {
	    if (path == null || path.trim().isEmpty()) {
	        this.avatarpath = "images/default-avatar.jpg";
	    } else {
	        this.avatarpath = path.trim();
	    }
	}

	/**
	 * Gets the player's name.
	 * @return the player's name
	 */
	public String getName() {
		return name;
	}

	/**
	 * Gets the path to the player's avatar image.
	 * @return the avatar image path
	 */
	public String getAvatarPath() {
		return avatarpath;
	}

	/**
	 * Sets the player's hand of cards.
	 * @param cards the list of card image paths
	 */
	public void setCards(List<String> cards) {
		this.cards = cards;
	}

	/**
	 * Adds a card to the player's hand.
	 * Enforces a maximum hand size of 4 cards.
	 * @param card the path to the card image
	 */
	public void addCard(String card) {
	    if (cards == null) cards = new ArrayList<>();
	    if (cards.size() >= 4) return; // hard cap
	    cards.add(card);
	}

	/**
	 * Gets the player's current hand of cards.
	 * @return the list of card image paths
	 */
	public List<String> getCards() {
		return cards;
	}

}
