package com.naveen.assessly.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.naveen.assessly.entity.Exam;

public interface ExamRepository extends JpaRepository<Exam, Long> {

    List<Exam> findByActiveTrue();
}