
package com.incubyte.booking.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.incubyte.booking.entity.Event;
import com.incubyte.booking.repository.BookingRepository;
import com.incubyte.booking.repository.EventRepository;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;
    
    @Mock
    private BookingRepository bookingRepository;

    @InjectMocks
    private EventService eventService;

    @Test
    void shouldCreateEventSuccessfully() {

        Event event = new Event();
        event.setEventCode("JAVA2027");
        event.setName("Java Developer Conference");
        event.setVenue("Pune");
        event.setCategory("Technology");
        event.setEventDate(LocalDateTime.now().plusDays(10));
        event.setTicketPrice(new BigDecimal("500.00"));
        event.setTotalSeats(100);
        event.setAvailableSeats(100);

        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Event savedEvent = eventService.createEvent(event);

        assertNotNull(savedEvent);
    }

    @Test
    void shouldRejectDuplicateEventCode() {

        Event event = new Event();
        event.setEventCode("JAVA2027");
        event.setName("Java Developer Conference");
        event.setTotalSeats(100);

        when(eventRepository.existsByEventCode("JAVA2027"))
                .thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> eventService.createEvent(event)
        );

        assertEquals("Event code already exists", exception.getMessage());

        verify(eventRepository, never()).save(any(Event.class));
    }

    @Test
    void shouldRejectEventWithInvalidTicketPrice() {

        Event event = new Event();
        event.setEventCode("JAVA2027");
        event.setName("Java Conference");
        event.setVenue("Pune");
        event.setCategory("Technology");
        event.setEventDate(LocalDateTime.now().plusDays(10));
        event.setTicketPrice(new BigDecimal("0.00"));
        event.setTotalSeats(100);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> eventService.createEvent(event)
        );

        assertEquals("Ticket price must be greater than zero",
                exception.getMessage());

        verify(eventRepository, never()).save(any(Event.class));
    }
    @Test
    void shouldRejectEventWithInvalidSeatCount() {

        Event event = new Event();
        event.setEventCode("JAVA2027");
        event.setName("Java Conference");
        event.setVenue("Pune");
        event.setCategory("Technology");
        event.setEventDate(LocalDateTime.now().plusDays(10));
        event.setTicketPrice(new BigDecimal("500.00"));
        event.setTotalSeats(0);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> eventService.createEvent(event)
        );

        assertEquals("Total seats must be at least 1",
                exception.getMessage());

        verify(eventRepository, never()).save(any(Event.class));
    }

    @Test
    void shouldRejectEventWithMissingName() {

        Event event = new Event();
        event.setEventCode("JAVA2027");
        event.setName(" ");
        event.setVenue("Pune");
        event.setCategory("Technology");
        event.setEventDate(LocalDateTime.now().plusDays(10));
        event.setTicketPrice(new BigDecimal("500.00"));
        event.setTotalSeats(100);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> eventService.createEvent(event)
        );

        assertEquals(
                "Event code, name, venue and category are required",
                exception.getMessage()
        );

        verify(eventRepository, never()).save(any(Event.class));
    }

    @Test
    void shouldRejectEventWithMissingEventCode() {

        Event event = new Event();
        event.setName("Java Conference");
        event.setVenue("Pune");
        event.setCategory("Technology");
        event.setEventDate(LocalDateTime.now().plusDays(10));
        event.setTicketPrice(new BigDecimal("500.00"));
        event.setTotalSeats(100);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> eventService.createEvent(event)
        );

        assertEquals(
                "Event code, name, venue and category are required",
                exception.getMessage()
        );

        verify(eventRepository, never()).save(any(Event.class));
    }

    @Test
    void shouldReturnUpcomingEvents() {

        Event event = new Event();
        event.setEventCode("JAVA2027");
        event.setName("Java Developer Conference");

        when(eventRepository.findByEventDateAfterOrderByEventDateAsc(any()))
                .thenReturn(List.of(event));

        List<Event> result = eventService.getUpcomingEvents();

        assertEquals(1, result.size());
        assertEquals("JAVA2027", result.get(0).getEventCode());

        verify(eventRepository)
                .findByEventDateAfterOrderByEventDateAsc(any());
    }


    @Test
    void shouldSearchEventsUsingAllFilters() {

        String name = "Java";
        String venue = "Pune";
        String category = "Technology";
        LocalDateTime startDate = LocalDateTime.of(2027, 1, 1, 0, 0);
        LocalDateTime endDate = LocalDateTime.of(2027, 12, 31, 23, 59);
        BigDecimal minPrice = BigDecimal.valueOf(200);
        BigDecimal maxPrice = BigDecimal.valueOf(1000);

        Event event = new Event();
        event.setEventCode("JAVA2027");
        event.setName("Java Developer Conference");

        when(eventRepository.searchEvents(
                name, venue, category, startDate, endDate, minPrice, maxPrice
        )).thenReturn(List.of(event));

        List<Event> result = eventService.searchEvents(
                name, venue, category, startDate, endDate, minPrice, maxPrice
        );

        assertEquals(1, result.size());
        assertEquals("JAVA2027", result.get(0).getEventCode());

        verify(eventRepository).searchEvents(
                name, venue, category, startDate, endDate, minPrice, maxPrice
        );
    }


    @Test
    void shouldSuccessfullyUpdateEvent() {

        Event existingEvent = new Event();
        existingEvent.setEventCode("JAVA2027");
        existingEvent.setName("Old Java Conference");
        existingEvent.setVenue("Mumbai");
        existingEvent.setCategory("Technology");
        existingEvent.setEventDate(LocalDateTime.now().plusDays(30));
        existingEvent.setTicketPrice(BigDecimal.valueOf(300));
        existingEvent.setTotalSeats(100);
        existingEvent.setAvailableSeats(70);

        Event updatedEvent = new Event();
        updatedEvent.setEventCode("JAVA2028");
        updatedEvent.setName("New Java Conference");
        updatedEvent.setVenue("Pune");
        updatedEvent.setCategory("Technology");
        updatedEvent.setEventDate(LocalDateTime.now().plusDays(60));
        updatedEvent.setTicketPrice(BigDecimal.valueOf(500));
        updatedEvent.setTotalSeats(120);

        when(eventRepository.findById(1L))
                .thenReturn(java.util.Optional.of(existingEvent));

        when(eventRepository.existsByEventCode("JAVA2028"))
                .thenReturn(false);

        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Event result = eventService.updateEvent(1L, updatedEvent);

        assertEquals("JAVA2028", result.getEventCode());
        assertEquals("New Java Conference", result.getName());
        assertEquals("Pune", result.getVenue());
        assertEquals(BigDecimal.valueOf(500), result.getTicketPrice());

        // 30 tickets were already booked.
        // New total seats = 120, so available seats = 90.
        assertEquals(90, result.getAvailableSeats());
    }

    
    @Test
    void shouldRejectUpdateWhenEventCodeAlreadyExists() {

        Event existingEvent = new Event();
        existingEvent.setEventCode("JAVA2027");
        existingEvent.setName("Old Java Conference");
        existingEvent.setVenue("Mumbai");
        existingEvent.setCategory("Technology");
        existingEvent.setEventDate(LocalDateTime.now().plusDays(30));
        existingEvent.setTicketPrice(BigDecimal.valueOf(300));
        existingEvent.setTotalSeats(100);
        existingEvent.setAvailableSeats(100);

        Event updatedEvent = new Event();
        updatedEvent.setEventCode("JAVA2028");
        updatedEvent.setName("Updated Java Conference");
        updatedEvent.setVenue("Pune");
        updatedEvent.setCategory("Technology");
        updatedEvent.setEventDate(LocalDateTime.now().plusDays(60));
        updatedEvent.setTicketPrice(BigDecimal.valueOf(500));
        updatedEvent.setTotalSeats(120);

        when(eventRepository.findById(1L))
                .thenReturn(java.util.Optional.of(existingEvent));

        when(eventRepository.existsByEventCode("JAVA2028"))
                .thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> eventService.updateEvent(1L, updatedEvent)
        );

        assertEquals("Event code already exists", exception.getMessage());

        verify(eventRepository, never()).save(any(Event.class));
    }

