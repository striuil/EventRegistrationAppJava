package org.striuil.eventregistrationappjava.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.striuil.eventregistrationappjava.dto.EventForm;
import org.striuil.eventregistrationappjava.model.Category;
import org.striuil.eventregistrationappjava.model.Event;
import org.striuil.eventregistrationappjava.model.Registration;
import org.striuil.eventregistrationappjava.model.User;
import org.striuil.eventregistrationappjava.repository.CategoryRepository;
import org.striuil.eventregistrationappjava.repository.EventRepository;
import org.striuil.eventregistrationappjava.repository.RegistrationRepository;
import org.striuil.eventregistrationappjava.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RegistrationRepository registrationRepository;

    @InjectMocks
    private EventService eventService;

    private User owner;
    private User otherOrganizer;
    private Category category;
    private Event ownedEvent;

    @BeforeEach
    void setUp() {
        owner = new User();
        owner.setId(1L);
        owner.setUsername("org_owner");
        owner.setRole("ORGANIZER");

        otherOrganizer = new User();
        otherOrganizer.setId(2L);
        otherOrganizer.setUsername("org_other");
        otherOrganizer.setRole("ORGANIZER");

        category = new Category();
        category.setName("Meetup");

        ownedEvent = new Event();
        ownedEvent.setName("Java Meetup");
        ownedEvent.setLocation("Prague");
        ownedEvent.setCapacity(50);
        ownedEvent.setStatus("OPEN");
        ownedEvent.setOrganizer(owner);
        ownedEvent.setCategory(category);
    }

    @Test
    void nonOwnerOrganizerCannotEditOrDeleteEvent_BR05() {
        when(eventRepository.findById(10L)).thenReturn(Optional.of(ownedEvent));
        when(userRepository.findByUsername("org_other")).thenReturn(Optional.of(otherOrganizer));

        assertThatThrownBy(() -> eventService.getEventForManagement(10L, "org_other", false))
                .isInstanceOf(AccessDeniedException.class);

        verify(eventRepository, never()).delete(any());
    }

    @Test
    void adminCanManageEventOwnedByAnotherUser_FR04() {
        when(eventRepository.findById(10L)).thenReturn(Optional.of(ownedEvent));

        Event result = eventService.getEventForManagement(10L, "admin_user", true);

        assertThat(result).isSameAs(ownedEvent);
    }

    @Test
    void eventWithNoRegistrationsIsDeleted_BR04() {
        when(eventRepository.findById(10L)).thenReturn(Optional.of(ownedEvent));
        when(userRepository.findByUsername("org_owner")).thenReturn(Optional.of(owner));
        when(registrationRepository.findByEventId(10L)).thenReturn(List.of());

        String outcome = eventService.cancelOrDeleteEvent(10L, "org_owner", false);

        assertThat(outcome).containsIgnoringCase("deleted");
        verify(eventRepository).delete(ownedEvent);
        verify(eventRepository, never()).save(any());
    }

    @Test
    void eventWithRegistrationsIsMarkedCancelledInsteadOfDeleted_BR04() {
        when(eventRepository.findById(10L)).thenReturn(Optional.of(ownedEvent));
        when(userRepository.findByUsername("org_owner")).thenReturn(Optional.of(owner));
        when(registrationRepository.findByEventId(10L)).thenReturn(List.of(new Registration()));
        when(eventRepository.save(ownedEvent)).thenReturn(ownedEvent);

        String outcome = eventService.cancelOrDeleteEvent(10L, "org_owner", false);

        assertThat(ownedEvent.getStatus()).isEqualTo("CANCELLED");
        assertThat(outcome).contains("CANCELLED");
        verify(eventRepository).save(ownedEvent);
        verify(eventRepository, never()).delete(any());
    }

    @Test
    void createEventRejectsEndTimeBeforeStartTime_BR06() {
        EventForm form = new EventForm();
        form.setName("Invalid Time Event");
        form.setLocation("Room 1");
        form.setStartTime(LocalDateTime.of(2027, 6, 1, 14, 0));
        form.setEndTime(LocalDateTime.of(2027, 6, 1, 12, 0));
        form.setRegistrationDeadline(LocalDateTime.of(2027, 5, 30, 12, 0));
        form.setCapacity(20);
        form.setCategoryId(1L);

        assertThatThrownBy(() -> eventService.createEvent(form, "org_owner"))
                .isInstanceOf(IllegalArgumentException.class);

        verify(eventRepository, never()).save(any());
    }
}
