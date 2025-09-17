package com.example.hackathonapp.controller;

import com.example.hackathonapp.model.ItineraryResponse;
import com.example.hackathonapp.model.ItinerarySearchRequest;
import com.example.hackathonapp.service.ItineraryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/itineraries")
@CrossOrigin
public class ItineraryController {

    private final ItineraryService itineraryService;

    public ItineraryController(ItineraryService itineraryService) {
        this.itineraryService = itineraryService;
    }

    @PostMapping("/search")
    public ResponseEntity<ItineraryResponse> search(@Valid @RequestBody ItinerarySearchRequest request) {
        return ResponseEntity.ok(itineraryService.fetchItinerary(request));
    }
}


