
package com.incubyte.booking.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.incubyte.booking.dto.EventResponse;
import com.incubyte.booking.entity.Event;
import com.incubyte.booking.repository.BookingRepository;
import com.incubyte.booking.repository.EventRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EventService {
    
    private final EventRepository eventRepository;
    private final BookingRepository bookingRepository;
    public Event createEvent(Event event) {

        if (eventRepository.existsByEventCode(event.getEventCode())) {
            throw new IllegalArgumentException("Event code already exists");
        }

        if (event.getTicketPrice() == null
                || event.getTicketPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Ticket price must be greater than zero"
            );
        }

        if (event.getTotalSeats() == null || event.getTotalSeats() < 1) {
            throw new IllegalArgumentException(
                    "Total seats must be at least 1"
            );
        }

        if (event.getEventDate() == null
                || !event.getEventDate().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Event date must be in the future"
            );
        }

        if (isBlank(event.getEventCode())
                || isBlank(event.getName())
                || isBlank(event.getVenue())
                || isBlank(event.getCategory())) {
            throw new IllegalArgumentException(
                    "Event code, name, venue and category are required"
            );
        }

        event.setAvailableSeats(event.getTotalSeats());

        return eventRepository.save(event);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public List<Event> getUpcomingEvents() {
        return eventRepository.findByEventDateAfterOrderByEventDateAsc(LocalDateTime.now());
    }


    public List<Event> searchEvents(
            String name,
            String venue,
            String category,
            LocalDateTime startDate,
            LocalDateTime endDate,
            BigDecimal minPrice,
            BigDecimal maxPrice
    ) {
        return eventRepository.searchEvents(
                name, venue, category,
                startDate, endDate,
                minPrice, maxPrice
        );
    }

   @Transactional
    public Event updateEvent(Long eventId, Event updatedEvent) {

        Event existingEvent = eventRepository.findByIdForUpdate(eventId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Event not found")
                );

        // Validate required fields
        if (isBlank(updatedEvent.getEventCode())
                || isBlank(updatedEvent.getName())
                || isBlank(updatedEvent.getVenue())
                || isBlank(updatedEvent.getCategory())) {

            throw new IllegalArgumentException(
                    "Event code, name, venue and category are required"
            );
        }

        // Check event code uniqueness, excluding the current event
        if (!existingEvent.getEventCode().equals(updatedEvent.getEventCode())
                && eventRepository.existsByEventCode(updatedEvent.getEventCode())) {

            throw new IllegalArgumentException("Event code already exists");
        }

        if (updatedEvent.getTicketPrice() == null
                || updatedEvent.getTicketPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Ticket price must be greater than zero"
            );
        }

        if (updatedEvent.getEventDate() == null
                || !updatedEvent.getEventDate().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Event date must be in the future"
            );
        }

        if (updatedEvent.getTotalSeats() == null
                || updatedEvent.getTotalSeats() < 1) {
            throw new IllegalArgumentException(
                    "Total seats must be at least 1"
            );
        }

        int bookedSeats = existingEvent.getTotalSeats()
                - existingEvent.getAvailableSeats();

        if (updatedEvent.getTotalSeats() < bookedSeats) {
            throw new IllegalArgumentException(
                    "Total seats cannot be less than already booked seats"
            );
        }

        existingEvent.setEventCode(updatedEvent.getEventCode());
        existingEvent.setName(updatedEvent.getName());
        existingEvent.setDescription(updatedEvent.getDescription());
        existingEvent.setVenue(updatedEvent.getVenue());
        existingEvent.setCategory(updatedEvent.getCategory());
        existingEvent.setEventDate(updatedEvent.getEventDate());
        existingEvent.setTicketPrice(updatedEvent.getTicketPrice());
        existingEvent.setTotalSeats(updatedEvent.getTotalSeats());

        existingEvent.setAvailableSeats(
                updatedEvent.getTotalSeats() - bookedSeats
        );

        return eventRepository.save(existingEvent);
    }


    @Transactional
    public void deleteEvent(Long eventId) {
        Event event = eventRepository.findByIdForUpdate(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found"));

        if (bookingRepository.existsByEventId(eventId)) {
            throw new IllegalArgumentException(
                    "Cannot delete event because bookings already exist"
            );
        }

        eventRepository.delete(event);
    }

    @Transactional
    public Event addSeats(Long eventId, int seats) {

        if (seats < 1) {
            throw new IllegalArgumentException(
                    "Seat count must be at least 1"
            );
        }

        Event event = eventRepository.findByIdForUpdate(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found"));

        event.setTotalSeats(event.getTotalSeats() + seats);

        event.setAvailableSeats(event.getAvailableSeats() + seats);

        return eventRepository.save(event);
    }

    private EventResponse toEventResponse(Event event) {
        return new EventResponse(
                event.getId(),
                event.getEventCode(),
                event.getName(),
                event.getDescription(),
                event.getVenue(),
                event.getCategory(),
                event.getEventDate(),
                event.getTicketPrice(),
                event.getTotalSeats(),
                event.getAvailableSeats()
        );
        }

        public EventResponse createEventResponse(Event event) {
        return toEventResponse(createEvent(event));
        }

        public List<EventResponse> getUpcomingEventResponses() {
        return getUpcomingEvents()
                .stream()
                .map(this::toEventResponse)
                .toList();
        }

        public List<EventResponse> searchEventResponses(
                String name,
                String venue,
                String category,
                LocalDateTime startDate,
                LocalDateTime endDate,
                BigDecimal minPrice,
                BigDecimal maxPrice) {

        return searchEvents(
                name, venue, category,
                startDate, endDate,
                minPrice, maxPrice
        ).stream()
                .map(this::toEventResponse)
                .toList();
        }

        
        @Transactional
        public EventResponse updateEventResponse(Long eventId, Event updatedEvent) {
        return toEventResponse(updateEvent(eventId, updatedEvent));
        }

        @Transactional
        public EventResponse addSeatsResponse(Long eventId, int seats) {
        return toEventResponse(addSeats(eventId, seats));
        }
}
