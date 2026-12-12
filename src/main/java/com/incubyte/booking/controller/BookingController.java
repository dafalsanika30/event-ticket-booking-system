
package com.incubyte.booking.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.incubyte.booking.entity.Booking;
import com.incubyte.booking.service.BookingService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @GetMapping("/me")
    public List<Booking> getMyBookings() {
        // Authentication integration will supply the real user ID.
        // This temporary placeholder must not be used in production.
        Long userId = 1L;

        return bookingService.getMyBookings(userId);
    }
}
