package org.striuil.eventregistrationappjava.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.striuil.eventregistrationappjava.model.Registration;

import java.util.List;
import java.util.Optional;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    Optional<Registration> findByUserIdAndEventId(Long userId, Long eventId);
    List<Registration> findByUserId(Long userId);
    List<Registration> findByEventId(Long eventId);
    long countByEventIdAndStatus(Long eventId, String status);
}
