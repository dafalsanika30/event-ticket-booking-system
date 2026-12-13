
package com.incubyte.booking.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.incubyte.booking.entity.Event;
import com.incubyte.booking.entity.User;
import com.incubyte.booking.repository.BookingRepository;
import com.incubyte.booking.repository.EventRepository;
import com.incubyte.booking.repository.UserRepository;

@SpringBootTest
@ActiveProfiles("local")
class BookingConcurrencyIntegrationTest {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldPreventOversellingWhenTwoCustomersBookSimultaneously()
            throws Exception {

        String uniqueId = UUID.randomUUID().toString();

        Event event = new Event();
        event.setEventCode("CONCURRENCY-" + uniqueId);
        event.setName("Concurrency Test Event");
        event.setVenue("Pune");
        event.setCategory("Technology");
        event.setEventDate(LocalDateTime.now().plusDays(30));
        event.setTicketPrice(new BigDecimal("500.00"));
        event.setTotalSeats(5);
        event.setAvailableSeats(5);

        event = eventRepository.save(event);

        User customerA = createCustomer("customerA-" + uniqueId);
        User customerB = createCustomer("customerB-" + uniqueId);

        Long eventId = event.getId();

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            Future<Boolean> customerAResult = executor.submit(() -> {
                ready.countDown();
                start.await();

                try {
                    bookingService.bookTickets(eventId, customerA, 4);
                    return true;
                } catch (IllegalArgumentException exception) {
                    if ("Not enough seats available".equals(exception.getMessage())) {
                        return false;
                    }
                    throw exception;
                }
            });

            Future<Boolean> customerBResult = executor.submit(() -> {
                ready.countDown();
                start.await();

                try {
                    bookingService.bookTickets(eventId, customerB, 3);
                    return true;
                } catch (IllegalArgumentException exception) {
                    if ("Not enough seats available".equals(exception.getMessage())) {
                        return false;
                    }
                    throw exception;
                }
            });

            ready.await();
            start.countDown();

            boolean customerASuccess = customerAResult.get();
            boolean customerBSuccess = customerBResult.get();

            assertTrue(
                    customerASuccess ^ customerBSuccess,
                    "Exactly one booking should succeed"
            );

            Event updatedEvent = eventRepository.findById(eventId)
                    .orElseThrow();

            int expectedRemainingSeats = customerASuccess ? 1 : 2;

assertEquals(expectedRemainingSeats, updatedEvent.getAvailableSeats());

long successfulBookings = bookingRepository.findAll().stream()
        .filter(booking -> booking.getEvent().getId().equals(eventId))
        .count();

assertEquals(1, successfulBookings);

        } finally {
            executor.shutdownNow();

            bookingRepository.deleteAll(
                    bookingRepository.findAll().stream()
                            .filter(booking ->
                                    booking.getEvent().getId().equals(eventId))
                            .toList()
            );

            userRepository.delete(customerA);
            userRepository.delete(customerB);
            eventRepository.deleteById(eventId);
        }
    }

    private User createCustomer(String emailPrefix) {
        User user = new User();
        user.setName("Concurrency Customer");
        user.setEmail(emailPrefix + "@example.com");
        user.setPassword("test-password");
        user.setRole("CUSTOMER");
        user.setCreatedAt(LocalDateTime.now());

        return userRepository.save(user);
    }
}
