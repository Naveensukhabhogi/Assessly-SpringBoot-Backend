package com.naveen.assessly.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.naveen.assessly.entity.Exam;
import com.naveen.assessly.entity.ExamAttempt;
import com.naveen.assessly.entity.User;
import com.naveen.assessly.repository.ExamAttemptRepository;
import com.naveen.assessly.repository.ExamRepository;
import com.naveen.assessly.repository.UserRepository;

@Service
public class ExamAttemptServiceImpl implements ExamAttemptService {

    private final ExamAttemptRepository examAttemptRepository;
    private final ExamRepository examRepository;
    private final UserRepository userRepository;

    public ExamAttemptServiceImpl(
            ExamAttemptRepository examAttemptRepository,
            ExamRepository examRepository,
            UserRepository userRepository) {

        this.examAttemptRepository = examAttemptRepository;
        this.examRepository = examRepository;
        this.userRepository = userRepository;
    }

    // =====================================================
    // START EXAM
    // =====================================================

    @Override
    public ExamAttempt startExam(Long examId, Long userId) {

        // -------------------------------------------------
        // 1. FIND EXAM
        // -------------------------------------------------

        Exam exam = examRepository.findById(examId)
                .orElseThrow(() ->
                        new RuntimeException("Exam not found"));

        // -------------------------------------------------
        // 2. FIND USER
        // -------------------------------------------------

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        // -------------------------------------------------
        // 3. CHECK EXAM ACTIVE
        // -------------------------------------------------

        if (!exam.isActive()) {

            throw new RuntimeException(
                    "Exam is not active"
            );
        }

        // -------------------------------------------------
        // 4. CHECK DUPLICATE ATTEMPT
        // -------------------------------------------------

        examAttemptRepository
                .findByUserIdAndExamId(userId, examId)
                .ifPresent(existingAttempt -> {

                    if (existingAttempt.isCompleted()) {

                        throw new RuntimeException(
                                "You have already completed this exam"
                        );

                    } else {

                        throw new RuntimeException(
                                "You already have an active attempt for this exam"
                        );
                    }
                });

        // -------------------------------------------------
        // 5. CREATE NEW ATTEMPT
        // -------------------------------------------------

        ExamAttempt attempt = new ExamAttempt();

        attempt.setExam(exam);

        attempt.setUser(user);

        attempt.setScore(0);

        attempt.setTotalMarks(
                exam.getTotalMarks()
        );

        attempt.setStartedAt(
                LocalDateTime.now()
        );

        attempt.setCompleted(false);

        // -------------------------------------------------
        // 6. SAVE ATTEMPT
        // -------------------------------------------------

        return examAttemptRepository.save(attempt);
    }


    // =====================================================
    // GET ATTEMPT BY ID
    // =====================================================

    @Override
    public ExamAttempt getAttemptById(Long id) {

        return examAttemptRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Exam attempt not found"
                        ));
    }


    // =====================================================
    // GET ATTEMPTS BY USER
    // =====================================================

    @Override
    public List<ExamAttempt> getAttemptsByUser(
            Long userId) {

        return examAttemptRepository.findByUserId(
                userId
        );
    }


    // =====================================================
    // GET ATTEMPTS BY EXAM
    // =====================================================

    @Override
    public List<ExamAttempt> getAttemptsByExam(
            Long examId) {

        return examAttemptRepository.findByExamId(
                examId
        );
    }


    // =====================================================
    // SUBMIT EXAM
    // =====================================================

    @Override
    public ExamAttempt submitExam(
            Long attemptId,
            int score) {

        ExamAttempt attempt =
                examAttemptRepository.findById(attemptId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Exam attempt not found"
                        ));

        // -------------------------------------------------
        // PREVENT SECOND SUBMISSION
        // -------------------------------------------------

        if (attempt.isCompleted()) {

            throw new RuntimeException(
                    "Exam already submitted"
            );
        }

        // -------------------------------------------------
        // SAVE SCORE
        // -------------------------------------------------

        attempt.setScore(score);

        attempt.setCompleted(true);

        attempt.setSubmittedAt(
                LocalDateTime.now()
        );

        return examAttemptRepository.save(
                attempt
        );
    }
}