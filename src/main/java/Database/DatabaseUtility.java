package Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/*public class DatabaseUtility {
    private static Connection connection = DatabaseConnection.getConnection();
    public static void addScore(String username, int score) {
        if (checkHighScore(score)) {
            String sqlQuery = "INSERT INTO highscores (username, score) VALUES (?, ?)";
            try (PreparedStatement prepState = connection.prepareStatement(sqlQuery)) {
                prepState.setString(1, username);
                prepState.setInt(2, score);
                prepState.executeUpdate();
                removeScore();
            } catch (SQLException e) { e.printStackTrace(); }
        }
    }
    public static ArrayList<String> getHighScores() {
        ArrayList<String> scores = new ArrayList<>();
        String sqlQuery = "SELECT * FROM highscores ORDER BY score DESC";
        try (ResultSet result = connection.createStatement().executeQuery(sqlQuery);) {
            while (result.next()) {
                scores.add(result.getString("username") + ": " + result.getInt("score"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return scores;
    }
    private static boolean checkHighScore(int score) {
        try {
            String sqlQuery = "SELECT COUNT(*) AS count FROM highscores";
            ResultSet result = connection.createStatement().executeQuery(sqlQuery);

            if (result.next() && result.getInt("count") < 3) {
                return true;
            }

            sqlQuery = "SELECT MIN(score) AS lowest FROM highscores";
            result = connection.createStatement().executeQuery(sqlQuery);
            if (result.next() && score > result.getInt("lowest")) {
                return true;
            }
            result.close();
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }
    private static void removeScore() {
        String sqlQuery = "SELECT COUNT(*) AS score_amount FROM highscores";
        try (ResultSet result = connection.createStatement().executeQuery(sqlQuery);) {
            if (result.next() && result.getInt("score_amount") > 3) {
                sqlQuery = "DELETE FROM highScores ORDER BY score ASC LIMIT 1";
                connection.createStatement().executeUpdate(sqlQuery);
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }
}*/