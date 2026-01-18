package ass3;
import java.sql.*;

public class Database {
    // JDBC URL, username, and password for MySQL
    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/pirates_quest?useSSL=false&serverTimezone=UTC";  // Your MySQL URL
    private static final String USER = "root"; // Your MySQL username
    private static final String PASSWORD = "RzaJanMohammadi@))@$20024"; // Your MySQL password

    // Establish the connection to the database
    private static Connection getConnection() throws SQLException {
        try {
            // Load the MySQL JDBC driver explicitly (if necessary)
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("Driver loaded successfully");
        } catch (ClassNotFoundException e) {
            System.err.println("Error loading MySQL driver: " + e.getMessage());
            throw new SQLException("MySQL JDBC Driver not found.");
        }
        
        // Return the connection to the database
        return DriverManager.getConnection(JDBC_URL, USER, PASSWORD);
    }

    // Create the table if it doesn't exist
    public static void createTable() {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS high_scores (" +
                                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                                "player_name VARCHAR(100), " +
                                "time_elapsed INT, " +
                                "level INT)";
        try (Connection conn = getConnection(); 
             Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSQL);
        } catch (SQLException e) {
            System.err.println("Error creating table: " + e.getMessage());
        }
    }

    // Insert a player's score into the database
public static void insertScore(String playerName, int timeElapsed, int level) {
    String insertSQL = "INSERT INTO high_scores (player_name, time_elapsed, level) VALUES (?, ?, ?)";
    try (Connection conn = getConnection(); 
         PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {
        pstmt.setString(1, playerName);
        pstmt.setInt(2, timeElapsed);
        pstmt.setInt(3, level);
        pstmt.executeUpdate();
    } catch (SQLException e) {
        System.err.println("Error inserting score: " + e.getMessage());
    }
}


    // Retrieve the top 10 scores from the database
    public static void getTopScores() {
        String selectSQL = "SELECT player_name, time_elapsed, level FROM high_scores ORDER BY time_elapsed ASC LIMIT 10";
        try (Connection conn = getConnection(); 
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(selectSQL)) {
            System.out.println("Top 10 Scores:");
            while (rs.next()) {
                String playerName = rs.getString("player_name");
                int timeElapsed = rs.getInt("time_elapsed");
                int level = rs.getInt("level");
                System.out.println("Player: " + playerName + " | Time: " + timeElapsed + "s | Level: " + level);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving scores: " + e.getMessage());
        }
    }
}
