package com.example.hackathonapp.service;

import com.example.hackathonapp.model.BookingRequest;
import com.example.hackathonapp.model.BookingResponse;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class BookingService {

    private final Map<String, BookingRequest> bookings = new ConcurrentHashMap<>();

    public BookingResponse createBooking(BookingRequest request) {
        String bookingId = UUID.randomUUID().toString();
        bookings.put(bookingId, request);
        return new BookingResponse(bookingId, "CONFIRMED", "Booking confirmed (mock)");
    }

    public BookingResponse getBooking(String bookingId) {
        BookingRequest req = bookings.get(bookingId);
        if (req == null) {
            return new BookingResponse(bookingId, "FAILED", "Booking not found");
        }
        return new BookingResponse(bookingId, "CONFIRMED", "Booking found (mock)");
    }
}


