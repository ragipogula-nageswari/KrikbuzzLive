
package websocket;

import java.io.IOException;
import java.util.List;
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

    private static final Map<Integer, Object> matchLocks =
            new ConcurrentHashMap<>();

    private static final Gson gson = new Gson();

    @OnOpen
    public void onOpen(Session session) {

        try {
            Map<String, List<String>> params =
                    session.getRequestParameterMap();

            if (params.get("matchId") == null ||
                params.get("matchId").isEmpty()) {
                session.close();
                return;
            }

            String matchParam = params.get("matchId").get(0);

            String sinceParam =
                    params.get("since") != null &&
                    !params.get("since").isEmpty()
                    ? params.get("since").get(0)
                    : "0";

            int matchId = Integer.parseInt(matchParam);
            int since = Integer.parseInt(sinceParam);

            if (matchId <= 0 || since < 0) {
                session.close();
                return;
            }

            Object lock = matchLocks.computeIfAbsent(
                    matchId, key -> new Object()
            );

            synchronized (lock) {

                session.getUserProperties().put("matchId", matchId);
                session.getUserProperties().put("lastSeq", since);

                // Replay missed balls before joining live updates
                BallDAO dao = new BallDAO();

                List<Ball> missedBalls =
                        dao.getBallsSince(matchId, since);

                int lastSeq = since;

                for (Ball ball : missedBalls) {

                    JsonObject json = new JsonObject();
                    json.addProperty("type", "ball");
                    json.addProperty("seq", ball.getSeq());

                    session.getBasicRemote().sendText(
                            gson.toJson(json)
                    );

                    lastSeq = Math.max(lastSeq, ball.getSeq());
                }

                session.getUserProperties().put("lastSeq", lastSeq);

                // Join live updates only after replay finishes
                clients.computeIfAbsent(
                        matchId,
                        key -> new CopyOnWriteArraySet<>()
                ).add(session);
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

    // Send a ball update with sequence number
    public static void sendBallUpdate(int matchId, int seq) {

        Object lock = matchLocks.computeIfAbsent(
                matchId, key -> new Object()
        );

        synchronized (lock) {

            JsonObject json = new JsonObject();
            json.addProperty("type", "ball");
            json.addProperty("seq", seq);

            String message = gson.toJson(json);

            Set<Session> matchClients = clients.get(matchId);

            if (matchClients == null) {
                return;
            }

            for (Session client : matchClients) {

                if (!client.isOpen()) {
                    matchClients.remove(client);
                    continue;
                }

                Object previous =
                        client.getUserProperties().get("lastSeq");

                int lastSeq = previous instanceof Integer
                        ? (Integer) previous : 0;

                if (seq > lastSeq) {

                    client.getAsyncRemote().sendText(message);

                    client.getUserProperties().put("lastSeq", seq);
                }
            }
        }
    }

    private static void broadcastToMatch(
            int matchId, String message) {

        Object lock = matchLocks.computeIfAbsent(
                matchId, key -> new Object()
        );

        synchronized (lock) {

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
