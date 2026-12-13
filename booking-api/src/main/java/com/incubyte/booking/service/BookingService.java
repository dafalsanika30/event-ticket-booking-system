package com.incubyte.booking.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.incubyte.booking.dto.BookingResponse;
import com.incubyte.booking.entity.Booking;
import com.incubyte.booking.entity.BookingStatus;
import com.incubyte.booking.entity.Event;
import com.incubyte.booking.entity.User;
import com.incubyte.booking.repository.BookingRepository;
import com.incubyte.booking.repository.EventRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;

    @Transactional
    public BookingResponse bookTickets(Long eventId, User user, int tickets) {

    // 1. Validate ticket count
    if (tickets < 1) {
        throw new IllegalArgumentException("Ticket count must be at least 1");
    }

    // 2. Find event
    Event event = eventRepository.findByIdForUpdate(eventId)
            .orElseThrow(() -> new IllegalArgumentException("Event not found"));

    // 3. Check whether event has already started
    if (!event.getEventDate().isAfter(LocalDateTime.now())) {
        throw new IllegalArgumentException("Cannot book tickets for past events");
    }

    // 4. Check available seats
    if (tickets > event.getAvailableSeats()) {
        throw new IllegalArgumentException("Not enough seats available");
    }

    // 5. Calculate total price
    BigDecimal totalPrice = event.getTicketPrice()
            .multiply(BigDecimal.valueOf(tickets));

    // 6. Update available seats
    event.setAvailableSeats(event.getAvailableSeats() - tickets);

    // 7. Create booking
    Booking booking = new Booking();
    booking.setUser(user);
    booking.setEvent(event);
    booking.setTickets(tickets);
    booking.setTotalPrice(totalPrice);
    booking.setBookedAt(LocalDateTime.now());
    booking.setStatus(BookingStatus.CONFIRMED);

    // 8. Save booking
    Booking savedBooking = bookingRepository.save(booking);
    return toBookingResponse(savedBooking);
    }

   
    @Transactional
    public Booking cancelBooking(Long bookingId, Long userId) {

        Booking booking = bookingRepository
                .findByIdAndUserIdForUpdate(bookingId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new IllegalArgumentException("Booking is already cancelled");
        }

        Event event = eventRepository.findByIdForUpdate(booking.getEvent().getId())
                .orElseThrow(() -> new IllegalStateException("Booking event no longer exists"));

        if (!event.getEventDate().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Cannot cancel booking after event has started");
        }

        event.setAvailableSeats(event.getAvailableSeats() + booking.getTickets());

        booking.setStatus(BookingStatus.CANCELLED);

        return bookingRepository.save(booking);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getMyBookings(Long userId) {
        return bookingRepository.findByUserId(userId)
                .stream()
                .map(this::toBookingResponse)
                .toList();
    }

    private BookingResponse toBookingResponse(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getEvent().getId(),
                booking.getEvent().getName(),
                booking.getTickets(),
                booking.getTotalPrice(),
                booking.getBookedAt(),
                booking.getStatus()
        );
    }

}