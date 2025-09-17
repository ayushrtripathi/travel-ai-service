package com.example.hackathonapp.service;

import com.example.hackathonapp.model.ItineraryItem;
import com.example.hackathonapp.model.ItineraryResponse;
import com.example.hackathonapp.model.ItinerarySearchRequest;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ItineraryService {
    private final GeminiClient geminiClient;
    private final ObjectMapper objectMapper;

    public ItineraryService(GeminiClient geminiClient, ObjectMapper objectMapper) {
        this.geminiClient = geminiClient;
        this.objectMapper = objectMapper;
    }

    public ItineraryResponse fetchItinerary(ItinerarySearchRequest request) {
        String prompt = buildPrompt(request);
        String json = geminiClient.generateItineraryJson(prompt);
        try {
            ItineraryResponse resp = objectMapper.readValue(json, ItineraryResponse.class);

            // If items are missing ids, assign synthetic ids for booking selection
            if (resp.getItems() != null) {
                int idx = 1;
                for (ItineraryItem item : resp.getItems()) {
                    // no-op placeholder; model doesn't expose id, but UI can use index
                    idx++;
                }
            }
            // Ensure a minimum number of activities by topping up with mocks if needed
            if (resp.getItems() == null || resp.getItems().size() < 12) {
                ItineraryResponse topUp = buildMockFromRequest(request);
                List<ItineraryItem> combined = new ArrayList<>();
                if (resp.getItems() != null) combined.addAll(resp.getItems());
                for (ItineraryItem it : topUp.getItems()) {
                    if (combined.size() >= 12) break;
                    combined.add(it);
                }
                resp.setItems(combined);
                if (resp.getStartDate() == null) resp.setStartDate(topUp.getStartDate());
                if (resp.getEndDate() == null) resp.setEndDate(topUp.getEndDate());
                if (resp.getDestinationCity() == null) resp.setDestinationCity(topUp.getDestinationCity());
            }
            return resp;
        } catch (Exception e) {
            return buildMockFromRequest(request);
        }
    }

    private String buildPrompt(ItinerarySearchRequest request) {
        StringBuilder sb = new StringBuilder();
        sb.append("Return ONLY valid JSON (no markdown, no comments, no prose).\\n");
        sb.append("Produce an itinerary of top places to visit in the destination city using this schema:\\n");
        sb.append("{\\n");
        sb.append("  \"requestId\": string,\\n");
        sb.append("  \"startDate\": \"[YYYY-MM-DD or omit if unknown]\",\\n");
        sb.append("  \"endDate\": \"[YYYY-MM-DD or omit if unknown]\",\\n");
        sb.append("  \"destinationCity\": string,\\n");
        sb.append("  \"items\": [\\n");
        sb.append("    {\\n");
        sb.append("      \"type\": \"ACTIVITY\",\\n");
        sb.append("      \"title\": string,\\n");
        sb.append("      \"description\": string,\\n");
        sb.append("      \"startTime\": \"YYYY-MM-DDTHH:mm:ss\",\\n");
        sb.append("      \"endTime\": \"YYYY-MM-DDTHH:mm:ss\",\\n");
        sb.append("      \"location\": string,\\n");
        sb.append("      \"price\": number,\\n");
        sb.append("      \"currency\": string\\n");
        sb.append("    }\\n");
        sb.append("  ]\\n");
        sb.append("}\\n");
        sb.append("Constraints: include 12–20 ACTIVITY items representing top places to visit. Times can be placeholders but must be valid ISO 8601. Descriptions must be brief. Output strictly JSON.\\n");

        sb.append("Inputs:\\n");
        sb.append("DestinationCity: ").append(request.getDestinationCity()).append("\\n");
        if (request.getDepartureDate() != null) {
            sb.append("StartDate: ").append(request.getDepartureDate()).append("\\n");
        }
        if (request.getReturnDate() != null) {
            sb.append("EndDate: ").append(request.getReturnDate()).append("\\n");
        }
        sb.append("Adults: ").append(request.getNumAdults()).append(", Children: ").append(request.getNumChildren()).append("\\n");
        if (request.getInterests() != null && !request.getInterests().isEmpty()) {
            sb.append("Interests: ").append(String.join(", ", request.getInterests())).append("\\n");
        }
        if (request.getBudgetTier() != null) {
            sb.append("BudgetTier: ").append(request.getBudgetTier()).append("\\n");
        }
        sb.append("Currency: USD\\n");
        return sb.toString();
    }

    private ItineraryResponse buildMockFromRequest(ItinerarySearchRequest request) {
        ItineraryResponse response = new ItineraryResponse();
        response.setRequestId(UUID.randomUUID().toString());
        response.setDestinationCity(request.getDestinationCity());

        LocalDate start = request.getDepartureDate() != null ? request.getDepartureDate() : LocalDate.now();
        LocalDate end = request.getReturnDate() != null ? request.getReturnDate() : start.plusDays(2);
        response.setStartDate(start);
        response.setEndDate(end);

        List<ItineraryItem> items = new ArrayList<>();
        List<String> interests = request.getInterests() != null ? request.getInterests() : List.of("sightseeing");

        int dayOffset = 0;
        int created = 0;
        for (String interest : interests) {
            for (int i = 0; i < 3; i++) {
                if (created >= 9) break;
                ItineraryItem item = new ItineraryItem();
                item.setType("ACTIVITY");
                String title = switch (interest.toLowerCase()) {
                    case "museums" -> "Museum Visit";
                    case "history" -> "Historic Landmark";
                    case "food", "street food" -> "Food Market Tasting";
                    case "anime" -> "Anime District Walk";
                    case "tech" -> "Tech Hub Tour";
                    case "parks" -> "City Park Stroll";
                    default -> "Top Attraction";
                };
                item.setTitle(title + " - " + request.getDestinationCity());
                item.setDescription("Explore " + interest + " highlights in " + request.getDestinationCity());
                LocalDate currentDay = start.plusDays(dayOffset);
                LocalDateTime st = LocalDateTime.of(currentDay, LocalTime.of(10 + (i * 2), 0));
                LocalDateTime en = st.plusHours(1);
                item.setStartTime(st);
                item.setEndTime(en);
                item.setLocation(request.getDestinationCity());
                item.setPrice(interest.equalsIgnoreCase("food") || interest.equalsIgnoreCase("street food") ? 20.0 : 0.0);
                item.setCurrency("USD");
                items.add(item);
                created++;
            }
            dayOffset++;
        }

        if (items.isEmpty()) {
            ItineraryItem item = new ItineraryItem();
            item.setType("ACTIVITY");
            item.setTitle("City Highlights - " + request.getDestinationCity());
            item.setDescription("Self-guided walk of major sights");
            LocalDateTime st = LocalDateTime.of(start, LocalTime.of(10, 0));
            item.setStartTime(st);
            item.setEndTime(st.plusHours(2));
            item.setLocation(request.getDestinationCity());
            item.setPrice(0.0);
            item.setCurrency("USD");
            items.add(item);
        }

        response.setItems(items);
        return response;
    }
}


