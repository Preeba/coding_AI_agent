package com.example;

import java.net.http.*;
import java.net.URI;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;

public class SimpleAIAgent {
    private static final String OPENAI_API_KEY = System.getenv("OPENAI_API_KEY");
    private static final String OPENAI_URL = "https://api.openai.com/v1/chat/completions";

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public SimpleAIAgent() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    public String askAgent(String userPrompt) throws Exception {
        // Build request body
        Map<String, Object> message = Map.of(
                "role", "user",
                "content", userPrompt
        );

        Map<String, Object> body = Map.of(
                "model", "gpt-4o-mini", // or gpt-4o / gpt-3.5-turbo
                "messages", List.of(message)
        );

        String requestBody = objectMapper.writeValueAsString(body);

        // Send HTTP request
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(OPENAI_URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + OPENAI_API_KEY)
                .POST(BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());

        // Parse response
        Map<?, ?> jsonResponse = objectMapper.readValue(response.body(), Map.class);
        List<Map<String, Object>> choices = (List<Map<String, Object>>) jsonResponse.get("choices");

        if (choices != null && !choices.isEmpty()) {
            Map<String, Object> messageResp = (Map<String, Object>) choices.get(0).get("message");
            return (String) messageResp.get("content");
        }

        return "No response from AI.";
    }

    public static void main(String[] args) throws Exception {
        SimpleAIAgent agent = new SimpleAIAgent();
        Scanner scanner = new Scanner(System.in);

        System.out.println("🤖 AI Agent started. Type 'exit' to quit.");

        while (true) {
            System.out.print("\nYou: ");
            String input = scanner.nextLine();
            if ("exit".equalsIgnoreCase(input)) break;

            String output = agent.askAgent(input);
            System.out.println("Agent: " + output);
        }
    }
}