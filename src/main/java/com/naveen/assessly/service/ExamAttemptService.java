package com.naveen.assessly.service;

import java.util.List;

import com.naveen.assessly.entity.ExamAttempt;

public interface ExamAttemptService {

    ExamAttempt startExam(Long examId, Long userId);

    ExamAttempt getAttemptById(Long id);

    List<ExamAttempt> getAttemptsByUser(Long userId);

    List<ExamAttempt> getAttemptsByExam(Long examId);

    ExamAttempt submitExam(Long attemptId, int score);
}