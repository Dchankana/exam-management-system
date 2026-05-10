package com.exammanagement.repository;

import com.exammanagement.model.Exam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ExamRepository extends JpaRepository<Exam, Long> {
    List<Exam> findByTitleContainingIgnoreCase(String title);
    List<Exam> findBySubjectContainingIgnoreCase(String subject);
}
