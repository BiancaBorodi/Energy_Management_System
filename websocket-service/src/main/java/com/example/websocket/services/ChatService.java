package com.example.websocket.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

@Service
public class ChatService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ChatService.class);

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    private static final String GEMINI_URL_TEMPLATE = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash-lite:generateContent?key=%s";

    private final Map<String, String> rules;
    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    public ChatService(WebClient.Builder webClientBuilder, ObjectMapper objectMapper) {
        this.webClient = webClientBuilder.build();
        this.objectMapper = objectMapper;

        rules = new HashMap<>();
        rules.put("hello", "Hello! How can I help you with your energy management?");
        rules.put("hi", "Hi there! I am the automated support bot.");
        rules.put("login", "Please contact admin@energy.com for login issues.");
        rules.put("password", "To reset your password, contact IT.");
        rules.put("device", "You can manage devices in the dashboard.");
        rules.put("admin", "Admin hours are 09:00 - 17:00.");
        rules.put("energy", "Hourly energy consumption charts are available on the dashboard. Select a device to view details.");
        rules.put("contact", "You can reach us at +40 700 123 456 or support@ems.com.");
        rules.put("joke", "Why did the lights go out? Because they liked each other!");
        rules.put("help", "I can help with login, devices, and alerts.");
    }

    public String processMessage(String userMessage) {
        if (userMessage == null || userMessage.trim().isEmpty()) return "I didn't catch that.";
        String lowerCaseMsg = userMessage.toLowerCase();

        for (Map.Entry<String, String> entry : rules.entrySet()) {
            if (lowerCaseMsg.contains(entry.getKey())) {
                return entry.getValue();
            }
        }

        LOGGER.info("No rule found. Asking AI...");
        return callGemini(userMessage);
    }

    private String callGemini(String userMessage) {
        try {
            String prompt = "You are a customer support agent. Answer short: " + userMessage;
            String requestBody = "{ \"contents\": [{ \"parts\": [{ \"text\": \"" + prompt + "\" }] }] }";
            String finalUrl = String.format(GEMINI_URL_TEMPLATE, geminiApiKey);

            String response = webClient.post()
                    .uri(finalUrl)
                    .header("Content-Type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .retry(1)
                    .block();

            return extractText(response);
        } catch (Exception e) {
            LOGGER.error("AI Error: " + e.getMessage());
            return "Our AI brain is currently overloaded. Please try again in 1 minute.";
        }
    }

    private String extractText(String jsonResponse) {
        try {
            JsonNode root = objectMapper.readTree(jsonResponse);
            return root.path("candidates").get(0)
                    .path("content").path("parts").get(0)
                    .path("text").asText();
        } catch (Exception e) {
            return "Error reading AI response.";
        }
    }
}