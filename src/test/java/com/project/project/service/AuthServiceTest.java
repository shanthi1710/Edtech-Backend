package com.project.project.service;

import com.project.project.entity.Role;
import com.project.project.entity.User;
import com.project.project.io.AuthResponse;
import com.project.project.io.LoginRequest;
import com.project.project.io.RegisterRequest;
import com.project.project.repository.UserRepository;
import com.project.project.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@org.junit.jupiter.api.extension.ExtendWith(MockitoExtension.class)
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    @Test
    void shouldRegisterStudent() {
        RegisterRequest request = new RegisterRequest();
        request.setName("John");
        request.setEmail("john@mail.com");
        request.setPassword("123456");

        when(userRepository.findByEmail("john@mail.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("123456")).thenReturn("hashed");

        authService.registerStudent(request);

        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldFailWhenEmailExists() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("john@mail.com");

        when(userRepository.findByEmail("john@mail.com"))
                .thenReturn(Optional.of(new User()));

        assertThrows(RuntimeException.class,
                () -> authService.registerStudent(request));
    }

    @Test
    void shouldLoginSuccessfully() {
        User user = new User();
        user.setEmail("john@mail.com");
        user.setPassword("hashed");
        user.setRole(Role.STUDENT);

        when(userRepository.findByEmail("john@mail.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("123456", "hashed")).thenReturn(true);
        when(jwtUtil.generateToken("john@mail.com")).thenReturn("jwt-token");

        LoginRequest login = new LoginRequest();
        login.setEmail("john@mail.com");
        login.setPassword("123456");

        AuthResponse response = authService.login(login);

        assertEquals("jwt-token", response.getToken());
        assertEquals("STUDENT", response.getRole());
    }

    @Test
    void shouldFailWhenPasswordWrong() {
        User user = new User();
        user.setPassword("hashed");

        when(userRepository.findByEmail("a@mail.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);

        LoginRequest login = new LoginRequest();
        login.setEmail("a@mail.com");
        login.setPassword("wrong");

        assertThrows(RuntimeException.class,
                () -> authService.login(login));
    }
}
