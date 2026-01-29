package com.project.project.controller;


import com.project.project.io.AuthResponse;
import com.project.project.io.LoginRequest;
import com.project.project.io.RegisterRequest;
import com.project.project.service.AuthService;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // STUDENT REGISTER
    @PostMapping("/register")
    public String register(@Valid @RequestBody RegisterRequest request) {
        authService.registerStudent(request);
        return "Student registered successfully";
    }

    // LOGIN
    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
