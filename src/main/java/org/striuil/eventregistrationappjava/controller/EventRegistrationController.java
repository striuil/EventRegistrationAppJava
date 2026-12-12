package org.striuil.eventregistrationappjava.controller;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.striuil.eventregistrationappjava.exception.BusinessRuleException;
import org.striuil.eventregistrationappjava.model.Event;
import org.striuil.eventregistrationappjava.repository.CategoryRepository;
import org.striuil.eventregistrationappjava.service.EventService;
import org.striuil.eventregistrationappjava.service.RegistrationService;

@Controller
public class EventRegistrationController {

    private final EventService eventService;
    private final RegistrationService registrationService;
    private final CategoryRepository categoryRepository;

    public EventRegistrationController(EventService eventService,
                                  RegistrationService registrationService,
                                  CategoryRepository categoryRepository) {
        this.eventService = eventService;
        this.registrationService = registrationService;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping("/events")
    public String listEvents(@RequestParam(required = false) String keyword,
                             @RequestParam(required = false) Long categoryId,
                             Model model) {
        model.addAttribute("events", eventService.browseEvents(keyword, categoryId));
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("keyword", keyword != null ? keyword : "");
        model.addAttribute("selectedCategoryId", categoryId);
        return "events/list";
    }

    @GetMapping("/events/{id:[0-9]+}")
    public String eventDetails(@PathVariable Long id, Model model) {
        Event event = eventService.getEventDetails(id);
        long confirmedCount = eventService.getConfirmedCount(id);
        long remainingSpots = Math.max(0, event.getCapacity() - confirmedCount);

        model.addAttribute("event", event);
        model.addAttribute("confirmedCount", confirmedCount);
        model.addAttribute("remainingSpots", remainingSpots);
        return "events/details";
    }

    @PostMapping("/events/{id:[0-9]+}/register")
    public String registerForEvent(@PathVariable Long id,
                                   Authentication auth,
                                   RedirectAttributes redirectAttributes) {
        try {
            registrationService.register(id, auth.getName());
            redirectAttributes.addFlashAttribute("message", "Registration confirmed!");
            return "redirect:/registrations";
        } catch (BusinessRuleException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/events/" + id;
        }
    }

    @GetMapping("/registrations")
    public String myRegistrations(Authentication auth, Model model) {
        model.addAttribute("registrations", registrationService.getUserRegistrations(auth.getName()));
        return "registrations/my-registrations";
    }

    @PostMapping("/registrations/{id:[0-9]+}/cancel")
    public String cancelRegistration(@PathVariable Long id,
                                     Authentication auth,
                                     RedirectAttributes redirectAttributes) {
        try {
            boolean isAdmin = hasRole(auth, "ROLE_ADMIN");
            registrationService.cancelRegistration(id, auth.getName(), isAdmin);
            redirectAttributes.addFlashAttribute("message", "Registration cancelled.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/registrations";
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
