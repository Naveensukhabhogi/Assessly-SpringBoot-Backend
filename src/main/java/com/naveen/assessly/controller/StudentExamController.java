package com.naveen.assessly.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.naveen.assessly.entity.Exam;
import com.naveen.assessly.repository.ExamRepository;

@RestController
@RequestMapping("/api/student/exams")
public class StudentExamController {

    private final ExamRepository examRepository;

    public StudentExamController(ExamRepository examRepository) {
        this.examRepository = examRepository;
    }

    // Get all active exams
    @GetMapping
    public ResponseEntity<List<Exam>> getActiveExams() {

        List<Exam> exams = examRepository.findAll()
                .stream()
                .filter(Exam::isActive)
                .toList();

        return ResponseEntity.ok(exams);
    }

    // Get exam details by ID
    @GetMapping("/{examId}")
    public ResponseEntity<?> getExamById(
            @PathVariable Long examId) {

        return examRepository.findById(examId)
                .filter(Exam::isActive)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}