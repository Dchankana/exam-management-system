# Online Exam Management System
## SE1020 - Object Oriented Programming Project

### Project Structure
```
exam-management/
├── pom.xml                          # Maven dependencies
├── database.sql                     # SQL script for phpMyAdmin
├── src/main/java/com/exammanagement/
│   ├── ExamManagementApplication.java   # Main class
│   ├── model/
│   │   ├── Student.java                 # Student entity
│   │   ├── Exam.java                    # Exam entity
│   │   └── Question.java               # Question entity
│   ├── repository/
│   │   ├── StudentRepository.java       # Student data access
│   │   ├── ExamRepository.java          # Exam data access
│   │   └── QuestionRepository.java      # Question data access
│   ├── service/
│   │   ├── StudentService.java          # Student business logic
│   │   ├── ExamService.java             # Exam business logic
│   │   └── QuestionService.java         # Question business logic
│   └── controller/
│       ├── HomeController.java          # Home page
│       ├── StudentController.java       # Student CRUD endpoints
│       └── ExamController.java          # Exam + Question CRUD endpoints
└── src/main/resources/
    ├── application.properties           # DB config
    └── templates/                       # HTML pages (Thymeleaf)
```

### Setup Instructions

#### Step 1: Create Database in phpMyAdmin
1. Open phpMyAdmin (http://localhost/phpmyadmin)
2. Click "SQL" tab at the top
3. Paste and run: `CREATE DATABASE exam_management;`
4. (Optional) Run the full `database.sql` file for sample data

#### Step 2: Open in IntelliJ IDEA
1. Open IntelliJ IDEA
2. File → Open → Select the `exam-management` folder
3. IntelliJ will detect it as a Maven project and download dependencies
4. Wait for indexing to complete

#### Step 3: Configure Database Password
- Open `src/main/resources/application.properties`
- If your MySQL has a password, update: `spring.datasource.password=YOUR_PASSWORD`
- Default is empty (no password) which works with default XAMPP/WAMP

#### Step 4: Run the Application
- Right-click `ExamManagementApplication.java` → Run
- OR use terminal: `./mvnw spring-boot:run`
- Open browser: http://localhost:8080

### OOP Concepts Used
- **Encapsulation**: Private fields with public getters/setters in all model classes
- **Inheritance**: JpaRepository extends base repository functionality
- **Polymorphism**: Method overriding (toString), interface implementations
- **Abstraction**: Service layer abstracts data access logic from controllers

### Pages / UIs
| Component 1 - Students | Component 2 - Exams & Questions |
|------------------------|-------------------------------|
| Student Registration   | Create Exam                   |
| Student Search         | Exam List                     |
| Student Edit/Update    | View Exam + Questions         |
| Student List (Admin)   | Edit Exam                     |
|                        | Add Question                  |
|                        | Edit Question                 |
|                        | Question Bank                 |

### Technologies
- Java 17, Spring Boot 3.2.5
- Spring Data JPA + MySQL
- Thymeleaf (template engine)
- Bootstrap 5.3 (CSS framework)
- Bootstrap Icons
