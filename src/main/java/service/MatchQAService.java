
package service;

import dao.MatchDAO;

public class MatchQAService {

    public String askQuestion(String question) {

        try {
            MatchDAO dao = new MatchDAO();

            int matchId = dao.getCurrentMatchId();

            if (matchId <= 0) {
                return "No live match is currently available.";
            }

            int[] score = dao.getBothTeamsScore(matchId);

            if (score == null || score.length < 4) {
                return "Unable to retrieve the current match score.";
            }

            String matchData =
                    "Match: India vs Australia. "
                    + "Match ID: " + matchId + ". "
                    + "India score: " + score[0] + "/"
                    + score[1] + ". "
                    + "Australia score: " + score[2] + "/"
                    + score[3] + ".";

            // Provide database-based answers if Gemini is unavailable
            String lowerQuestion = question == null
                    ? ""
                    : question.toLowerCase();

            if (lowerQuestion.contains("score")
                    || lowerQuestion.contains("runs")
                    || lowerQuestion.contains("wicket")
                    || lowerQuestion.contains("india")
                    || lowerQuestion.contains("australia")) {

                return "🏏 Current Match Score\n"
                        + "Match ID: " + matchId + "\n"
                        + "India: " + score[0] + "/" + score[1] + "\n"
                        + "Australia: " + score[2] + "/" + score[3]
                        + "\n\nThis answer is based on live match data.";
            }

            String prompt =
                    "You are Krikbuzz AI, a cricket match assistant. "
                    + "Answer the user's question using only the "
                    + "match information provided below. "
                    + "Do not invent scores, players, or events. "
                    + "If the information is unavailable, say so. "
                    + "Keep the answer simple and clear. "
                    + "\nMatch information: " + matchData
                    + "\nUser question: " + question;

            try {

                GeminiService gemini = new GeminiService();

                String answer = gemini.generateText(prompt);

                if (answer != null && !answer.trim().isEmpty()) {
                    return answer;
                }

            } catch (Exception aiError) {

                System.out.println(
                        "Gemini unavailable. Using database fallback: "
                        + aiError.getMessage()
                );
            }

            return "Gemini AI is temporarily unavailable. "
                    + "Current match information:\n"
                    + matchData;

        } catch (Exception e) {

            e.printStackTrace();

            return "Unable to retrieve match information right now.";
        }
    }
}
