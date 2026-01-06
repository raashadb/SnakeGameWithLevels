import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages database operations for highscores using SQLite.
 */
public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:highscores.db";

    /**
     * Static block to load the SQLite JDBC driver.
     */
    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC driver not found! Make sure sqlite-jdbc.jar.");
            e.printStackTrace();
        }
    }

    /**
     * Creates the highscores table if it does not exist.
     */
    public void createTableIfNotExists() {
        String sql = "CREATE TABLE IF NOT EXISTS highscores (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "score INTEGER NOT NULL," +
                "created_at DATETIME DEFAULT CURRENT_TIMESTAMP" +
                ")";
        try (Connection conn = DriverManager.getConnection(DB_URL);
                Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Inserts a new highscore entry.
     * 
     * @param name  the player's name
     * @param score the score
     */
    public void insertScore(String name, int score) {
        String sql = "INSERT INTO highscores (name, score) VALUES (?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL);
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setInt(2, score);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Retrieves the top 10 highscores ordered by score descending.
     * 
     * @return list of ScoreEntry
     */
    public List<ScoreEntry> getTop10Scores() {
        List<ScoreEntry> scores = new ArrayList<>();
        String sql = "SELECT name, score FROM highscores ORDER BY score DESC LIMIT 10";
        try (Connection conn = DriverManager.getConnection(DB_URL);
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                ScoreEntry entry = new ScoreEntry();
                entry.setName(rs.getString("name"));
                entry.setScore(rs.getInt("score"));
                scores.add(entry);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return scores;
    }
}