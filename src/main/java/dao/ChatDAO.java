
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import dto.Chat;

public class ChatDAO {

    // Save a chat message
    public boolean saveMessage(Chat chat) {

        if (chat == null || chat.getUserId() <= 0
                || chat.getMatchId() <= 0
                || chat.getMessage() == null
                || chat.getMessage().trim().isEmpty()
                || chat.getMessage().length() > 1000) {

            return false;
        }

        String sql = "INSERT INTO chat (user_id, match_id, message) "
                   + "VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return false;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, chat.getUserId());
                ps.setInt(2, chat.getMatchId());
                ps.setString(3, chat.getMessage().trim());

                return ps.executeUpdate() > 0;
            }

        } catch (Exception e) {

            System.out.println("Failed to save chat message.");
            e.printStackTrace();
        }

        return false;
    }

    // Get latest 50 chat messages
    public List<Chat> getMessages(int matchId) {

        List<Chat> messages = new ArrayList<>();

        if (matchId <= 0) {
            return messages;
        }

        String sql = "SELECT c.id, c.user_id, c.match_id, "
                   + "c.message, c.created_at, u.name "
                   + "FROM chat c "
                   + "JOIN users u ON c.user_id = u.id "
                   + "WHERE c.match_id = ? "
                   + "ORDER BY c.id DESC LIMIT 50";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return messages;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, matchId);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        Chat chat = new Chat();

                        chat.setId(rs.getInt("id"));
                        chat.setUserId(rs.getInt("user_id"));
                        chat.setMatchId(rs.getInt("match_id"));
                        chat.setMessage(rs.getString("message"));
                        chat.setCreatedAt(
                            rs.getString("created_at")
                        );
                        chat.setUserName(rs.getString("name"));

                        messages.add(chat);
                    }
                }
            }

        } catch (Exception e) {

            System.out.println("Failed to retrieve chat messages.");
            e.printStackTrace();
        }

        return messages;
    }
}
