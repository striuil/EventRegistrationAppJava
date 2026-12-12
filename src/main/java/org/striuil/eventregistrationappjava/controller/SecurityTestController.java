package org.striuil.eventregistrationappjava.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/security-test")
public class SecurityTestController {

    @GetMapping("/user")
    @ResponseBody
    public String userAccess() {
        return "SUCCESS: USER-level access granted.";
    }

    @GetMapping("/organizer")
    @ResponseBody
    public String organizerAccess() {
        return "SUCCESS: ORGANIZER-level access granted.";
    }

    @GetMapping("/admin")
    @ResponseBody
    public String adminAccess() {
        return "SUCCESS: ADMIN-level access granted.";
    }
}
