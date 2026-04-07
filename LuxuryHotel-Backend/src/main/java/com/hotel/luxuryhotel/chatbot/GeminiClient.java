package com.hotel.luxuryhotel.chatbot;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class GeminiClient {

    @Value("${gemini.api.key}")
    private String apiKey;

    // ✅ NORMAL CHAT (WITH SYSTEM PROMPT)
    public String callGemini(String message) {

        String systemPrompt = "You are a smart and polite AI assistant for a luxury hotel booking system. " +
                "Help users with room booking, suggestions, and hotel queries only.";

        String finalPrompt = systemPrompt + "\nUser: " + message;

        return callGeminiInternal(finalPrompt);
    }

    // ✅ RAW CALL (NO SYSTEM PROMPT)
    public String callGeminiRaw(String message) {
        return callGeminiInternal(message);
    }

    // 🔥 COMMON METHOD (SAFE + CLEAN)
    private String callGeminiInternal(String prompt) {

        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=" + apiKey;

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // ✅ Escape quotes safely
        String safePrompt = prompt.replace("\"", "\\\"");

        String requestBody = "{ \"contents\": [{ \"parts\": [{ \"text\": \"" + safePrompt + "\" }] }] }";

        HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response.getBody());

            // ✅ Safe extraction (avoid null crash)
            JsonNode candidates = root.path("candidates");

            if (candidates.isArray() && candidates.size() > 0) {
                return candidates.get(0)
                        .path("content")
                        .path("parts")
                        .get(0)
                        .path("text")
                        .asText();
            }

            return "No response from AI";

        } catch (Exception e) {
            e.printStackTrace();
            return "AI Error: " + e.getMessage();
        }
    }

    // ✅ AI INTENT DETECTION (STEP 17)
    public String detectIntentWithAI(String message) {

        String prompt = "You are an AI that classifies user intent.\n\n" +
                "Possible intents:\n" +
                "- GREETING\n" +
                "- SEARCH_ROOMS\n" +
                "- BOOK_ROOM\n" +
                "- CANCEL_BOOKING\n" +
                "- RECOMMEND_ROOM\n" +   // ✅ ADD THIS
                "- UNKNOWN\n\n" +
                "Rules:\n" +
                "- If user asks for suggestions, best room, cheapest room, or mentions budget → RECOMMEND_ROOM\n" +
                "- If user says hi/hello → GREETING\n" +
                "- If user wants to book → BOOK_ROOM\n" +
                "- If user wants to cancel → CANCEL_BOOKING\n\n" +
                "Return ONLY JSON like:\n" +
                "{ \"intent\": \"BOOK_ROOM\" }\n\n" +
                "User message:\n" + message;

        return callGeminiRaw(prompt);
    }
}