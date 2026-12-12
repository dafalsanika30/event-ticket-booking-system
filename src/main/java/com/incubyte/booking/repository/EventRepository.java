package com.incubyte.booking.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.incubyte.booking.entity.Event;

import jakarta.persistence.LockModeType;

public interface EventRepository extends JpaRepository<Event, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM Event e WHERE e.id = :eventId")
    Optional<Event> findByIdForUpdate(@Param("eventId") Long eventId);
    boolean existsByEventCode(String eventCode);
    List<Event> findByEventDateAfterOrderByEventDateAsc(
        LocalDateTime currentDateTime);

    
    @Query("""
            SELECT e FROM Event e
            WHERE e.eventDate > CURRENT_TIMESTAMP
            AND (:name IS NULL OR LOWER(e.name) LIKE LOWER(CONCAT('%', :name, '%')))
            AND (:venue IS NULL OR LOWER(e.venue) LIKE LOWER(CONCAT('%', :venue, '%')))
            AND (:category IS NULL OR LOWER(e.category) = LOWER(:category))
            AND (:startDate IS NULL OR e.eventDate >= :startDate)
            AND (:endDate IS NULL OR e.eventDate <= :endDate)
            AND (:minPrice IS NULL OR e.ticketPrice >= :minPrice)
            AND (:maxPrice IS NULL OR e.ticketPrice <= :maxPrice)
            ORDER BY e.eventDate ASC
            """)
    List<Event> searchEvents(
            @Param("name") String name,
            @Param("venue") String venue,
            @Param("category") String category,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice
    );
    
}