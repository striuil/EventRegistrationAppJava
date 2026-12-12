package org.striuil.eventregistrationappjava.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.striuil.eventregistrationappjava.model.Event;
import org.striuil.eventregistrationappjava.model.Registration;
import org.striuil.eventregistrationappjava.model.User;
import org.striuil.eventregistrationappjava.repository.EventRepository;
import org.striuil.eventregistrationappjava.repository.RegistrationRepository;
import org.striuil.eventregistrationappjava.repository.UserRepository;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventRegistrationServiceTest {

    @Mock
    private RegistrationRepository registrationRepository;

    @Mock
    private EventRepository eventRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private EventRegistrationService eventRegistrationService;

    private User user;
    private Event openEvent;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("participant1");
        user.setRole("USER");

        Instant now = Instant.now();
        openEvent = new Event();
        openEvent.setId(10L);
        openEvent.setName("Java Workshop");
        openEvent.setCapacity(2);
        openEvent.setStatus("OPEN");
        openEvent.setRegistrationDeadline(now.plus(1, ChronoUnit.DAYS));
        openEvent.setStartTime(now.plus(2, ChronoUnit.DAYS));
    }

    @Test
    void registerSucceedsWhenSpotsAvailableAndBeforeDeadline() {
        when(userRepository.findByUsername("participant1")).thenReturn(Optional.of(user));
        when(eventRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(openEvent));
        when(registrationRepository.findByUserIdAndEventId(1L, 10L)).thenReturn(Optional.empty());
        when(registrationRepository.countByEventIdAndStatus(10L, "CONFIRMED")).thenReturn(1L);
        when(registrationRepository.save(any(Registration.class))).thenAnswer(inv -> inv.getArgument(0));

        Registration created = eventRegistrationService.register(10L, "participant1");

        assertThat(created.getStatus()).isEqualTo("CONFIRMED");
        assertThat(created.getUser()).isSameAs(user);
        assertThat(created.getEvent()).isSameAs(openEvent);
        verify(eventRepository).findByIdForUpdate(10L);
        verify(registrationRepository).save(any(Registration.class));
    }

    @Test
    void registerRejectsWhenEventAtFullCapacity_BR01() {
        when(userRepository.findByUsername("participant1")).thenReturn(Optional.of(user));
        when(eventRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(openEvent));
        when(registrationRepository.findByUserIdAndEventId(1L, 10L)).thenReturn(Optional.empty());
        when(registrationRepository.countByEventIdAndStatus(10L, "CONFIRMED")).thenReturn(2L);

        assertThatThrownBy(() -> eventRegistrationService.register(10L, "participant1"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("capacity");

        verify(registrationRepository, never()).save(any());
    }

    @Test
    void registerRejectsDuplicateConfirmedRegistration_BR02() {
        Registration existing = new Registration();
        existing.setStatus("CONFIRMED");

        when(userRepository.findByUsername("participant1")).thenReturn(Optional.of(user));
        when(eventRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(openEvent));
        when(registrationRepository.findByUserIdAndEventId(1L, 10L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> eventRegistrationService.register(10L, "participant1"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("already registered");

        verify(registrationRepository, never()).save(any());
    }

    @Test
    void registerRejectsAfterDeadline_BR03() {
        openEvent.setRegistrationDeadline(Instant.now().minus(1, ChronoUnit.HOURS));

        when(userRepository.findByUsername("participant1")).thenReturn(Optional.of(user));
        when(eventRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(openEvent));

        assertThatThrownBy(() -> eventRegistrationService.register(10L, "participant1"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("deadline");

        verify(registrationRepository, never()).save(any());
    }
}
