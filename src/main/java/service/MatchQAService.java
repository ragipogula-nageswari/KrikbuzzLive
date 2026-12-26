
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

            String prompt =
                    "You are Krikbuzz AI, a cricket match assistant. "
                    + "Answer the user's question using only the "
                    + "match information provided below. "
                    + "Do not invent scores, players, or events. "
                    + "If the information is unavailable, say so. "
                    + "Do not calculate or guess missing information. "
                    + "Keep the answer simple and clear. "
                    + "\nMatch information: " + matchData
                    + "\nUser question: " + question;

            GeminiService gemini = new GeminiService();

            String answer = gemini.generateText(prompt);

            if (answer == null || answer.trim().isEmpty()) {
                return "AI service is temporarily unavailable.";
            }

            return answer;

        } catch (Exception e) {

            e.printStackTrace();

            return "Sorry, I could not answer your question right now.";
        }
    }
}
