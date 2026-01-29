package com.project.project.service;

import com.project.project.entity.*;
import com.project.project.io.SuperTeacherUpdateTeacherRequest;
import com.project.project.repository.*;
import com.project.project.service.teacher.TeacherService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TeacherServiceTest {

    @Mock UserRepository userRepository;
    @Mock ClassTeacherRepository classTeacherRepository;
    @Mock SchoolClassRepository schoolClassRepository;
    @Mock StudentClassRepository studentClassRepository;

    @InjectMocks
    TeacherService service;

    @Test
    void shouldGetTeacherDetails() {
        User teacher = new User();
        teacher.setId(1L);
        teacher.setName("John");
        teacher.setEmail("j@mail.com");
        teacher.setRole(Role.TEACHER);
        teacher.setEnabled(true);

        when(userRepository.findById(1L)).thenReturn(Optional.of(teacher));
        when(classTeacherRepository.findByTeacherAndActiveTrue(teacher))
                .thenReturn(List.of());

        var res = service.getTeacher(1L);

        assertEquals("John", res.getName());
    }

    @Test
    void shouldDeactivateTeacher() {
        User teacher = new User();
        teacher.setId(1L);
        teacher.setRole(Role.TEACHER);
        teacher.setEnabled(true);

        when(userRepository.findById(1L)).thenReturn(Optional.of(teacher));

        service.removeTeacher(1L);

        assertFalse(teacher.isEnabled());
        verify(userRepository).save(teacher);
    }

    @Test
    void shouldRestoreTeacher() {
        User teacher = new User();
        teacher.setId(1L);
        teacher.setRole(Role.TEACHER);
        teacher.setEnabled(false);

        when(userRepository.findById(1L)).thenReturn(Optional.of(teacher));

        service.restoreTeacher(1L);

        assertTrue(teacher.isEnabled());
    }

    @Test
    void shouldUpdateTeacher() {
        User teacher = new User();
        teacher.setId(1L);
        teacher.setRole(Role.TEACHER);
        teacher.setEnabled(true);

        when(userRepository.findById(1L)).thenReturn(Optional.of(teacher));

        SuperTeacherUpdateTeacherRequest req = new SuperTeacherUpdateTeacherRequest();
        req.setName("New Name");

        service.updateTeacher(1L, req);

        assertEquals("New Name", teacher.getName());
        verify(userRepository).save(teacher);
    }
}
