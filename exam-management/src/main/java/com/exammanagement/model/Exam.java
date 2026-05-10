package com.exammanagement.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "exams")
public class Exam {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Exam title is required")
    private String title;

    @NotBlank(message = "Subject is required")
    private String subject;

    @Positive(message = "Duration must be positive")
    private int durationMinutes;

    @Positive(message = "Total marks must be positive")
    private int totalMarks;

    private String description;

    @OneToMany(mappedBy = "exam", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Question> questions = new ArrayList<>();

    // Default constructor
    public Exam() {}

    // Parameterized constructor
    public Exam(String title, String subject, int durationMinutes, int totalMarks, String description) {
        this.title = title;
        this.subject = subject;
        this.durationMinutes = durationMinutes;
        this.totalMarks = totalMarks;
        this.description = description;
    }

    // Getters and Setters (Encapsulation)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }

    public int getTotalMarks() { return totalMarks; }
    public void setTotalMarks(int totalMarks) { this.totalMarks = totalMarks; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<Question> getQuestions() { return questions; }
    public void setQuestions(List<Question> questions) { this.questions = questions; }

    // Helper method to add a question
    public void addQuestion(Question question) {
        questions.add(question);
        question.setExam(this);
    }

    // Helper method to remove a question
    public void removeQuestion(Question question) {
        questions.remove(question);
        question.setExam(null);
    }

    @Override
    public String toString() {
        return "Exam{" +
                "title='" + title + '\'' +
                ", subject='" + subject + '\'' +
                ", duration=" + durationMinutes + " mins" +
                ", totalMarks=" + totalMarks +
                '}';
    }
}
