package com.naveen.assessly.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.naveen.assessly.entity.Question;
import com.naveen.assessly.entity.Exam;
import com.naveen.assessly.repository.QuestionRepository;
import com.naveen.assessly.repository.ExamRepository;

@Service
public class QuestionServiceImpl implements QuestionService {

    private final QuestionRepository questionRepository;
    private final ExamRepository examRepository;

    public QuestionServiceImpl(
            QuestionRepository questionRepository,
            ExamRepository examRepository) {

        this.questionRepository = questionRepository;
        this.examRepository = examRepository;
    }

    @Override
    public Question createQuestion(Question question) {

        Long examId = question.getExam().getId();

        Exam exam = examRepository.findById(examId)
                .orElseThrow(() ->
                        new RuntimeException("Exam not found"));

        question.setExam(exam);

        return questionRepository.save(question);
    }

    @Override
    public List<Question> getQuestionsByExam(Long examId) {

        return questionRepository.findByExamId(examId);
    }

    @Override
    public Question getQuestionById(Long id) {

        return questionRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Question not found"));
    }

    @Override
    public Question updateQuestion(
            Long id,
            Question question) {

        Question existingQuestion =
                questionRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Question not found"));

        existingQuestion.setQuestionText(
                question.getQuestionText());

        existingQuestion.setOptionA(
                question.getOptionA());

        existingQuestion.setOptionB(
                question.getOptionB());

        existingQuestion.setOptionC(
                question.getOptionC());

        existingQuestion.setOptionD(
                question.getOptionD());

        existingQuestion.setCorrectAnswer(
                question.getCorrectAnswer());

        existingQuestion.setMarks(
                question.getMarks());

        return questionRepository.save(existingQuestion);
    }

    @Override
    public void deleteQuestion(Long id) {

        Question question =
                questionRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Question not found"));

        questionRepository.delete(question);
    }
}