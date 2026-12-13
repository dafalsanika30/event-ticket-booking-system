package com.incubyte.booking.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class EventResponse {

    private Long id;
    private String eventCode;
    private String name;
    private String description;
    private String venue;
    private String category;
    private LocalDateTime eventDate;
    private BigDecimal ticketPrice;
    private Integer totalSeats;
    private Integer availableSeats;
}