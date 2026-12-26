
package servlet;

import java.io.IOException;
import java.util.List;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.google.gson.Gson;

import dao.ChatDAO;
import dao.MatchDAO;
import dto.Chat;

@WebServlet("/chat-history")
public class ChatHistoryServlet extends HttpServlet {

    private ChatDAO dao = new ChatDAO();

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        int matchId = MatchDAO.getCurrentMatchId();

        List<Chat> messages = dao.getMessages(matchId);

        Gson gson = new Gson();

        String json = gson.toJson(messages);

        response.getWriter().write(json);
    }
}
