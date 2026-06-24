/**
 * AdminService.java  –  Admin Login Authentication
 * --------------------------------------------------
 * This class handles admin login validation.

 * Currently uses STATIC credentials (hardcoded).
 * Bonus: You can change loginFromDB() to validate against the 'admin' MySQL table.
 */
public class AdminService {

    // ── Static admin credentials (default login) ──────────────────────────────
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";

    /**
     * Validates login against hardcoded credentials.
     * Returns true if username AND password are correct.
     */
    public static boolean login(String username, String password) {
        return ADMIN_USERNAME.equals(username) && ADMIN_PASSWORD.equals(password);
    }

    /**
     * BONUS METHOD: Validates login from MySQL 'admin' table.

     * Uncomment this method and call it instead of login() if you want
     * DB-based authentication (advanced feature).

     * public static boolean loginFromDB(String username, String password) {
     *     String sql = "SELECT * FROM admin WHERE username = ? AND password = ?";
     *     try (Connection conn = DatabaseConnection.getConnection();
     *          PreparedStatement ps = conn.prepareStatement(sql)) {
     *         ps.setString(1, username);
     *         ps.setString(2, password);
     *         ResultSet rs = ps.executeQuery();
     *         return rs.next(); // true if a matching record is found
     *     } catch (Exception e) {
     *         System.out.println("Login error: " + e.getMessage());
     *         return false;
     *     }
     * }
     */
}


