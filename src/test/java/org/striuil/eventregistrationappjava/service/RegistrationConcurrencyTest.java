package org.striuil.eventregistrationappjava.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.striuil.eventregistrationappjava.exception.BusinessRuleException;
import org.striuil.eventregistrationappjava.model.Category;
import org.striuil.eventregistrationappjava.model.Event;
import org.striuil.eventregistrationappjava.model.Registration;
import org.striuil.eventregistrationappjava.model.User;
import org.striuil.eventregistrationappjava.repository.CategoryRepository;
import org.striuil.eventregistrationappjava.repository.EventRepository;
import org.striuil.eventregistrationappjava.repository.RegistrationRepository;
import org.striuil.eventregistrationappjava.repository.UserRepository;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class RegistrationConcurrencyTest {

    @Autowired
    private EventRegistrationService eventRegistrationService;

    @Autowired
    private RegistrationRepository registrationRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private Long eventId;
    private String userAUsername;
    private String userBUsername;

    @BeforeEach
    void setUp() {
        Category category = categoryRepository.findAll().stream()
                .findFirst()
                .orElseGet(() -> {
                    Category c = new Category();
                    c.setName("Concurrency Test Category");
                    return categoryRepository.save(c);
                });

        User organizer = new User();
        organizer.setUsername("conc_organizer_" + System.nanoTime());
        organizer.setPassword("encoded-password");
        organizer.setRole("ORGANIZER");
        organizer = userRepository.save(organizer);

        User userA = new User();
        userA.setUsername("conc_user_a_" + System.nanoTime());
        userA.setPassword("encoded-password");
        userA.setRole("USER");
        userA = userRepository.save(userA);
        userAUsername = userA.getUsername();

        User userB = new User();
        userB.setUsername("conc_user_b_" + System.nanoTime());
        userB.setPassword("encoded-password");
        userB.setRole("USER");
        userB = userRepository.save(userB);
        userBUsername = userB.getUsername();

        Instant now = Instant.now();
        Event event = new Event();
        event.setName("Single Seat Workshop");
        event.setDescription("Tests pessimistic locking on the last seat");
        event.setLocation("Prague");
        event.setStartTime(now.plus(2, ChronoUnit.DAYS));
        event.setEndTime(now.plus(2, ChronoUnit.DAYS).plus(2, ChronoUnit.HOURS));
        event.setRegistrationDeadline(now.plus(1, ChronoUnit.DAYS));
        event.setCapacity(1);
        event.setStatus("OPEN");
        event.setCategory(category);
        event.setOrganizer(organizer);

        eventId = eventRepository.save(event).getId();
    }

    @AfterEach
    void tearDown() {
        if (eventId != null) {
            registrationRepository.findByEventId(eventId).forEach(registrationRepository::delete);
            eventRepository.findById(eventId).ifPresent(eventRepository::delete);
        }
        userRepository.findByUsername(userAUsername).ifPresent(userRepository::delete);
        userRepository.findByUsername(userBUsername).ifPresent(userRepository::delete);
    }

    @Test
    void twoConcurrentThreadsRegisteringForLastSeatAllowOnlyOneConfirmation_BR01_NFR02() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch readyLatch = new CountDownLatch(2);
        CountDownLatch startLatch = new CountDownLatch(1);

        Callable<Object> taskA = () -> {
            readyLatch.countDown();
            assertThat(startLatch.await(5, TimeUnit.SECONDS)).isTrue();
            try {
                return eventRegistrationService.register(eventId, userAUsername);
            } catch (Exception ex) {
                return ex;
            }
        };

        Callable<Object> taskB = () -> {
            readyLatch.countDown();
            assertThat(startLatch.await(5, TimeUnit.SECONDS)).isTrue();
            try {
                return eventRegistrationService.register(eventId, userBUsername);
            } catch (Exception ex) {
                return ex;
            }
        };

        Future<Object> futureA = executor.submit(taskA);
        Future<Object> futureB = executor.submit(taskB);

        // Wait until both threads are ready, then release them simultaneously
        assertThat(readyLatch.await(5, TimeUnit.SECONDS)).isTrue();
        startLatch.countDown();

        Object resultA = futureA.get(10, TimeUnit.SECONDS);
        Object resultB = futureB.get(10, TimeUnit.SECONDS);
        executor.shutdown();

        long successes = List.of(resultA, resultB).stream()
                .filter(Registration.class::isInstance)
                .count();
        long rejections = List.of(resultA, resultB).stream()
                .filter(BusinessRuleException.class::isInstance)
                .count();

        assertThat(successes).isEqualTo(1);
        assertThat(rejections).isEqualTo(1);
        assertThat(registrationRepository.countByEventIdAndStatus(eventId, "CONFIRMED")).isEqualTo(1L);
    }
}
