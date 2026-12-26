
package service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class GeminiService {

    private static final String API_URL =
        "https://generativelanguage.googleapis.com/v1beta/interactions";

    private static final HttpClient CLIENT =
        HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    public String generateText(String prompt) throws Exception {

        String apiKey = System.getenv("GEMINI_API_KEY");

        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new Exception("Gemini API key not found!");
        }

        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("model", "gemini-3.5-flash-lite");
        requestBody.addProperty("input", prompt);

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(API_URL))
            .timeout(Duration.ofSeconds(30))
            .header("Content-Type", "application/json")
            .header("x-goog-api-key", apiKey)
            .POST(HttpRequest.BodyPublishers.ofString(
                requestBody.toString()))
            .build();

        HttpResponse<String> response = CLIENT.send(
            request,
            HttpResponse.BodyHandlers.ofString()
        );

        int status = response.statusCode();

        if (status == 429) {
            throw new Exception(
                "Gemini API quota exceeded. Please try again later."
            );
        }

        if (status == 401 || status == 403) {
            throw new Exception(
                "Gemini API authentication or permission error."
            );
        }

        if (status != 200) {
            throw new Exception(
                "Gemini API request failed. HTTP Status: " + status
            );
        }

        JsonObject result = JsonParser
            .parseString(response.body())
            .getAsJsonObject();

        JsonArray steps = result.getAsJsonArray("steps");

        if (steps == null) {
            throw new Exception("No response steps received.");
        }

        for (int i = 0; i < steps.size(); i++) {

            JsonObject step = steps.get(i).getAsJsonObject();

            if (step.has("type")
                    && "model_output".equals(
                        step.get("type").getAsString())) {

                JsonArray content = step.getAsJsonArray("content");

                if (content == null) {
                    continue;
                }

                for (int j = 0; j < content.size(); j++) {

                    JsonObject item = content.get(j).getAsJsonObject();

                    if (item.has("type")
                            && "text".equals(
                                item.get("type").getAsString())) {

                        return item.get("text").getAsString();
                    }
                }
            }
        }

        throw new Exception("Gemini returned no text response.");
    }
}
