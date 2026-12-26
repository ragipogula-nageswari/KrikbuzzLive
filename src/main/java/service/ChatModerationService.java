
package service;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class ChatModerationService {

    // Stop calling Gemini after its quota is exhausted.
    private static volatile boolean geminiQuotaExceeded = false;

    // Basic local moderation fallback.
    private static final Set<String> BLOCKED_WORDS =
            new HashSet<>(Arrays.asList(
                "idiot",
                "stupid",
                "fool",
                "bastard",
                "asshole",
                "fuck",
                "shit",
                "bitch"
            ));

    private static final Set<String> BLOCKED_PHRASES =
            new HashSet<>(Arrays.asList(
                "go die",
                "kill yourself",
                "i will kill you",
                "i am going to kill you"
            ));

    public boolean isMessageAllowed(String message) {

        if (message == null || message.trim().isEmpty()) {
            return false;
        }

        // Use Gemini when its quota is available.
        if (!geminiQuotaExceeded) {

            try {
                String prompt =
                    "You are a chat moderation assistant for a cricket fan chat. "
                    + "Reject hate speech, threats, personal attacks, "
                    + "severe abusive language, and sexually explicit content. "
                    + "Allow normal cricket discussions and friendly conversations. "
                    + "Return ONLY ALLOW or REJECT. "
                    + "\nUser message: " + message;

                GeminiService gemini = new GeminiService();

                String result = gemini.generateText(prompt);

                result = result.trim().toUpperCase(Locale.ROOT);

                if (result.equals("ALLOW")) {
                    return true;
                }

                if (result.equals("REJECT")) {
                    return false;
                }

            } catch (Exception e) {

                String error = e.getMessage();

                if (error != null &&
                    (error.contains("429")
                    || error.toLowerCase(Locale.ROOT).contains("quota")
                    || error.toLowerCase(Locale.ROOT).contains("resource_exhausted"))) {

                    geminiQuotaExceeded = true;

                    System.out.println(
                        "Gemini quota exhausted. Using local chat moderation."
                    );

                } else {
                    System.out.println(
                        "Gemini moderation unavailable. Using local moderation."
                    );
                }
            }
        }

        // Use local moderation if Gemini is unavailable.
        return isLocallyAllowed(message);
    }

    private boolean isLocallyAllowed(String message) {

        String normalized = message.toLowerCase(Locale.ROOT);

        // Check abusive words as complete words.
        for (String word : BLOCKED_WORDS) {

            String pattern =
                "(?<![a-z0-9])" + java.util.regex.Pattern.quote(word)
                + "(?![a-z0-9])";

            if (java.util.regex.Pattern
                    .compile(pattern)
                    .matcher(normalized)
                    .find()) {

                return false;
            }
        }

        // Check threatening phrases.
        for (String phrase : BLOCKED_PHRASES) {

            if (normalized.contains(phrase)) {
                return false;
            }
        }

        return true;
    }
}
