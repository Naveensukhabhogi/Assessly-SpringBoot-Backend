package com.naveen.assessly.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.naveen.assessly.dto.QuestionResponse;
import com.naveen.assessly.entity.Question;
import com.naveen.assessly.service.QuestionService;

@RestController
@RequestMapping("/api/student/questions")
public class StudentQuestionController {

    private final QuestionService questionService;

    public StudentQuestionController(
            QuestionService questionService) {

        this.questionService = questionService;
    }

    // Get Questions For Student

    @GetMapping("/exam/{examId}")
    public ResponseEntity<List<QuestionResponse>> getQuestions(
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