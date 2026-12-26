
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

@WebServlet(urlPatterns = {"/ball-feed", "/api/matches/*"})
public class BallFeedServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private BallDAO dao = new BallDAO();

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            String path = request.getPathInfo();

            int matchId;
            int since = 0;

            // Old endpoint: /ball-feed
            if (path == null) {
                matchId = MatchDAO.getCurrentMatchId();
            }

            // New endpoint: /api/matches/{id}/balls
            else {
                String[] parts = path.split("/");

                if (parts.length != 3 || !"balls".equals(parts[2])) {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    response.getWriter().write(
                        "{\"error\":\"Invalid endpoint\"}"
                    );
                    return;
                }

                matchId = Integer.parseInt(parts[1]);

                String sinceParam = request.getParameter("since");

                if (sinceParam != null) {
                    since = Integer.parseInt(sinceParam);
                }

                if (matchId <= 0 || since < 0) {
                    throw new NumberFormatException();
                }
            }

            List<Ball> balls;

            if (path == null) {
                balls = dao.getRecentBalls(matchId);
            } else {
                balls = dao.getBallsSince(matchId, since);
            }

            response.getWriter().write(
                new Gson().toJson(
                    java.util.Collections.singletonMap("balls", balls)
                )
            );

        } catch (NumberFormatException e) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(
                "{\"error\":\"Invalid match ID or since value\"}"
            );

        } catch (Exception e) {

            e.printStackTrace();
            response.setStatus(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            );
            response.getWriter().write(
                "{\"error\":\"Unable to fetch balls\"}"
            );
        }
    }
}
