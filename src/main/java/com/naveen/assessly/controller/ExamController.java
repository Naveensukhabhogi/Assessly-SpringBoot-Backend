package com.naveen.assessly.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.naveen.assessly.entity.Exam;
import com.naveen.assessly.service.ExamService;

@RestController
@RequestMapping("/api")
public class ExamController {

    private final ExamService examService;

    public ExamController(ExamService examService) {
        this.examService = examService;
    }

    // =====================================================
    // ADMIN - CREATE EXAM
    // POST /api/admin/exams
    // =====================================================

    @PostMapping("/admin/exams")
    public ResponseEntity<Exam> createExam(
            @RequestBody Exam exam) {

        return ResponseEntity.ok(
                examService.createExam(exam)
        );
    }

    // =====================================================
    // ADMIN - GET ALL EXAMS
    // GET /api/admin/exams
    // =====================================================

    @GetMapping("/admin/exams")
    public ResponseEntity<List<Exam>> getAllExams() {

        return ResponseEntity.ok(
                examService.getAllExams()
        );
    }

    // =====================================================
    // ADMIN - GET EXAM BY ID
    // GET /api/admin/exams/{id}
    // =====================================================

    @GetMapping("/admin/exams/{id}")
    public ResponseEntity<Exam> getExamById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                examService.getExamById(id)
        );
    }

    // =====================================================
    // ADMIN - UPDATE EXAM
    // PUT /api/admin/exams/{id}
    // =====================================================

    @PutMapping("/admin/exams/{id}")
    public ResponseEntity<Exam> updateExam(
            @PathVariable Long id,
            @RequestBody Exam exam) {

        return ResponseEntity.ok(
                examService.updateExam(id, exam)
        );
    }

    // =====================================================
    // ADMIN - DELETE EXAM
    // DELETE /api/admin/exams/{id}
    // =====================================================

    @DeleteMapping("/admin/exams/{id}")
    public ResponseEntity<String> deleteExam(
            @PathVariable Long id) {

        examService.deleteExam(id);

        return ResponseEntity.ok(
                "Exam deleted successfully"
        );
    }

    // =====================================================
    // STUDENT - GET ACTIVE EXAMS
    // GET /api/exams/active
    // =====================================================

    @GetMapping("/exams/active")
    public ResponseEntity<List<Exam>> getActiveExams() {

        return ResponseEntity.ok(
                examService.getActiveExams()
        );
    }
}