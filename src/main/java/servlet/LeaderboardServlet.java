
package servlet;

import java.io.IOException;
import java.util.List;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.google.gson.Gson;

import dao.LeaderboardDAO;
import dto.Leaderboard;

@WebServlet("/leaderboard")
public class LeaderboardServlet extends HttpServlet {

    private LeaderboardDAO dao = new LeaderboardDAO();

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        List<Leaderboard> list = dao.getLeaderboard();

        Gson gson = new Gson();

        String json = gson.toJson(list);

        response.getWriter().write(json);
    }
}
