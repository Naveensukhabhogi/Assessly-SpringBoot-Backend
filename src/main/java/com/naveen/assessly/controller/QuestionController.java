package com.naveen.assessly.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.naveen.assessly.dto.QuestionResponse;
import com.naveen.assessly.entity.Question;
import com.naveen.assessly.service.QuestionService;

@RestController
@RequestMapping("/api/questions")
@CrossOrigin(origins = {
        "http://localhost:5173",
        "http://localhost:5174",
        "http://localhost:5175"
})
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    // =========================
    // ADMIN - CREATE QUESTION
    // =========================

    @PostMapping
    public ResponseEntity<Question> createQuestion(
            @RequestBody Question question) {

        return ResponseEntity.ok(
                questionService.createQuestion(question)
        );
    }

    // =========================
    // ADMIN - GET QUESTIONS
    // =========================

    @GetMapping("/admin/exam/{examId}")
    public ResponseEntity<List<Question>> getQuestionsByExam(
            @PathVariable Long examId) {

        return ResponseEntity.ok(
                questionService.getQuestionsByExam(examId)
        );
    }

    // =========================
    // ADMIN - GET QUESTION
    // =========================

    @GetMapping("/admin/{id}")
    public ResponseEntity<Question> getQuestionById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                questionService.getQuestionById(id)
        );
    }

    // =========================
    // ADMIN - UPDATE QUESTION
    // =========================

    @PutMapping("/admin/{id}")
    public ResponseEntity<Question> updateQuestion(
            @PathVariable Long id,
            @RequestBody Question question) {

        return ResponseEntity.ok(
                questionService.updateQuestion(id, question)
        );
    }

    // =========================
    // ADMIN - DELETE QUESTION
    // =========================

    @DeleteMapping("/admin/{id}")
    public ResponseEntity<String> deleteQuestion(
            @PathVariable Long id) {

        questionService.deleteQuestion(id);

        return ResponseEntity.ok(
                "Question deleted successfully"
        );
    }

    // =========================
    // STUDENT - GET QUESTIONS
    // =========================

    @GetMapping("/exam/{examId}")
    public ResponseEntity<List<QuestionResponse>> getStudentQuestions(
            @PathVariable Long examId) {

        List<Question> questions =
                questionService.getQuestionsByExam(examId);

        List<QuestionResponse> response =
                questions.stream()
                        .map(QuestionResponse::new)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }
}