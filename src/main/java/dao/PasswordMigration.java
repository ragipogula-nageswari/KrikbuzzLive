
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordMigration {

    public static void main(String[] args) {

        String selectSQL = "SELECT id, password FROM users";
        String updateSQL = "UPDATE users SET password = ? WHERE id = ?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try (PreparedStatement select =
                    con.prepareStatement(selectSQL);
                 ResultSet rs = select.executeQuery()) {

                try (PreparedStatement update =
                        con.prepareStatement(updateSQL)) {

                    int count = 0;

                    while (rs.next()) {

                        int id = rs.getInt("id");
                        String password = rs.getString("password");

                        // Skip passwords already hashed with BCrypt
                        if (password.startsWith("$2a$")
                                || password.startsWith("$2b$")
                                || password.startsWith("$2y$")) {
                            continue;
                        }

                        String hashedPassword = BCrypt.hashpw(
                            password,
                            BCrypt.gensalt(12)
                        );

                        update.setString(1, hashedPassword);
                        update.setInt(2, id);
                        update.addBatch();

                        count++;
                    }

                    update.executeBatch();
                    con.commit();

                    System.out.println(
                        "Password migration successful! Accounts updated: "
                        + count
                    );

                }

            } catch (Exception e) {
                con.rollback();
                throw e;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
