
package com.incubyte.booking.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.incubyte.booking.entity.Booking;
import com.incubyte.booking.entity.BookingStatus;
import com.incubyte.booking.entity.Event;
import com.incubyte.booking.entity.User;
import com.incubyte.booking.repository.BookingRepository;
import com.incubyte.booking.repository.EventRepository;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private BookingService bookingService;

    @Test
    void shouldSuccessfullyBookTickets() {

        User user = new User();
        user.setId(1L);

        Event event = new Event();
        event.setId(1L);
        event.setName("Java Developer Conference");
        event.setTicketPrice(new BigDecimal("500.00"));
        event.setTotalSeats(10);
        event.setAvailableSeats(10);
        event.setEventDate(LocalDateTime.now().plusDays(5));

        when(eventRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(event));

        when(bookingRepository.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Booking booking = bookingService.bookTickets(1L, user, 2);

        assertNotNull(booking);
        assertEquals(2, booking.getTickets());
        assertEquals(new BigDecimal("1000.00"), booking.getTotalPrice());
        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
        assertEquals(8, event.getAvailableSeats());

        verify(bookingRepository, times(1))
                .save(any(Booking.class));
    }

    @Test
    void shouldRejectBookingWhenSeatsAreInsufficient() {

        User user = new User();
        user.setId(1L);

        Event event = new Event();
        event.setId(1L);
        event.setTicketPrice(new BigDecimal("500.00"));
        event.setTotalSeats(10);
        event.setAvailableSeats(1);
        event.setEventDate(LocalDateTime.now().plusDays(5));

        when(eventRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(event));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.bookTickets(1L, user, 2)
        );

        assertEquals("Not enough seats available", exception.getMessage());
        assertEquals(1, event.getAvailableSeats());

        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void shouldRejectZeroTickets() {

        User user = new User();
        user.setId(1L);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.bookTickets(1L, user, 0)
        );

        assertEquals(
                "Ticket count must be at least 1",
                exception.getMessage()
        );

        verify(eventRepository, never()).findByIdForUpdate(anyLong());
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void shouldRejectNegativeTickets() {

        User user = new User();
        user.setId(1L);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.bookTickets(1L, user, -2)
        );

        assertEquals(
                "Ticket count must be at least 1",
                exception.getMessage()
        );

        verify(eventRepository, never()).findByIdForUpdate(anyLong());
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void shouldRejectBookingForPastEvent() {

        User user = new User();
        user.setId(1L);

        Event event = new Event();
        event.setId(1L);
        event.setTicketPrice(new BigDecimal("500.00"));
        event.setTotalSeats(10);
        event.setAvailableSeats(10);
        event.setEventDate(LocalDateTime.now().minusDays(1));

        when(eventRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(event));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.bookTickets(1L, user, 2)
        );

        assertEquals(
                "Cannot book tickets for past events",
                exception.getMessage()
        );

        assertEquals(10, event.getAvailableSeats());

        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void shouldRejectBookingWhenEventDoesNotExist() {

        User user = new User();
        user.setId(1L);

        when(eventRepository.findByIdForUpdate(999L))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.bookTickets(999L, user, 2)
        );

        assertEquals("Event not found", exception.getMessage());

        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void shouldStoreTotalPriceAtBookingTime() {

        User user = new User();
        user.setId(1L);

        Event event = new Event();
        event.setId(1L);
        event.setTicketPrice(new BigDecimal("500.00"));
        event.setTotalSeats(10);
        event.setAvailableSeats(10);
        event.setEventDate(LocalDateTime.now().plusDays(5));

        when(eventRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(event));

        when(bookingRepository.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Booking booking = bookingService.bookTickets(1L, user, 2);

        event.setTicketPrice(new BigDecimal("800.00"));

        assertEquals(
                new BigDecimal("1000.00"),
                booking.getTotalPrice()
        );
    }

    @Test
    void shouldCancelBookingSuccessfully() {

        User user = new User();
        user.setId(1L);

        Event event = new Event();
        event.setId(1L);
        event.setAvailableSeats(8);
        event.setEventDate(LocalDateTime.now().plusDays(5));

        Booking booking = new Booking();
        booking.setId(1L);
        booking.setUser(user);
        booking.setEvent(event);
        booking.setTickets(2);
        booking.setTotalPrice(new BigDecimal("1000.00"));
        booking.setStatus(BookingStatus.CONFIRMED);

        when(bookingRepository.findByIdAndUserIdForUpdate(1L, 1L))
                .thenReturn(Optional.of(booking));

        when(eventRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(event));

        bookingService.cancelBooking(1L, 1L);

        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertEquals(10, event.getAvailableSeats());

        verify(bookingRepository, times(1)).save(booking);
    }

    @Test
    void shouldRejectCancellationByAnotherUser() {

        when(bookingRepository.findByIdAndUserIdForUpdate(1L, 2L))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.cancelBooking(1L, 2L)
        );

        assertEquals("Booking not found", exception.getMessage());

        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void shouldRejectCancellationAfterEventStarts() {

        User user = new User();
        user.setId(1L);

        Event event = new Event();
        event.setId(1L);
        event.setAvailableSeats(8);
        event.setEventDate(LocalDateTime.now().minusDays(1));

        Booking booking = new Booking();
        booking.setId(1L);
        booking.setUser(user);
        booking.setEvent(event);
        booking.setTickets(2);
        booking.setStatus(BookingStatus.CONFIRMED);

        when(bookingRepository.findByIdAndUserIdForUpdate(1L, 1L))
                .thenReturn(Optional.of(booking));

        when(eventRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(event));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.cancelBooking(1L, 1L)
        );

        assertEquals(
                "Cannot cancel booking after event has started",
                exception.getMessage()
        );

        assertEquals(8, event.getAvailableSeats());

        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void shouldRejectDuplicateCancellation() {

        User user = new User();
        user.setId(1L);

        Event event = new Event();
        event.setId(1L);
        event.setAvailableSeats(10);
        event.setEventDate(LocalDateTime.now().plusDays(5));

        Booking booking = new Booking();
        booking.setId(1L);
        booking.setUser(user);
        booking.setEvent(event);
        booking.setTickets(2);
        booking.setStatus(BookingStatus.CANCELLED);

        when(bookingRepository.findByIdAndUserIdForUpdate(1L, 1L))
                .thenReturn(Optional.of(booking));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.cancelBooking(1L, 1L)
        );

        assertEquals(
                "Booking is already cancelled",
                exception.getMessage()
        );

        assertEquals(10, event.getAvailableSeats());

        verify(eventRepository, never()).findByIdForUpdate(anyLong());
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void shouldReturnBookingsForSpecificUser() {

        // Arrange
        User user = new User();
        user.setId(1L);

        Booking booking1 = new Booking();
        booking1.setId(1L);
        booking1.setUser(user);
        booking1.setTickets(2);
        booking1.setStatus(BookingStatus.CONFIRMED);

        Booking booking2 = new Booking();
        booking2.setId(2L);
        booking2.setUser(user);
        booking2.setTickets(3);
        booking2.setStatus(BookingStatus.CONFIRMED);

        when(bookingRepository.findByUserId(1L))
                .thenReturn(List.of(booking1, booking2));

        // Act
        List<Booking> bookings = bookingService.getMyBookings(1L);

        // Assert
        assertEquals(2, bookings.size());
        assertEquals(1L, bookings.get(0).getId());
        assertEquals(2L, bookings.get(1).getId());

        verify(bookingRepository, times(1)).findByUserId(1L);
    }
}
