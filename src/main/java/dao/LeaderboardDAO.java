
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import dto.Leaderboard;

public class LeaderboardDAO {

    public List<Leaderboard> getLeaderboard() {

        List<Leaderboard> list = new ArrayList<>();

        String sql = "SELECT u.name, COALESCE(SUM(p.points), 0) AS total_points "
                + "FROM users u "
                + "LEFT JOIN predictions p ON u.id = p.user_id "
                + "GROUP BY u.id, u.name "
                + "ORDER BY total_points DESC, u.name ASC";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Leaderboard leaderboard = new Leaderboard();

                leaderboard.setUserName(rs.getString("name"));

                leaderboard.setPoints(
                        rs.getInt("total_points"));

                list.add(leaderboard);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
}
