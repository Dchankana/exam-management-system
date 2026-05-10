package com.exammanagement.service;

import com.exammanagement.model.Question;
import com.exammanagement.repository.QuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class QuestionService {

    @Autowired
    private QuestionRepository questionRepository;

    // CREATE - Add a new question
    public Question createQuestion(Question question) {
        return questionRepository.save(question);
    }

    // READ - Get all questions
    public List<Question> getAllQuestions() {
        return questionRepository.findAll();
    }

    // READ - Get question by ID
    public Optional<Question> getQuestionById(Long id) {
        return questionRepository.findById(id);
    }

    // READ - Get questions by exam ID
    public List<Question> getQuestionsByExamId(Long examId) {
        return questionRepository.findByExamId(examId);
    }

    // UPDATE - Update a question
    public Question updateQuestion(Long id, Question updatedQuestion) {
        Optional<Question> existingQuestion = questionRepository.findById(id);
        if (existingQuestion.isPresent()) {
            Question question = existingQuestion.get();
            question.setQuestionText(updatedQuestion.getQuestionText());
            question.setOptionA(updatedQuestion.getOptionA());
            question.setOptionB(updatedQuestion.getOptionB());
            question.setOptionC(updatedQuestion.getOptionC());
            question.setOptionD(updatedQuestion.getOptionD());
            question.setCorrectAnswer(updatedQuestion.getCorrectAnswer());
            question.setMarks(updatedQuestion.getMarks());
            return questionRepository.save(question);
        }
        return null;
    }

    // DELETE - Remove a question
    public void deleteQuestion(Long id) {
        questionRepository.deleteById(id);
    }
}
