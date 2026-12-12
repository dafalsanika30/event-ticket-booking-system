package com.incubyte.booking.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.incubyte.booking.dto.BookTicketsRequest;
import com.incubyte.booking.entity.Booking;
import com.incubyte.booking.entity.User;
import com.incubyte.booking.service.BookingService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/events/{id}/book")
    public ResponseEntity<Booking> bookTickets(
            @PathVariable Long id,
            @Valid @RequestBody BookTicketsRequest request) {

        // Temporary user until JWT authentication is implemented
        User user = new User();
        user.setId(1L);

        Booking booking = bookingService.bookTickets(
                id, user, request.getTickets()
        );

        return ResponseEntity.status(201).body(booking);
    }

    @GetMapping("/bookings/me")
    public ResponseEntity<List<Booking>> getMyBookings() {

        // Temporary user until JWT authentication is implemented
        Long userId = 1L;

        return ResponseEntity.ok(
                bookingService.getMyBookings(userId)
        );
    }

    @PostMapping("/bookings/{id}/cancel")
    public ResponseEntity<Void> cancelBooking(
            @PathVariable Long id) {

        // Temporary user until JWT authentication is implemented
        Long userId = 1L;

        bookingService.cancelBooking(id, userId);

        return ResponseEntity.noContent().build();
    }
}