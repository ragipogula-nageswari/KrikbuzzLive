
package websocket;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.websocket.OnClose;
import javax.websocket.OnError;
import javax.websocket.OnMessage;
import javax.websocket.OnOpen;
import javax.websocket.SendResult;
import javax.websocket.Session;
import javax.websocket.SendHandler;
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

    private static final String QUEUE_KEY = "outgoingQueue";
    private static final String SENDING_KEY = "sendingMessage";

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

            session.getUserProperties().put(
                    QUEUE_KEY,
                    new ConcurrentLinkedQueue<String>()
            );

            session.getUserProperties().put(
                    SENDING_KEY,
                    new AtomicBoolean(false)
            );

            Object lock = matchLocks.computeIfAbsent(
                    matchId, key -> new Object()
            );

            synchronized (lock) {

                session.getUserProperties().put("matchId", matchId);
                session.getUserProperties().put("lastSeq", since);

                BallDAO dao = new BallDAO();

                List<Ball> missedBalls =
                        dao.getBallsSince(matchId, since);

                int lastSeq = since;

                // Replay missed balls before joining live updates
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

    // Queue messages so each session sends only one message at a time
    private static void enqueueMessage(
            Session session, String message) {

        if (session == null || !session.isOpen()) {
            removeClient(session);
            return;
        }

        Object queueObject =
                session.getUserProperties().get(QUEUE_KEY);

        Object sendingObject =
                session.getUserProperties().get(SENDING_KEY);

        if (!(queueObject instanceof ConcurrentLinkedQueue) ||
            !(sendingObject instanceof AtomicBoolean)) {
            return;
        }

        @SuppressWarnings("unchecked")
        ConcurrentLinkedQueue<String> queue =
                (ConcurrentLinkedQueue<String>) queueObject;

        queue.offer(message);

        sendNextMessage(session);
    }

    private static void sendNextMessage(Session session) {

        if (session == null || !session.isOpen()) {
            removeClient(session);
            return;
        }

        Object queueObject =
                session.getUserProperties().get(QUEUE_KEY);

        Object sendingObject =
                session.getUserProperties().get(SENDING_KEY);

        if (!(queueObject instanceof ConcurrentLinkedQueue) ||
            !(sendingObject instanceof AtomicBoolean)) {
            return;
        }

        @SuppressWarnings("unchecked")
        ConcurrentLinkedQueue<String> queue =
                (ConcurrentLinkedQueue<String>) queueObject;

        AtomicBoolean sending = (AtomicBoolean) sendingObject;

        if (!sending.compareAndSet(false, true)) {
            return;
        }

        String message = queue.poll();

        if (message == null) {

            sending.set(false);

            // Check again in case a message arrived just now
            if (!queue.isEmpty()) {
                sendNextMessage(session);
            }

            return;
        }

        try {

            session.getAsyncRemote().sendText(
                    message,
                    new SendHandler() {

                        @Override
                        public void onResult(SendResult result) {

                            sending.set(false);

                            if (!result.isOK()) {

                                System.out.println(
                                        "WebSocket send failed: "
                                        + result.getException()
                                );

                                removeClient(session);

                                try {
                                    if (session.isOpen()) {
                                        session.close();
                                    }
                                } catch (IOException ignored) {
                                }

                                return;
                            }

                            sendNextMessage(session);
                        }
                    }
            );

        } catch (Exception e) {

            sending.set(false);

            System.out.println(
                    "WebSocket sending error: " + e.getMessage()
            );

            removeClient(session);

            try {
                if (session.isOpen()) {
                    session.close();
                }
            } catch (IOException ignored) {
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

                    enqueueMessage(client, message);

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
                    enqueueMessage(client, message);
                } else {
                    matchClients.remove(client);
                }
            }
        }
    }

    // Scoreboard update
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
