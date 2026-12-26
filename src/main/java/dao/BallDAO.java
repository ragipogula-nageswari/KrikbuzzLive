
package dao;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;

import dto.Ball;

public class BallDAO {

    // Save ball and return its database ID
    public int saveBall(int matchId, int innings,
            int overNumber, int ballNumber,
            int runs, boolean wicket, String commentary) {

        String sql = "INSERT INTO balls "
                + "(match_id, innings, over_number, ball_number, "
                + "runs, is_wicket, commentary) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, matchId);
            ps.setInt(2, innings);
            ps.setInt(3, overNumber);
            ps.setInt(4, ballNumber);
            ps.setInt(5, runs);
            ps.setBoolean(6, wicket);
            ps.setString(7, commentary);

            int result = ps.executeUpdate();

            if (result > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int ballId = keys.getInt(1);

                        System.out.println(
                            "Ball saved successfully! ID: " + ballId
                        );

                        return ballId;
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return -1;
    }

    // Update commentary after Gemini generates it
    public boolean updateCommentary(int ballId, String commentary) {

        String sql = "UPDATE balls SET commentary = ? WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, commentary);
            ps.setInt(2, ballId);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    // Get latest 20 balls
    public List<Ball> getRecentBalls(int matchId) {

        List<Ball> balls = new ArrayList<>();

        String sql = "SELECT innings, over_number, ball_number, "
                + "runs, is_wicket, commentary "
                + "FROM balls WHERE match_id = ? "
                + "ORDER BY id DESC LIMIT 20";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, matchId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Ball ball = new Ball(
                        rs.getInt("innings"),
                        rs.getInt("over_number"),
                        rs.getInt("ball_number"),
                        rs.getInt("runs"),
                        rs.getBoolean("is_wicket"),
                        rs.getString("commentary")
                    );

                    balls.add(ball);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return balls;
    }

    // Get latest saved ball position for restart recovery
    // Returns: [innings, overNumber, ballNumber]
    public int[] getLatestBallPosition(int matchId) {

        int[] position = {0, 0, 0};

        String sql = "SELECT innings, over_number, ball_number "
                + "FROM balls WHERE match_id = ? "
                + "ORDER BY id DESC LIMIT 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, matchId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    position[0] = rs.getInt("innings");
                    position[1] = rs.getInt("over_number");
                    position[2] = rs.getInt("ball_number");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return position;
    }

public boolean deleteBall(int ballId) {

    String sql = "DELETE FROM balls WHERE id = ?";

    try (Connection con = DBConnection.getConnection()) {

        if (con == null) {
            return false;
        }

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, ballId);

            int result = ps.executeUpdate();

            return result > 0;
        }

    } catch (Exception e) {
        e.printStackTrace();
        return false;
    }
}

}
