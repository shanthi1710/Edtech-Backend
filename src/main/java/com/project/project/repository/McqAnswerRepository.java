package com.project.project.repository;

import com.project.project.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface McqAnswerRepository extends JpaRepository<McqAnswer, Long> {

    Optional<McqAnswer> findByQuestionAndStudent(McqQuestion q, User s);

    List<McqAnswer> findByStudent(User student);

    List<McqAnswer> findByQuestion_AssignmentAndStudent(
            Assignment assignment,
            User student
    );

    List<McqAnswer> findByQuestion_Assignment_Id(Long assignmentId);



}
