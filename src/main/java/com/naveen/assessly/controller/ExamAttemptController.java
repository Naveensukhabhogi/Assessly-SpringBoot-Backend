
package com.naveen.assessly.controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.naveen.assessly.dto.StudentAnswerResponse;
import com.naveen.assessly.entity.Exam;
import com.naveen.assessly.entity.ExamAttempt;
import com.naveen.assessly.entity.Question;
import com.naveen.assessly.entity.StudentAnswer;
import com.naveen.assessly.entity.User;
import com.naveen.assessly.repository.ExamAttemptRepository;
import com.naveen.assessly.repository.ExamRepository;
import com.naveen.assessly.repository.QuestionRepository;
import com.naveen.assessly.repository.StudentAnswerRepository;
import com.naveen.assessly.repository.UserRepository;

@RestController
@RequestMapping("/api/attempts")
public class ExamAttemptController {

    private final ExamAttemptRepository examAttemptRepository;
    private final ExamRepository examRepository;
    private final UserRepository userRepository;
    private final QuestionRepository questionRepository;
    private final StudentAnswerRepository studentAnswerRepository;

    public ExamAttemptController(
            ExamAttemptRepository examAttemptRepository,
            ExamRepository examRepository,
            UserRepository userRepository,
            QuestionRepository questionRepository,
            StudentAnswerRepository studentAnswerRepository) {

        this.examAttemptRepository = examAttemptRepository;
        this.examRepository = examRepository;
        this.userRepository = userRepository;
        this.questionRepository = questionRepository;
        this.studentAnswerRepository = studentAnswerRepository;
    }

    // CHECK LOGGED-IN USER

    private User getLoggedInUser(Authentication authentication) {

        if (authentication == null) {
            return null;
        }

        return userRepository.findByEmail(authentication.getName())
                .orElse(null);
    }

    // CHECK ATTEMPT OWNERSHIP

    private boolean isOwner(ExamAttempt attempt, User user) {

        return attempt != null
                && user != null
                && attempt.getUser() != null
                && attempt.getUser().getId().equals(user.getId());
    }

    // START EXAM

