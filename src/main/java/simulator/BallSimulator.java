
package simulator;
import dao.MatchDAO;
import java.util.Random;

import dao.BallDAO;
import websocket.LiveSocket;
public class BallSimulator {

    private static final int MATCH_ID = 1;

    private static int totalRuns = 0;
    private static int totalWickets = 0;

    private static int overNumber = 0;
    private static int ballNumber = 0;

    private static final Random random = new Random();

    private static final BallDAO dao = new BallDAO();
    private static final MatchDAO matchDAO = new MatchDAO();
    public static void main(String[] args) {

        System.out.println("Krikbuzz Live Simulator Started!");

        while (true) {

            try {

            	boolean wicket = random.nextInt(10) == 0;

            	int runs = wicket ? 0 : random.nextInt(7);

                if (wicket) {
                    totalWickets++;
                } else {
                    totalRuns += runs;
                }

                ballNumber++;

                String commentary;

                if (wicket) {
                    commentary = "OUT! A wicket has fallen!";
                } else if (runs == 4) {
                    commentary = "FOUR! Beautiful boundary!";
                } else if (runs == 6) {
                    commentary = "SIX! What a massive hit!";
                } else {
                    commentary = runs + " runs scored.";
                }

                dao.saveBall(
                    MATCH_ID,
                    1,
                    overNumber,
                    ballNumber,
                    runs,
                    wicket,
                    commentary
                );
                matchDAO.updateScore(MATCH_ID, runs, wicket);
//                LiveSocket.sendBallUpdate(
//                        runs,
//                        wicket,
//                        commentary,
//                        totalRuns,
//                        totalWickets
//                );

                System.out.println(
                    "Score: " + totalRuns + "/" + totalWickets
                );

                if (ballNumber == 6) {
                    ballNumber = 0;
                    overNumber++;
                }

                Thread.sleep(3000);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
