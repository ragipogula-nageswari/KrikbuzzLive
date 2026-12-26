
package dto;

public class Ball {

    private int innings;
    private int overNumber;
    private int ballNumber;
    private int runs;
    private boolean wicket;
    private String commentary;

    public Ball(int innings, int overNumber, int ballNumber,
                int runs, boolean wicket, String commentary) {

        this.innings = innings;
        this.overNumber = overNumber;
        this.ballNumber = ballNumber;
        this.runs = runs;
        this.wicket = wicket;
        this.commentary = commentary;
    }

    public int getInnings() {
        return innings;
    }

    public int getOverNumber() {
        return overNumber;
    }

    public int getBallNumber() {
        return ballNumber;
    }

    public int getRuns() {
        return runs;
    }

    public boolean isWicket() {
        return wicket;
    }

    public String getCommentary() {
        return commentary;
    }
}
