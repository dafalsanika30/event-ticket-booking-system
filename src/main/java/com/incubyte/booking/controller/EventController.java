
package com.incubyte.booking.controller;


import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.incubyte.booking.dto.CreateEventRequest;
import com.incubyte.booking.dto.AddSeatsRequest;
import jakarta.validation.Valid;
import com.incubyte.booking.entity.Event;
import com.incubyte.booking.service.EventService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    @PostMapping
    public ResponseEntity<Event> createEvent(
            @RequestBody CreateEventRequest request) {

        Event event = new Event();

        event.setEventCode(request.getEventCode());
        event.setName(request.getName());
        event.setDescription(request.getDescription());
        event.setVenue(request.getVenue());
        event.setCategory(request.getCategory());
        event.setEventDate(request.getEventDate());
        event.setTicketPrice(request.getTicketPrice());
        event.setTotalSeats(request.getTotalSeats());

        Event savedEvent = eventService.createEvent(event);

        return ResponseEntity.status(HttpStatus.CREATED).body(savedEvent);
    }
    @GetMapping
    public ResponseEntity<List<Event>> getUpcomingEvents() {

        List<Event> events = eventService.getUpcomingEvents();

        return ResponseEntity.ok(events);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Event>> searchEvents(

            @RequestParam(required = false) String name,

            @RequestParam(required = false) String venue,

            @RequestParam(required = false) String category,

            @RequestParam(required = false)
            @DateTimeFormat(iso = ISO.DATE_TIME)
            LocalDateTime startDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = ISO.DATE_TIME)
            LocalDateTime endDate,

            @RequestParam(required = false) BigDecimal minPrice,

            @RequestParam(required = false) BigDecimal maxPrice

    ) {

        List<Event> events = eventService.searchEvents(
                name, venue, category,
                startDate, endDate,
                minPrice, maxPrice
        );

        return ResponseEntity.ok(events);
    }


    @PutMapping("/{id}")
    public ResponseEntity<Event> updateEvent(
            @PathVariable Long id,
            @RequestBody CreateEventRequest request) {

        Event updatedEvent = new Event();

        updatedEvent.setEventCode(request.getEventCode());
        updatedEvent.setName(request.getName());
        updatedEvent.setDescription(request.getDescription());
        updatedEvent.setVenue(request.getVenue());
        updatedEvent.setCategory(request.getCategory());
        updatedEvent.setEventDate(request.getEventDate());
        updatedEvent.setTicketPrice(request.getTicketPrice());
        updatedEvent.setTotalSeats(request.getTotalSeats());

        Event result = eventService.updateEvent(id, updatedEvent);

        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long id) {

        eventService.deleteEvent(id);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/add-seats")
    public ResponseEntity<Event> addSeats(
            @PathVariable Long id,
            @Valid @RequestBody AddSeatsRequest request) {

        Event updatedEvent = eventService.addSeats(id, request.getSeats());

        return ResponseEntity.ok(updatedEvent);
    }

}
