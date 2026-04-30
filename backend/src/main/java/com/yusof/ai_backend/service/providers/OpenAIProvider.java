package com.yusof.ai_backend.service.providers;

import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.*;

@Component
public class OpenAIProvider implements AiProvider {

    private final String API_KEY = "i will add later";

    @Override
    public String generate(String prompt) {
        try {
            var client = HttpClient.newHttpClient();

            org.json.JSONObject message = new org.json.JSONObject();
            message.put("role", "user");
            message.put("content", prompt);

            org.json.JSONArray messages = new org.json.JSONArray();
            messages.put(message);

            org.json.JSONObject payload = new org.json.JSONObject();
            payload.put("model", "gpt-3.5-turbo");
            payload.put("messages", messages);

            String body = payload.toString();

            var request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.openai.com/v1/chat/completions"))
                    .header("Authorization", "Bearer " + API_KEY)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            var response = client.send(request, HttpResponse.BodyHandlers.ofString());

            var json = new org.json.JSONObject(response.body());

            if (json.has("error")) {
                return json.getJSONObject("error").getString("message");
            }

            return json
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content");

        } catch (Exception e) {
            e.printStackTrace();
            return e.getMessage();
        }
    }
}