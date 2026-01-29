package com.project.project.io;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ResetPasswordRequest {
    private String email;
    private String otp;

    @Size(min = 6,max=10)
    private String newPassword;
}
