
package servlet;

import java.io.IOException;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.SessionCookieConfig;

import dao.UserDAO;
import dto.User;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private UserDAO dao = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        request.setCharacterEncoding("UTF-8");

        response.setContentType("text/plain");
        response.setCharacterEncoding("UTF-8");

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        // Validate input
        if (email == null || password == null
                || email.trim().isEmpty()
                || password.isEmpty()) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);

            response.getWriter().write(
                "Please enter email and password."
            );

            return;
        }

        // Authenticate user
        User user = dao.loginUser(email.trim(), password);

        if (user != null) {

            // Invalidate old session
            HttpSession oldSession = request.getSession(false);

            if (oldSession != null) {
                oldSession.invalidate();
            }

            // Create fresh session
            HttpSession session = request.getSession(true);

            session.setAttribute("userId", user.getId());
            session.setAttribute("userName", user.getName());
            session.setAttribute("userEmail", user.getEmail());

            // Session timeout: 30 minutes
            session.setMaxInactiveInterval(30 * 60);

            response.getWriter().write("Login successful!");

        } else {

            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

            response.getWriter().write(
                "Invalid email or password."
            );
        }
    }
}
