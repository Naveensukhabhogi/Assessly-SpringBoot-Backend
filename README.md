
# Assessly - Online Exam & Assessment System

## Project Overview
Assessly is a Spring Boot-based Online Exam and Assessment System. It allows students to attend online exams, submit answers, and view their results. Administrators can manage exams and questions.

## Technologies Used
- Java 25
- Spring Boot 4.1.0
- Spring Security
- Spring Data JPA
- Hibernate
- MySQL 8
- JWT Authentication
- Maven
- Postman
- Eclipse IDE

## Key Features
- Student and Admin login
- JWT-based authentication
- Role-based authorization
- Create and manage exams
- Retrieve exam questions
- Start exam attempts
- Save student answers
- Automatic answer evaluation
- Automatic score calculation
- Exam submission
- Student result viewing
- Exam time-limit validation
- Attempt ownership validation
- Duplicate submission prevention
- Password protection

## Main API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | /api/users/login | User login |
| GET | /api/questions/exam/{examId} | Get exam questions |
| POST | /api/attempts/start | Start an exam |
| POST | /api/attempts/{attemptId}/answer | Save an answer |
| POST | /api/attempts/{attemptId}/submit | Submit an exam |
| GET | /api/attempts/{attemptId}/result | View exam result |

## Database
Database: MySQL

Database name: assessly_db

Main tables:
- users
- exam
- questions
- exam_attempts
- student_answers

## How to Run the Project

1. Clone or download the repository.
2. Open the project in Eclipse as a Maven project.
3. Create a MySQL database named `assessly_db`.
4. Configure your local database and JWT secret in `application.properties`.
5. Run the Spring Boot application.
6. The application runs on:

   http://localhost:8081

## Testing
APIs were tested using Postman with JWT Bearer Token authentication.

## Author
Naveen Sukhabhogi
