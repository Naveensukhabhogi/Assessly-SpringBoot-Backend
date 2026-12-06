package com.naveen.assessly.repository;

import com.naveen.assessly.entity.ExamAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExamAttemptRepository
        extends JpaRepository<ExamAttempt, Long> {

    List<ExamAttempt> findByUserId(Long userId);

    List<ExamAttempt> findByExamId(Long examId);

    // =====================================================
    // CHECK IF STUDENT ALREADY HAS AN ATTEMPT FOR AN EXAM
    // =====================================================

    Optional<ExamAttempt> findByUserIdAndExamId(
            Long userId,
            Long examId
    );
}