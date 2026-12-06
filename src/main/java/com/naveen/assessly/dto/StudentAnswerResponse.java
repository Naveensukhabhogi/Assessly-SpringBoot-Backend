
package com.naveen.assessly.dto;

public class StudentAnswerResponse {

    private Long id;
    private Long attemptId;
    private Long questionId;
    private String questionText;
    private String selectedAnswer;

    public StudentAnswerResponse(
            Long id,
            Long attemptId,
            Long questionId,
            String questionText,
            String selectedAnswer) {

        this.id = id;
        this.attemptId = attemptId;
        this.questionId = questionId;
        this.questionText = questionText;
        this.selectedAnswer = selectedAnswer;
    }

    public Long getId() {
        return id;
    }

    public Long getAttemptId() {
        return attemptId;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public String getQuestionText() {
        return questionText;
    }

    public String getSelectedAnswer() {
        return selectedAnswer;
    }
}
