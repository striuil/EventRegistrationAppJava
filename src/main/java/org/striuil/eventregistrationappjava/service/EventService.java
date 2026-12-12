package org.striuil.eventregistrationappjava.service;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.striuil.eventregistrationappjava.dto.EventForm;
import org.striuil.eventregistrationappjava.exception.BusinessRuleException;
import org.striuil.eventregistrationappjava.exception.ResourceNotFoundException;
import org.striuil.eventregistrationappjava.model.Category;
import org.striuil.eventregistrationappjava.model.Event;
import org.striuil.eventregistrationappjava.model.User;
import org.striuil.eventregistrationappjava.repository.CategoryRepository;
import org.striuil.eventregistrationappjava.repository.EventRepository;
import org.striuil.eventregistrationappjava.repository.RegistrationRepository;
import org.striuil.eventregistrationappjava.repository.UserRepository;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final RegistrationRepository registrationRepository;

    public EventService(EventRepository eventRepository,
                        CategoryRepository categoryRepository,
                        UserRepository userRepository,
                        RegistrationRepository registrationRepository) {
        this.eventRepository = eventRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.registrationRepository = registrationRepository;
    }

    @Transactional(readOnly = true)
    public List<Event> browseEvents(String keyword, Long categoryId) {
        String cleanKeyword = (keyword != null) ? keyword.trim() : "";
        return eventRepository.searchEvents(cleanKeyword, categoryId);
    }

    @Transactional(readOnly = true)
    public Event getEventDetails(Long eventId) {
        return eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found: " + eventId));
    }

    @Transactional(readOnly = true)
    public long getConfirmedCount(Long eventId) {
        return registrationRepository.countByEventIdAndStatus(eventId, "CONFIRMED");
    }

    @Transactional(readOnly = true)
    public List<Event> getManagedEvents(String username, boolean isAdmin) {
        if (isAdmin) {
            return eventRepository.findAll();
        }
        User organizer = getUserByUsername(username);
        return eventRepository.findByOrganizerId(organizer.getId());
    }

    @Transactional(readOnly = true)
    public Event getEventForManagement(Long eventId, String username, boolean isAdmin) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found: " + eventId));
        checkCanManage(event, username, isAdmin);
        return event;
    }

    @Transactional
    public Event createEvent(EventForm form, String username) {
        validateEventRules(form, null);

        User organizer = getUserByUsername(username);
        Category category = categoryRepository.findById(form.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + form.getCategoryId()));

        Event event = new Event();
        applyForm(event, form, category);
        event.setOrganizer(organizer);
        event.setStatus("OPEN");

        return eventRepository.save(event);
    }

    @Transactional
    public Event updateEvent(Long eventId, EventForm form, String username, boolean isAdmin) {
        Event event = getEventForManagement(eventId, username, isAdmin);
        validateEventRules(form, eventId);

        Category category = categoryRepository.findById(form.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + form.getCategoryId()));

        applyForm(event, form, category);
        return eventRepository.save(event);
    }

    @Transactional
    public String cancelOrDeleteEvent(Long eventId, String username, boolean isAdmin) {
        Event event = getEventForManagement(eventId, username, isAdmin);
        long registrationCount = registrationRepository.findByEventId(eventId).size();

        if (registrationCount > 0) {
            event.setStatus("CANCELLED");
            eventRepository.save(event);
            return "Event had existing registrations and was marked as CANCELLED (BR-04).";
        }

        eventRepository.delete(event);
        return "Event deleted.";
    }

    private void validateEventRules(EventForm form, Long existingEventId) {
        if (form.getCapacity() == null || form.getCapacity() <= 0) {
            throw new BusinessRuleException("Event capacity must be positive.");
        }
        if (!form.getEndTime().isAfter(form.getStartTime())) {
            throw new BusinessRuleException("Event end time must be after start time.");
        }
        if (form.getRegistrationDeadline().isAfter(form.getStartTime())) {
            throw new BusinessRuleException("Registration deadline cannot be after event start time.");
        }
        if (existingEventId != null) {
            long confirmedCount = registrationRepository.countByEventIdAndStatus(existingEventId, "CONFIRMED");
            if (form.getCapacity() < confirmedCount) {
                throw new BusinessRuleException("Capacity cannot be lower than current confirmed registrations (" + confirmedCount + ").");
            }
        }
    }

    private void applyForm(Event event, EventForm form, Category category) {
        event.setName(form.getName().trim());
        event.setDescription(form.getDescription() != null ? form.getDescription().trim() : null);
        event.setLocation(form.getLocation().trim());
        event.setStartTime(form.getStartTime().toInstant(ZoneOffset.UTC));
        event.setEndTime(form.getEndTime().toInstant(ZoneOffset.UTC));
        event.setRegistrationDeadline(form.getRegistrationDeadline().toInstant(ZoneOffset.UTC));
        event.setCapacity(form.getCapacity());
        event.setCategory(category);
    }

    private void checkCanManage(Event event, String username, boolean isAdmin) {
        if (isAdmin) {
            return;
        }
        User currentUser = getUserByUsername(username);
        if (!event.getOrganizer().getId().equals(currentUser.getId())) {
            throw new BusinessRuleException("You can only manage your own events.");
        }
    }

    private User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
    }
}
