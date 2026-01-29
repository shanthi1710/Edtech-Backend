package com.project.project.service;

import com.project.project.entity.Role;
import com.project.project.entity.User;
import com.project.project.repository.SchoolClassRepository;
import com.project.project.repository.StudentClassRepository;
import com.project.project.repository.UserRepository;
import com.project.project.service.student.StudentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;


@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    UserRepository userRepository;
    @Mock
    StudentClassRepository studentClassRepository;
    @Mock
    SchoolClassRepository schoolClassRepository;

    @InjectMocks
    StudentService service;

    @Test
    void shouldReturnStudentDetails() {
        User student = new User();
        student.setId(1L);
        student.setRole(Role.STUDENT);
        student.setEnabled(true);
        student.setName("John");
        student.setEmail("j@mail.com");

        when(userRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentClassRepository.findByStudentAndActiveTrue(student))
                .thenReturn(Optional.empty());

        var res = service.getStudentDetails(1L);

        assertEquals("John", res.getName());
    }
}

