package com.exammanagement.service;

import com.exammanagement.model.Exam;
import com.exammanagement.repository.ExamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ExamService {

    @Autowired
    private ExamRepository examRepository;

    // CREATE - Add a new exam
    public Exam createExam(Exam exam) {
        return examRepository.save(exam);
    }

    // READ - Get all exams
    public List<Exam> getAllExams() {
        return examRepository.findAll();
    }

    // READ - Get exam by ID
    public Optional<Exam> getExamById(Long id) {
        return examRepository.findById(id);
    }

    // READ - Search exams by title
    public List<Exam> searchExamsByTitle(String title) {
        return examRepository.findByTitleContainingIgnoreCase(title);
    }

    // READ - Search exams by subject
    public List<Exam> searchExamsBySubject(String subject) {
        return examRepository.findBySubjectContainingIgnoreCase(subject);
    }

    // UPDATE - Update exam details
    public Exam updateExam(Long id, Exam updatedExam) {
        Optional<Exam> existingExam = examRepository.findById(id);
        if (existingExam.isPresent()) {
            Exam exam = existingExam.get();
            exam.setTitle(updatedExam.getTitle());
            exam.setSubject(updatedExam.getSubject());
            exam.setDurationMinutes(updatedExam.getDurationMinutes());
            exam.setTotalMarks(updatedExam.getTotalMarks());
            exam.setDescription(updatedExam.getDescription());
            return examRepository.save(exam);
        }
        return null;
    }

    // DELETE - Remove an exam
    public void deleteExam(Long id) {
        examRepository.deleteById(id);
    }
}
