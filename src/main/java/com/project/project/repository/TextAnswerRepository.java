package com.project.project.repository;

import com.project.project.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TextAnswerRepository extends JpaRepository<TextAnswer, Long> {

    Optional<TextAnswer> findByQuestionAndStudent(TextQuestion q, User s);

    List<TextAnswer> findByStudent(User student);



    List<TextAnswer> findByQuestion_Assignment_IdAndStudent_IdAndQuestion_Assignment_ActiveTrue(
            Long assignmentId,
            Long studentId
    );


    List<TextAnswer> findByQuestion_AssignmentAndStudent(
            Assignment assignment,
            User student
    );

    List<TextAnswer> findByQuestion_Assignment_Id(Long assignmentId);


}
