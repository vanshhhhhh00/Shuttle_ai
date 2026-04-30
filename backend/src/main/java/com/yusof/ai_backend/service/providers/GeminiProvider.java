package com.yusof.ai_backend.service.providers;

import org.springframework.stereotype.Component;
import org.json.JSONObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Component
public class GeminiProvider implements AiProvider {

    private final String API_KEY = "i will add later";

    @Override
    public String generate(String prompt) {

        int retries = 3;

        for (int i = 0; i < retries; i++) {
            try {
                return callGemini(prompt);
            } catch (Exception e) {
                System.out.println("Retry " + (i + 1) + " failed: " + e.getMessage());

                try {
                    Thread.sleep(2000); // ⏳ wait 2 seconds before retry
                } catch (InterruptedException ignored) {}
            }
        }

        return "Gemini is currently overloaded. Try again in a few seconds.";
    }

    private String callGemini(String prompt) throws Exception {

        HttpClient client = HttpClient.newHttpClient();

        String body = """
        {
          "contents": [{
            "parts": [{
              "text": "%s"
            }]
          }]
        }
        """.formatted(prompt);

        //  ONLY use most stable available model
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=" + API_KEY))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        String responseBody = response.body();

        System.out.println("Gemini response: " + responseBody);

        JSONObject json = new JSONObject(responseBody);

        if (json.has("error")) {
            throw new RuntimeException(
                    json.getJSONObject("error").getString("message")
            );
        }

        return json
                .getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text");
    }
}
