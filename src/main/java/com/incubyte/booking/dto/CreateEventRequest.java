
package com.incubyte.booking.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateEventRequest {

    private String eventCode;
    private String name;
    private String description;
    private String venue;
    private String category;
    private LocalDateTime eventDate;
    private BigDecimal ticketPrice;
    private Integer totalSeats;
}
