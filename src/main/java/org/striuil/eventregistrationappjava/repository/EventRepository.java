package org.striuil.eventregistrationappjava.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.striuil.eventregistrationappjava.model.Event;

import java.util.List;
import java.util.Optional;

public interface EventRepository extends JpaRepository<Event, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM Event e WHERE e.id = :id")
    Optional<Event> findByIdForUpdate(@Param("id") Long id);

    List<Event> findByOrganizerId(Long organizerId);

    @Query("""
            SELECT e FROM Event e
            JOIN FETCH e.category c
            WHERE (:categoryId IS NULL OR c.id = :categoryId)
              AND (
                :keyword IS NULL OR :keyword = '' OR
                LOWER(e.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                LOWER(e.location) LIKE LOWER(CONCAT('%', :keyword, '%'))
              )
            ORDER BY e.startTime ASC
            """)
    List<Event> searchEvents(@Param("keyword") String keyword,
                             @Param("categoryId") Long categoryId);
}