    @PostMapping("/start")
    public ResponseEntity<?> startExam(
            @RequestParam Long examId,
            @RequestParam Long userId,
            Authentication authentication) {

        User user = getLoggedInUser(authentication);

        if (user == null || !user.getId().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "message",
                            "You are not allowed to start an exam for this user."
                    ));
        }

        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));

        if (!exam.isActive()) {
            return ResponseEntity.badRequest().body("Exam is not active");
        }

        if (exam.getDurationMinutes() == null
                || exam.getDurationMinutes() <= 0) {

            return ResponseEntity.badRequest()
                    .body("Exam duration must be greater than zero");
        }

        ExamAttempt attempt = new ExamAttempt();

        attempt.setExam(exam);
        attempt.setUser(user);
        attempt.setScore(0);
        attempt.setTotalMarks(
                exam.getTotalMarks() != null ? exam.getTotalMarks() : 0);
        attempt.setStartedAt(LocalDateTime.now());
        attempt.setCompleted(false);

        ExamAttempt savedAttempt = examAttemptRepository.save(attempt);

        return ResponseEntity.ok(toAttemptResponse(savedAttempt));
    }

    // SAVE OR UPDATE ANSWER

    @PostMapping("/{attemptId}/answer")
    public ResponseEntity<?> submitAnswer(
            @PathVariable Long attemptId,
            @RequestParam Long questionId,
            @RequestParam String selectedAnswer,
            Authentication authentication) {

        User user = getLoggedInUser(authentication);

        ExamAttempt attempt = examAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new RuntimeException("Attempt not found"));

        if (!isOwner(attempt, user)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Access denied."));
        }

        if (selectedAnswer == null || selectedAnswer.trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("Please select an answer.");
        }

        selectedAnswer = selectedAnswer.trim();

        if (attempt.isCompleted()) {
            return ResponseEntity.badRequest()
                    .body("Exam is already submitted.");
        }

        if (isTimeExpired(attempt)) {
            return ResponseEntity.badRequest()
                    .body("Exam time has expired. Please submit your exam.");
        }

        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found"));

        if (question.getExam() == null
                || !question.getExam().getId()
                        .equals(attempt.getExam().getId())) {

            return ResponseEntity.badRequest()
                    .body("This question does not belong to this exam.");
        }

        String selectedOption = selectedAnswer;

        if (selectedAnswer.equalsIgnoreCase("A")) {
            selectedOption = question.getOptionA();
        } else if (selectedAnswer.equalsIgnoreCase("B")) {
            selectedOption = question.getOptionB();
        } else if (selectedAnswer.equalsIgnoreCase("C")) {
            selectedOption = question.getOptionC();
        } else if (selectedAnswer.equalsIgnoreCase("D")) {
            selectedOption = question.getOptionD();
        }

        String correctAnswer = question.getCorrectAnswer();

        boolean correct = correctAnswer != null
                && (correctAnswer.equalsIgnoreCase(selectedAnswer)
                || (selectedOption != null
                && correctAnswer.equalsIgnoreCase(selectedOption)));

        StudentAnswer answer =
                studentAnswerRepository.findByAttemptIdAndQuestionId(
                        attemptId, questionId);

        if (answer == null) {
            answer = new StudentAnswer();
            answer.setAttempt(attempt);
            answer.setQuestion(question);
        }

        answer.setSelectedAnswer(selectedAnswer);
        answer.setCorrect(correct);
        answer.setMarksObtained(correct ? question.getMarks() : 0);

        StudentAnswer savedAnswer =
                studentAnswerRepository.save(answer);

        StudentAnswerResponse response = new StudentAnswerResponse(
                savedAnswer.getId(),
                savedAnswer.getAttempt().getId(),
                savedAnswer.getQuestion().getId(),
                savedAnswer.getQuestion().getQuestionText(),
                savedAnswer.getSelectedAnswer()
        );

        return ResponseEntity.ok(response);
    }

    // SUBMIT EXAM

    @PostMapping("/{attemptId}/submit")
    public ResponseEntity<?> submitExam(
            @PathVariable Long attemptId,
            Authentication authentication) {

        User user = getLoggedInUser(authentication);

        ExamAttempt attempt = examAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new RuntimeException("Attempt not found"));

        if (!isOwner(attempt, user)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Access denied."));
        }

        if (attempt.isCompleted()) {
            return ResponseEntity.badRequest()
                    .body("Exam is already submitted.");
        }

        List<StudentAnswer> answers =
                studentAnswerRepository.findByAttemptId(attemptId);

        double earnedMarks = 0;

        for (StudentAnswer answer : answers) {
            earnedMarks += answer.getMarksObtained();
        }

        List<Question> questions =
                questionRepository.findByExamId(attempt.getExam().getId());

        double questionTotalMarks = 0;

        for (Question question : questions) {
            questionTotalMarks += question.getMarks();
        }

        int finalScore = 0;

        if (questionTotalMarks > 0) {
            finalScore = (int) Math.round(
                    (earnedMarks * attempt.getTotalMarks())
                            / questionTotalMarks);
        }

        attempt.setScore(finalScore);
        attempt.setSubmittedAt(LocalDateTime.now());
        attempt.setCompleted(true);

        ExamAttempt savedAttempt = examAttemptRepository.save(attempt);

        return ResponseEntity.ok(toAttemptResponse(savedAttempt));
    }

    // GET ATTEMPT ANSWERS

    @GetMapping("/{attemptId}/answers")
    public ResponseEntity<?> getAttemptAnswers(
            @PathVariable Long attemptId,
            Authentication authentication) {

        User user = getLoggedInUser(authentication);

        ExamAttempt attempt = examAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new RuntimeException("Attempt not found"));

        if (!isOwner(attempt, user)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Access denied."));
        }

        List<StudentAnswer> answers =
                studentAnswerRepository.findByAttemptId(attemptId);

        List<StudentAnswerResponse> response = new ArrayList<>();

        for (StudentAnswer answer : answers) {
            response.add(toAnswerResponse(answer));
        }

        return ResponseEntity.ok(response);
    }

    // GET ATTEMPT

    @GetMapping("/{attemptId}")
    public ResponseEntity<?> getAttempt(
            @PathVariable Long attemptId,
            Authentication authentication) {

        User user = getLoggedInUser(authentication);

        ExamAttempt attempt = examAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new RuntimeException("Attempt not found"));

        if (!isOwner(attempt, user)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Access denied."));
        }

        return ResponseEntity.ok(toAttemptResponse(attempt));
    }

    // GET USER ATTEMPTS

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserAttempts(
            @PathVariable Long userId,
            Authentication authentication) {

        User user = getLoggedInUser(authentication);

        if (user == null || !user.getId().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Access denied."));
        }

        List<ExamAttempt> attempts =
                examAttemptRepository.findByUserId(userId);

        List<Map<String, Object>> response = new ArrayList<>();

        for (ExamAttempt attempt : attempts) {
            response.add(toAttemptResponse(attempt));
        }

        return ResponseEntity.ok(response);
    }

    // GET EXAM RESULT

    @GetMapping("/{attemptId}/result")
    public ResponseEntity<?> getResult(
            @PathVariable Long attemptId,
            Authentication authentication) {

        User user = getLoggedInUser(authentication);

        ExamAttempt attempt = examAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new RuntimeException("Attempt not found"));

        if (!isOwner(attempt, user)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Access denied."));
        }

        if (!attempt.isCompleted()) {
            return ResponseEntity.badRequest()
                    .body("Exam is not submitted yet.");
        }

        List<StudentAnswer> answers =
                studentAnswerRepository.findByAttemptId(attemptId);

        int correctAnswers = 0;
        int wrongAnswers = 0;

        for (StudentAnswer answer : answers) {
            if (answer.isCorrect()) {
                correctAnswers++;
            } else {
                wrongAnswers++;
            }
        }

        List<Question> questions =
                questionRepository.findByExamId(attempt.getExam().getId());

        int totalQuestions = questions.size();

        double percentage = 0;

        if (attempt.getTotalMarks() > 0) {
            percentage = (attempt.getScore() * 100.0)
                    / attempt.getTotalMarks();
        }

        Map<String, Object> result = new HashMap<>();

        result.put("attemptId", attempt.getId());
        result.put("studentName", attempt.getUser().getFullName());
        result.put("examTitle", attempt.getExam().getTitle());
        result.put("totalQuestions", totalQuestions);
        result.put("answeredQuestions", answers.size());
        result.put("correctAnswers", correctAnswers);
        result.put("wrongAnswers", wrongAnswers);
        result.put("unansweredQuestions",
                Math.max(0, totalQuestions - answers.size()));
        result.put("score", attempt.getScore());
        result.put("totalMarks", attempt.getTotalMarks());
        result.put("percentage", percentage);
        result.put("completed", attempt.isCompleted());
        result.put("submittedAt", attempt.getSubmittedAt());

        return ResponseEntity.ok(result);
    }

    // ADMIN - GET ALL STUDENT EXAM ATTEMPTS

    @GetMapping("/admin/all")
    public ResponseEntity<?> getAllAttempts() {

        List<ExamAttempt> attempts = examAttemptRepository.findAll();

        List<Map<String, Object>> response = new ArrayList<>();

        for (ExamAttempt attempt : attempts) {
            response.add(toAttemptResponse(attempt));
        }

        return ResponseEntity.ok(response);
    }

    // SAFE ATTEMPT RESPONSE

    private Map<String, Object> toAttemptResponse(ExamAttempt attempt) {

        Map<String, Object> response = new HashMap<>();

        response.put("id", attempt.getId());
        response.put("completed", attempt.isCompleted());
        response.put("score", attempt.getScore());
        response.put("totalMarks", attempt.getTotalMarks());
        response.put("startedAt", attempt.getStartedAt());
        response.put("submittedAt", attempt.getSubmittedAt());
        response.put("exam", toExamResponse(attempt.getExam()));
        response.put("user", toUserResponse(attempt.getUser()));

        return response;
    }

    // SAFE EXAM RESPONSE

    private Map<String, Object> toExamResponse(Exam exam) {

        Map<String, Object> response = new HashMap<>();

        response.put("id", exam.getId());
        response.put("title", exam.getTitle());
        response.put("description", exam.getDescription());
        response.put("durationMinutes", exam.getDurationMinutes());
        response.put("totalMarks", exam.getTotalMarks());
        response.put("active", exam.isActive());

        return response;
    }

    // SAFE USER RESPONSE

    private Map<String, Object> toUserResponse(User user) {

        Map<String, Object> response = new HashMap<>();

        response.put("id", user.getId());
        response.put("fullName", user.getFullName());
        response.put("email", user.getEmail());
        response.put("role", user.getRole());

        return response;
    }

    // SAFE STUDENT ANSWER RESPONSE

    private StudentAnswerResponse toAnswerResponse(StudentAnswer answer) {

        return new StudentAnswerResponse(
                answer.getId(),
                answer.getAttempt().getId(),
                answer.getQuestion().getId(),
                answer.getQuestion().getQuestionText(),
                answer.getSelectedAnswer()
        );
    }

    // CHECK SERVER-SIDE EXAM TIME

    private boolean isTimeExpired(ExamAttempt attempt) {

        if (attempt.getStartedAt() == null
                || attempt.getExam().getDurationMinutes() == null) {

            return false;
        }

        LocalDateTime expiryTime = attempt.getStartedAt()
                .plusMinutes(attempt.getExam().getDurationMinutes());

        return !LocalDateTime.now().isBefore(expiryTime);
    }
}
