
package com.incubyte.booking.exception;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(
            IllegalArgumentException exception) {

        HttpStatus status = exception.getMessage().equals("Event not found")
                ? HttpStatus.NOT_FOUND
                : exception.getMessage().equals("Event code already exists")
                    ? HttpStatus.CONFLICT
                    : HttpStatus.BAD_REQUEST;

        Map<String, Object> response = Map.of(
                "timestamp", LocalDateTime.now(),
                "status", status.value(),
                "error", status.getReasonPhrase(),
                "message", exception.getMessage()
        );

        return ResponseEntity.status(status).body(response);
    }
}
