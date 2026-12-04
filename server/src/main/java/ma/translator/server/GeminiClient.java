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
    private static final String BASE_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/";
    private static final String[] MODELS =
            {"gemini-3.5-flash", "gemini-2.5-flash", "gemini-flash-latest"};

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
            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> response = null;

            models:
            for (String model : MODELS) {
                HttpRequest request = HttpRequest.newBuilder(
                                URI.create(BASE_URL + model + ":generateContent"))
                        .header("Content-Type", "application/json")
                        .header("x-goog-api-key", key)
                        .POST(HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8))
                        .build();

                for (int attempt = 1; attempt <= 2; attempt++) {
                    response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                    int status = response.statusCode();
                    if (status == 200) {
                        break models;
                    }
                    if (status == 404) {
                        LOG.warning("Model not available: " + model);
                        break;
                    }
                    if (status != 503 && status != 429) {
                        break models;
                    }
                    LOG.warning("Gemini " + model + " status " + status + ", attempt " + attempt + " of 2");
                    if (attempt < 2) {
                        Thread.sleep(1000L);
                    }
                }
            }

            if (response == null || response.statusCode() != 200) {
                int code = response == null ? 0 : response.statusCode();
                LOG.severe("Gemini status " + code + " body: "
                        + (response == null ? "" : response.body()));
                throw new WebApplicationException("LLM error " + code, 502);
            }
            return Json.createReader(new StringReader(response.body())).readObject()
                    .getJsonArray("candidates").getJsonObject(0)
                    .getJsonObject("content").getJsonArray("parts")
                    .getJsonObject(0).getString("text").trim();

        } catch (IOException e) {
            LOG.log(Level.SEVERE, "Gemini call failed", e);
            throw new WebApplicationException("LLM call failed", 502);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOG.log(Level.SEVERE, "Gemini call interrupted", e);
            throw new WebApplicationException("LLM call interrupted", 502);
        }
    }
}