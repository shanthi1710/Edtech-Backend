package com.project.project.service;

import com.project.project.entity.*;
import com.project.project.io.*;
import com.project.project.repository.*;
import com.project.project.service.student.StudentAssignmentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentAssignmentServiceTest {

    @Mock AssignmentRepository assignmentRepository;
    @Mock UserRepository userRepository;
    @Mock TextQuestionRepository textQuestionRepository;
    @Mock TextAnswerRepository textAnswerRepository;
    @Mock McqQuestionRepository mcqQuestionRepository;
    @Mock McqAnswerRepository mcqAnswerRepository;
    @Mock StudentClassRepository studentClassRepository;

    @InjectMocks
    StudentAssignmentService service;

    @Test
    void studentCanSubmitTextAssignment() {

        User student = new User();
        student.setRole(Role.STUDENT);
        student.setEnabled(true);

        SchoolClass cls = new SchoolClass();
        Assignment assignment = new Assignment();
        assignment.setType(AssignmentType.TEXT);
        assignment.setActive(true);
        assignment.setSchoolClass(cls);
        assignment.setId(1L);

        TextQuestion q = new TextQuestion();
        q.setId(10L);
        q.setAssignment(assignment);

        SubmitTextAssignmentRequest.TextAnswerItem item = new SubmitTextAssignmentRequest.TextAnswerItem();
        item.setQuestionId(10L);
        item.setAnswer("Java is OOP");

        SubmitTextAssignmentRequest req = new SubmitTextAssignmentRequest();
        req.setAssignmentId(1L);
        req.setAnswers(List.of(item));

        when(userRepository.findByEmail("s@mail.com")).thenReturn(Optional.of(student));
        when(assignmentRepository.findById(1L)).thenReturn(Optional.of(assignment));
        when(studentClassRepository.findByStudentAndSchoolClassAndActiveTrue(student, cls))
                .thenReturn(Optional.of(new StudentClass()));
        when(textQuestionRepository.findById(10L)).thenReturn(Optional.of(q));
        when(textAnswerRepository.findByQuestion_AssignmentAndStudent(assignment, student))
                .thenReturn(List.of());

        service.submitTextAssignment(req, "s@mail.com");

        verify(textAnswerRepository, times(1)).save(any(TextAnswer.class));
    }

    @Test
    void studentCanSubmitMcqAssignment() {

        User student = new User();
        student.setRole(Role.STUDENT);
        student.setEnabled(true);

        SchoolClass cls = new SchoolClass();
        Assignment assignment = new Assignment();
        assignment.setType(AssignmentType.MCQ);
        assignment.setActive(true);
        assignment.setSchoolClass(cls);
        assignment.setId(1L);

        McqQuestion q = new McqQuestion();
        q.setId(5L);
        q.setCorrectOption("B");
        q.setMarks(2);
        q.setAssignment(assignment);

        SubmitMcqAssignmentRequest.McqAnswerItem item = new SubmitMcqAssignmentRequest.McqAnswerItem();
        item.setQuestionId(5L);
        item.setSelectedOption("B");

        SubmitMcqAssignmentRequest req = new SubmitMcqAssignmentRequest();
        req.setAssignmentId(1L);
        req.setAnswers(List.of(item));

        when(userRepository.findByEmail("s@mail.com")).thenReturn(Optional.of(student));
        when(assignmentRepository.findById(1L)).thenReturn(Optional.of(assignment));
        when(studentClassRepository.findByStudentAndSchoolClassAndActiveTrue(student, cls))
                .thenReturn(Optional.of(new StudentClass()));
        when(mcqQuestionRepository.findById(5L)).thenReturn(Optional.of(q));
        when(mcqAnswerRepository.findByQuestion_AssignmentAndStudent(assignment, student))
                .thenReturn(List.of());

        service.submitMcqAssignment(req, "s@mail.com");

        verify(mcqAnswerRepository, times(1)).save(any(McqAnswer.class));
    }
}
