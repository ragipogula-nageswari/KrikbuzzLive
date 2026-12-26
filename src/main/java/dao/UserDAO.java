
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.mindrot.jbcrypt.BCrypt;

import dto.User;

public class UserDAO {

    // Register user with BCrypt password hashing
    public boolean registerUser(User user) {

        String sql = "INSERT INTO users (name, email, password) VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return false;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                String hashedPassword = BCrypt.hashpw(
                    user.getPassword(),
                    BCrypt.gensalt(12)
                );

                ps.setString(1, user.getName());
                ps.setString(2, user.getEmail().trim().toLowerCase());
                ps.setString(3, hashedPassword);

                return ps.executeUpdate() > 0;
            }

        } catch (Exception e) {

            System.out.println("User registration failed.");
            e.printStackTrace();
        }

        return false;
    }

    // Login user using BCrypt password verification
    public User loginUser(String email, String password) {

        String sql = "SELECT id, name, email, password FROM users WHERE email = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return null;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, email.trim().toLowerCase());

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        String storedHash = rs.getString("password");

                        if (storedHash != null
                                && BCrypt.checkpw(password, storedHash)) {

                            User user = new User();

                            user.setId(rs.getInt("id"));
                            user.setName(rs.getString("name"));
                            user.setEmail(rs.getString("email"));

                            return user;
                        }
                    }
                }
            }

        } catch (Exception e) {

            System.out.println("User login failed.");
            e.printStackTrace();
        }

        return null;
    }
}
