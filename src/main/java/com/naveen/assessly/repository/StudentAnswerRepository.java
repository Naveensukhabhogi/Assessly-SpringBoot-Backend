
package com.naveen.assessly.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.naveen.assessly.entity.StudentAnswer;

public interface StudentAnswerRepository
        extends JpaRepository<StudentAnswer, Long> {

    List<StudentAnswer> findByAttemptId(Long attemptId);

    boolean existsByAttemptIdAndQuestionId(
            Long attemptId,
            Long questionId
    );

    StudentAnswer findByAttemptIdAndQuestionId(
            Long attemptId,
            Long questionId
    );
}
