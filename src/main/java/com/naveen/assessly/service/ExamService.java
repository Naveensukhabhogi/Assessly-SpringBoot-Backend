package com.naveen.assessly.service;

import java.util.List;

import com.naveen.assessly.entity.Exam;

public interface ExamService {

    Exam createExam(Exam exam);

    List<Exam> getAllExams();

    Exam getExamById(Long id);

    Exam updateExam(Long id, Exam exam);

    void deleteExam(Long id);

    List<Exam> getActiveExams();
}