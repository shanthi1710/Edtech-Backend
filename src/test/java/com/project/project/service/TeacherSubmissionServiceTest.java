package com.project.project.service;


import com.project.project.entity.*;
import com.project.project.exception.AccessViolationException;

import com.project.project.exception.InactiveAccountException;

import com.project.project.io.TeacherAssignmentSubmissionsResponse;
import com.project.project.repository.*;
import com.project.project.service.teacher.TeacherSubmissionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TeacherSubmissionServiceTest {

    @Mock AssignmentRepository assignmentRepository;
    @Mock UserRepository userRepository;
    @Mock ClassTeacherRepository classTeacherRepository;
    @Mock StudentClassRepository studentClassRepository;
    @Mock TextAnswerRepository textAnswerRepository;
    @Mock McqAnswerRepository mcqAnswerRepository;

    @InjectMocks
    TeacherSubmissionService service;

    @Test
    void shouldReturnStudentSubmissions() {

        // 👨‍🏫 Teacher
        User teacher = new User();
        teacher.setEmail("t@mail.com");
        teacher.setEnabled(true);

        // 👨‍🎓 Student
        User student = new User();
        student.setId(2L);
        student.setName("Alice");

        SchoolClass cls = new SchoolClass();
        cls.setId(10L);
        cls.setActive(true);

        Assignment assignment = new Assignment();
        assignment.setId(5L);
        assignment.setActive(true);
        assignment.setSchoolClass(cls);

        StudentClass sc = new StudentClass();
        sc.setStudent(student);
        sc.setSchoolClass(cls);

        // Text answers
        TextAnswer t1 = new TextAnswer();
        t1.setMarksObtained(5);
        TextAnswer t2 = new TextAnswer();
        t2.setMarksObtained(3);

        // MCQ answers
        McqAnswer m1 = new McqAnswer();
        m1.setMarksObtained(2);

        when(userRepository.findByEmail("t@mail.com"))
                .thenReturn(Optional.of(teacher));

        when(assignmentRepository.findById(5L))
                .thenReturn(Optional.of(assignment));

        when(classTeacherRepository.findByTeacherAndSchoolClassAndActiveTrue(teacher, cls))
                .thenReturn(Optional.of(new ClassTeacher()));

        when(studentClassRepository.findBySchoolClassAndActiveTrue(cls))
                .thenReturn(List.of(sc));

        when(textAnswerRepository.findByQuestion_AssignmentAndStudent(assignment, student))
                .thenReturn(List.of(t1, t2));

        when(mcqAnswerRepository.findByQuestion_AssignmentAndStudent(assignment, student))
                .thenReturn(List.of(m1));

        List<TeacherAssignmentSubmissionsResponse> result =
                service.getAssignmentSubmissions(5L, "t@mail.com");

        assertEquals(1, result.size());
        assertEquals("Alice", result.get(0).getStudentName());
        assertEquals(10, result.get(0).getTotalMarksObtained());        // ✅ FIXED
        assertTrue(result.get(0).getSubmitted());
    }

    @Test
    void shouldRejectIfTeacherDisabled() {
        User teacher = new User();
        teacher.setEmail("t@mail.com");
        teacher.setEnabled(false);

        when(userRepository.findByEmail("t@mail.com"))
                .thenReturn(Optional.of(teacher));

        assertThrows(InactiveAccountException.class, () ->
                service.getAssignmentSubmissions(1L, "t@mail.com")
        );
    }

    @Test
    void shouldRejectIfTeacherNotAssigned() {

        User teacher = new User();
        teacher.setEnabled(true);

        SchoolClass cls = new SchoolClass();

        Assignment assignment = new Assignment();
        assignment.setActive(true);
        assignment.setSchoolClass(cls);

        when(userRepository.findByEmail("t@mail.com"))
                .thenReturn(Optional.of(teacher));

        when(assignmentRepository.findById(1L))
                .thenReturn(Optional.of(assignment));

        when(classTeacherRepository.findByTeacherAndSchoolClassAndActiveTrue(teacher, cls))
                .thenReturn(Optional.empty());

        assertThrows(AccessViolationException.class, () ->
                service.getAssignmentSubmissions(1L, "t@mail.com")
        );
    }
}
