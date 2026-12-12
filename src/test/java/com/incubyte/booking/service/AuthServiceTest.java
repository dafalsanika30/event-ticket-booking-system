
package com.incubyte.booking.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import com.incubyte.booking.dto.LoginResponse;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.incubyte.booking.entity.User;
import com.incubyte.booking.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @Mock
    private JwtService jwtService;

    @Test
    void shouldRegisterUserSuccessfully() {

        User user = new User();
        user.setName("Test Customer");
        user.setEmail("customer@example.com");
        user.setPassword("password123");

        when(userRepository.existsByEmail("customer@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("encoded-password");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User registeredUser = authService.register(user);

        assertNotNull(registeredUser);
        assertEquals("Test Customer", registeredUser.getName());
        assertEquals("customer@example.com", registeredUser.getEmail());
        assertEquals("encoded-password", registeredUser.getPassword());
        assertEquals("CUSTOMER", registeredUser.getRole());

        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldRejectRegistrationWhenEmailAlreadyExists() {

        User user = new User();
        user.setName("Test Customer");
        user.setEmail("customer@example.com");
        user.setPassword("password123");

        when(userRepository.existsByEmail("customer@example.com"))
                .thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(user)
        );

        assertEquals("Email already registered", exception.getMessage());

        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(anyString());
    }


        @Test
        void shouldLoginSuccessfullyWithValidCredentials() {
        User user = new User();
        user.setId(10L);
        user.setName("Test Customer");
        user.setEmail("customer@example.com");
        user.setPassword("encoded-password");
        user.setRole("CUSTOMER");

        when(userRepository.findByEmail("customer@example.com"))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "encoded-password"))
                .thenReturn(true);
        when(jwtService.generateToken(user))
                .thenReturn("test-jwt-token");

        LoginResponse response = authService.login(
                "customer@example.com", "password123");

        assertNotNull(response);
        assertEquals("test-jwt-token", response.getAccessToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals(10L, response.getId());
        assertEquals("customer@example.com", response.getEmail());
        assertEquals("CUSTOMER", response.getRole());

        verify(jwtService).generateToken(user);
        }

        @Test
        void shouldRejectLoginWhenEmailDoesNotExist() {
        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authService.login("unknown@example.com", "password123")
        );

        assertEquals("Invalid email or password", exception.getMessage());

        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verifyNoInteractions(jwtService);
        }

        @Test
        void shouldRejectLoginWhenPasswordIsIncorrect() {
        User user = new User();
        user.setEmail("customer@example.com");
        user.setPassword("encoded-password");

        when(userRepository.findByEmail("customer@example.com"))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-password", "encoded-password"))
                .thenReturn(false);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authService.login(
                        "customer@example.com", "wrong-password")
        );

        assertEquals("Invalid email or password", exception.getMessage());

        verifyNoInteractions(jwtService);
        }

}
