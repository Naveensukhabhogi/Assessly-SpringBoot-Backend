package com.naveen.assessly.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.naveen.assessly.entity.Role;
import com.naveen.assessly.repository.ExamAttemptRepository;
import com.naveen.assessly.repository.ExamRepository;
import com.naveen.assessly.repository.QuestionRepository;
import com.naveen.assessly.repository.UserRepository;

@RestController
@RequestMapping("/api/admin/dashboard")
public class DashboardController {

    private final UserRepository userRepository;
    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;
    private final ExamAttemptRepository examAttemptRepository;

    public DashboardController(
            UserRepository userRepository,
            ExamRepository examRepository,
            QuestionRepository questionRepository,
            ExamAttemptRepository examAttemptRepository) {

        this.userRepository = userRepository;
        this.examRepository = examRepository;
        this.questionRepository = questionRepository;
        this.examAttemptRepository = examAttemptRepository;
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {

        Map<String, Object> stats = new HashMap<>();

        stats.put("totalUsers", userRepository.count());

        stats.put("totalStudents",
                userRepository.countByRole(Role.STUDENT));

        stats.put("totalAdmins",
                userRepository.countByRole(Role.ADMIN));

        stats.put("totalExams", examRepository.count());

        stats.put("totalQuestions", questionRepository.count());

        stats.put("totalAttempts", examAttemptRepository.count());

        return ResponseEntity.ok(stats);
    }
}