package com.incubyte.booking.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookTicketsRequest {

    @NotNull(message = "Ticket count is required")
    @Min(value = 1, message = "At least 1 ticket must be booked")
    private Integer tickets;
}