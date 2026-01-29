package com.project.project.service;

import com.project.project.entity.*;
import com.project.project.io.AssignmentResultResponse;
import com.project.project.repository.*;
import com.project.project.service.student.StudentResultService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentResultServiceTest {

    @Mock AssignmentRepository assignmentRepository;
    @Mock UserRepository userRepository;
    @Mock McqAnswerRepository mcqAnswerRepository;
    @Mock TextAnswerRepository textAnswerRepository;
    @Mock McqQuestionRepository mcqQuestionRepository;
    @Mock TextQuestionRepository textQuestionRepository;
    @Mock StudentClassRepository studentClassRepository;

    @InjectMocks
    StudentResultService service;

    @Test
    void studentGetsCorrectResultForMcqAssignment() {

        User student = new User();
        student.setRole(Role.STUDENT);
        student.setEnabled(true);

        SchoolClass cls = new SchoolClass();

        Assignment assignment = new Assignment();
        assignment.setId(1L);
        assignment.setType(AssignmentType.MCQ);
        assignment.setActive(true);
        assignment.setSchoolClass(cls);

        McqQuestion q1 = new McqQuestion();
        q1.setMarks(5);
        McqQuestion q2 = new McqQuestion();
        q2.setMarks(5);

        McqAnswer a1 = new McqAnswer();
        a1.setMarksObtained(5);
        McqAnswer a2 = new McqAnswer();
        a2.setMarksObtained(3);

        when(userRepository.findByEmail("s@mail.com")).thenReturn(Optional.of(student));
        when(assignmentRepository.findById(1L)).thenReturn(Optional.of(assignment));
        when(studentClassRepository.findByStudentAndSchoolClassAndActiveTrue(student, cls))
                .thenReturn(Optional.of(new StudentClass()));
        when(mcqQuestionRepository.findByAssignment(assignment)).thenReturn(List.of(q1, q2));
        when(mcqAnswerRepository.findByQuestion_AssignmentAndStudent(assignment, student))
                .thenReturn(List.of(a1, a2));
        when(textAnswerRepository.findByQuestion_AssignmentAndStudent(assignment, student))
                .thenReturn(List.of());

        AssignmentResultResponse res = service.getResult(1L, "s@mail.com");

        assertEquals(10, res.getTotalMarks());
        assertEquals(8, res.getObtainedMarks());
    }

    @Test
    void throwsIfStudentDidNotSubmit() {

        User student = new User();
        student.setRole(Role.STUDENT);
        student.setEnabled(true);

        SchoolClass cls = new SchoolClass();
        Assignment assignment = new Assignment();
        assignment.setActive(true);
        assignment.setSchoolClass(cls);

        when(userRepository.findByEmail("s@mail.com")).thenReturn(Optional.of(student));
        when(assignmentRepository.findById(1L)).thenReturn(Optional.of(assignment));
        when(studentClassRepository.findByStudentAndSchoolClassAndActiveTrue(student, cls))
                .thenReturn(Optional.of(new StudentClass()));
        when(mcqAnswerRepository.findByQuestion_AssignmentAndStudent(assignment, student))
                .thenReturn(List.of());
        when(textAnswerRepository.findByQuestion_AssignmentAndStudent(assignment, student))
                .thenReturn(List.of());

        assertThrows(RuntimeException.class, () ->
                service.getResult(1L, "s@mail.com")
        );
    }
}
