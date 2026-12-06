package com.naveen.assessly.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.naveen.assessly.entity.Exam;
import com.naveen.assessly.repository.ExamRepository;

@Service
public class ExamServiceImpl implements ExamService {

    private final ExamRepository examRepository;

    public ExamServiceImpl(ExamRepository examRepository) {
        this.examRepository = examRepository;
    }

    @Override
    public Exam createExam(Exam exam) {
        return examRepository.save(exam);
    }

    @Override
    public List<Exam> getAllExams() {
        return examRepository.findAll();
    }

    @Override
    public Exam getExamById(Long id) {
        return examRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Exam not found with id: " + id));
    }

    @Override
    public Exam updateExam(Long id, Exam exam) {

        Exam existingExam = getExamById(id);

        existingExam.setTitle(exam.getTitle());
        existingExam.setDescription(exam.getDescription());
        existingExam.setDurationMinutes(exam.getDurationMinutes());
        existingExam.setTotalMarks(exam.getTotalMarks());
        existingExam.setActive(exam.isActive());

        return examRepository.save(existingExam);
    }

    @Override
    public void deleteExam(Long id) {

        Exam existingExam = getExamById(id);

        examRepository.delete(existingExam);
    }

    @Override
    public List<Exam> getActiveExams() {
        return examRepository.findByActiveTrue();
    }
}