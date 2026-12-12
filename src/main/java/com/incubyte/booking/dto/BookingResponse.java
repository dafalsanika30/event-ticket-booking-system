
package com.incubyte.booking.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.incubyte.booking.entity.BookingStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class BookingResponse {

    private Long id;
    private Long eventId;
    private String eventName;
    private Integer tickets;
    private BigDecimal totalPrice;
    private LocalDateTime bookedAt;
    private BookingStatus status;
}