@Test
void shouldRejectUpdateWhenTotalSeatsAreLessThanBookedSeats() {

    Event existingEvent = new Event();
    existingEvent.setEventCode("JAVA2027");
    existingEvent.setTotalSeats(100);
    existingEvent.setAvailableSeats(70);

    Event updatedEvent = new Event();
    updatedEvent.setEventCode("JAVA2027");
    updatedEvent.setName("Updated Conference");
    updatedEvent.setVenue("Pune");
    updatedEvent.setCategory("Technology");
    updatedEvent.setEventDate(LocalDateTime.now().plusDays(60));
    updatedEvent.setTicketPrice(BigDecimal.valueOf(500));
    updatedEvent.setTotalSeats(20);

    when(eventRepository.findById(1L))
            .thenReturn(java.util.Optional.of(existingEvent));

    IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> eventService.updateEvent(1L, updatedEvent)
    );

    assertEquals(
            "Total seats cannot be less than already booked seats",
            exception.getMessage()
    );

    verify(eventRepository, never()).save(any(Event.class));
}

@Test
void shouldRejectUpdateWhenEventDoesNotExist() {

    Event updatedEvent = new Event();

    when(eventRepository.findById(1L))
            .thenReturn(java.util.Optional.empty());

    IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> eventService.updateEvent(1L, updatedEvent)
    );

    assertEquals("Event not found", exception.getMessage());

    verify(eventRepository, never()).save(any(Event.class));
}

