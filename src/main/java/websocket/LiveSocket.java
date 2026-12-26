
package websocket;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

import javax.websocket.OnClose;
import javax.websocket.OnError;
import javax.websocket.OnMessage;
import javax.websocket.OnOpen;
import javax.websocket.Session;
import javax.websocket.server.ServerEndpoint;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import dao.BallDAO;
import dto.Ball;
import dto.Chat;

@ServerEndpoint("/ws")
public class LiveSocket {

    private static final Map<Integer, Set<Session>> clients =
            new ConcurrentHashMap<>();

    private static final Gson gson = new Gson();

    @OnOpen
    public void onOpen(Session session) {

        try {
            String matchParam =
                    session.getRequestParameterMap()
                           .get("matchId").get(0);

            String sinceParam =
                    session.getRequestParameterMap()
                           .get("since") != null
                    ? session.getRequestParameterMap()
                             .get("since").get(0)
                    : "0";

            int matchId = Integer.parseInt(matchParam);
            int since = Integer.parseInt(sinceParam);

            if (matchId <= 0 || since < 0) {
                session.close();
                return;
            }

            session.getUserProperties().put("matchId", matchId);

            clients.computeIfAbsent(
                    matchId, key -> new CopyOnWriteArraySet<>()
            ).add(session);

            // Replay missed balls before live updates
            BallDAO dao = new BallDAO();

            for (Ball ball : dao.getBallsSince(matchId, since)) {

                JsonObject json = new JsonObject();

                json.addProperty("type", "ball");
                json.addProperty("seq", ball.getSeq());

                session.getBasicRemote().sendText(
                        gson.toJson(json)
                );
            }

            System.out.println(
                    "Fan connected to match " + matchId
                    + ", since " + since
            );

        } catch (Exception e) {

            e.printStackTrace();

            try {
                session.close();
            } catch (IOException ignored) {
            }
        }
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        System.out.println("WebSocket message: " + message);
    }

    @OnClose
    public void onClose(Session session) {
        removeClient(session);
    }

    @OnError
    public void onError(Session session, Throwable error) {

        removeClient(session);

        System.out.println(
                "WebSocket error: " + error.getMessage()
        );
    }

    private static void removeClient(Session session) {

        Object value =
                session.getUserProperties().get("matchId");

        if (value instanceof Integer) {

            int matchId = (Integer) value;

            Set<Session> matchClients = clients.get(matchId);

            if (matchClients != null) {
                matchClients.remove(session);

                if (matchClients.isEmpty()) {
                    clients.remove(matchId, matchClients);
                }
            }
        }
    }

    // Send a ball update to clients of the same match
    public static void sendBallUpdate(int matchId, int seq) {

        JsonObject json = new JsonObject();

        json.addProperty("type", "ball");
        json.addProperty("seq", seq);

        broadcastToMatch(matchId, gson.toJson(json));
    }

    private static void broadcastToMatch(
            int matchId, String message) {

        Set<Session> matchClients = clients.get(matchId);

        if (matchClients == null) {
            return;
        }

        for (Session client : matchClients) {

            if (client.isOpen()) {
                client.getAsyncRemote().sendText(message);
            } else {
                matchClients.remove(client);
            }
        }
    }

    // Existing scoreboard update
    public static void sendScoreUpdate(
            int matchId, int innings,
            int indiaRuns, int indiaWickets,
            int australiaRuns, int australiaWickets,
            int runs, boolean wicket, String commentary) {

        JsonObject json = new JsonObject();

        json.addProperty("type", "BALL_UPDATE");
        json.addProperty("matchId", matchId);
        json.addProperty("innings", innings);
        json.addProperty("indiaRuns", indiaRuns);
        json.addProperty("indiaWickets", indiaWickets);
        json.addProperty("australiaRuns", australiaRuns);
        json.addProperty("australiaWickets", australiaWickets);
        json.addProperty("runs", runs);
        json.addProperty("wicket", wicket);
        json.addProperty("commentary", commentary);

        broadcastToMatch(matchId, gson.toJson(json));
    }

    public static void sendCommentaryUpdate(
            int ballId, int matchId, String commentary) {

        JsonObject json = new JsonObject();

        json.addProperty("type", "COMMENTARY_UPDATE");
        json.addProperty("ballId", ballId);
        json.addProperty("matchId", matchId);
        json.addProperty("commentary", commentary);

        broadcastToMatch(matchId, gson.toJson(json));
    }

    public static void sendNewMatch(int matchId) {

        JsonObject json = new JsonObject();

        json.addProperty("type", "NEW_MATCH");
        json.addProperty("matchId", matchId);
        json.addProperty("commentary", "New match started!");

        broadcastToMatch(matchId, gson.toJson(json));
    }

    public static void sendChatMessage(Chat chat) {

        JsonObject json = new JsonObject();

        json.addProperty("type", "CHAT_MESSAGE");
        json.addProperty("id", chat.getId());
        json.addProperty("matchId", chat.getMatchId());
        json.addProperty("userName", chat.getUserName());
        json.addProperty("message", chat.getMessage());
        json.addProperty("createdAt", chat.getCreatedAt());

        broadcastToMatch(chat.getMatchId(), gson.toJson(json));
    }
}
