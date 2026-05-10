-- =============================================
-- Run this SQL in phpMyAdmin to create the database
-- Spring Boot will auto-create the tables
-- =============================================

CREATE DATABASE IF NOT EXISTS exam_management;
USE exam_management;

-- NOTE: You do NOT need to create tables manually.
-- Spring Boot JPA with ddl-auto=update will create them automatically.
-- But if you want to create them manually, here they are:

CREATE TABLE IF NOT EXISTS students (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id VARCHAR(255) NOT NULL UNIQUE,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    program VARCHAR(255) NOT NULL,
    year INT DEFAULT 1,
    phone VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS exams (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    subject VARCHAR(255) NOT NULL,
    duration_minutes INT NOT NULL,
    total_marks INT NOT NULL,
    description TEXT
);

CREATE TABLE IF NOT EXISTS questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_text TEXT NOT NULL,
    option_a VARCHAR(255) NOT NULL,
    option_b VARCHAR(255) NOT NULL,
    option_c VARCHAR(255),
    option_d VARCHAR(255),
    correct_answer VARCHAR(255) NOT NULL,
    marks INT DEFAULT 1,
    exam_id BIGINT,
    FOREIGN KEY (exam_id) REFERENCES exams(id) ON DELETE CASCADE
);

-- =============================================
-- Sample Data for Demonstration
-- =============================================

INSERT INTO students (student_id, first_name, last_name, email, program, year, phone) VALUES
('STU001', 'Kasun', 'Perera', 'kasun@email.com', 'Software Engineering', 2, '+94 77 123 4567'),
('STU002', 'Nimali', 'Fernando', 'nimali@email.com', 'Computer Science', 3, '+94 71 234 5678'),
('STU003', 'Amal', 'Silva', 'amal@email.com', 'Information Technology', 1, '+94 76 345 6789');

INSERT INTO exams (title, subject, duration_minutes, total_marks, description) VALUES
('Java OOP Midterm', 'Object Oriented Programming', 60, 100, 'Midterm exam covering OOP concepts in Java'),
('Data Structures Quiz', 'Data Structures & Algorithms', 30, 50, 'Quick quiz on arrays, linked lists, and trees');

INSERT INTO questions (question_text, option_a, option_b, option_c, option_d, correct_answer, marks, exam_id) VALUES
('Which keyword is used to create a class in Java?', 'class', 'Class', 'create', 'new', 'A', 5, 1),
('What is encapsulation?', 'Hiding data', 'Inheriting data', 'Deleting data', 'Copying data', 'A', 5, 1),
('Which OOP concept allows a child class to use parent class methods?', 'Encapsulation', 'Polymorphism', 'Inheritance', 'Abstraction', 'C', 5, 1),
('What is the time complexity of accessing an array element by index?', 'O(n)', 'O(1)', 'O(log n)', 'O(n^2)', 'B', 5, 2),
('Which data structure uses FIFO principle?', 'Stack', 'Queue', 'Array', 'Tree', 'B', 5, 2);
