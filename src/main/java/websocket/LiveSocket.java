
package websocket;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

import javax.websocket.OnClose;
import javax.websocket.OnError;
import javax.websocket.OnMessage;
import javax.websocket.OnOpen;
import javax.websocket.Session;
import javax.websocket.server.ServerEndpoint;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import dto.Chat;

@ServerEndpoint("/live")
public class LiveSocket {

    private static final Set<Session> clients =
            new CopyOnWriteArraySet<>();

    private static final Gson gson = new Gson();

    @OnOpen
    public void onOpen(Session session) {

        clients.add(session);

        System.out.println(
            "Fan connected: " + session.getId()
        );
    }

    @OnMessage
    public void onMessage(String message, Session session) {

        System.out.println(
            "Message received from " + session.getId()
            + ": " + message
        );
    }

    @OnClose
    public void onClose(Session session) {

        clients.remove(session);

        System.out.println(
            "Fan disconnected: " + session.getId()
        );
    }

    @OnError
    public void onError(Session session, Throwable error) {

        if (session != null) {
            clients.remove(session);
        }

        System.out.println(
            "WebSocket error: " + error.getMessage()
        );
    }

    // Broadcast message to all connected clients
    public static void broadcast(String message) {

        for (Session client : clients) {

            if (client.isOpen()) {

                try {

                    client.getAsyncRemote().sendText(
                        message,
                        result -> {

                            if (!result.isOK()) {

                                clients.remove(client);

                                System.out.println(
                                    "Failed to send message to client: "
                                    + client.getId()
                                );
                            }
                        }
                    );

                } catch (Exception e) {

                    clients.remove(client);

                    System.out.println(
                        "Broadcast error: " + e.getMessage()
                    );
                }

            } else {

                clients.remove(client);
            }
        }
    }

    // Send live scoreboard updates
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

        broadcast(gson.toJson(json));
    }

    // Send AI commentary after Gemini responds
    public static void sendCommentaryUpdate(
            int ballId, int matchId, String commentary) {

        JsonObject json = new JsonObject();

        json.addProperty("type", "COMMENTARY_UPDATE");
        json.addProperty("ballId", ballId);
        json.addProperty("matchId", matchId);
        json.addProperty("commentary", commentary);

        broadcast(gson.toJson(json));
    }

    // Send new match notification
    public static void sendNewMatch(int matchId) {

        JsonObject json = new JsonObject();

        json.addProperty("type", "NEW_MATCH");
        json.addProperty("matchId", matchId);
        json.addProperty("innings", 1);
        json.addProperty("indiaRuns", 0);
        json.addProperty("indiaWickets", 0);
        json.addProperty("australiaRuns", 0);
        json.addProperty("australiaWickets", 0);
        json.addProperty("commentary", "New match started!");

        broadcast(gson.toJson(json));
    }

    // Send live fan chat message
    public static void sendChatMessage(Chat chat) {

        JsonObject json = new JsonObject();

        json.addProperty("type", "CHAT_MESSAGE");
        json.addProperty("id", chat.getId());
        json.addProperty("matchId", chat.getMatchId());
        json.addProperty("userName", chat.getUserName());
        json.addProperty("message", chat.getMessage());
        json.addProperty("createdAt", chat.getCreatedAt());

        broadcast(gson.toJson(json));
    }
}
