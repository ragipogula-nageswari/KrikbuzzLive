
package servlet;

import java.io.IOException;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import service.GeminiService;

@WebServlet("/gemini-test")
public class GeminiTestServlet extends HttpServlet {

    private GeminiService gemini = new GeminiService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
                         throws IOException {

        response.setContentType("text/plain");
        response.setCharacterEncoding("UTF-8");

        try {
            String result = gemini.generateText(
                "Reply with exactly: Gemini connection successful!"
            );

            response.getWriter().write(result);

        } catch (Exception e) {

            e.printStackTrace();

            response.setStatus(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            );

            response.getWriter().write(
                "Gemini connection failed: " + e.getMessage()
            );
        }
    }
}
