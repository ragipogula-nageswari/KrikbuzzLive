
package simulator;

import java.util.Random;

import dao.BallDAO;
import dao.MatchDAO;
import service.AICommentaryService;
import websocket.LiveSocket;

public class BallSimulatorTask implements Runnable {

    private int matchId;
    private int innings = 1;

    private int totalRuns = -1;
    private int totalWickets = 0;

    private int overNumber = 0;
    private int ballNumber = 0;

    private Random random = new Random();

    private BallDAO dao = new BallDAO();
    private MatchDAO matchDAO = new MatchDAO();

    private static final int MAX_OVERS = 20;
    private static final int MAX_WICKETS = 10;

    public BallSimulatorTask() {

        matchId = matchDAO.initializeCurrentMatch();

        System.out.println(
            "Simulator initialized with Match ID: " + matchId
        );
    }

    @Override
    public void run() {

        if (matchId <= 0) {
            System.out.println("No active match available!");
            return;
        }

        // Restore match position after server restart
        if (totalRuns == -1) {
            initializeScore();
        }

        // Check innings completion
        if (isInningsCompleted()) {

            if (innings == 1) {

                innings = 2;

                int[] score = matchDAO.getBothTeamsScore(matchId);

                totalRuns = score[2];
                totalWickets = score[3];

                overNumber = 0;
                ballNumber = 0;

                System.out.println("India innings completed!");
                System.out.println("Australia innings started!");

                return;

            } else {

                int[] score = matchDAO.getBothTeamsScore(matchId);

                String winner;

                if (score[0] > score[2]) {
                    winner = "India";
                } else if (score[2] > score[0]) {
                    winner = "Australia";
                } else {
                    winner = "TIE";
                }

                completeMatch(winner);
                return;
            }
        }

        // Generate simulated delivery
        boolean wicket = random.nextInt(10) == 0;

        int runs = wicket ? 0 : random.nextInt(7);

        int nextBallNumber = ballNumber + 1;

        boolean overCompleted = nextBallNumber == 6;

        // Default commentary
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

        // Save ball first
        int ballId = dao.saveBall(
            matchId,
            innings,
            overNumber,
            nextBallNumber,
            runs,
            wicket,
            commentary
        );

        if (ballId <= 0) {
            System.out.println("Ball could not be saved!");
            return;
        }

        // Update database scoreboard
        boolean scoreUpdated = matchDAO.updateInningsScore(
            matchId,
            innings,
            runs,
            wicket
        );

        // If scoreboard update fails, remove the saved ball
        if (!scoreUpdated) {

            System.out.println(
                "Score update failed. Removing saved ball!"
            );

            boolean deleted = dao.deleteBall(ballId);

            if (!deleted) {
                System.out.println(
                    "WARNING: Saved ball could not be deleted! "
                    + "Database needs checking."
                );
            }

            return;
        }

        // Update local values only after successful DB updates
        if (wicket) {
            totalWickets++;
        } else {
            totalRuns += runs;
        }

        ballNumber = nextBallNumber;

        // Get updated scores
        int[] score = matchDAO.getBothTeamsScore(matchId);

        // Broadcast scoreboard
        LiveSocket.sendScoreUpdate(
            matchId,
            innings,
            score[0],
            score[1],
            score[2],
            score[3],
            runs,
            wicket,
            commentary
        );

        // Broadcast ball event with increasing sequence ID
        LiveSocket.sendBallUpdate(matchId, ballId);

        // Generate AI commentary for important events
        if (wicket || runs == 4 || runs == 6 || overCompleted) {

            AICommentaryService.generateCommentary(
                ballId,
                matchId,
                innings,
                overNumber,
                ballNumber,
                runs,
                wicket,
                score[0],
                score[1],
                score[2],
                score[3]
            );
        }

        System.out.println(
            "Innings " + innings + " Score: "
            + totalRuns + "/" + totalWickets
        );

        // Move to next over
        if (overCompleted) {
            ballNumber = 0;
            overNumber++;
        }

        // Check whether Australia has won
        if (innings == 2 && score[2] > score[0]) {
            completeMatch("Australia");
        }
    }

    // Restore scores and exact ball position from database
    private void initializeScore() {

        int[] score = matchDAO.getBothTeamsScore(matchId);

        int[] position = dao.getLatestBallPosition(matchId);

        // Restore innings
        if (position[0] == 1 || position[0] == 2) {
            innings = position[0];
        } else if (score[1] >= MAX_WICKETS) {
            innings = 2;
        } else {
            innings = 1;
        }

        // Restore the correct team's score
        if (innings == 1) {
            totalRuns = score[0];
            totalWickets = score[1];
        } else {
            totalRuns = score[2];
            totalWickets = score[3];
        }

        // Restore last saved over and ball
        if (position[0] == innings) {

            overNumber = position[1];
            ballNumber = position[2];

            if (ballNumber >= 6) {
                overNumber++;
                ballNumber = 0;
            }

        } else {

            overNumber = 0;
            ballNumber = 0;
        }

        System.out.println("Restart recovery successful!");
        System.out.println("Match ID: " + matchId);
        System.out.println("Innings: " + innings);

        System.out.println(
            "Score: " + totalRuns + "/" + totalWickets
        );

        System.out.println(
            "Next position: "
            + overNumber + "." + (ballNumber + 1)
        );
    }

    // Check innings completion
    public boolean isInningsCompleted() {

        return totalWickets >= MAX_WICKETS
            || overNumber >= MAX_OVERS;
    }

    // Complete match and create next demo match
    private void completeMatch(String winner) {

        System.out.println(
            "Match completed! Winner: " + winner
        );

        // Finish the existing match first
        boolean finished = matchDAO.finishMatch(
            matchId,
            winner
        );

        if (!finished) {
            System.out.println(
                "Match completion failed. New match not created."
            );
            return;
        }

        // Create new match only after successful completion
        int newMatchId = matchDAO.createNewDemoMatch();

        if (newMatchId <= 0) {

            System.out.println(
                "Failed to create a new match!"
            );

            matchId = -1;
            return;
        }

        // Reset simulator values
        matchId = newMatchId;

        innings = 1;
        totalRuns = 0;
        totalWickets = 0;

        overNumber = 0;
        ballNumber = 0;

        LiveSocket.sendNewMatch(matchId);

        System.out.println(
            "New demo match started! ID: " + matchId
        );
    }
}
