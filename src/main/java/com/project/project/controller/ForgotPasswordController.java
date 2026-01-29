package com.project.project.controller;

import com.project.project.io.*;
import com.project.project.service.ForgotPasswordService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/password")
@RequiredArgsConstructor
public class ForgotPasswordController {

    private final ForgotPasswordService forgotPasswordService;

    // STEP 1: SEND OTP
    @PostMapping("/forgot")
    public String forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        forgotPasswordService.sendOtp(request.getEmail());
        return "OTP sent to email";
    }

    // STEP 2: VERIFY OTP
    @PostMapping("/verify-otp")
    public String verifyOtp(@RequestBody VerifyOtpRequest request) {
        forgotPasswordService.verifyOtp(
                request.getEmail(),
                request.getOtp()
        );
        return "OTP verified successfully";
    }

    // STEP 3: RESET PASSWORD
    @PostMapping("/reset")
    public String resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        forgotPasswordService.resetPassword(
                request.getEmail(),
                request.getOtp(),
                request.getNewPassword()
        );
        return "Password reset successfully";
    }
}