@Test
void shouldSuccessfullyDeleteEventWithoutBookings() {

    Event event = new Event();
    event.setId(1L);
    event.setEventCode("JAVA2027");

    when(eventRepository.findByIdForUpdate(1L))
            .thenReturn(java.util.Optional.of(event));

    when(bookingRepository.existsByEventId(1L))
            .thenReturn(false);

    eventService.deleteEvent(1L);

    verify(eventRepository).delete(event);
}


@Test
void shouldRejectEventDeletionWhenBookingsExist() {

    Event event = new Event();
    event.setId(1L);
    event.setEventCode("JAVA2027");

    when(eventRepository.findByIdForUpdate(1L))
            .thenReturn(java.util.Optional.of(event));

    when(bookingRepository.existsByEventId(1L))
            .thenReturn(true);

    IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> eventService.deleteEvent(1L)
    );

    assertEquals(
            "Cannot delete event because bookings already exist",
            exception.getMessage()
    );

    verify(eventRepository, never()).delete(any(Event.class));
}


    @Test
    void shouldRejectDeletionWhenEventDoesNotExist() {

        when(eventRepository.findByIdForUpdate(1L))
                .thenReturn(java.util.Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> eventService.deleteEvent(1L)
        );

        assertEquals("Event not found", exception.getMessage());

        verify(eventRepository, never()).delete(any(Event.class));
    }

    @Test
    void shouldSuccessfullyAddSeatsToEvent() {
        Event event = new Event();
        event.setId(1L);
        event.setTotalSeats(100);
        event.setAvailableSeats(70);

        when(eventRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(event));

        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Event result = eventService.addSeats(1L, 50);

        assertEquals(150, result.getTotalSeats());
        assertEquals(120, result.getAvailableSeats());

        verify(eventRepository).save(event);
    }

    @Test
    void shouldRejectInvalidSeatCount() {
        assertThrows(IllegalArgumentException.class,
                () -> eventService.addSeats(1L, 0));

        assertThrows(IllegalArgumentException.class,
                () -> eventService.addSeats(1L, -5));

        verify(eventRepository, never()).save(any(Event.class));
    }

    @Test
    void shouldRejectAddingSeatsToNonexistentEvent() {
        when(eventRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> eventService.addSeats(1L, 50)
        );

        assertEquals("Event not found", exception.getMessage());

        verify(eventRepository, never()).save(any(Event.class));
    }

}
