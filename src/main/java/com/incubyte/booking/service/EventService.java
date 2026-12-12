
package com.incubyte.booking.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.incubyte.booking.entity.Event;
import com.incubyte.booking.repository.EventRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;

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

}
