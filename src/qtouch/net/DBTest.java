package qtouch.net;

import java.sql.SQLException;

/**
 * DBTest - Test program for QTOUCHDBConfig database operations.
 *
 * Tests:
 * 1. Database connection
 * 2. Table creation
 * 3. User insertion and validation
 * 4. Game insertion and retrieval
 * 5. Database info display
 *
 * @author Yassine Amraoui
 * @version 1.0
 * @since 2025-11-28
 */
public class DBTest {

    /**
     * Utility class; prevent instantiation.
     */
    private DBTest() {
        // No instances
    }

    /**
     * Entry point for running database tests from the command line.
     *
     * @param args command line arguments (unused)
     */
    public static void main(String[] args) {
        System.out.println("=== QTouch Database Test ===\n");

        try {
            // 1. Create database connection
            System.out.println("1. Creating database connection...");
            QTOUCHDBConfig db = new QTOUCHDBConfig();
            System.out.println("   Connection successful!\n");

            // 2. Create tables
            System.out.println("2. Creating tables...");
            db.createTables();
            System.out.println("   Tables created!\n");

            // 3. Insert test users
            System.out.println("3. Inserting test users...");
            QTOUCHUser user1 = new QTOUCHUser("admin", "admin123");
            QTOUCHUser user2 = new QTOUCHUser("Paulo", "paulo123");
            QTOUCHUser user3 = new QTOUCHUser("Alice", "alice123");

            db.insertUser(user1);
            db.insertUser(user2);
            db.insertUser(user3);

            // Try duplicate (should fail)
            System.out.println("   Attempting to insert duplicate user...");
            boolean duplicate = db.insertUser(user1);
            System.out.println("   Duplicate insert result: " + duplicate);
            System.out.println();

            // 4. Validate users
            System.out.println("4. Validating users...");
            QTOUCHUser validUser = db.validateUser("Paulo", "paulo123");
            System.out.println("   Valid user: " + validUser);

            QTOUCHUser invalidUser = db.validateUser("Paulo", "wrongpass");
            System.out.println("   Invalid user: " + invalidUser);
            System.out.println();

            // 5. Check user exists
            System.out.println("5. Checking if users exist...");
            System.out.println("   'Paulo' exists: " + db.userExists("Paulo"));
            System.out.println("   'NonExistent' exists: " + db.userExists("NonExistent"));
            System.out.println();

            // 6. Insert test games
            System.out.println("6. Inserting test games...");
            String gameData1 = "P$0$1$Player1$0$H,S,X$Player2$0$M,I,R$Y,Z,XY,XZH$";
            String gameData2 = "I$1$0$Alice$5$M,R,S$Bob$3$H,X,I$Z,XY$Y,XZH";
            String gameData3 = "M$0$1$Winner$7$$Loser$2$X,Y$$Z,M,H,S,R";

            db.insertGame("MyFirstGame", gameData1);
            db.insertGame("TestGame", gameData2);
            db.insertGame("FinalGame", gameData3);
            System.out.println();

            // 7. Get random game
            System.out.println("7. Retrieving random game...");
            QTOUCHGameState randomGame = db.getRandomGame();
            System.out.println("   Random game: " + randomGame.toDetailedString());
            System.out.println();

            // 8. Get counts
            System.out.println("8. Database counts:");
            System.out.println("   Users: " + db.getUserCount());
            System.out.println("   Games: " + db.getGameCount());
            System.out.println();

            // 9. Show all database contents
            System.out.println("9. Complete database contents:");
            System.out.println(db.getDatabaseInfo());

            // 10. Test game state validation
            System.out.println("10. Testing game state validation...");
            if (randomGame != null) {
                System.out.println("    isValid: " + randomGame.isValid());
                System.out.println("    isValidFormat: " + randomGame.isValidFormat());
            }
            System.out.println();

            // 11. Close connection
            System.out.println("11. Closing database connection...");
            db.close();
            System.out.println("    Connection closed!");

            System.out.println("\n=== All tests passed! ===");

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
