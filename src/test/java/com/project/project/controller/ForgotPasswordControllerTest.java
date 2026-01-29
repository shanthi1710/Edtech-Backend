package com.project.project.controller;

import com.project.project.TestDatabaseCleaner;
import com.project.project.entity.PasswordResetOtp;
import com.project.project.entity.Role;
import com.project.project.entity.User;
import com.project.project.repository.PasswordResetOtpRepository;
import com.project.project.repository.StudentClassRepository;
import com.project.project.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ForgotPasswordControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordResetOtpRepository otpRepository;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    TestDatabaseCleaner cleaner;

    @BeforeEach
    void setup() {
        cleaner.clear();
    }

    @Test
    void fullForgotPasswordFlow() throws Exception {

        // 1️⃣ Create user
        User user = new User();
        user.setName("Test User");
        user.setEmail("test@mail.com");
        user.setPassword(encoder.encode("old123"));
        user.setRole(Role.STUDENT);
        userRepository.save(user);


        // 2️⃣ Send OTP
        mockMvc.perform(post("/api/password/forgot")
                        .contentType("application/json")
                        .content("""
                                { "email":"test@mail.com" }
                                """))
                .andExpect(status().isOk());

        PasswordResetOtp otp = otpRepository.findAll().get(0);

        // 3️⃣ Verify OTP
        mockMvc.perform(post("/api/password/verify-otp")
                        .contentType("application/json")
                        .content("""
                                {
                                  "email":"test@mail.com",
                                  "otp":"%s"
                                }
                                """.formatted(otp.getOtp())))
                .andExpect(status().isOk());

        // 4️⃣ Reset password
        mockMvc.perform(post("/api/password/reset")
                        .contentType("application/json")
                        .content("""
                                {
                                  "email":"test@mail.com",
                                  "otp":"%s",
                                  "newPassword":"newpass"
                                }
                                """.formatted(otp.getOtp())))
                .andExpect(status().isOk());

        // 5️⃣ Verify password changed
        User updated = userRepository.findByEmail("test@mail.com").get();
        assertTrue(encoder.matches("newpass", updated.getPassword()));
    }
}
