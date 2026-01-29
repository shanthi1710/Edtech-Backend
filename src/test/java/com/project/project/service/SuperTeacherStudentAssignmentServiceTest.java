package com.project.project.service;

import com.project.project.entity.*;
import com.project.project.repository.SchoolClassRepository;
import com.project.project.repository.StudentClassRepository;
import com.project.project.repository.UserRepository;
import com.project.project.service.superteacher.SuperTeacherStudentAssignmentService;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@org.junit.jupiter.api.extension.ExtendWith(MockitoExtension.class)
class SuperTeacherStudentAssignmentServiceTest {

    @Mock
    SchoolClassRepository classRepository;

    @Mock
    UserRepository userRepository;

    @Mock
    StudentClassRepository studentClassRepository;

    @InjectMocks
    SuperTeacherStudentAssignmentService service;

    @Test
    void shouldAssignStudentToClass() {
        SchoolClass cls = new SchoolClass();
        cls.setId(1L);

        User student = new User();
        student.setId(10L);
        student.setRole(Role.STUDENT);

        when(classRepository.findById(1L)).thenReturn(Optional.of(cls));
        when(userRepository.findById(10L)).thenReturn(Optional.of(student));
        when(studentClassRepository.findByStudentAndActiveTrue(student))
                .thenReturn(Optional.empty());
        when(studentClassRepository.findByStudent(student))
                .thenReturn(Optional.empty());

        service.assignStudentToClass(1L, 10L);

        verify(studentClassRepository).save(any(StudentClass.class));
    }

    @Test
    void shouldRejectIfNotStudent() {
        User teacher = new User();
        teacher.setRole(Role.TEACHER);

        when(classRepository.findById(1L))
                .thenReturn(Optional.of(new SchoolClass()));
        when(userRepository.findById(2L))
                .thenReturn(Optional.of(teacher));

        assertThrows(RuntimeException.class,
                () -> service.assignStudentToClass(1L, 2L));
    }

    @Test
    void shouldRejectIfAlreadyAssigned() {
        User student = new User();
        student.setRole(Role.STUDENT);

        when(classRepository.findById(1L))
                .thenReturn(Optional.of(new SchoolClass()));
        when(userRepository.findById(10L))
                .thenReturn(Optional.of(student));
        when(studentClassRepository.findByStudentAndActiveTrue(student))
                .thenReturn(Optional.of(new StudentClass()));

        assertThrows(RuntimeException.class,
                () -> service.assignStudentToClass(1L, 10L));
    }
}
