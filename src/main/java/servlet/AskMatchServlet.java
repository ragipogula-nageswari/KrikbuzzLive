
package servlet;

import java.io.IOException;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import service.MatchQAService;

@WebServlet("/ask-match")
public class AskMatchServlet extends HttpServlet {

    private MatchQAService service = new MatchQAService();

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/plain");
        response.setCharacterEncoding("UTF-8");

        String question = request.getParameter("question");

        if (question == null || question.trim().isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("Please enter a question.");
            return;
        }

        question = question.trim();

        if (question.length() > 500) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(
                "Question is too long. Maximum 500 characters."
            );
            return;
        }

        try {
            String answer = service.askQuestion(question);

            if (answer == null || answer.trim().isEmpty()) {
                response.setStatus(
                    HttpServletResponse.SC_SERVICE_UNAVAILABLE
                );
                response.getWriter().write(
                    "AI service is temporarily unavailable. Please try again later."
                );
                return;
            }

            response.getWriter().write(answer);

        } catch (Exception e) {
            e.printStackTrace();

            response.setStatus(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            );

            response.getWriter().write(
                "Unable to process your question right now."
            );
        }
    }
}
