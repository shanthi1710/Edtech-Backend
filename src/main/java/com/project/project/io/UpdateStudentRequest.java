package com.project.project.io;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateStudentRequest {

    @NotBlank
    private String name;

    @Email
    private String email;
}
