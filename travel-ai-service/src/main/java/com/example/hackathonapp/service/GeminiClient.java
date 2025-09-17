package com.example.hackathonapp.service;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Component
public class GeminiClient {

    private final RestTemplate restTemplate;
    private final String apiKey;

    public GeminiClient(RestTemplate restTemplate, String geminiApiKey) {
        this.restTemplate = restTemplate;
        this.apiKey = geminiApiKey;
    }

    public String generateItineraryJson(String prompt) {
        if (apiKey == null || apiKey.isBlank()) {
            return mockItinerary();
        }

        try {
            String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-pro:generateContent?key=" + apiKey;

            Map<String, Object> body = new HashMap<>();
            Map<String, Object> part = new HashMap<>();
            part.put("text", prompt);
            Map<String, Object> content = new HashMap<>();
            content.put("parts", new Object[]{part});
            body.put("contents", new Object[]{content});

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);
            Map<String, Object> responseBody = response.getBody();
            if (responseBody == null) {
                return mockItinerary();
            }

            // very light extraction from Gemini response
            // Expecting candidates[0].content.parts[0].text
            Object candidates = responseBody.get("candidates");
            if (candidates instanceof java.util.List<?> list && !list.isEmpty()) {
                Object first = list.get(0);
                if (first instanceof Map<?, ?> firstMap) {
                    Object contentObj = firstMap.get("content");
                    if (contentObj instanceof Map<?, ?> contentMap) {
                        Object partsObj = contentMap.get("parts");
                        if (partsObj instanceof java.util.List<?> parts && !parts.isEmpty()) {
                            Object part0 = parts.get(0);
                            if (part0 instanceof Map<?, ?> partMap) {
                                Object text = partMap.get("text");
                                if (text instanceof String s) {
                                    String cleaned = extractJsonFromText(s);
                                    return cleaned != null ? cleaned : s;
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            return mockItinerary();
        }
        return mockItinerary();
    }

    private String extractJsonFromText(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        String s = text.trim();
        // Strip fenced code blocks ```json ... ``` or ``` ... ```
        if (s.startsWith("```")) {
            int firstNewline = s.indexOf('\n');
            if (firstNewline > 0) {
                s = s.substring(firstNewline + 1);
            }
            int fence = s.lastIndexOf("```");
            if (fence > 0) {
                s = s.substring(0, fence).trim();
            }
        }
        // If still has prose, try to extract the largest JSON object block
        int firstBrace = s.indexOf('{');
        int lastBrace = s.lastIndexOf('}');
        if (firstBrace != -1 && lastBrace != -1 && lastBrace > firstBrace) {
            return s.substring(firstBrace, lastBrace + 1).trim();
        }
        return null;
    }

    private String mockItinerary() {
        return "{\n" +
                "  \"requestId\": \"mock-req-123\",\n" +
                "  \"startDate\": \"2025-10-01\",\n" +
                "  \"endDate\": \"2025-10-05\",\n" +
                "  \"destinationCity\": \"Paris\",\n" +
                "  \"items\": [\n" +
                "    {\n" +
                "      \"type\": \"FLIGHT\",\n" +
                "      \"title\": \"Flight to Paris\",\n" +
                "      \"description\": \"Non-stop flight\",\n" +
                "      \"startTime\": \"2025-10-01T09:00:00\",\n" +
                "      \"endTime\": \"2025-10-01T13:00:00\",\n" +
                "      \"location\": \"JFK -> CDG\",\n" +
                "      \"price\": 650.0,\n" +
                "      \"currency\": \"USD\"\n" +
                "    }\n" +
                "  ]\n" +
                "}";
    }
}


