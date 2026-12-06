
package com.naveen.assessly.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.naveen.assessly.entity.ExamAttempt;
import com.naveen.assessly.entity.User;
import com.naveen.assessly.repository.UserRepository;
import com.naveen.assessly.service.ExamAttemptService;

@RestController
@RequestMapping("/api/student/results")
public class StudentResultController {

    private final ExamAttemptService examAttemptService;
    private final UserRepository userRepository;

    public StudentResultController(
            ExamAttemptService examAttemptService,
            UserRepository userRepository) {

        this.examAttemptService = examAttemptService;
        this.userRepository = userRepository;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<?> getStudentResults(
            @PathVariable Long userId,
            Authentication authentication) {

        // Get logged-in user using JWT email
        User loggedInUser = userRepository
                .findByEmail(authentication.getName())
                .orElse(null);

        // Check whether requested userId belongs to logged-in user
        if (loggedInUser == null ||
                !loggedInUser.getId().equals(userId)) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "message",
                            "You are not allowed to view these results."
                    ));
        }

        List<ExamAttempt> attempts =
                examAttemptService.getAttemptsByUser(userId);

        List<Map<String, Object>> results = attempts.stream()
                .map(attempt -> {

                    Map<String, Object> result = new HashMap<>();

                    result.put("id", attempt.getId());
                    result.put("score", attempt.getScore());
                    result.put("totalMarks", attempt.getTotalMarks());
                    result.put("completed", attempt.isCompleted());
                    result.put("startedAt", attempt.getStartedAt());
                    result.put("submittedAt", attempt.getSubmittedAt());

                    Map<String, Object> exam = new HashMap<>();

                    exam.put("id", attempt.getExam().getId());
                    exam.put("title", attempt.getExam().getTitle());
                    exam.put("description", attempt.getExam().getDescription());
                    exam.put("durationMinutes", attempt.getExam().getDurationMinutes());
                    exam.put("totalMarks", attempt.getExam().getTotalMarks());
                    exam.put("active", attempt.getExam().isActive());

                    result.put("exam", exam);

                    Map<String, Object> user = new HashMap<>();

                    user.put("id", attempt.getUser().getId());
                    user.put("fullName", attempt.getUser().getFullName());
                    user.put("email", attempt.getUser().getEmail());
                    user.put("role", attempt.getUser().getRole());

                    result.put("user", user);

                    return result;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(results);
    }
}
