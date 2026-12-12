package org.striuil.eventregistrationappjava.controller;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.striuil.eventregistrationappjava.model.User;
import org.striuil.eventregistrationappjava.repository.UserRepository;

import java.util.Set;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private static final Set<String> ALLOWED_ROLES = Set.of("USER", "ORGANIZER", "ADMIN");

    private final UserRepository userRepository;

    public AdminController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", userRepository.findAll());
        model.addAttribute("allowedRoles", ALLOWED_ROLES);
        return "admin/users";
    }

    @PostMapping("/users/{id:[0-9]+}/role")
    public String updateUserRole(@PathVariable Long id,
                                 @RequestParam String role,
                                 RedirectAttributes redirectAttributes) {
        if (!ALLOWED_ROLES.contains(role)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid role selected.");
            return "redirect:/admin/users";
        }

        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + id));
        user.setRole(role);
        userRepository.save(user);

        redirectAttributes.addFlashAttribute("message", "Updated role for " + user.getUsername() + " to " + role + ".");
        return "redirect:/admin/users";
    }
}
