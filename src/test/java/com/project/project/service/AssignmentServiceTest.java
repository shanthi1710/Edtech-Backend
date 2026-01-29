package com.project.project.service;

import com.project.project.entity.*;
import com.project.project.exception.AccessViolationException;
import com.project.project.io.CreateAssignmentRequest;
import com.project.project.repository.*;
import com.project.project.service.teacher.AssignmentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssignmentServiceTest {

    @Mock AssignmentRepository assignmentRepository;
    @Mock SchoolClassRepository classRepository;
    @Mock UserRepository userRepository;
    @Mock ClassTeacherRepository classTeacherRepository;

    @InjectMocks
    AssignmentService service;

    @Test
    void teacherCanCreateAssignment() {

        User teacher = new User();
        teacher.setId(1L);
        teacher.setRole(Role.TEACHER);
        teacher.setEnabled(true);
        teacher.setEmail("t@mail.com");

        SchoolClass schoolClass = new SchoolClass();
        schoolClass.setId(10L);
        schoolClass.setActive(true);

        CreateAssignmentRequest req = new CreateAssignmentRequest();
        req.setTitle("Math Test");
        req.setType(AssignmentType.MCQ);
        req.setDueDate(LocalDateTime.now());
        req.setClassId(10L);

        when(userRepository.findByEmail("t@mail.com"))
                .thenReturn(Optional.of(teacher));

        when(classRepository.findById(10L))
                .thenReturn(Optional.of(schoolClass));

        when(classTeacherRepository.findByTeacherAndSchoolClassAndActiveTrue(teacher, schoolClass))
                .thenReturn(Optional.of(new ClassTeacher()));

        service.createAssignment(req, "t@mail.com");

        verify(assignmentRepository).save(any(Assignment.class));
    }

    @Test
    void teacherCannotCreateAssignmentForUnassignedClass() {

        User teacher = new User();
        teacher.setId(1L);
        teacher.setRole(Role.TEACHER);
        teacher.setEnabled(true);
        teacher.setEmail("t@mail.com");

        SchoolClass schoolClass = new SchoolClass();
        schoolClass.setId(10L);
        schoolClass.setActive(true);

        CreateAssignmentRequest req = new CreateAssignmentRequest();
        req.setTitle("Math");
        req.setType(AssignmentType.MCQ);
        req.setDueDate(LocalDateTime.now());
        req.setClassId(10L);

        when(userRepository.findByEmail("t@mail.com"))
                .thenReturn(Optional.of(teacher));
        when(classRepository.findById(10L))
                .thenReturn(Optional.of(schoolClass));
        when(classTeacherRepository.findByTeacherAndSchoolClassAndActiveTrue(teacher, schoolClass))
                .thenReturn(Optional.empty());

        assertThrows(AccessViolationException.class,
                () -> service.createAssignment(req, "t@mail.com"));
    }
}
