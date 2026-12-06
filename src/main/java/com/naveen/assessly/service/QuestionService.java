package com.naveen.assessly.service;

import java.util.List;

import com.naveen.assessly.entity.Question;

public interface QuestionService {

    Question createQuestion(Question question);

    List<Question> getQuestionsByExam(Long examId);

    Question getQuestionById(Long id);

    Question updateQuestion(Long id, Question question);

    void deleteQuestion(Long id);
}