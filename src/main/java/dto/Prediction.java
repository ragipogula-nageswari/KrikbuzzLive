
package dto;

public class Prediction {

    private int id;
    private int userId;
    private int matchId;
    private String predictedWinner;
    private int points;

    public Prediction() {

    }

    public Prediction(int id, int userId, int matchId,
            String predictedWinner, int points) {

        this.id = id;
        this.userId = userId;
        this.matchId = matchId;
        this.predictedWinner = predictedWinner;
        this.points = points;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getMatchId() {
        return matchId;
    }

    public void setMatchId(int matchId) {
        this.matchId = matchId;
    }

    public String getPredictedWinner() {
        return predictedWinner;
    }

    public void setPredictedWinner(String predictedWinner) {
        this.predictedWinner = predictedWinner;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }
}
