package org.striuil.eventregistrationappjava.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.striuil.eventregistrationappjava.config.SecurityConfig;
import org.striuil.eventregistrationappjava.dto.EventForm;
import org.striuil.eventregistrationappjava.model.Category;
import org.striuil.eventregistrationappjava.model.Event;
import org.striuil.eventregistrationappjava.repository.CategoryRepository;
import org.striuil.eventregistrationappjava.service.CustomUserDetailsService;
import org.striuil.eventregistrationappjava.service.EventService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EventController.class)
@Import(SecurityConfig.class)
class EventControllerWebTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EventService eventService;

    @MockitoBean
    private CategoryRepository categoryRepository;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void anonymousUserRedirectedToLoginWhenOpeningNewEventForm() throws Exception {
        mockMvc.perform(get("/events/new"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = "john", roles = "USER")
    void regularUserGetsForbiddenOnOrganizerEvents() throws Exception {
        mockMvc.perform(get("/organizer/events"))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/403"));
    }

    @Test
    @WithMockUser(username = "organizer1", roles = "ORGANIZER")
    void invalidEventFormReturnsFormViewWithErrors() throws Exception {
        Category workshop = new Category();
        workshop.setName("Workshop");
        when(categoryRepository.findAll()).thenReturn(List.of(workshop));

        mockMvc.perform(post("/events/new")
                        .with(csrf())
                        .param("name", "")
                        .param("location", "Room A1")
                        .param("startTime", "2026-12-13T10:00")
                        .param("endTime", "2026-12-13T12:00")
                        .param("registrationDeadline", "2026-12-12T19:00")
                        .param("capacity", "0")
                        .param("categoryId", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("organizer/event-form"))
                .andExpect(model().attributeHasFieldErrors("eventForm", "name", "capacity"));

        verify(eventService, never()).createEvent(any(), any());
    }

    @Test
    @WithMockUser(username = "organizer1", roles = "ORGANIZER")
    void validEventFormRedirectsToOrganizerEvents() throws Exception {
        when(eventService.createEvent(any(EventForm.class), eq("organizer1")))
                .thenReturn(new Event());

        mockMvc.perform(post("/events/new")
                        .with(csrf())
                        .param("name", "UHK Holidays")
                        .param("description", "Free time to reflect on studies and life.")
                        .param("location", "Remote")
                        .param("startTime", "2026-12-20T00:00")
                        .param("endTime", "2027-02-10T00:00")
                        .param("registrationDeadline", "2026-12-19T10:00")
                        .param("capacity", "25")
                        .param("categoryId", "5"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/organizer/events"));

        verify(eventService).createEvent(any(EventForm.class), eq("organizer1"));
    }
}
