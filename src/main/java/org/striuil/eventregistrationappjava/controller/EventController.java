package org.striuil.eventregistrationappjava.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.striuil.eventregistrationappjava.dto.EventForm;
import org.striuil.eventregistrationappjava.model.Event;
import org.striuil.eventregistrationappjava.repository.CategoryRepository;
import org.striuil.eventregistrationappjava.service.EventService;

import java.time.ZoneOffset;

@Controller
public class EventController {

    private final EventService eventService;
    private final CategoryRepository categoryRepository;

    public EventController(EventService eventService, CategoryRepository categoryRepository) {
        this.eventService = eventService;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping("/organizer/events")
    public String listManagedEvents(Authentication auth, Model model) {
        model.addAttribute("events", eventService.getManagedEvents(auth.getName(), hasRole(auth, "ROLE_ADMIN")));
        return "organizer/events";
    }

    @GetMapping("/events/new")
    public String showCreateForm(Model model) {
        model.addAttribute("eventForm", new EventForm());
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("formAction", "/events/new");
        return "organizer/event-form";
    }

    @PostMapping("/events/new")
    public String createEvent(@Valid @ModelAttribute("eventForm") EventForm form,
                              BindingResult bindingResult,
                              Authentication auth,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryRepository.findAll());
            model.addAttribute("formAction", "/events/new");
            return "organizer/event-form";
        }
        try {
            eventService.createEvent(form, auth.getName());
            redirectAttributes.addFlashAttribute("message", "Event created successfully.");
            return "redirect:/organizer/events";
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("eventRule", ex.getMessage());
            model.addAttribute("categories", categoryRepository.findAll());
            model.addAttribute("formAction", "/events/new");
            return "organizer/event-form";
        }
    }

    @GetMapping("/events/{id}/edit")
    public String showEditForm(@PathVariable Long id, Authentication auth, Model model) {
        Event event = eventService.getEventForManagement(id, auth.getName(), hasRole(auth, "ROLE_ADMIN"));
        EventForm form = new EventForm();
        form.setName(event.getName());
        form.setDescription(event.getDescription());
        form.setLocation(event.getLocation());
        form.setStartTime(event.getStartTime().atOffset(ZoneOffset.UTC).toLocalDateTime());
        form.setEndTime(event.getEndTime().atOffset(ZoneOffset.UTC).toLocalDateTime());
        form.setRegistrationDeadline(event.getRegistrationDeadline().atOffset(ZoneOffset.UTC).toLocalDateTime());
        form.setCapacity(event.getCapacity());
        form.setCategoryId(event.getCategory().getId());

        model.addAttribute("eventForm", form);
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("formAction", "/events/" + id + "/edit");
        return "organizer/event-form";
    }

    @PostMapping("/events/{id}/edit")
    public String updateEvent(@PathVariable Long id,
                              @Valid @ModelAttribute("eventForm") EventForm form,
                              BindingResult bindingResult,
                              Authentication auth,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryRepository.findAll());
            model.addAttribute("formAction", "/events/" + id + "/edit");
            return "organizer/event-form";
        }
        try {
            eventService.updateEvent(id, form, auth.getName(), hasRole(auth, "ROLE_ADMIN"));
            redirectAttributes.addFlashAttribute("message", "Event updated successfully.");
            return "redirect:/organizer/events";
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("eventRule", ex.getMessage());
            model.addAttribute("categories", categoryRepository.findAll());
            model.addAttribute("formAction", "/events/" + id + "/edit");
            return "organizer/event-form";
        }
    }

    @PostMapping("/events/{id}/delete")
    public String deleteOrCancelEvent(@PathVariable Long id,
                                      Authentication auth,
                                      RedirectAttributes redirectAttributes) {
        String outcome = eventService.cancelOrDeleteEvent(id, auth.getName(), hasRole(auth, "ROLE_ADMIN"));
        redirectAttributes.addFlashAttribute("message", outcome);
        return "redirect:/organizer/events";
    }

    private boolean hasRole(Authentication auth, String role) {
        if (auth == null) return false;
        for (GrantedAuthority authority : auth.getAuthorities()) {
            if (role.equals(authority.getAuthority())) {
                return true;
            }
        }
        return false;
    }
}
