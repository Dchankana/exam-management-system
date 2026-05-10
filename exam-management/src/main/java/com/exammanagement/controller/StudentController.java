package com.exammanagement.controller;

import com.exammanagement.model.Student;
import com.exammanagement.service.StudentService;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/students")
public class StudentController {

    @Autowired
    private StudentService studentService;

    private static final String SESSION_STUDENT_DB_ID = "loggedInStudentDbId";
    private static final String SESSION_ADMIN_LOGGED_IN = "isAdminLoggedIn";

    private boolean isAdmin(HttpSession session) {
        Object v = session.getAttribute(SESSION_ADMIN_LOGGED_IN);
        return (v instanceof Boolean) && (Boolean) v;
    }

    // ========== LIST ALL STUDENTS ==========
    @GetMapping
    public String listStudents(HttpSession session,
                               RedirectAttributes redirectAttributes,
                               Model model) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("error", "Admin login required");
            return "redirect:/admin/login";
        }
        model.addAttribute("students", studentService.getAllStudents());
        return "students/list";
    }

    // ========== REGISTER FORM ==========
    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("student", new Student());
        return "students/register";
    }

    // ========== LOGIN FORM ==========
    @GetMapping("/login")
    public String showLoginForm() {
        return "students/login";
    }

    // ========== LOGIN SUBMIT ==========
    @PostMapping("/login")
    public String login(@RequestParam("studentId") String studentId,
                        HttpSession session,
                        RedirectAttributes redirectAttributes) {
        if (studentId == null || studentId.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Student ID is required");
            return "redirect:/students/login";
        }

        Optional<Student> studentOpt = studentService.getStudentByStudentId(studentId.trim());
        if (studentOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Invalid Student ID");
            return "redirect:/students/login";
        }

        session.setAttribute(SESSION_STUDENT_DB_ID, studentOpt.get().getId());
        redirectAttributes.addFlashAttribute("success", "Login successful!");
        return "redirect:/students/profile?loggedIn=1";
    }

    // ========== STUDENT PROFILE (AFTER LOGIN) ==========
    @GetMapping("/profile")
    public String profile(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        Object dbIdObj = session.getAttribute(SESSION_STUDENT_DB_ID);
        if (!(dbIdObj instanceof Long dbId)) {
            redirectAttributes.addFlashAttribute("error", "Please login first");
            return "redirect:/students/login";
        }

        Optional<Student> studentOpt = studentService.getStudentById(dbId);
        if (studentOpt.isEmpty()) {
            session.removeAttribute(SESSION_STUDENT_DB_ID);
            redirectAttributes.addFlashAttribute("error", "Session expired. Please login again.");
            return "redirect:/students/login";
        }

        model.addAttribute("student", studentOpt.get());
        return "students/profile";
    }

    // ========== STUDENT PROFILE EDIT (SELF) ==========
    @GetMapping("/profile/edit")
    public String editOwnProfile(HttpSession session,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        Object dbIdObj = session.getAttribute(SESSION_STUDENT_DB_ID);
        if (!(dbIdObj instanceof Long dbId)) {
            redirectAttributes.addFlashAttribute("error", "Please login first");
            return "redirect:/students/login";
        }

        Optional<Student> studentOpt = studentService.getStudentById(dbId);
        if (studentOpt.isEmpty()) {
            session.removeAttribute(SESSION_STUDENT_DB_ID);
            redirectAttributes.addFlashAttribute("error", "Session expired. Please login again.");
            return "redirect:/students/login";
        }

        model.addAttribute("student", studentOpt.get());
        return "students/profile-edit";
    }

    // ========== STUDENT PROFILE UPDATE (SELF) ==========
    @PostMapping("/profile/update")
    public String updateOwnProfile(@Valid @ModelAttribute("student") Student student,
                                   BindingResult result,
                                   HttpSession session,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {

        Object dbIdObj = session.getAttribute(SESSION_STUDENT_DB_ID);
        if (!(dbIdObj instanceof Long dbId)) {
            redirectAttributes.addFlashAttribute("error", "Please login first");
            return "redirect:/students/login";
        }

        if (result.hasErrors()) {
            // ensure template has the model
            model.addAttribute("student", student);
            return "students/profile-edit";
        }

        // Email uniqueness check (avoid DB unique constraint crash)
        if (studentService.emailInUseByAnotherStudent(student.getEmail(), dbId)) {
            model.addAttribute("error", "This email is already used by another student.");
            return "students/profile-edit";
        }

        studentService.updateStudent(dbId, student);
        redirectAttributes.addFlashAttribute("success", "Profile updated successfully!");
        return "redirect:/students/profile";
    }

    // ========== LOGOUT ==========
    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        session.removeAttribute(SESSION_STUDENT_DB_ID);
        redirectAttributes.addFlashAttribute("success", "Logged out successfully");
        return "redirect:/?studentLoggedOut=1";
    }

    // ========== REGISTER SUBMIT ==========
    @PostMapping("/register")
    public String registerStudent(@Valid @ModelAttribute("student") Student student,
                                  BindingResult result,
                                  RedirectAttributes redirectAttributes,
                                  Model model) {
        // Check for validation errors
        if (result.hasErrors()) {
            return "students/register";
        }

        // Check if student ID already exists
        if (studentService.studentIdExists(student.getStudentId())) {
            model.addAttribute("error", "Student ID already exists!");
            return "students/register";
        }

        studentService.registerStudent(student);
        redirectAttributes.addFlashAttribute("success", "Student registered successfully!");
        return "redirect:/students/login";
    }

    // ========== SEARCH PAGE ==========
    @GetMapping("/search")
    public String searchPage(@RequestParam(value = "keyword", required = false) String keyword,
                             @RequestParam(value = "searchBy", required = false, defaultValue = "name") String searchBy,
                              HttpSession session,
                              RedirectAttributes redirectAttributes,
                             Model model) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("error", "Admin login required");
            return "redirect:/admin/login";
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            List<Student> results;
            if ("id".equals(searchBy)) {
                results = studentService.searchStudentsByStudentId(keyword);
            } else {
                results = studentService.searchStudentsByName(keyword);
            }
            model.addAttribute("students", results);
            model.addAttribute("keyword", keyword);
            model.addAttribute("searchBy", searchBy);
        }
        return "students/search";
    }

    // ========== EDIT FORM ==========
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id,
                               HttpSession session,
                               RedirectAttributes redirectAttributes,
                               Model model) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("error", "Admin login required");
            return "redirect:/admin/login";
        }
        Optional<Student> student = studentService.getStudentById(id);
        if (student.isPresent()) {
            model.addAttribute("student", student.get());
            return "students/edit";
        }
        return "redirect:/students";
    }

    // ========== UPDATE SUBMIT ==========
    @PostMapping("/update/{id}")
    public String updateStudent(@PathVariable Long id,
                                @Valid @ModelAttribute("student") Student student,
                                BindingResult result,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("error", "Admin login required");
            return "redirect:/admin/login";
        }
        if (result.hasErrors()) {
            return "students/edit";
        }
        studentService.updateStudent(id, student);
        redirectAttributes.addFlashAttribute("success", "Student updated successfully!");
        return "redirect:/students";
    }

    // ========== DELETE ==========
    @GetMapping("/delete/{id}")
    public String deleteStudent(@PathVariable Long id,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("error", "Admin login required");
            return "redirect:/admin/login";
        }
        studentService.deleteStudent(id);
        redirectAttributes.addFlashAttribute("success", "Student deleted successfully!");
        return "redirect:/students";
    }
}
