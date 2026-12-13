
package com.incubyte.booking.service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.incubyte.booking.entity.User;

import io.jsonwebtoken.JwtException;

class JwtServiceTest {

    private JwtService jwtService;
    private User user;

    // Test-only Base64 secret (32 bytes).
    private static final String TEST_SECRET =
            "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=";

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(TEST_SECRET, 3600000);

        user = new User();
        user.setId(10L);
        user.setName("Test Customer");
        user.setEmail("customer@example.com");
        user.setRole("CUSTOMER");
    }

    @Test
    void shouldGenerateValidToken() {
        String token = jwtService.generateToken(user);

        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    void shouldExtractUserDetailsFromToken() {
        String token = jwtService.generateToken(user);

        assertEquals("customer@example.com",
                jwtService.extractUsername(token));

        assertEquals(10L,
                jwtService.extractUserId(token));

        assertEquals("CUSTOMER",
                jwtService.extractRole(token));
    }

    @Test
    void shouldRejectInvalidToken() {
        assertThrows(
                JwtException.class,
                () -> jwtService.extractUsername("invalid.token.value")
        );
    }
}
