package com.exammanagement.controller;

import com.exammanagement.model.Exam;
import com.exammanagement.model.Question;
import com.exammanagement.service.ExamService;
import com.exammanagement.service.QuestionService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.Optional;

@Controller
@RequestMapping("/exams")
public class ExamController {

    private static final String SESSION_ADMIN_LOGGED_IN = "isAdminLoggedIn";

    @Autowired
    private ExamService examService;

    @Autowired
    private QuestionService questionService;

    // ========== LIST ALL EXAMS ==========
    @GetMapping
    public String listExams(Model model) {
        model.addAttribute("exams", examService.getAllExams());
        return "exams/list";
    }

    // ========== CREATE EXAM FORM ==========
    @GetMapping("/create")
    public String showCreateForm(HttpSession session,
                                 RedirectAttributes redirectAttributes,
                                 Model model) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("error", "Admin login required");
            return "redirect:/admin/login";
        }
        model.addAttribute("exam", new Exam());
        return "exams/create";
    }

    // ========== CREATE EXAM SUBMIT ==========
    @PostMapping("/create")
    public String createExam(@Valid @ModelAttribute("exam") Exam exam,
                             BindingResult result,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("error", "Admin login required");
            return "redirect:/admin/login";
        }
        if (result.hasErrors()) {
            return "exams/create";
        }
        examService.createExam(exam);
        redirectAttributes.addFlashAttribute("success", "Exam created successfully!");
        return "redirect:/exams";
    }

    // ========== VIEW EXAM DETAILS + QUESTIONS ==========
    @GetMapping("/view/{id}")
    public String viewExam(@PathVariable Long id, Model model) {
        Optional<Exam> exam = examService.getExamById(id);
        if (exam.isPresent()) {
            model.addAttribute("exam", exam.get());
            model.addAttribute("questions", questionService.getQuestionsByExamId(id));
            return "exams/view";
        }
        return "redirect:/exams";
    }

    // ========== EDIT EXAM FORM ==========
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id,
                               HttpSession session,
                               RedirectAttributes redirectAttributes,
                               Model model) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("error", "Admin login required");
            return "redirect:/admin/login";
        }
        Optional<Exam> exam = examService.getExamById(id);
        if (exam.isPresent()) {
            model.addAttribute("exam", exam.get());
            return "exams/edit";
        }
        return "redirect:/exams";
    }

    // ========== UPDATE EXAM SUBMIT ==========
    @PostMapping("/update/{id}")
    public String updateExam(@PathVariable Long id,
                             @Valid @ModelAttribute("exam") Exam exam,
                             BindingResult result,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("error", "Admin login required");
            return "redirect:/admin/login";
        }
        if (result.hasErrors()) {
            return "exams/edit";
        }
        examService.updateExam(id, exam);
        redirectAttributes.addFlashAttribute("success", "Exam updated successfully!");
        return "redirect:/exams";
    }

    // ========== DELETE EXAM ==========
    @GetMapping("/delete/{id}")
    public String deleteExam(@PathVariable Long id,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("error", "Admin login required");
            return "redirect:/admin/login";
        }
        examService.deleteExam(id);
        redirectAttributes.addFlashAttribute("success", "Exam deleted successfully!");
        return "redirect:/exams";
    }

    // ========== ADD QUESTION TO EXAM ==========
    @GetMapping("/{examId}/questions/add")
    public String showAddQuestionForm(@PathVariable Long examId,
                                      HttpSession session,
                                      RedirectAttributes redirectAttributes,
                                      Model model) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("error", "Admin login required");
            return "redirect:/admin/login";
        }
        Optional<Exam> exam = examService.getExamById(examId);
        if (exam.isPresent()) {
            model.addAttribute("exam", exam.get());
            model.addAttribute("question", new Question());
            return "questions/add";
        }
        return "redirect:/exams";
    }

    @PostMapping("/{examId}/questions/add")
    public String addQuestion(@PathVariable Long examId,
                              @Valid @ModelAttribute("question") Question question,
                              BindingResult result,
                              HttpSession session,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("error", "Admin login required");
            return "redirect:/admin/login";
        }
        Optional<Exam> exam = examService.getExamById(examId);
        if (exam.isEmpty()) {
            return "redirect:/exams";
        }
        if (result.hasErrors()) {
            model.addAttribute("exam", exam.get());
            return "questions/add";
        }
        question.setExam(exam.get());
        questionService.createQuestion(question);
        redirectAttributes.addFlashAttribute("success", "Question added successfully!");
        return "redirect:/exams/view/" + examId;
    }

    // ========== EDIT QUESTION ==========
    @GetMapping("/{examId}/questions/edit/{questionId}")
    public String showEditQuestionForm(@PathVariable Long examId,
                                       @PathVariable Long questionId,
                                        HttpSession session,
                                        RedirectAttributes redirectAttributes,
                                       Model model) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("error", "Admin login required");
            return "redirect:/admin/login";
        }
        Optional<Exam> exam = examService.getExamById(examId);
        Optional<Question> question = questionService.getQuestionById(questionId);
        if (exam.isPresent() && question.isPresent()) {
            model.addAttribute("exam", exam.get());
            model.addAttribute("question", question.get());
            return "questions/edit";
        }
        return "redirect:/exams/view/" + examId;
    }

    @PostMapping("/{examId}/questions/update/{questionId}")
    public String updateQuestion(@PathVariable Long examId,
                                  @PathVariable Long questionId,
                                  @Valid @ModelAttribute("question") Question question,
                                  BindingResult result,
                                  HttpSession session,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("error", "Admin login required");
            return "redirect:/admin/login";
        }
        if (result.hasErrors()) {
            Optional<Exam> exam = examService.getExamById(examId);
            exam.ifPresent(e -> model.addAttribute("exam", e));
            return "questions/edit";
        }
        questionService.updateQuestion(questionId, question);
        redirectAttributes.addFlashAttribute("success", "Question updated successfully!");
        return "redirect:/exams/view/" + examId;
    }

    // ========== DELETE QUESTION ==========
    @GetMapping("/{examId}/questions/delete/{questionId}")
    public String deleteQuestion(@PathVariable Long examId,
                                  @PathVariable Long questionId,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("error", "Admin login required");
            return "redirect:/admin/login";
        }
        questionService.deleteQuestion(questionId);
        redirectAttributes.addFlashAttribute("success", "Question deleted successfully!");
        return "redirect:/exams/view/" + examId;
    }

    // ========== QUESTION BANK (ALL QUESTIONS) ==========
    @GetMapping("/question-bank")
    public String questionBank(HttpSession session,
                               RedirectAttributes redirectAttributes,
                               Model model) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("error", "Admin login required");
            return "redirect:/admin/login";
        }
        model.addAttribute("questions", questionService.getAllQuestions());
        model.addAttribute("exams", examService.getAllExams());
        return "questions/bank";
    }

    private boolean isAdmin(HttpSession session) {
        Object v = session.getAttribute(SESSION_ADMIN_LOGGED_IN);
        return (v instanceof Boolean) && (Boolean) v;
    }
}
