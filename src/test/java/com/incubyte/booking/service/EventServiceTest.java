
package com.incubyte.booking.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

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
import com.incubyte.booking.repository.EventRepository;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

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

}
