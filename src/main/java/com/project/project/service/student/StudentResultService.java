package com.project.project.service.student;

import com.project.project.entity.*;
import com.project.project.io.AssignmentResultResponse;
import com.project.project.repository.*;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional()
public class StudentResultService {

    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    private final McqAnswerRepository mcqAnswerRepository;
    private final TextAnswerRepository textAnswerRepository;
    private final McqQuestionRepository mcqQuestionRepository;
    private final TextQuestionRepository textQuestionRepository;
    private final StudentClassRepository studentClassRepository;


    public AssignmentResultResponse getResult(
            Long assignmentId,
            String studentEmail
    ) {

        User student = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        if (student.getRole() != Role.STUDENT)
            throw new RuntimeException("Not a student");

        if (!student.isEnabled())
            throw new RuntimeException("Student account is deactivated");


        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        if (!assignment.isActive())
            throw new RuntimeException("Assignment has been removed");

        // Student must belong to this assignment's class
        SchoolClass schoolClass = assignment.getSchoolClass();

        studentClassRepository
                .findByStudentAndSchoolClassAndActiveTrue(student, schoolClass)
                .orElseThrow(() -> new RuntimeException("You are not assigned to this class"));

        int total = 0;
        int obtained = 0;

        // count total marks
        if (assignment.getType() == AssignmentType.MCQ) {
            total = mcqQuestionRepository
                    .findByAssignment(assignment)
                    .stream()
                    .mapToInt(McqQuestion::getMarks)
                    .sum();
        }

        if (assignment.getType() == AssignmentType.TEXT) {
            total = textQuestionRepository
                    .findByAssignment(assignment)
                    .stream()
                    .mapToInt(TextQuestion::getMarks)
                    .sum();
        }

        //count obtained marks

        // MCQ
        List<McqAnswer> mcqAnswers =
                mcqAnswerRepository.findByQuestion_AssignmentAndStudent(assignment, student);

        for (McqAnswer a : mcqAnswers) {
            obtained += a.getMarksObtained();
        }

        // TEXT (only evaluated)
        List<TextAnswer> textAnswers =
                textAnswerRepository.findByQuestion_AssignmentAndStudent(assignment, student);

        for (TextAnswer a : textAnswers) {
            if (a.isEvaluated()) {
                obtained += a.getMarksObtained();
            }
        }


        if (mcqAnswers.isEmpty() && textAnswers.isEmpty()) {
            throw new RuntimeException("You have not submitted this assignment");
        }

        return new AssignmentResultResponse(
                assignmentId,
                total,
                obtained
        );
    }


}
