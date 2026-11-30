package ma.translator.server;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.ws.rs.WebApplicationException;

import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import java.util.logging.Logger;

public class GeminiClient {

    private static final Logger LOG = Logger.getLogger(GeminiClient.class.getName());
    private static final String URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent";

    public String translateToDarija(String text) {
        String key = System.getenv("GEMINI_API_KEY");
        if (key == null || key.isBlank()) {
            throw new WebApplicationException("GEMINI_API_KEY is not set", 500);
        }
        String prompt = "Translate the following text to Moroccan Arabic (Darija), "
                + "in Arabic script. Return only the translation.\n\n" + text;

        JsonObject body = Json.createObjectBuilder()
                .add("contents", Json.createArrayBuilder().add(
                        Json.createObjectBuilder().add("parts", Json.createArrayBuilder().add(
                                Json.createObjectBuilder().add("text", prompt)))))
                .build();

        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(URL))
                    .header("Content-Type", "application/json")
                    .header("x-goog-api-key", key)
                    .POST(HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

            if (response.statusCode() != 200) {
                LOG.severe("Gemini status " + response.statusCode() + " body: " + response.body());
                throw new WebApplicationException("LLM error " + response.statusCode(), 502);
            }
            return Json.createReader(new StringReader(response.body())).readObject()
                    .getJsonArray("candidates").getJsonObject(0)
                    .getJsonObject("content").getJsonArray("parts")
                    .getJsonObject(0).getString("text").trim();

        } catch (IOException | InterruptedException e) {
            LOG.log(Level.SEVERE, "Gemini call failed", e);
            throw new WebApplicationException("LLM call failed", 502);
        }
    }
}
