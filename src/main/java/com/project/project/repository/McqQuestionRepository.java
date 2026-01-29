package com.project.project.repository;

import com.project.project.entity.McqQuestion;
import com.project.project.entity.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface McqQuestionRepository extends JpaRepository<McqQuestion, Long> {

    List<McqQuestion> findByAssignment(Assignment assignment);

    List<McqQuestion> findByAssignmentAndActiveTrue(Assignment assignment);

    void deleteByAssignment(Assignment assignment);

    List<McqQuestion> findByAssignmentAndAssignment_ActiveTrue(Assignment assignment);
}
