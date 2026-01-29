package com.project.project.service;

import com.project.project.entity.*;
import com.project.project.io.TeacherResponse;
import com.project.project.repository.ClassTeacherRepository;
import com.project.project.repository.SchoolClassRepository;
import com.project.project.repository.UserRepository;
import com.project.project.service.superteacher.SuperTeacherClassAssignmentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SuperTeacherClassAssignmentServiceTest {

    @Mock UserRepository userRepository;
    @Mock SchoolClassRepository schoolClassRepository;
    @Mock ClassTeacherRepository classTeacherRepository;

    @InjectMocks
    SuperTeacherClassAssignmentService service;

    @Test
    void shouldAssignTeacherToClass() {
        User teacher = new User();
        teacher.setId(1L);
        teacher.setRole(Role.TEACHER);
        teacher.setEnabled(true);

        SchoolClass schoolClass = new SchoolClass();
        schoolClass.setId(10L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(teacher));
        when(schoolClassRepository.findById(10L)).thenReturn(Optional.of(schoolClass));
        when(classTeacherRepository.findByTeacherAndSchoolClass(teacher, schoolClass))
                .thenReturn(Optional.empty());

        service.assignTeacherToClass(10L, 1L);

        verify(classTeacherRepository).save(any(ClassTeacher.class));
    }

    @Test
    void shouldThrowIfAlreadyAssigned() {
        User teacher = new User();
        teacher.setId(1L);
        teacher.setRole(Role.TEACHER);
        teacher.setEnabled(true);

        SchoolClass schoolClass = new SchoolClass();
        schoolClass.setId(10L);

        ClassTeacher ct = new ClassTeacher();
        ct.setTeacher(teacher);
        ct.setSchoolClass(schoolClass);
        ct.setActive(true);

        when(userRepository.findById(1L)).thenReturn(Optional.of(teacher));
        when(schoolClassRepository.findById(10L)).thenReturn(Optional.of(schoolClass));
        when(classTeacherRepository.findByTeacherAndSchoolClass(teacher, schoolClass))
                .thenReturn(Optional.of(ct));

        assertThrows(RuntimeException.class,
                () -> service.assignTeacherToClass(10L, 1L));
    }

    @Test
    void shouldReturnTeachersOfClass() {
        User teacher = new User();
        teacher.setId(1L);
        teacher.setName("Mr. John");
        teacher.setEmail("john@mail.com");
        teacher.setRole(Role.TEACHER);
        teacher.setEnabled(true);

        SchoolClass schoolClass = new SchoolClass();
        schoolClass.setId(10L);

        ClassTeacher ct = new ClassTeacher();
        ct.setTeacher(teacher);
        ct.setSchoolClass(schoolClass);
        ct.setActive(true);

        when(schoolClassRepository.findById(10L)).thenReturn(Optional.of(schoolClass));
        when(classTeacherRepository.findBySchoolClassAndActiveTrue(schoolClass))
                .thenReturn(List.of(ct));
        when(userRepository.findById(1L)).thenReturn(Optional.of(teacher));

        List<TeacherResponse> res = service.getTeachersOfClass(10L);

        assertEquals(1, res.size());
        assertEquals("Mr. John", res.get(0).getName());
    }
}

