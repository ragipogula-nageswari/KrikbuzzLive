
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class MatchDAO {

    private static volatile int currentMatchId = -1;

    public static int getCurrentMatchId() {
        return currentMatchId;
    }

    // Find the latest LIVE match when the server starts
    public int initializeCurrentMatch() {

        currentMatchId = -1;

        String sql = "SELECT id FROM matches "
                   + "WHERE status = 'LIVE' "
                   + "ORDER BY id DESC LIMIT 1";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                System.out.println("Database connection failed!");
                return -1;
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    currentMatchId = rs.getInt("id");
                } else {
                    currentMatchId = createNewDemoMatch();
                }

                System.out.println(
                    "Current demo match ID: " + currentMatchId
                );

                return currentMatchId;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            currentMatchId = -1;
            return -1;
        }
    }

    public void getMatchDetails() {

        String sql = "SELECT * FROM matches WHERE status = 'LIVE' "
                   + "ORDER BY id DESC LIMIT 1";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    System.out.println("Match: "
                        + rs.getString("team1") + " vs "
                        + rs.getString("team2"));

                    System.out.println("India Score: "
                        + rs.getInt("team1_score") + "/"
                        + rs.getInt("team1_wickets"));

                    System.out.println("Australia Score: "
                        + rs.getInt("team2_score") + "/"
                        + rs.getInt("team2_wickets"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateScore(int matchId, int runs, boolean wicket) {

        String sql = "UPDATE matches SET "
                   + "team1_score = team1_score + ?, "
                   + "team1_wickets = team1_wickets + ? "
                   + "WHERE id = ? AND status = 'LIVE' "
                   + "AND team1_wickets < 10";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, runs);
                ps.setInt(2, wicket ? 1 : 0);
                ps.setInt(3, matchId);

                int result = ps.executeUpdate();

                if (result > 0) {
                    System.out.println("Scoreboard updated!");
                } else {
                    System.out.println("Scoreboard update rejected!");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public int[] getCurrentScore(int matchId) {

        int[] score = new int[2];

        String sql = "SELECT team1_score, team1_wickets "
                   + "FROM matches WHERE id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return score;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, matchId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        score[0] = rs.getInt("team1_score");
                        score[1] = rs.getInt("team1_wickets");
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return score;
    }

    // Update the score for the selected innings
    // Prevent wickets from exceeding 10
    public boolean updateInningsScore(int matchId, int innings,
            int runs, boolean wicket) {

        if (innings != 1 && innings != 2) {
            System.out.println("Invalid innings number!");
            return false;
        }

        if (runs < 0) {
            System.out.println("Invalid runs!");
            return false;
        }

        String sql;

        if (innings == 1) {

            sql = "UPDATE matches SET "
                + "team1_score = team1_score + ?, "
                + "team1_wickets = team1_wickets + ? "
                + "WHERE id = ? AND status = 'LIVE' "
                + "AND team1_wickets < 10";

        } else {

            sql = "UPDATE matches SET "
                + "team2_score = team2_score + ?, "
                + "team2_wickets = team2_wickets + ? "
                + "WHERE id = ? AND status = 'LIVE' "
                + "AND team2_wickets < 10";
        }

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                System.out.println("Database connection failed!");
                return false;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, runs);
                ps.setInt(2, wicket ? 1 : 0);
                ps.setInt(3, matchId);

                int result = ps.executeUpdate();

                if (result > 0) {

                    System.out.println(
                        "Innings " + innings + " scoreboard updated!"
                    );

                    return true;

                } else {

                    System.out.println(
                        "Score update rejected: match completed "
                        + "or innings reached 10 wickets."
                    );

                    return false;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public int[] getBothTeamsScore(int matchId) {

        int[] score = new int[4];

        String sql = "SELECT team1_score, team1_wickets, "
                   + "team2_score, team2_wickets "
                   + "FROM matches WHERE id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return score;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, matchId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        score[0] = rs.getInt("team1_score");
                        score[1] = rs.getInt("team1_wickets");
                        score[2] = rs.getInt("team2_score");
                        score[3] = rs.getInt("team2_wickets");
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return score;
    }

    public void resetMatch(int matchId) {

        String sql = "UPDATE matches SET "
                   + "team1_score = 0, "
                   + "team1_wickets = 0, "
                   + "team2_score = 0, "
                   + "team2_wickets = 0, "
                   + "status = 'LIVE', "
                   + "winner = NULL "
                   + "WHERE id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, matchId);

                int result = ps.executeUpdate();

                if (result > 0) {
                    System.out.println("Demo match reset successfully!");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Complete match and update prediction points
    public boolean finishMatch(int matchId, String winner) {

        String matchSQL = "UPDATE matches SET winner = ?, "
                        + "status = 'COMPLETED' WHERE id = ? "
                        + "AND status = 'LIVE'";

        String pointsSQL = "UPDATE predictions SET points = "
                         + "CASE WHEN predicted_winner = ? "
                         + "THEN 10 ELSE 0 END WHERE match_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return false;
            }

            con.setAutoCommit(false);

            try (PreparedStatement matchPS =
                    con.prepareStatement(matchSQL);

                 PreparedStatement pointsPS =
                    con.prepareStatement(pointsSQL)) {

                matchPS.setString(1, winner);
                matchPS.setInt(2, matchId);

                int updated = matchPS.executeUpdate();

                if (updated == 0) {
                    con.rollback();
                    System.out.println("Match was not updated!");
                    return false;
                }

                pointsPS.setString(1, winner);
                pointsPS.setInt(2, matchId);

                pointsPS.executeUpdate();

                con.commit();

                System.out.println("Match completed! Winner: " + winner);
                System.out.println("Prediction points updated!");

                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Create a new demo match
    public int createNewDemoMatch() {

        String sql = "INSERT INTO matches "
                   + "(match_code, team1, team2, team1_score, "
                   + "team1_wickets, team2_score, team2_wickets, status) "
                   + "VALUES (?, ?, ?, 0, 0, 0, 0, 'LIVE')";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return -1;
            }

            try (PreparedStatement ps = con.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                String matchCode = "demo-" + System.currentTimeMillis();

                ps.setString(1, matchCode);
                ps.setString(2, "India");
                ps.setString(3, "Australia");

                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {

                    if (rs.next()) {

                        int newMatchId = rs.getInt(1);

                        currentMatchId = newMatchId;

                        System.out.println(
                            "New match created! ID: " + newMatchId
                        );

                        return newMatchId;
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }
}
