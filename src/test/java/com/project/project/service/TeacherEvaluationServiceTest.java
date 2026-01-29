package com.project.project.service;

import com.project.project.entity.*;
import com.project.project.exception.AccessViolationException;
import com.project.project.exception.InactiveAccountException;
import com.project.project.io.EvaluateTextAnswersBulkRequest;
import com.project.project.repository.*;
import com.project.project.service.teacher.TeacherEvaluationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TeacherEvaluationServiceTest {

    @Mock TextAnswerRepository textAnswerRepository;
    @Mock AssignmentRepository assignmentRepository;
    @Mock UserRepository userRepository;
    @Mock ClassTeacherRepository classTeacherRepository;
    @Mock StudentClassRepository studentClassRepository;

    @InjectMocks
    TeacherEvaluationService service;

    // ===================== GET TEXT SUBMISSIONS =====================

    @Test
    void shouldReturnStudentTextSubmissions() {

        User teacher = new User();
        teacher.setId(1L);
        teacher.setEmail("t@mail.com");
        teacher.setRole(Role.TEACHER);
        teacher.setEnabled(true);

        User student = new User();
        student.setId(2L);
        student.setName("Alice");
        student.setEnabled(true);

        SchoolClass cls = new SchoolClass();
        cls.setId(3L);
        cls.setActive(true);

        Assignment assignment = new Assignment();
        assignment.setId(4L);
        assignment.setActive(true);
        assignment.setSchoolClass(cls);

        TextQuestion q = new TextQuestion();
        q.setQuestion("What is Java?");
        q.setAssignment(assignment);

        TextAnswer ans = new TextAnswer();
        ans.setId(10L);
        ans.setStudent(student);
        ans.setQuestion(q);
        ans.setAnswer("Java is OOP");
        ans.setMarksObtained(7);
        ans.setEvaluated(true);

        when(userRepository.findByEmail("t@mail.com")).thenReturn(Optional.of(teacher));
        when(assignmentRepository.findById(4L)).thenReturn(Optional.of(assignment));
        when(classTeacherRepository.findByTeacherAndSchoolClassAndActiveTrue(teacher, cls))
                .thenReturn(Optional.of(new ClassTeacher()));
        when(userRepository.findById(2L)).thenReturn(Optional.of(student));
        when(studentClassRepository.findByStudentAndSchoolClassAndActiveTrue(student, cls))
                .thenReturn(Optional.of(new StudentClass()));
        when(textAnswerRepository
                .findByQuestion_Assignment_IdAndStudent_IdAndQuestion_Assignment_ActiveTrue(4L, 2L))
                .thenReturn(List.of(ans));

        var result = service.getTextSubmissionsByStudent(4L, 2L, "t@mail.com");

        assertEquals(1, result.size());
        assertEquals("Alice", result.get(0).getStudentName());
        assertEquals("Java is OOP", result.get(0).getAnswer());
    }

    @Test
    void shouldRejectIfTeacherInactive() {

        User teacher = new User();
        teacher.setEmail("t@mail.com");
        teacher.setRole(Role.TEACHER);
        teacher.setEnabled(false);

        when(userRepository.findByEmail("t@mail.com")).thenReturn(Optional.of(teacher));

        assertThrows(InactiveAccountException.class, () ->
                service.getTextSubmissionsByStudent(1L, 2L, "t@mail.com")
        );
    }

    // ===================== BULK EVALUATION =====================

    @Test
    void shouldEvaluateTextAnswers() {

        User teacher = new User();
        teacher.setEmail("t@mail.com");

        SchoolClass cls = new SchoolClass();
        cls.setId(3L);

        Assignment assignment = new Assignment();
        assignment.setSchoolClass(cls);

        TextQuestion q = new TextQuestion();
        q.setAssignment(assignment);

        TextAnswer answer = new TextAnswer();
        answer.setId(5L);
        answer.setQuestion(q);

        when(textAnswerRepository.findById(5L)).thenReturn(Optional.of(answer));
        when(userRepository.findByEmail("t@mail.com")).thenReturn(Optional.of(teacher));
        when(classTeacherRepository.findByTeacherAndSchoolClassAndActiveTrue(teacher, cls))
                .thenReturn(Optional.of(new ClassTeacher()));

        EvaluateTextAnswersBulkRequest.TextEvaluationItem item =
                new EvaluateTextAnswersBulkRequest.TextEvaluationItem();
        item.setTextAnswerId(5L);
        item.setMarksObtained(9);

        EvaluateTextAnswersBulkRequest req = new EvaluateTextAnswersBulkRequest();
        req.setEvaluations(List.of(item));

        service.evaluateTextAnswersBulk(req, "t@mail.com");

        verify(textAnswerRepository).save(answer);
        assertTrue(answer.isEvaluated());
        assertEquals(9, answer.getMarksObtained());
    }

    @Test
    void shouldRejectEvaluationIfTeacherNotAssigned() {

        TextAnswer answer = new TextAnswer();
        TextQuestion q = new TextQuestion();
        Assignment assignment = new Assignment();
        SchoolClass cls = new SchoolClass();
        assignment.setSchoolClass(cls);
        q.setAssignment(assignment);
        answer.setQuestion(q);

        when(textAnswerRepository.findById(1L)).thenReturn(Optional.of(answer));
        when(userRepository.findByEmail("t@mail.com")).thenReturn(Optional.of(new User()));
        when(classTeacherRepository.findByTeacherAndSchoolClassAndActiveTrue(any(), any()))
                .thenReturn(Optional.empty());

        EvaluateTextAnswersBulkRequest.TextEvaluationItem item =
                new EvaluateTextAnswersBulkRequest.TextEvaluationItem();
        item.setTextAnswerId(1L);
        item.setMarksObtained(5);

        EvaluateTextAnswersBulkRequest req = new EvaluateTextAnswersBulkRequest();
        req.setEvaluations(List.of(item));

        assertThrows(AccessViolationException.class, () ->
                service.evaluateTextAnswersBulk(req, "t@mail.com")
        );
    }
}
