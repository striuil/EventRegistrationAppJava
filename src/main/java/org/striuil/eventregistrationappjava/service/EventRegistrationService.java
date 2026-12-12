package org.striuil.eventregistrationappjava.service;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.striuil.eventregistrationappjava.exception.BusinessRuleException;
import org.striuil.eventregistrationappjava.exception.ResourceNotFoundException;
import org.striuil.eventregistrationappjava.model.Event;
import org.striuil.eventregistrationappjava.model.Registration;
import org.striuil.eventregistrationappjava.model.User;
import org.striuil.eventregistrationappjava.repository.EventRepository;
import org.striuil.eventregistrationappjava.repository.RegistrationRepository;
import org.striuil.eventregistrationappjava.repository.UserRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class EventRegistrationService {

    private final RegistrationRepository registrationRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public EventRegistrationService(RegistrationRepository registrationRepository,
                                    EventRepository eventRepository,
                                    UserRepository userRepository) {
        this.registrationRepository = registrationRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Registration register(Long eventId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        // Lock the event row first so concurrent registrations serialize on the last seat (NFR-02)
        Event event = eventRepository.findByIdForUpdate(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found: " + eventId));

        if (!"OPEN".equalsIgnoreCase(event.getStatus())) {
            throw new BusinessRuleException("Registration is not open for this event (status: " + event.getStatus() + ").");
        }

        Instant now = Instant.now();
        // BR-03: Registration not allowed after deadline or once event has started
        if (now.isAfter(event.getRegistrationDeadline()) || !now.isBefore(event.getStartTime())) {
            throw new BusinessRuleException("Registration deadline has passed or the event has already started.");
        }

        Optional<Registration> existingOpt = registrationRepository.findByUserIdAndEventId(user.getId(), event.getId());
        if (existingOpt.isPresent()) {
            Registration existing = existingOpt.get();
            // BR-02: User cannot register for the same event twice
            if ("CONFIRMED".equalsIgnoreCase(existing.getStatus())) {
                throw new BusinessRuleException("You are already registered for this event.");
            }
            // If previously cancelled, re-check capacity (BR-01) and reactivate
            long confirmedCount = registrationRepository.countByEventIdAndStatus(event.getId(), "CONFIRMED");
            if (confirmedCount >= event.getCapacity()) {
                throw new BusinessRuleException("Event has reached full capacity.");
            }
            existing.setStatus("CONFIRMED");
            existing.setCancelledAt(null);
            return registrationRepository.save(existing);
        }

        // BR-01: Registration not possible if event is at full capacity
        long confirmedCount = registrationRepository.countByEventIdAndStatus(event.getId(), "CONFIRMED");
        if (confirmedCount >= event.getCapacity()) {
            throw new BusinessRuleException("Event has reached full capacity.");
        }

        Registration registration = new Registration();
        registration.setUser(user);
        registration.setEvent(event);
        registration.setStatus("CONFIRMED");

        return registrationRepository.save(registration);
    }

    @Transactional
    public Registration cancelRegistration(Long registrationId, String username, boolean isAdmin) {
        Registration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found: " + registrationId));

        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        boolean isOwner = registration.getUser().getId().equals(currentUser.getId());
        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("You can only cancel your own registration.");
        }

        if (!"CANCELLED".equalsIgnoreCase(registration.getStatus())) {
            registration.setStatus("CANCELLED");
            registration.setCancelledAt(Instant.now());
        }
        return registrationRepository.save(registration);
    }

    @Transactional(readOnly = true)
    public List<Registration> getUserRegistrations(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
        return registrationRepository.findByUserId(user.getId());
    }
}