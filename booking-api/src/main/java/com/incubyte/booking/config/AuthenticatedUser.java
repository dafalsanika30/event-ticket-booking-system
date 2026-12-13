package com.incubyte.booking.config;

public record AuthenticatedUser(
        Long id,
        String email,
        String role
) {
}