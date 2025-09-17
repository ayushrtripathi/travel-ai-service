package com.example.hackathonapp.controller;

import com.example.hackathonapp.model.BookingRequest;
import com.example.hackathonapp.model.BookingResponse;
import com.example.hackathonapp.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public ResponseEntity<BookingResponse> create(@Valid @RequestBody BookingRequest request) {
        return ResponseEntity.ok(bookingService.createBooking(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingResponse> get(@PathVariable("id") String id) {
        return ResponseEntity.ok(bookingService.getBooking(id));
    }
}


