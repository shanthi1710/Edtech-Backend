package com.project.project.repository;

import com.project.project.entity.Assignment;
import com.project.project.entity.TextQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TextQuestionRepository extends JpaRepository<TextQuestion, Long> {

    List<TextQuestion> findByAssignment(Assignment assignment);

    List<TextQuestion> findByAssignmentAndActiveTrue(Assignment assignment);

    void deleteByAssignment(Assignment assignment);

    List<TextQuestion> findByAssignmentAndAssignment_ActiveTrue(Assignment assignment);

}
