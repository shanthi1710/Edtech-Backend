package com.project.project.service;

import com.project.project.entity.*;
import com.project.project.exception.BusinessException;
import com.project.project.io.SuperTeacherRequest;
import com.project.project.repository.ClassTeacherRepository;
import com.project.project.repository.SchoolClassRepository;
import com.project.project.repository.StudentClassRepository;
import com.project.project.repository.UserRepository;
import com.project.project.service.superteacher.SuperTeacherService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SuperTeacherServiceTest {

    @Mock UserRepository userRepository;
    @Mock StudentClassRepository studentClassRepository;
    @Mock ClassTeacherRepository classTeacherRepository;
    @Mock SchoolClassRepository schoolClassRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock EmailService emailService;

    @InjectMocks
    SuperTeacherService service;

    // ---------------- ADD STUDENT ----------------

    @Test
    void shouldAddStudentWithClass() {

        SuperTeacherRequest req = new SuperTeacherRequest();
        req.setName("John");
        req.setEmail("john@mail.com");
        req.setPassword("123");
        req.setRole(Role.STUDENT);
        req.setClassId(1L);

        SchoolClass cls = new SchoolClass();
        cls.setId(1L);

        when(userRepository.findByEmail("john@mail.com"))
                .thenReturn(Optional.empty());
        when(passwordEncoder.encode("123")).thenReturn("hashed");
        when(schoolClassRepository.findById(1L))
                .thenReturn(Optional.of(cls));

        service.addUser(req);

        verify(userRepository).save(any(User.class));
        verify(studentClassRepository).save(any(StudentClass.class));
        verify(emailService).sendNewUserWelcomeMail(any(User.class), eq("123"));
    }

    // ---------------- ADD TEACHER ----------------

    @Test
    void shouldAddTeacherWithClass() {

        SuperTeacherRequest req = new SuperTeacherRequest();
        req.setName("Alex");
        req.setEmail("alex@mail.com");
        req.setPassword("123");
        req.setRole(Role.TEACHER);
        req.setClassId(1L);

        SchoolClass cls = new SchoolClass();
        cls.setId(1L);

        when(userRepository.findByEmail("alex@mail.com"))
                .thenReturn(Optional.empty());
        when(passwordEncoder.encode("123")).thenReturn("hashed");
        when(schoolClassRepository.findById(1L))
                .thenReturn(Optional.of(cls));

        service.addUser(req);

        verify(userRepository).save(any(User.class));
        verify(classTeacherRepository).save(any(ClassTeacher.class));
        verify(emailService).sendNewUserWelcomeMail(any(User.class), eq("123"));
    }

    // ---------------- VALIDATION ----------------

    @Test
    void shouldRejectDuplicateEmail() {

        SuperTeacherRequest req = new SuperTeacherRequest();
        req.setEmail("dup@mail.com");
        req.setRole(Role.STUDENT);

        when(userRepository.findByEmail("dup@mail.com"))
                .thenReturn(Optional.of(new User()));

        assertThrows(BusinessException.class,
                () -> service.addUser(req));
    }

    @Test
    void shouldRejectSuperTeacher() {

        SuperTeacherRequest req = new SuperTeacherRequest();
        req.setRole(Role.SUPER_TEACHER);

        assertThrows(BusinessException.class,
                () -> service.addUser(req));
    }

    @Test
    void shouldRejectInvalidClass() {

        SuperTeacherRequest req = new SuperTeacherRequest();
        req.setName("John");
        req.setEmail("john@mail.com");
        req.setPassword("123");
        req.setRole(Role.STUDENT);
        req.setClassId(99L);

        when(userRepository.findByEmail("john@mail.com"))
                .thenReturn(Optional.empty());
        when(schoolClassRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(BusinessException.class,
                () -> service.addUser(req));
    }
}
