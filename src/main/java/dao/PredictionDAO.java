
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import dto.Prediction;

public class PredictionDAO {

    public boolean savePrediction(Prediction prediction) {

        String sql = "INSERT INTO predictions "
                + "(user_id, match_id, predicted_winner, points) "
                + "VALUES (?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "predicted_winner = VALUES(predicted_winner)";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, prediction.getUserId());
            ps.setInt(2, prediction.getMatchId());
            ps.setString(3, prediction.getPredictedWinner());
            ps.setInt(4, prediction.getPoints());

            int result = ps.executeUpdate();

            return result > 0;

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return false;
    }
}
