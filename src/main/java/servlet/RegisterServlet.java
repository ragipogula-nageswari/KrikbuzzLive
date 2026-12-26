
package servlet;

import java.io.IOException;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import dao.UserDAO;
import dto.User;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private UserDAO dao = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        request.setCharacterEncoding("UTF-8");

        response.setContentType("text/plain");
        response.setCharacterEncoding("UTF-8");

        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        // Check empty fields
        if (name == null || email == null || password == null
                || name.trim().isEmpty()
                || email.trim().isEmpty()
                || password.isEmpty()) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("All fields are required.");
            return;
        }

        name = name.trim();
        email = email.trim();

        // Validate name
        if (name.length() < 2 || name.length() > 50) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(
                "Name must contain 2 to 50 characters."
            );
            return;
        }

        // Validate email
        if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
                || email.length() > 254) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("Please enter a valid email.");
            return;
        }

        // Validate password
        if (password.length() < 8 || password.length() > 72) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(
                "Password must contain 8 to 72 characters."
            );
            return;
        }

        // Create user
        User user = new User();

        user.setName(name);
        user.setEmail(email);
        user.setPassword(password);

        // Save user
        boolean result = dao.registerUser(user);

        if (result) {

            response.getWriter().write(
                "Registration successful!"
            );

        } else {

            response.setStatus(
                HttpServletResponse.SC_CONFLICT
            );

            response.getWriter().write(
                "Registration failed. Email may already exist."
            );
        }
    }
}
