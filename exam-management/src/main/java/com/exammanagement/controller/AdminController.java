package com.exammanagement.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private static final String SESSION_ADMIN_LOGGED_IN = "isAdminLoggedIn";

    // Hardcoded credentials (as requested)
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "1234";

    @GetMapping
    public String adminRoot(HttpSession session) {
        if (Boolean.TRUE.equals(session.getAttribute(SESSION_ADMIN_LOGGED_IN))) {
            return "redirect:/admin/dashboard";
        }
        return "redirect:/admin/login";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "admin/login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam("username") String username,
                          @RequestParam("password") String password,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {

        if (ADMIN_USERNAME.equals(username) && ADMIN_PASSWORD.equals(password)) {
            session.setAttribute(SESSION_ADMIN_LOGGED_IN, Boolean.TRUE);
            redirectAttributes.addFlashAttribute("success", "Admin login successful!");
            return "redirect:/admin/dashboard?loggedIn=1";
        }

        redirectAttributes.addFlashAttribute("error", "Invalid admin username or password");
        return "redirect:/admin/login";
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, RedirectAttributes redirectAttributes) {
        if (!Boolean.TRUE.equals(session.getAttribute(SESSION_ADMIN_LOGGED_IN))) {
            redirectAttributes.addFlashAttribute("error", "Admin login required");
            return "redirect:/admin/login";
        }
        return "admin/dashboard";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        session.removeAttribute(SESSION_ADMIN_LOGGED_IN);
        redirectAttributes.addFlashAttribute("success", "Admin logged out successfully");
        return "redirect:/?adminLoggedOut=1";
    }
}

