import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

    /**
     * DatabaseConnection.java
     * -----------------------
     * This class handles the connection to MySQL database.
     * It uses a Singleton pattern so only ONE connection is used throughout the app.

     * HOW TO USE:
     *   Connection conn = DatabaseConnection.getConnection();
     */
    public class DatabaseConnection {

        // ── Change these if your MySQL setup is different ──────────────────────────
        private static final String URL      = "jdbc:mysql://localhost:3306/SmartStudent";
        private static final String USERNAME = "root";
        private static final String PASSWORD = "Hitu@7102004";   // XAMPP default has NO password
        // ──────────────────────────────────────────────────────────────────────────

        private static Connection connection = null;

        /**
         * Returns a live database connection.
         * Creates a new one if none exists or the old one was closed.
         */
        public static Connection getConnection() throws SQLException {
            if (connection == null || connection.isClosed()) {
                try {
                    // Load the MySQL JDBC driver
                    Class.forName("com.mysql.cj.jdbc.Driver");

                    // Create the connection
                    connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                    System.out.println("  ✅ Database connected successfully!");

                } catch (ClassNotFoundException e) {
                    System.out.println("  ❌ MySQL JDBC Driver NOT found!");
                    System.out.println("  ➡  Download mysql-connector-java.jar and add it to your classpath.");
                    System.exit(1);
                }
            }
            return connection;
        }

        /** Closes the database connection safely. */
        public static void closeConnection() {
            try {
                if (connection != null && !connection.isClosed()) {
                    connection.close();
                    System.out.println("  🔌 Database connection closed.");
                }
            } catch (SQLException e) {
                System.out.println("  ⚠️  Error closing connection: " + e.getMessage());
            }
        }
    }


