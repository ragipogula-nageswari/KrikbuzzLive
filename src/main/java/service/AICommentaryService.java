
package service;

import java.util.Locale;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.RejectedExecutionException;

import dao.BallDAO;
import websocket.LiveSocket;

public class AICommentaryService {

    private static volatile long cooldownUntil = 0;

    private static final long COOLDOWN_TIME =
            25 * 60 * 1000;

    private static final ThreadPoolExecutor executor =
            new ThreadPoolExecutor(
                    1,
                    1,
                    0L,
                    TimeUnit.MILLISECONDS,
                    new ArrayBlockingQueue<>(10),
                    new ThreadPoolExecutor.AbortPolicy()
            );

    public static void generateCommentary(
            int ballId,
            int matchId,
            int innings,
            int overNumber,
            int ballNumber,
            int runs,
            boolean wicket,
            int indiaRuns,
            int indiaWickets,
            int australiaRuns,
            int australiaWickets) {

        if (System.currentTimeMillis() < cooldownUntil) {
            return;
        }

        try {
            executor.execute(() -> {

                if (System.currentTimeMillis() < cooldownUntil) {
                    return;
                }

                try {
                    String battingTeam =
                            innings == 1 ? "India" : "Australia";

                    String prompt =
                            "You are a professional cricket commentator. "
                            + "Generate exactly one short sentence. "
                            + "Use only the facts provided. "
                            + "Never invent player names, shots, or events. "
                            + "Never mention the total match score. "
                            + "Never invent additional runs or wickets. "
                            + "If wicket is true, mention only the wicket. "
                            + "If runs are zero and wicket is false, "
                            + "mention a dot ball. "
                            + "If runs are 4, mention exactly four runs. "
                            + "If runs are 6, mention exactly six runs. "
                            + "For other runs, mention the exact number. "
                            + "Maximum 20 words. "
                            + "Return only the commentary sentence. "

                            + "Match: India vs Australia. "
                            + "Batting team: " + battingTeam + ". "
                            + "Innings: " + innings + ". "
                            + "Over: " + overNumber + "." + ballNumber + ". "
                            + "Runs: " + runs + ". "
                            + "Wicket: " + wicket + ".";

                    GeminiService gemini = new GeminiService();

                    String commentary =
                            gemini.generateText(prompt);

                    if (!isValidCommentary(commentary, runs, wicket)) {
                        commentary =
                                getFallbackCommentary(runs, wicket);

                        System.out.println(
                                "AI commentary validation failed. "
                                + "Using factual fallback."
                        );
                    } else {
                        commentary = commentary.trim();
                    }

                    BallDAO dao = new BallDAO();

                    boolean updated =
                            dao.updateCommentary(ballId, commentary);

                    if (!updated) {
                        System.out.println(
                                "Commentary database update failed. "
                                + "Ball ID: " + ballId
                        );
                        return;
                    }

                    LiveSocket.sendCommentaryUpdate(
                            ballId,
                            matchId,
                            commentary
                    );

                    System.out.println(
                            "AI Commentary: " + commentary
                    );

                } catch (Exception e) {

                    String errorMessage = e.getMessage();

                    if (errorMessage != null) {

                        String error = errorMessage.toLowerCase(
                                Locale.ROOT
                        );

                        if (error.contains("429")
                                || error.contains("quota")
                                || error.contains("too_many_requests")
                                || error.contains("rate limit")) {

                            cooldownUntil =
                                    System.currentTimeMillis()
                                    + COOLDOWN_TIME;

                            System.out.println(
                                    "Gemini rate limit reached!"
                            );

                            System.out.println(
                                    "AI commentary paused for 25 minutes."
                            );

                        } else {
                            System.out.println(
                                    "AI commentary failed: "
                                    + errorMessage
                            );
                        }
                    }
                }
            });

        } catch (RejectedExecutionException e) {

            System.out.println(
                    "AI commentary queue is full. "
                    + "This commentary task was skipped."
            );
        }
    }

    private static boolean isValidCommentary(
            String commentary,
            int runs,
            boolean wicket) {

        if (commentary == null || commentary.trim().isEmpty()) {
            return false;
        }

        String text = commentary.toLowerCase(Locale.ROOT);

        if (wicket) {
            return text.contains("wicket");
        }

        if (runs == 0) {
            return text.contains("dot ball");
        }

        String number = String.valueOf(runs);

        String word = switch (runs) {
            case 1 -> "one";
            case 2 -> "two";
            case 3 -> "three";
            case 4 -> "four";
            case 5 -> "five";
            case 6 -> "six";
            default -> number;
        };

        return text.contains(number + " run")
                || text.contains(word + " run");
    }

    private static String getFallbackCommentary(
            int runs,
            boolean wicket) {

        if (wicket) {
            return "OUT! A wicket has fallen!";
        }

        if (runs == 0) {
            return "A dot ball! No runs scored.";
        }

        if (runs == 4) {
            return "FOUR! Four runs scored!";
        }

        if (runs == 6) {
            return "SIX! Six runs scored!";
        }

        return runs + " runs scored.";
    }
}
