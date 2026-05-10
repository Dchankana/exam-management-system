package com.exammanagement.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private static final String SESSION_ADMIN_LOGGED_IN = "isAdminLoggedIn";
    private static final String SESSION_STUDENT_DB_ID = "loggedInStudentDbId";

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/contact")
    public String contact() {
        return "contact";
    }

    /**
     * Unified logout for both roles.
     * Clears session and redirects to landing page with query params used by index.html
     * to clear localStorage flags.
     */
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.removeAttribute(SESSION_ADMIN_LOGGED_IN);
        session.removeAttribute(SESSION_STUDENT_DB_ID);
        return "redirect:/?studentLoggedOut=1&adminLoggedOut=1";
    }
}
