package com.incubyte.booking.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.incubyte.booking.config.AuthenticatedUser;
import com.incubyte.booking.dto.BookTicketsRequest;
import com.incubyte.booking.dto.BookingResponse;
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
    public ResponseEntity<BookingResponse> bookTickets(
            @PathVariable Long id,
            @Valid @RequestBody BookTicketsRequest request,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser) {

        User user = new User();
        user.setId(authenticatedUser.id());

        BookingResponse bookingResponse =
        bookingService.bookTickets(id, user, request.getTickets());

        return ResponseEntity.status(201).body(bookingResponse);
    }

    @GetMapping("/bookings/me")
    public ResponseEntity<List<BookingResponse>> getMyBookings(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser) {

        return ResponseEntity.ok(
                bookingService.getMyBookings(authenticatedUser.id())
        );
    }

    @PostMapping("/bookings/{id}/cancel")
    public ResponseEntity<Void> cancelBooking(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser) {

        bookingService.cancelBooking(id, authenticatedUser.id());

        return ResponseEntity.noContent().build();
    }
}
