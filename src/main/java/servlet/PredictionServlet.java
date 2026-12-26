
package servlet;

import java.io.IOException;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import dao.PredictionDAO;
import dao.MatchDAO;
import dto.Prediction;

@WebServlet("/predict")
public class PredictionServlet extends HttpServlet {

    private PredictionDAO dao = new PredictionDAO();

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        response.setContentType("text/plain");
        response.setCharacterEncoding("UTF-8");

        // Check login session
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {

            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Please login first.");
            return;
        }

        // Get logged-in user ID
        int userId = (Integer) session.getAttribute("userId");

        // Get current match ID
        int matchId = MatchDAO.getCurrentMatchId();

        if (matchId <= 0) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("No active match available.");
            return;
        }

        // Get predicted winner
        String predictedWinner = request.getParameter("predictedWinner");

        if (predictedWinner != null) {
            predictedWinner = predictedWinner.trim();
        }

        if (predictedWinner == null ||
                (!predictedWinner.equals("India") &&
                 !predictedWinner.equals("Australia"))) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("Please select a valid team.");
            return;
        }

        // Create prediction object
        Prediction prediction = new Prediction();

        prediction.setUserId(userId);
        prediction.setMatchId(matchId);
        prediction.setPredictedWinner(predictedWinner);
        prediction.setPoints(0);

        // Save prediction
        boolean result = dao.savePrediction(prediction);

        if (result) {

            response.getWriter().write(
                "Prediction submitted successfully!"
            );

        } else {

            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write(
                "Failed to submit prediction."
            );
        }
    }
}