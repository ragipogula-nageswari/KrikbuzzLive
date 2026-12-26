
package servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.google.gson.Gson;

import dao.DBConnection;

@WebServlet("/api/matches")
public class MatchListServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        List<Map<String, Object>> matches = new ArrayList<>();

        String sql = "SELECT id, match_code, team1, team2, "
                   + "team1_score, team1_wickets, "
                   + "team2_score, team2_wickets, status, winner "
                   + "FROM matches ORDER BY id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> match = new HashMap<>();

                match.put("id", rs.getInt("id"));
                match.put("matchCode", rs.getString("match_code"));
                match.put("team1", rs.getString("team1"));
                match.put("team2", rs.getString("team2"));
                match.put("team1Score", rs.getInt("team1_score"));
                match.put("team1Wickets", rs.getInt("team1_wickets"));
                match.put("team2Score", rs.getInt("team2_score"));
                match.put("team2Wickets", rs.getInt("team2_wickets"));
                match.put("status", rs.getString("status"));
                match.put("winner", rs.getString("winner"));

                matches.add(match);
            }

            response.getWriter().write(new Gson().toJson(matches));

        } catch (Exception e) {

            e.printStackTrace();

            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);

            Map<String, String> error = new HashMap<>();
            error.put("error", "Unable to fetch matches");

            response.getWriter().write(new Gson().toJson(error));
        }
    }
}
