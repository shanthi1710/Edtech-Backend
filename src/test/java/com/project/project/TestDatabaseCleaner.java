package com.project.project;

import com.project.project.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;


@Component
@Profile("test")
@RequiredArgsConstructor
public class TestDatabaseCleaner {

    private final McqAnswerRepository mcqAnswerRepository;
    private final TextAnswerRepository textAnswerRepository;

    private final McqQuestionRepository mcqQuestionRepository;
    private final TextQuestionRepository textQuestionRepository;

    private final StudentClassRepository studentClassRepository;
    private final ClassTeacherRepository classTeacherRepository;

    private final AssignmentRepository assignmentRepository;
    private final SchoolClassRepository classRepository;

    private final PasswordResetOtpRepository passwordResetOtpRepository;
    private final UserRepository userRepository;

    @Transactional
    public void clear() {

        // Level 1 – Answers
        mcqAnswerRepository.deleteAll();
        textAnswerRepository.deleteAll();

        // Level 2 – Questions
        mcqQuestionRepository.deleteAll();
        textQuestionRepository.deleteAll();

        // Level 3 – Password tokens
        passwordResetOtpRepository.deleteAll();

        // Level 4 – Class mappings
        studentClassRepository.deleteAll();
        classTeacherRepository.deleteAll();

        // Level 5 – Assignments
        assignmentRepository.deleteAll();

        // Level 6 – Classes
        classRepository.deleteAll();

        // Level 7 – Users
        userRepository.deleteAll();
    }
}

