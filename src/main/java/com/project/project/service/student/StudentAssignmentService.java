package com.project.project.service.student;

import com.project.project.entity.*;
import com.project.project.io.*;
import com.project.project.repository.*;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
@RequiredArgsConstructor
public class StudentAssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    private final TextQuestionRepository textQuestionRepository;
    private final TextAnswerRepository textAnswerRepository;
    private final McqQuestionRepository mcqQuestionRepository;
    private final McqAnswerRepository mcqAnswerRepository;
    private final StudentClassRepository studentClassRepository;

    // TEXT SUBMISSION
    public void submitTextAssignment(
            SubmitTextAssignmentRequest request,
            String studentEmail
    ) {

        User student = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        if (student.getRole() != Role.STUDENT)
            throw new RuntimeException("Not a student");

        if (!student.isEnabled())
            throw new RuntimeException("Student account is deactivated");


        Assignment assignment = assignmentRepository.findById(request.getAssignmentId())
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        if (!assignment.isActive())
            throw new RuntimeException("Assignment is removed");

        if (assignment.getType() != AssignmentType.TEXT)
            throw new RuntimeException("Not a TEXT assignment");


        SchoolClass schoolClass = assignment.getSchoolClass();

        StudentClass studentClass = studentClassRepository
                .findByStudentAndSchoolClassAndActiveTrue(student, schoolClass)
                .orElseThrow(() -> new RuntimeException("You are not assigned to this class"));


        if (!textAnswerRepository
                .findByQuestion_AssignmentAndStudent(assignment, student)
                .isEmpty()) {
            throw new RuntimeException("You have already submitted this assignment");
        }


        for (SubmitTextAssignmentRequest.TextAnswerItem item : request.getAnswers()) {

            TextQuestion question = textQuestionRepository.findById(item.getQuestionId())
                    .orElseThrow(() -> new RuntimeException("Question not found"));


            if (!question.getAssignment().getId().equals(assignment.getId())) {
                throw new RuntimeException("Invalid question for this assignment");
            }

            TextAnswer answer = new TextAnswer();
            answer.setQuestion(question);
            answer.setStudent(student);
            answer.setAnswer(item.getAnswer());
            answer.setEvaluated(false);

            textAnswerRepository.save(answer);
        }
    }


    // MCQ SUBMISSION
    public void submitMcqAssignment(
            SubmitMcqAssignmentRequest request,
            String studentEmail
    ) {

        User student = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        if (student.getRole() != Role.STUDENT)
            throw new RuntimeException("Not a student");

        if (!student.isEnabled())
            throw new RuntimeException("Student account is deactivated");


        Assignment assignment = assignmentRepository.findById(request.getAssignmentId())
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        if (!assignment.isActive())
            throw new RuntimeException("Assignment is removed");

        if (assignment.getType() != AssignmentType.MCQ)
            throw new RuntimeException("Not an MCQ assignment");


        SchoolClass schoolClass = assignment.getSchoolClass();

        studentClassRepository
                .findByStudentAndSchoolClassAndActiveTrue(student, schoolClass)
                .orElseThrow(() -> new RuntimeException("You are not assigned to this class"));


        if (!mcqAnswerRepository
                .findByQuestion_AssignmentAndStudent(assignment, student)
                .isEmpty()) {
            throw new RuntimeException("You have already submitted this assignment");
        }


        for (SubmitMcqAssignmentRequest.McqAnswerItem item : request.getAnswers()) {

            McqQuestion question = mcqQuestionRepository.findById(item.getQuestionId())
                    .orElseThrow(() -> new RuntimeException("MCQ not found"));

            // Ensure question belongs to the same assignment
            if (!question.getAssignment().getId().equals(assignment.getId())) {
                throw new RuntimeException("Invalid question for this assignment");
            }

            boolean correct = question.getCorrectOption()
                    .equalsIgnoreCase(item.getSelectedOption());

            McqAnswer answer = new McqAnswer();
            answer.setQuestion(question);
            answer.setStudent(student);
            answer.setSelectedOption(item.getSelectedOption());
            answer.setCorrect(correct);
            answer.setMarksObtained(correct ? question.getMarks() : 0);

            mcqAnswerRepository.save(answer);
        }
    }


    public StudentAssignmentViewResponse viewAssignmentWithQuestions(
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
            throw new RuntimeException("Assignment is removed");


        studentClassRepository
                .findByStudentAndSchoolClassAndActiveTrue(student, assignment.getSchoolClass())
                .orElseThrow(() -> new RuntimeException("You are not assigned to this class"));

        if (assignment.getType() == AssignmentType.MCQ) {

            var mcqs = mcqQuestionRepository
                    .findByAssignmentAndAssignment_ActiveTrue(assignment)
                    .stream()
                    .map(q -> new McqQuestionResponse(
                            q.getId(),
                            q.getQuestion(),
                            q.getOptionA(),
                            q.getOptionB(),
                            q.getOptionC(),
                            q.getOptionD(),
                            q.getMarks()
                    ))
                    .toList();

            return new StudentAssignmentViewResponse(
                    assignment.getId(),
                    assignment.getTitle(),
                    assignment.getDescription(),
                    assignment.getType().name(),
                    assignment.getDueDate(),
                    mcqs
            );
        }

        // TEXT
        var texts = textQuestionRepository
                .findByAssignmentAndAssignment_ActiveTrue(assignment)
                .stream()
                .map(q -> new TextQuestionResponse(
                        q.getId(),
                        q.getQuestion(),
                        q.getMarks()
                ))
                .toList();

        return new StudentAssignmentViewResponse(
                assignment.getId(),
                assignment.getTitle(),
                assignment.getDescription(),
                assignment.getType().name(),
                assignment.getDueDate(),
                texts
        );
    }


    public List<StudentSubmittedAssignmentResponse> getMySubmittedAssignments(String email) {

        User student = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        if (student.getRole() != Role.STUDENT)
            throw new RuntimeException("Not a student");

        if (!student.isEnabled())
            throw new RuntimeException("Student account is deactivated");


        StudentClass sc = studentClassRepository
                .findByStudentAndActiveTrue(student)
                .orElseThrow(() -> new RuntimeException("You are not assigned to any class"));

        SchoolClass schoolClass = sc.getSchoolClass();

        Set<Long> assignmentIds = new HashSet<>();


        mcqAnswerRepository.findByStudent(student)
                .forEach(a -> assignmentIds.add(a.getQuestion().getAssignment().getId()));


        textAnswerRepository.findByStudent(student)
                .forEach(a -> assignmentIds.add(a.getQuestion().getAssignment().getId()));

        return assignmentIds.stream()
                .map(id -> assignmentRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("Assignment not found")))
                .filter(Assignment::isActive)   // only active
                .filter(a -> a.getSchoolClass().getId().equals(schoolClass.getId())) // only own class
                .map(a -> {

                    boolean evaluated;

                    if (a.getType() == AssignmentType.MCQ) {
                        evaluated = true; // MCQ auto evaluated
                    } else {
                        evaluated = textAnswerRepository
                                .findByQuestion_AssignmentAndStudent(a, student)
                                .stream()
                                .allMatch(TextAnswer::isEvaluated);
                    }

                    return new StudentSubmittedAssignmentResponse(
                            a.getId(),
                            a.getTitle(),
                            a.getType(),
                            a.getDueDate(),
                            a.getSchoolClass().getName(),
                            evaluated
                    );
                })
                .toList();
    }


}
