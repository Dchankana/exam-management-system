package com.exammanagement.service;

import com.exammanagement.model.Student;
import com.exammanagement.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    // CREATE - Register a new student
    public Student registerStudent(Student student) {
        return studentRepository.save(student);
    }

    // READ - Get all students
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    // READ - Find student by database ID
    public Optional<Student> getStudentById(Long id) {
        return studentRepository.findById(id);
    }

    // READ - Find student by Student ID
    public Optional<Student> getStudentByStudentId(String studentId) {
        return studentRepository.findByStudentId(studentId);
    }

    // READ - Search students by name
    public List<Student> searchStudentsByName(String name) {
        return studentRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(name, name);
    }

    // READ - Search students by Student ID
    public List<Student> searchStudentsByStudentId(String studentId) {
        return studentRepository.findByStudentIdContainingIgnoreCase(studentId);
    }

    // UPDATE - Update student details
    public Student updateStudent(Long id, Student updatedStudent) {
        Optional<Student> existingStudent = studentRepository.findById(id);
        if (existingStudent.isPresent()) {
            Student student = existingStudent.get();
            student.setFirstName(updatedStudent.getFirstName());
            student.setLastName(updatedStudent.getLastName());
            student.setEmail(updatedStudent.getEmail());
            student.setProgram(updatedStudent.getProgram());
            student.setYear(updatedStudent.getYear());
            student.setPhone(updatedStudent.getPhone());
            return studentRepository.save(student);
        }
        return null;
    }

    // DELETE - Remove a student
    public void deleteStudent(Long id) {
        studentRepository.deleteById(id);
    }

    // Check if student ID already exists
    public boolean studentIdExists(String studentId) {
        return studentRepository.existsByStudentId(studentId);
    }

    // Check if email already exists
    public boolean emailExists(String email) {
        return studentRepository.existsByEmail(email);
    }

    /**
     * True if the email is used by another student record (not the given id).
     */
    public boolean emailInUseByAnotherStudent(String email, Long currentStudentDbId) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return studentRepository.findByEmail(email.trim())
                .map(s -> !s.getId().equals(currentStudentDbId))
                .orElse(false);
    }
}
