package org.striuil.eventregistrationappjava;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.striuil.eventregistrationappjava.model.*;
import org.striuil.eventregistrationappjava.repository.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace= AutoConfigureTestDatabase.Replace.NONE)
class PersistenceSmokeTest {

    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private EventRepository eventRepository;
    @Autowired
    private RegistrationRepository registrationRepository;

    @Test
    void shouldSaveAndReadEntities() {
        Category category = new Category();
        category.setName("Workshop");
        category = categoryRepository.save(category);

        User organizer = new User();
        organizer.setUsername("org1");
        organizer.setPassword("hashed-placeholder");
        organizer.setRole("ORGANIZER");
        organizer = userRepository.save(organizer);

        User attendee = new User();
        attendee.setUsername("user1");
        attendee.setPassword("hashed-placeholder");
        attendee.setRole("USER");
        attendee = userRepository.save(attendee);

        Instant now = Instant.now();
        Event event = new Event();
        event.setName("Spring Boot Intro");
        event.setDescription("Hands-on session");
        event.setLocation("Room A1");
        event.setStartTime(now.plus(2, ChronoUnit.DAYS));
        event.setEndTime(now.plus(2, ChronoUnit.DAYS).plus(2, ChronoUnit.HOURS));
        event.setRegistrationDeadline(now.plus(1, ChronoUnit.DAYS));
        event.setCapacity(30);
        event.setStatus("OPEN");
        event.setOrganizer(organizer);
        event.setCategory(category);
        event = eventRepository.save(event);

        Registration reg = new Registration();
        reg.setUser(attendee);
        reg.setEvent(event);
        reg.setStatus("CONFIRMED");
        reg = registrationRepository.save(reg);

        assertThat(registrationRepository.findById(reg.getId())).isPresent();
        assertThat(registrationRepository.countByEventIdAndStatus(event.getId(), "CONFIRMED")).isEqualTo(1);
    }
}
