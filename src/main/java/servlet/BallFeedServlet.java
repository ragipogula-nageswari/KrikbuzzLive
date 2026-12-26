
package servlet;

import java.io.IOException;
import java.util.List;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.google.gson.Gson;

import dao.BallDAO;
import dao.MatchDAO;
import dto.Ball;

@WebServlet("/ball-feed")
public class BallFeedServlet extends HttpServlet {

    private BallDAO dao = new BallDAO();

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        // Get balls from the current live match
        int matchId = MatchDAO.getCurrentMatchId();

        List<Ball> balls = dao.getRecentBalls(matchId);

        Gson gson = new Gson();

        String json = gson.toJson(balls);

        response.getWriter().write(json);
    }
}
