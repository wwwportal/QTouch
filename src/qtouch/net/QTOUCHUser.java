package qtouch.net;

/**
 * QTOUCHUser - Model class representing a user in the QTouch system.
 *
 * Corresponds to the 'users' table in the database:
 * CREATE TABLE users (
 *     id INTEGER PRIMARY KEY AUTOINCREMENT,
 *     name TEXT NOT NULL UNIQUE,
 *     password TEXT NOT NULL
 * );
 *
 * @author Yassine Amraoui
 * @version 1.0
 * @since 2025-11-28
 */
public class QTOUCHUser {

    /**
     * User's unique ID (database primary key).
     */
    private int id;

    /**
     * User's username (unique).
     */
    private String name;

    /**
     * User's password (plain text for educational purposes).
     */
    private String password;

    /**
     * Default constructor.
     */
    public QTOUCHUser() {
        this.id = -1;
        this.name = "";
        this.password = "";
    }

    /**
     * Constructor with name and password (for new users).
     *
     * @param name The username
     * @param password The password
     */
    public QTOUCHUser(String name, String password) {
        this.id = -1;  // Will be assigned by database
        this.name = name;
        this.password = password;
    }

    /**
     * Constructor with all fields (for existing users from database).
     *
     * @param id The user ID
     * @param name The username
     * @param password The password
     */
    public QTOUCHUser(int id, String name, String password) {
        this.id = id;
        this.name = name;
        this.password = password;
    }

    /**
     * Gets the user ID.
     *
     * @return The user ID
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the user ID.
     *
     * @param id The user ID
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Gets the username.
     *
     * @return The username
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the username.
     *
     * @param name The username
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the password.
     *
     * @return The password
     */
    public String getPassword() {
        return password;
    }

    /**
     * Sets the password.
     *
     * @param password The password
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Validates if the user has valid data.
     *
     * @return true if name and password are not empty
     */
    public boolean isValid() {
        return name != null && !name.trim().isEmpty() &&
               password != null && !password.isEmpty();
    }

    /**
     * Returns a string representation of the user.
     *
     * @return String in format "User[id=X, name=Y]"
     */
    @Override
    public String toString() {
        return "User[id=" + id + ", name=" + name + "]";
    }

    /**
     * Checks equality based on ID.
     *
     * @param obj The object to compare
     * @return true if same user ID
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        QTOUCHUser user = (QTOUCHUser) obj;
        return id == user.id;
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
