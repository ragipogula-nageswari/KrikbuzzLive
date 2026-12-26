
package servlet;

import java.io.IOException;
import java.util.List;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import dao.ChatDAO;
import dao.MatchDAO;
import dto.Chat;
import websocket.LiveSocket;
import service.ChatModerationService;

@WebServlet("/send-chat")
public class ChatServlet extends HttpServlet {

    private ChatDAO dao = new ChatDAO();

    private ChatModerationService moderation =
            new ChatModerationService();

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        request.setCharacterEncoding("UTF-8");

        response.setContentType("text/plain");
        response.setCharacterEncoding("UTF-8");

        // Check login session
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {

            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Please login first.");
            return;
        }

        int userId = (Integer) session.getAttribute("userId");

        String userName = (String) session.getAttribute("userName");

        // Get current match
        int matchId = MatchDAO.getCurrentMatchId();

        if (matchId <= 0) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("No active match available.");
            return;
        }

        // Get message
        String message = request.getParameter("message");

        if (message == null || message.trim().isEmpty()) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("Please enter a message.");
            return;
        }

        message = message.trim();

        // Validate message length
        if (message.length() > 1000) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("Message is too long.");
            return;
        }

        // AI message moderation
        boolean allowed;

        try {

            allowed = moderation.isMessageAllowed(message);

        } catch (Exception e) {

            e.printStackTrace();

            response.setStatus(
                HttpServletResponse.SC_SERVICE_UNAVAILABLE
            );

            response.getWriter().write(
                "AI moderation is temporarily unavailable. Please try again."
            );

            return;
        }

        if (!allowed) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);

            response.getWriter().write(
                "Your message was blocked by AI moderation. "
                + "Please send a respectful message."
            );

            return;
        }

        // Create chat object
        Chat chat = new Chat();

        chat.setUserId(userId);
        chat.setMatchId(matchId);
        chat.setMessage(message);
        chat.setUserName(userName);

        // Save message in database
        boolean result = dao.saveMessage(chat);

        if (result) {

            // Broadcast latest message to connected users
            List<Chat> messages = dao.getMessages(matchId);

            if (!messages.isEmpty()) {
                LiveSocket.sendChatMessage(messages.get(0));
            }

            response.getWriter().write(
                "Message sent successfully!"
            );

        } else {

            response.setStatus(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            );

            response.getWriter().write(
                "Failed to send message."
            );
        }
    }
}
