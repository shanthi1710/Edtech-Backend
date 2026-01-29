package com.project.project.service;

import com.project.project.entity.PasswordResetOtp;
import com.project.project.entity.User;
import com.project.project.repository.PasswordResetOtpRepository;
import com.project.project.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@org.junit.jupiter.api.extension.ExtendWith(MockitoExtension.class)
class ForgotPasswordServiceTest {

    @Mock
    UserRepository userRepository;

    @Mock
    PasswordResetOtpRepository otpRepository;

    @Mock
    EmailService emailService;

    @Mock
    PasswordEncoder passwordEncoder;

    @InjectMocks
    ForgotPasswordService forgotPasswordService;

    @Test
    void shouldSendOtp() {
        User user = new User();
        user.setEmail("a@mail.com");

        when(userRepository.findByEmail("a@mail.com"))
                .thenReturn(Optional.of(user));

        forgotPasswordService.sendOtp("a@mail.com");

        verify(otpRepository).save(any(PasswordResetOtp.class));
        verify(emailService).sendOtp(eq("a@mail.com"), anyString());
    }

    @Test
    void shouldVerifyOtp() {
        PasswordResetOtp otp = new PasswordResetOtp();
        otp.setExpiryTime(LocalDateTime.now().plusMinutes(5));

        when(otpRepository.findTopByEmailAndOtpAndUsedFalse("a@mail.com", "123456"))
                .thenReturn(Optional.of(otp));

        assertDoesNotThrow(() ->
                forgotPasswordService.verifyOtp("a@mail.com", "123456"));
    }

    @Test
    void shouldResetPassword() {
        PasswordResetOtp otp = new PasswordResetOtp();
        otp.setExpiryTime(LocalDateTime.now().plusMinutes(5));

        User user = new User();
        user.setEmail("a@mail.com");

        when(otpRepository.findTopByEmailAndOtpAndUsedFalse("a@mail.com", "123456"))
                .thenReturn(Optional.of(otp));
        when(userRepository.findByEmail("a@mail.com"))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.encode("new123")).thenReturn("hashed");

        forgotPasswordService.resetPassword("a@mail.com", "123456", "new123");

        verify(userRepository).save(user);
        verify(otpRepository).save(otp);
        assertTrue(otp.isUsed());
    }
}

