package com.project.project.io;

import lombok.Data;

@Data
public class VerifyOtpRequest {
    private String email;
    private String otp;
}
